# =====================================================================
# VulnFollowUp - Genera el certificado SSL LOCAL (autofirmado) para HTTPS
#
# Uso (PowerShell, desde la carpeta vulnfollowup):
#   powershell -ExecutionPolicy Bypass -File backend\scripts\generate-cert.ps1
#
# Crea certs\vulnfollowup.p12 (formato PKCS12) con:
#   - alias vulnfollowup, RSA 2048, validez 365 días
#   - SAN localhost, 127.0.0.1 y 10.0.2.2 (la IP del PC vista desde el emulador Android)
# La contraseña del almacén se lee de SSL_KEYSTORE_PASSWORD en el fichero .env.
# El certificado NUNCA se sube a Git (certs/ y *.p12 están en .gitignore).
#
# Además exporta la parte PÚBLICA del certificado (sin la clave privada) a
#   android-app\app\src\debug\res\raw\vulnfollowup_local.crt
# para que la app Android en modo debug confíe en ESTE servidor local por HTTPS
# (ver android-app\app\src\debug\res\xml\network_security_config.xml). También está en .gitignore.
# =====================================================================
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)   # carpeta vulnfollowup
$certDir = Join-Path $root "certs"
$keystore = Join-Path $certDir "vulnfollowup.p12"

# 1) Contraseña desde .env (nunca escrita en el script)
$envFile = Join-Path $root ".env"
if (-not (Test-Path $envFile)) { throw "No existe $envFile. Copia .env.example como .env y rellénalo." }
$password = (Get-Content $envFile | Where-Object { $_ -match '^\s*SSL_KEYSTORE_PASSWORD\s*=' } |
             Select-Object -First 1) -replace '^\s*SSL_KEYSTORE_PASSWORD\s*=\s*', ''
if ([string]::IsNullOrWhiteSpace($password) -or $password.Length -lt 6) {
    throw "Define SSL_KEYSTORE_PASSWORD (mínimo 6 caracteres) en el fichero .env"
}

New-Item -ItemType Directory -Force -Path $certDir | Out-Null

$dname = "CN=localhost, OU=DAM2, O=VulnFollowUp, L=Madrid, C=ES"
$san = "SAN=dns:localhost,ip:127.0.0.1,ip:10.0.2.2"

# 2) Buscar keytool: PATH -> JAVA_HOME -> JDKs de IntelliJ (~/.jdks)
$keytool = (Get-Command keytool -ErrorAction SilentlyContinue).Source
if (-not $keytool -and $env:JAVA_HOME) {
    $candidate = Join-Path $env:JAVA_HOME "bin\keytool.exe"
    if (Test-Path $candidate) { $keytool = $candidate }
}
if (-not $keytool) {
    $keytool = Get-ChildItem "$env:USERPROFILE\.jdks\*\bin\keytool.exe" -ErrorAction SilentlyContinue |
               Select-Object -First 1 -ExpandProperty FullName
}

if (Test-Path $keystore) {
    Write-Host "Ya existe $keystore (no se genera otro; bórralo si quieres uno nuevo)." -ForegroundColor Yellow
} elseif ($keytool) {
    Write-Host "Usando keytool: $keytool"
    & $keytool -genkeypair -alias vulnfollowup -keyalg RSA -keysize 2048 -validity 365 `
        -storetype PKCS12 -keystore $keystore -storepass $password `
        -dname $dname -ext $san
} else {
    # 3) Sin JDK en el PC: usamos el keytool de una imagen Docker con Java 21
    Write-Host "No se encuentra keytool; se usa Docker (eclipse-temurin:21-jre)"
    docker run --rm -v "${certDir}:/certs" eclipse-temurin:21-jre keytool -genkeypair `
        -alias vulnfollowup -keyalg RSA -keysize 2048 -validity 365 `
        -storetype PKCS12 -keystore /certs/vulnfollowup.p12 -storepass $password `
        -dname $dname -ext $san
}

if (-not (Test-Path $keystore)) { throw "No se ha podido generar el certificado" }
Write-Host "Certificado listo: $keystore" -ForegroundColor Green

# 4) Exportar el certificado PÚBLICO para la app Android (debug)
$rawDir = Join-Path $root "android-app\app\src\debug\res\raw"
$crt = Join-Path $rawDir "vulnfollowup_local.crt"
New-Item -ItemType Directory -Force -Path $rawDir | Out-Null
if ($keytool) {
    & $keytool -exportcert -rfc -alias vulnfollowup -keystore $keystore -storetype PKCS12 `
        -storepass $password -file $crt
} else {
    docker run --rm -v "${certDir}:/certs" -v "${rawDir}:/out" eclipse-temurin:21-jre keytool -exportcert -rfc `
        -alias vulnfollowup -keystore /certs/vulnfollowup.p12 -storetype PKCS12 -storepass $password `
        -file /out/vulnfollowup_local.crt
}
if (-not (Test-Path $crt)) { throw "No se ha podido exportar el certificado para Android" }
Write-Host "Certificado público para Android: $crt" -ForegroundColor Green
