$ErrorActionPreference = 'Stop'

# Load optional local secrets (gitignored: *.env, e.g. .pkcs11.env).
# This is the ONLY place the HSM PIN may live locally - never in Git.
if (-not $env:PKCS11_PIN) {
    $secretsFile = Join-Path $PSScriptRoot '.pkcs11.env'
    if (Test-Path $secretsFile) {
        Get-Content $secretsFile | ForEach-Object {
            if ($_ -match '^\s*([^#=][^=]*)=(.*)$') {
                [Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), 'Process')
            }
        }
    }
}
if (-not $env:PKCS11_PIN) {
    Write-Host 'WARNING: PKCS11_PIN is not set. Create a local .pkcs11.env (gitignored) with PKCS11_PIN=... or set the environment variable.' -ForegroundColor Yellow
}

$softhsmRoots = @(
    'D:\SoftHSM2',
    'C:\Program Files\SoftHSM2',
    'C:\Program Files (x86)\SoftHSM2',
    'C:\SoftHSM2'
)

$softhsmRoot = $null
foreach ($root in $softhsmRoots) {
    $dll32 = Join-Path $root 'lib\softhsm2.dll'
    $dll64 = Join-Path $root 'lib\softhsm2-x64.dll'
    if ((Test-Path $dll32) -or (Test-Path $dll64)) {
        $softhsmRoot = $root
        break
    }
}

if (-not $softhsmRoot) {
    Write-Host 'ERROR: SoftHSM2 was not found. Install it first or set $env:PKCS11_LIBRARY explicitly.' -ForegroundColor Red
    exit 1
}
Write-Host "SoftHSM2 detected at: $softhsmRoot"

if (-not $env:SOFTHSM2_CONF) {
    $conf = Join-Path $softhsmRoot 'etc\softhsm2.conf'
    if (Test-Path $conf) {
        $env:SOFTHSM2_CONF = $conf
        Write-Host "SOFTHSM2_CONF set to: $conf"
    }
}

$env:Path = "$softhsmRoot\bin;$softhsmRoot\lib;$env:Path"

if (-not $env:JAVA_HOME) {
    $env:JAVA_HOME = (Get-ChildItem 'C:\Users\Mnl\.jdks' -Directory -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -First 1).FullName
}
if (-not $env:JAVA_HOME) {
    Write-Host 'ERROR: JAVA_HOME is not set and no JDK was found under C:\Users\Mnl\.jdks. Set JAVA_HOME and retry.' -ForegroundColor Red
    exit 1
}
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Write-Host "JAVA_HOME=$env:JAVA_HOME"

Write-Host 'Starting pdf-signer...'
.\mvnw.cmd spring-boot:run