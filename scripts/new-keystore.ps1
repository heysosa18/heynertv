# Crea el keystore propio de release de TvHome (P10). Se ejecuta UNA vez.
# Guarda, FUERA del repositorio:
#   ~/.android/tvhome-release.jks          (la clave)
#   ~/.android/tvhome-release.properties   (ruta + contraseña, lo lee Gradle)
# La contraseña la escribes tú; no aparece en pantalla ni en la línea de comandos.
# Guarda una copia de los dos archivos: sin ellos no se puede actualizar TvHome sin desinstalarla.
$ErrorActionPreference = 'Stop'

$dir   = Join-Path $env:USERPROFILE '.android'
$jks   = Join-Path $dir 'tvhome-release.jks'
$props = Join-Path $dir 'tvhome-release.properties'
$alias = 'tvhome'

if ((Test-Path $jks) -or (Test-Path $props)) {
    throw "Ya existe $jks o $props. No se sobrescribe. Bórralos a mano si de verdad quieres otra clave."
}

$keytool = Join-Path $env:JAVA_HOME 'bin\keytool.exe'
if (-not (Test-Path $keytool)) { throw "No se encontró keytool en $keytool (revisa JAVA_HOME)." }

function Read-Plain([string]$prompt) {
    $sec = Read-Host -Prompt $prompt -AsSecureString
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($sec)
    try { return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}

$p1 = Read-Plain 'Contraseña nueva para el keystore (mínimo 6 caracteres)'
$p2 = Read-Plain 'Repite la contraseña'
if ($p1 -ne $p2) { throw 'Las contraseñas no coinciden. Vuelve a ejecutar el script.' }
if ($p1.Length -lt 6) { throw 'La contraseña debe tener al menos 6 caracteres.' }
if ($p1 -match '[^\x20-\x7E]') { throw 'Usa solo letras sin tilde, números y símbolos normales (sin ñ ni tildes).' }

New-Item -ItemType Directory -Force $dir | Out-Null
$env:TVHOME_KS_PASS = $p1
try {
    & $keytool -genkeypair -v -storetype PKCS12 -keystore $jks -alias $alias `
        -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=TvHome' `
        -storepass:env TVHOME_KS_PASS -keypass:env TVHOME_KS_PASS
    if ($LASTEXITCODE -ne 0) { throw 'keytool falló.' }
} finally {
    Remove-Item Env:TVHOME_KS_PASS -ErrorAction SilentlyContinue
}

# Properties de Java: barras normales en la ruta; "\" se escapa en la contraseña.
$esc = $p1.Replace('\', '\\')
@(
    "storeFile=$($jks.Replace('\', '/'))"
    "storePassword=$esc"
    "keyAlias=$alias"
    "keyPassword=$esc"
) | Set-Content -Path $props -Encoding ASCII

Write-Host ''
Write-Host "Listo. Keystore: $jks"
Write-Host "Datos para Gradle: $props"
Write-Host 'Guarda una copia de esos dos archivos fuera del PC (USB, gestor de contraseñas).'
