# Ejecuta la colección de Postman desde la línea de comandos con Newman.
# Requisitos: Node.js y Newman (npm install -g newman) y el backend arrancado en https://localhost:8443.
# Uso (desde la carpeta vulnfollowup):  powershell -ExecutionPolicy Bypass -File backend\tests\run-newman.ps1
$ErrorActionPreference = "Stop"
$tests = $PSScriptRoot
$root  = Resolve-Path (Join-Path $tests "..\..")     # carpeta vulnfollowup (para la carpeta 08, que sube data/...)

newman run (Join-Path $tests "VulnFollowUp.postman_collection.json") `
    --environment (Join-Path $tests "VulnFollowUp.local.postman_environment.json") `
    --working-dir $root `
    --insecure `
    --reporters cli
# --insecure: el certificado local es autofirmado (solo para localhost; en producción se usaría uno de una CA)
