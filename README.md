# PDF Digital Signature Service (PKCS#11)

A Spring Boot REST API that digitally signs PDF documents using a **PKCS#11 cryptographic token** (HSM, smart card, or the SoftHSM2 software simulator for development/testing).

The private key **never leaves the token** — the actual RSA signature is computed inside the hardware device. The application only asks the token to sign; it never extracts or exports the private key.

---

## How It Works

### High-level flow

```
┌──────────┐   POST /sign   ┌────────────────────┐   PKCS#11 C_Sign   ┌──────────────┐
│  Client  │ ─────────────► │  Spring Boot REST   │ ─────────────────► │  HSM / Token   │
│ (browser │                │  API (pdf-signer)   │ ◄───────────────── │  (SoftHSM2)   │
│  /Postman)│ ◄──────────── │                    │      signature     └──────────────┘
└──────────┘   signed PDF   └────────────────────┘
```

### Step by step

1. **Upload** — the client sends a PDF via `POST /sign` (multipart form-data, field `file`). The controller validates it (non-empty and starts with the `%PDF` header) and returns a JSON error for invalid input.

2. **Get the signing key** — `Pkcs11KeyStoreProvider.getSigningEntry()` looks up the key alias (`signingkey` by default) on the token:
   - already present → returned,
   - missing and `pkcs11.generate-if-missing=true` → an **RSA key pair is generated *inside* the token** (`KeyPairGenerator.getInstance("RSA", SunPKCS11Provider)`), wrapped in a **self-signed X.509 certificate** (Bouncy Castle) and stored with `setKeyEntry(...)`. The private key never leaves the token.
   - missing and generation disabled → the request fails with a clear message.

3. **Build the signature structure** — `PdfSigningServiceImpl` loads the PDF with PDFBox and creates a `PDSignature` (`Filter /Adobe.PPKLite`, `SubFilter /adbe.pkcs7.detached`). PDFBox is given a `SignatureInterface` that:
   - hashes the PDF byte ranges (SHA-256),
   - calls `BouncyCastleCmsSignatureBuilder` to build a **detached CMS (PKCS#7)** signature container,
   - delegates the cryptographic signing to `Pkcs11TokenSigner` → `Signature.getInstance("SHA256withRSA", provider)`, which performs the operation **on the token**.

4. **Embed** — PDFBox performs an **incremental save**: the original PDF bytes are left untouched and the CMS signature is appended inside a `/ByteRange`-protected envelope.

5. **Return** — the signed PDF is streamed back as `application/pdf` (`signed_<name>.pdf`) for download.

### After signing (verification)

Anyone opening the PDF in Adobe Acrobat/Reader can verify:
- **"Document not modified"** — guaranteed by the `/ByteRange` + CMS integrity check.
- **Identity/trust** — the signature is valid but the signer identity only appears **trusted** if the signer's certificate (downloadable via `GET /certificate`) was installed in the reader/OS trusted certificate store. The certificate is self-signed, so this step is required to see a green "trusted" badge.

---

## Architecture & Modules

```
src/main/java/com/example/pdf_signer/
├── PdfSignerApplication.java            # Spring Boot entry point
├── PdfSignerController.java             # REST endpoints (/sign, /health, /certificate, /)
├── config/
│   └── Pkcs11Properties.java            # @ConfigurationProperties (prefix "pkcs11")
├── keystore/
│   ├── KeyStoreProvider.java            # Interface: token access, cert export
│   └── Pkcs11KeyStoreProvider.java      # SunPKCS11 wiring, config resolution,
│                                        #   auto-DLL detection, key generation,
│                                        #   self-signed certificate provisioning
├── service/
│   ├── PdfSigningService.java           # Interface
│   └── PdfSigningServiceImpl.java       # PDFBox sign/embed orchestration
├── signature/
│   ├── CmsSignatureBuilder.java         # Interface
│   └── BouncyCastleCmsSignatureBuilder.java  # detached CMS (PKCS#7) build
└── signer/
    ├── TokenSigner.java                 # Interface
    └── Pkcs11TokenSigner.java           # signature = Signature.getInstance(..., provider)

src/main/resources/
├── application.properties               # application + pkcs11.* configuration
└── pkcs11.cfg                           # base SunPKCS11 config (name/library/slot)
```

The `pkcs11.cfg` file is used as a **base template**: on Windows the app reads it, overrides the `library` line with the auto-detected SoftHSM2 DLL and replaces `slot` with `slotListIndex = 0`, then writes a temporary config file for the `SunPKCS11` provider.

---

## Tech Stack

| Technology    | Version        | Purpose                                   |
|---------------|----------------|-------------------------------------------|
| Java          | 17+            | Runtime (also tested on JDK 26)           |
| Spring Boot   | 3.4.1          | REST framework                            |
| Apache PDFBox | 3.0.1          | PDF manipulation & signature embedding    |
| Bouncy Castle | 1.78           | CMS/PKCS#7 signature structure            |
| Lombok        | 1.18.46        | Boilerplate reduction                     |
| SoftHSM2      | 2.5 (Windows)  | PKCS#11 token (development/testing)       |

---

## Quick Start (Windows)

### 1. Install SoftHSM2

```powershell
choco install softhsm -y      # requires an elevated (Administrator) shell
```

The app auto-detects the SoftHSM2 DLL on Windows (checks `D:\SoftHSM2`, `C:\Program Files\SoftHSM2`, x86 and `C:\SoftHSM2` variants, preferring the **64-bit** `softhsm2-x64.dll` on 64-bit JDKs), so no library config is normally needed.

### 2. Initialize a token

```powershell
$env:SOFTHSM2_CONF='D:\SoftHSM2\etc\softhsm2.conf'   # adjust to your install
$env:Path="D:\SoftHSM2\bin;$env:Path"
& "D:\SoftHSM2\bin\softhsm2-util.exe" --init-token --free --label "MyToken" --pin 123456 --so-pin 12345678
```

### 3. Run the service

```powershell
cd C:\Users\Mnl\Downloads\digital-signature-RootCA-main\digital-signature-RootCA-main
Set-ExecutionPolicy -Scope Process Bypass   # if PowerShell blocks the script
.\run.ps1
```

`run.ps1` sets `SOFTHSM2_CONF`, adds SoftHSM2's `bin`/`lib` and a JDK to `PATH`, then runs `mvnw.cmd spring-boot:run`.

> **HSM PIN (never committed!)** — the PIN is supplied at runtime via the `PKCS11_PIN` environment variable; there is **no PIN in any Git file**. For local dev, `run.ps1` picks it up from a gitignored `.pkcs11.env` file (create it with `PKCS11_PIN=123456`), or you can set `$env:PKCS11_PIN` yourself. In production, inject it via a secrets manager (Vault, AWS/GCP/Azure secrets) — the app fails fast at startup if it's missing.

Without the script, the equivalent is:

```powershell
$env:SOFTHSM2_CONF = 'D:\SoftHSM2\etc\softhsm2.conf'
$env:Path          = "D:\SoftHSM2\bin;D:\SoftHSM2\lib;$env:Path"
.\mvnw.cmd spring-boot:run
```

### 4. Sign a PDF

Browser: open `http://localhost:8080/` and use the upload form.

Postman: `POST http://localhost:8080/sign`, Body → **form-data**, key `file` (type File) → choose your PDF.

cURL:
```powershell
curl.exe -F "file=@document.pdf" http://localhost:8080/sign --output signed.pdf
```

On the first sign the app auto-generates the `signingkey` RSA pair inside the token (see log: *"No key found on token... Generating RSA-2048 key pair inside the token"*).

### 5. Make signatures trusted

1. Download the signer certificate: `GET http://localhost:8080/certificate` (Postman → Send and Download).
2. Double-click the `.cer` → *Install Certificate* → *Current User* → *Trusted Root Certification Authorities*.
3. Re-open the signed PDF — the signature now shows as trusted.

> The certificate is generated once when the key is first created. If you change `pkcs11.cert-subject-dn`, delete & re-initialize the token (`softhsm2-util --delete-token --token "MyToken"` then `--init-token ...`) so a new key/certificate is generated with the new DN.

---

## Quick Start (Linux)

```bash
# 1. Install
sudo apt install softhsm2

# 2. Initialize token (note the slot number printed)
softhsm2-util --init-token --free --label "MyToken" --pin 123456 --so-pin 12345678

# 3. Point pkcs11.cfg at your SoftHSM library + slot
#    src/main/resources/pkcs11.cfg
#    library = /usr/lib/softhsm/libsofthsm2.so
#    slot    = YOUR_SLOT

# 4. Run
./mvnw spring-boot:run

# 5. Sign
curl -F "file=@document.pdf" http://localhost:8080/sign --output signed.pdf
```

---

## API Endpoints

| Method | Path         | Description                                                |
|--------|--------------|------------------------------------------------------------|
| `GET`  | `/`          | HTML upload form                                           |
| `GET`  | `/health`    | Health check (`{"status":"UP",...}`)                       |
| `POST` | `/sign`      | Upload PDF (`file` field) → returns the signed PDF         |
| `GET`  | `/certificate` | Download the signer's self-signed certificate as `.cer`  |

---

## Configuration Reference

`application.properties` / env vars / `--pkcs11.*` CLI arguments (highest precedence — CLI, then env, then property file).

| Property                  | Env var             | Description                                            | Default |
|---------------------------|---------------------|--------------------------------------------------------|---------|
| `pkcs11.config-path`      | `PKCS11_CONFIG_PATH`| Base PKCS#11 config file                               | `classpath:pkcs11.cfg` |
| `pkcs11.pin`              | `PKCS11_PIN`        | Token user PIN (**env/secrets manager only — never hardcode**) | required |
| `pkcs11.alias`            | `PKCS11_ALIAS`      | Key alias used for search/signing                      | `signingkey` |
| `pkcs11.library`          | `PKCS11_LIBRARY`    | Override the PKCS#11 library (e.g. Windows DLL)        | auto-detected on Windows |
| `pkcs11.slot`             | `PKCS11_SLOT`       | Override the token slot number                         | auto (`slotListIndex=0` on Windows) |
| `pkcs11.key-size`         | –                   | RSA key size for auto-generated keys                   | `2048` |
| `pkcs11.generate-if-missing` | –                | Auto-generate a key when the alias has none on the token | `true` |
| `pkcs11.cert-subject-dn`  | –                   | RFC 2253 subject DN of the self-signed certificate     | `CN=PDF Signer, O=MyOrg` |
| `pkcs11.cert-validity-days` | –                | Validity of the generated certificate                  | `3650` |

**Windows example:**

```properties
pkcs11.cert-subject-dn=CN=PDF Signer, O=Isicod
pkcs11.library=C:/Program Files/SoftHSM2/lib/softhsm2-x64.dll
pkcs11.slot=0
```

> When `pkcs11.library`/`pkcs11.slot` are set, a temporary config is generated from the base file with those values substituted, then handed to the SunPKCS11 provider.

---

## Troubleshooting

| Symptom | Cause / Fix |
|---------|-------------|
| `CKR_GENERAL_ERROR` at startup | SoftHSM2 can't find its config. Set `$env:SOFTHSM2_CONF` to the `softhsm2.conf` (`D:\SoftHSM2\etc\softhsm2.conf`), then start again. |
| `... n'est pas une application Win32 valide` / `%1 is not a valid Win32 application` | DLL/JVM architecture mismatch. Use `softhsm2-x64.dll` on a 64-bit JDK. |
| `Port 8080 was already in use` | Another instance is running. Stop it (or let the first one serve requests) and restart. |
| Signature shows *"identity unknown"* | The self-signed certificate isn't trusted on the machine opening the PDF. Install it via `GET /certificate` → *Trusted Root Certification Authorities*. |
| Dictionary/changed DN has no effect | The certificate is only generated once per key. Delete & re-initialize the token to regenerate with a new DN. |

---

## Production Considerations

- Use a real HSM (Thales, Utimaco, Nitrokey, YubiKey) instead of SoftHSM2.
- Store the PIN in a secrets manager (Vault, AWS Secrets Manager) or pull it from a secure environment.
- Add PKCS#11 session pooling for high concurrency.
- Expose the API over TLS and add authentication/authorization.
- Validate / rotate certificate trust chains as required by your document policy.

---

## Tests

```bash
./mvnw test
```

Controller, CMS-builder and error-path unit tests run without a token. `PdfSignerApplicationTests` is skipped unless a PKCS#11 token is available.