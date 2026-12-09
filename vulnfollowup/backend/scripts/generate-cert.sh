#!/usr/bin/env bash
# =====================================================================
# VulnFollowUp - Genera el certificado SSL LOCAL (autofirmado) para HTTPS
# Uso (Linux/macOS/Git Bash, desde la carpeta vulnfollowup):
#   bash backend/scripts/generate-cert.sh
# Igual que generate-cert.ps1: crea certs/vulnfollowup.p12 (PKCS12, alias vulnfollowup,
# SAN localhost / 127.0.0.1 / 10.0.2.2) con la contraseña SSL_KEYSTORE_PASSWORD del .env,
# y exporta el certificado PÚBLICO a android-app/app/src/debug/res/raw/vulnfollowup_local.crt.
# =====================================================================
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
CERT_DIR="$ROOT/certs"
KEYSTORE="$CERT_DIR/vulnfollowup.p12"

[ -f "$ROOT/.env" ] || { echo "No existe $ROOT/.env (copia .env.example)"; exit 1; }
PASSWORD="$(grep -E '^\s*SSL_KEYSTORE_PASSWORD\s*=' "$ROOT/.env" | head -1 | sed -E 's/^\s*SSL_KEYSTORE_PASSWORD\s*=\s*//' | tr -d '\r')"
[ ${#PASSWORD} -ge 6 ] || { echo "Define SSL_KEYSTORE_PASSWORD (mínimo 6 caracteres) en .env"; exit 1; }
mkdir -p "$CERT_DIR"

ARGS=(-genkeypair -alias vulnfollowup -keyalg RSA -keysize 2048 -validity 365 -storetype PKCS12
      -storepass "$PASSWORD" -dname "CN=localhost, OU=DAM2, O=VulnFollowUp, L=Madrid, C=ES"
      -ext "SAN=dns:localhost,ip:127.0.0.1,ip:10.0.2.2")
if [ -f "$KEYSTORE" ]; then
  echo "Ya existe $KEYSTORE (no se genera otro)"
elif command -v keytool >/dev/null 2>&1; then
  keytool "${ARGS[@]}" -keystore "$KEYSTORE"
else
  docker run --rm -v "$CERT_DIR:/certs" eclipse-temurin:21-jre keytool "${ARGS[@]}" -keystore /certs/vulnfollowup.p12
fi
echo "Certificado listo: $KEYSTORE"

# Certificado PÚBLICO para la app Android (debug)
RAW_DIR="$ROOT/android-app/app/src/debug/res/raw"
mkdir -p "$RAW_DIR"
EXPORT=(-exportcert -rfc -alias vulnfollowup -storetype PKCS12 -storepass "$PASSWORD")
if command -v keytool >/dev/null 2>&1; then
  keytool "${EXPORT[@]}" -keystore "$KEYSTORE" -file "$RAW_DIR/vulnfollowup_local.crt"
else
  docker run --rm -v "$CERT_DIR:/certs" -v "$RAW_DIR:/out" eclipse-temurin:21-jre keytool "${EXPORT[@]}" \
    -keystore /certs/vulnfollowup.p12 -file /out/vulnfollowup_local.crt
fi
echo "Certificado público para Android: $RAW_DIR/vulnfollowup_local.crt"
