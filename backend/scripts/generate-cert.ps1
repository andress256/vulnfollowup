# Generates a self-signed certificate for LOCAL development only (HTTPS on localhost).
# Output: backend/certs/vulnfollowup.p12 (ignored by git). Needs keytool (it ships with the JDK).
param([string]$Password = "changeit")

$certs = Join-Path $PSScriptRoot "..\certs"
New-Item -ItemType Directory -Force $certs | Out-Null
$store = Join-Path $certs "vulnfollowup.p12"
if (Test-Path $store) { Write-Host "Certificate already exists: $store"; exit 0 }

keytool -genkeypair -alias vulnfollowup -keyalg RSA -keysize 2048 -validity 365 `
  -storetype PKCS12 -keystore $store -storepass $Password `
  -dname "CN=localhost, OU=DAM, O=VulnFollowUp, C=ES" `
  -ext "SAN=dns:localhost,ip:127.0.0.1"
Write-Host "Created $store (valid 365 days). Never commit it."
