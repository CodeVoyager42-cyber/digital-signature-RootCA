package com.example.pdf_signer.keystore;

import com.example.pdf_signer.config.Pkcs11Properties;
<<<<<<< HEAD
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
=======
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
<<<<<<< HEAD
import java.io.IOException;
import java.math.BigInteger;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.Provider;
import java.security.Security;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Date;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
=======
import java.net.URL;
import java.security.KeyStore;
import java.security.Provider;
import java.security.Security;
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc

@Component
public class Pkcs11KeyStoreProvider implements KeyStoreProvider {

    private static final Logger log = LoggerFactory.getLogger(Pkcs11KeyStoreProvider.class);

<<<<<<< HEAD
    private static final Pattern LIBRARY_PROPERTY = Pattern.compile("(?im)^\\s*library\\s*=");
    private static final Pattern SLOT_PROPERTY = Pattern.compile("(?im)^\\s*slot\\s*=");

    private final KeyStore keyStore;
    private final Provider provider;
    private final Pkcs11Properties properties;
    private final String pin;

    public Pkcs11KeyStoreProvider(Pkcs11Properties properties) throws Exception {
        this.properties = properties;
        this.pin = resolveProperty(properties.getPin(), System.getenv("PKCS11_PIN"), System.getProperty("pkcs11.pin"));
        if (this.pin == null || this.pin.isBlank()) {
            throw new IllegalArgumentException("pkcs11.pin must be configured (property, PKCS11_PIN env var, or --pkcs11.pin argument)");
        }

        String config = resolvePkcs11Config(properties);
        log.info("PKCS#11 config: {}", config);

        Provider prototype = Security.getProvider("SunPKCS11");
        if (prototype == null) {
            throw new IllegalStateException("SunPKCS11 provider is not available in this JVM");
        }
        try {
            this.provider = prototype.configure(config);
        } catch (Exception e) {
            throw new IllegalStateException(buildInitializationHint(config), e);
        }
        Security.addProvider(this.provider);

        this.keyStore = KeyStore.getInstance("PKCS11", this.provider);
        this.keyStore.load(null, this.pin.toCharArray());
        log.info("PKCS#11 initialized. Available keys: {}", listAliases(this.keyStore));
=======
    private final KeyStore keyStore;
    private final Provider provider;
    private final String pin;

    public Pkcs11KeyStoreProvider(Pkcs11Properties properties) throws Exception {
        this.pin = properties.getPin();
        String resolvedPath = resolveConfigPath(properties.getConfigPath());
        log.info("PKCS#11 config: {}", resolvedPath);

        Provider prototype = Security.getProvider("SunPKCS11");
        this.provider = prototype.configure(resolvedPath);
        Security.addProvider(this.provider);

        this.keyStore = KeyStore.getInstance("PKCS11", this.provider);
        this.keyStore.load(null, pin.toCharArray());
        log.info("PKCS#11 initialized. Has keys: {}", keyStore.aliases().hasMoreElements());
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
    }

    @Override
    public KeyStore.PrivateKeyEntry getSigningEntry() throws Exception {
<<<<<<< HEAD
        String keyAlias = resolveAlias();
        log.debug("Using PKCS#11 key alias: {}", keyAlias);

        KeyStore.PrivateKeyEntry existing = getExistingKeyEntry(keyAlias);
        if (existing != null) {
            return existing;
        }

        if (!properties.isGenerateIfMissing()) {
            throw new IllegalStateException("No key entry found on the token for alias '" + keyAlias
                    + "' and automatic generation is disabled (pkcs11.generate-if-missing=false). "
                    + "Provision a key with keytool or set pkcs11.generate-if-missing=true.");
        }

        return generateAndStoreKey(keyAlias);
=======
        String alias = keyStore.aliases().nextElement();
        return (KeyStore.PrivateKeyEntry) keyStore.getEntry(
                alias, new KeyStore.PasswordProtection(pin.toCharArray()));
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
    }

    @Override
    public Provider getProvider() {
        return provider;
    }

<<<<<<< HEAD
    @Override
    public X509Certificate getSigningCertificate() throws Exception {
        return (X509Certificate) getSigningEntry().getCertificate();
    }

    private KeyStore.PrivateKeyEntry getExistingKeyEntry(String keyAlias) throws Exception {
        if (!keyStore.containsAlias(keyAlias) || !keyStore.isKeyEntry(keyAlias)) {
            return null;
        }
        KeyStore.PrivateKeyEntry entry = (KeyStore.PrivateKeyEntry) keyStore.getEntry(
                keyAlias, new KeyStore.PasswordProtection(pin.toCharArray()));
        if (entry == null) {
            log.warn("Alias '{}' exists but has no usable private key entry", keyAlias);
        }
        return entry;
    }

    private synchronized KeyStore.PrivateKeyEntry generateAndStoreKey(String keyAlias) throws Exception {
        KeyStore.PrivateKeyEntry raced = getExistingKeyEntry(keyAlias);
        if (raced != null) {
            return raced;
        }

        log.info("No key found on token for alias '{}'. Generating RSA-{} key pair inside the token",
                keyAlias, properties.getKeySize());
        KeyPair keyPair = generateKeyPairOnToken();
        X509Certificate certificate = buildSelfSignedCertificate(keyPair);

        keyStore.setKeyEntry(keyAlias, keyPair.getPrivate(), pin.toCharArray(),
                new Certificate[]{certificate});
        log.info("RSA key pair generated and stored on the token under alias '{}'", keyAlias);

        KeyStore.PrivateKeyEntry entry = (KeyStore.PrivateKeyEntry) keyStore.getEntry(
                keyAlias, new KeyStore.PasswordProtection(pin.toCharArray()));
        if (entry == null) {
            throw new IllegalStateException("Key was generated on the token but could not be retrieved under alias '" + keyAlias + "'");
        }
        return entry;
    }

    private KeyPair generateKeyPairOnToken() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA", provider);
        generator.initialize(properties.getKeySize());
        return generator.generateKeyPair();
    }

    private X509Certificate buildSelfSignedCertificate(KeyPair keyPair) throws Exception {
        long now = System.currentTimeMillis();
        X500Name subject = new X500Name(properties.getCertSubjectDn());
        long validityMillis = properties.getCertValidityDays() * 86_400_000L;

        JcaX509v3CertificateBuilder certBuilder = new JcaX509v3CertificateBuilder(
                subject,
                BigInteger.valueOf(now),
                new Date(now - 86_400_000L),
                new Date(now + validityMillis),
                subject,
                keyPair.getPublic());

        X509CertificateHolder holder = certBuilder.build(
                new JcaContentSignerBuilder("SHA256withRSA").setProvider(provider).build(keyPair.getPrivate()));
        return new JcaX509CertificateConverter().getCertificate(holder);
    }

    private String resolveAlias() {
        String configured = resolveProperty(
                properties.getAlias(),
                System.getenv("PKCS11_ALIAS"),
                System.getProperty("pkcs11.alias"));
        return (configured != null) ? configured : Pkcs11Properties.DEFAULT_KEY_ALIAS;
    }

    private static String listAliases(KeyStore keyStore) throws Exception {
        java.util.List<String> aliases = new java.util.ArrayList<>();
        for (Enumeration<String> e = keyStore.aliases(); e.hasMoreElements(); ) {
            aliases.add(e.nextElement());
        }
        return String.join(", ", aliases);
    }

    private static String resolvePkcs11Config(Pkcs11Properties properties) {
        boolean windows = isWindows();

        String library = resolveProperty(
                properties.getLibrary(),
                System.getenv("PKCS11_LIBRARY"),
                System.getProperty("pkcs11.library"));
        String slot = resolveProperty(
                properties.getSlot(),
                System.getenv("PKCS11_SLOT"),
                System.getProperty("pkcs11.slot"));

        if (windows && library == null) {
            library = defaultWindowsLibraryPath();
        }

        String baseConfig = resolveBaseConfigPath(properties.getConfigPath());

        if (library == null && slot == null) {
            return baseConfig;
        }

        String content;
        try {
            content = Files.readString(Paths.get(baseConfig), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read PKCS#11 config: " + baseConfig, e);
        }

        if (library != null) {
            content = applyOverride(content, LIBRARY_PROPERTY, "library", library);
        }
        if (slot != null) {
            content = applyOverride(content, SLOT_PROPERTY, "slot", slot);
        } else if (windows && library != null) {
            content = removeProperty(content, "slot");
            content = applyOverride(content, Pattern.compile("(?im)^\\s*slotListIndex\\s*="),
                    "slotListIndex", "0");
        }

        try {
            Path tmp = Files.createTempFile("pkcs11", ".cfg");
            Files.writeString(tmp, content, StandardCharsets.UTF_8);
            tmp.toFile().deleteOnExit();
            return tmp.toAbsolutePath().toString();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write temporary PKCS#11 config", e);
        }
    }

    private static String buildInitializationHint(String config) {
        StringBuilder sb = new StringBuilder("Failed to initialize SunPKCS11 provider with config: ")
                .append(config).append(". ");
        sb.append("Check that the PKCS#11 library DLL loads correctly. Common causes on Windows with SoftHSM2:\n")
          .append("  - AN ARCHITECTURE MISMATCH: a 32-bit DLL with a 64-bit JVM (or vice versa); use softhsm2-x64.dll on 64-bit JDKs)\n")
          .append("  - The SoftHSM2 configuration file (softhsm2.conf) is not reachable.\n")
          .append("    Set the SOFTHSM2_CONF environment variable to your softhsm2.conf, e.g.\n")
          .append("      $env:SOFTHSM2_CONF = 'D:\\SoftHSM2\\etc\\softhsm2.conf'; .\\mvnw.cmd spring-boot:run\n")
          .append("  - SoftHSM2's own dependencies (e.g. its bin/lib folder) are missing from PATH.");
        return sb.toString();
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    private static String defaultWindowsLibraryPath() {
        boolean x64 = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT).contains("64");
        String[] baseDirs = {
                "C:/Program Files/SoftHSM2",
                "C:/Program Files (x86)/SoftHSM2",
                "C:/SoftHSM2",
                "D:/SoftHSM2"
        };
        List<String> allCandidates = new java.util.ArrayList<>();
        for (String baseDir : baseDirs) {
            if (Files.exists(Paths.get(baseDir))) {
                if (x64) {
                    for (String name : List.of("softhsm2-x64.dll", "softhsm2.dll")) {
                        allCandidates.add(baseDir + "/lib/" + name);
                    }
                } else {
                    allCandidates.add(baseDir + "/lib/softhsm2.dll");
                }
            }
        }
        for (String candidate : allCandidates) {
            if (Files.exists(Paths.get(candidate))) {
                return candidate;
            }
        }
        log.warn("SoftHSM2 was not found in the standard Windows locations ({}). "
                + "Install SoftHSM2 or set pkcs11.library / PKCS11_LIBRARY explicitly.",
                String.join(", ", allCandidates));
        return "C:/Program Files/SoftHSM2/lib/softhsm2.dll";
    }

    private static String removeProperty(String content, String key) {
        return content.replaceAll("(?im)^\\s*" + key + "\\s*=.*(?:\\r?\\n|$)", "");
    }

    private static String applyOverride(String content, Pattern existing, String key, String value) {
        if (existing.matcher(content).find()) {
            return content.replaceAll("(?im)^\\s*" + key + "\\s*=.*$",
                    key + " = " + Matcher.quoteReplacement(value));
        }
        return content + System.lineSeparator() + key + " = " + value;
    }

    private static String resolveBaseConfigPath(String configPath) {
        String raw = resolveProperty(configPath, System.getenv("PKCS11_CONFIG_PATH"), System.getProperty("pkcs11.configPath"));
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("pkcs11.config-path must not be empty");
        }
        if (!raw.startsWith("classpath:")) {
            Path path = Paths.get(raw);
            if (!Files.exists(path)) {
                throw new IllegalArgumentException("PKCS#11 config file not found: " + raw);
            }
            return path.toAbsolutePath().toString();
        }
        String resource = raw.substring("classpath:".length());
        URL url = Pkcs11KeyStoreProvider.class.getClassLoader().getResource(resource);
        if (url == null) {
            throw new IllegalArgumentException("PKCS#11 config resource not found on classpath: " + resource);
        }
        try {
            return new File(url.toURI()).getAbsolutePath();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid PKCS#11 config path: " + raw, e);
        }
    }

    private static String resolveProperty(String... candidates) {
        for (String candidate : candidates) {
            if (candidate != null && !candidate.isBlank()) {
                return candidate.trim();
            }
        }
        return null;
    }
}
=======
    private static String resolveConfigPath(String configPath) {
        if (!configPath.startsWith("classpath:")) {
            return configPath;
        }
        try {
            String resource = configPath.substring("classpath:".length());
            URL url = Pkcs11KeyStoreProvider.class.getClassLoader().getResource(resource);
            return new File(url.toURI()).getAbsolutePath();
        } catch (Exception e) {
            throw new RuntimeException("Failed to resolve PKCS#11 config path", e);
        }
    }
}
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
