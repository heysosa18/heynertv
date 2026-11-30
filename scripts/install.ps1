# Instala TvHome en el Chromecast desde dist/ (P10).
#   1. Conecta (connect.ps1)
#   2. Instala la APK (install -r: conserva datos si la firma coincide)
#   3. Da el permiso READ_TV_LISTINGS
#   4. Pregunta si el botón Home debe abrir TvHome (use-tvhome.ps1)
# Uso:  powershell -ExecutionPolicy Bypass -File scripts\install.ps1
# Sin preguntas: -ActivateHome (o -SkipHome) y -ReplaceSigned (desinstala si la firma cambió).
# Deshacer todo: README.md → "Volver al estado original".
param(
    [string]$Apk = '',
    [switch]$ActivateHome,
    [switch]$SkipHome,
    [switch]$ReplaceSigned
)

. "$PSScriptRoot\common.ps1"

$Package    = 'dev.heyner.tvhome'
$Permission = 'android.permission.READ_TV_LISTINGS'

# La tvhome-<versión>.apk con la versión más alta (1.10.0 > 1.9.0); otros nombres se ignoran.
function Get-LatestApk([string]$Dir) {
    Get-ChildItem -Path $Dir -Filter 'tvhome-*.apk' -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -match '^tvhome-\d+(\.\d+){1,3}\.apk$' } |
        Sort-Object { [version]($_.BaseName -replace '^tvhome-', '') } |
        Select-Object -Last 1 -ExpandProperty FullName
}

if (-not $Apk) {
    $Apk = Get-LatestApk (Join-Path $ProjectRoot 'dist')
    if (-not $Apk) { $Apk = Join-Path $ProjectRoot 'dist\tvhome-*.apk' }
}
if (-not (Test-Path -LiteralPath $Apk)) { throw "No existe $Apk. Compila con: ./gradlew test assembleRelease (deja la APK en dist/)." }

# adb escribe los fallos en stderr; con ErrorActionPreference=Stop, PowerShell 5.1 los convierte
# en excepción. Aquí se capturan como texto para poder leer el motivo.
function Invoke-AdbText([string[]]$AdbArgs) {
    $prev = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try { return (& $Adb -s $serial @AdbArgs 2>&1 | ForEach-Object { "$_" } |
                  Where-Object { $_ -ne 'System.Management.Automation.RemoteException' } | Out-String) }
    finally { $ErrorActionPreference = $prev }
}

function Ask-YesNo([string]$question) {
    $a = Read-Host "$question (s/n)"
    return $a -match '^(s|si|sí|y|yes)$'
}

$serial = & "$PSScriptRoot\connect.ps1" | Select-Object -Last 1

Write-Host "Instalando $Apk ..."
$out = Invoke-AdbText @('install', '-r', $Apk)
Write-Host $out.Trim()

if ($out -match 'INSTALL_FAILED_UPDATE_INCOMPATIBLE') {
    Write-Host ''
    Write-Host 'La HeynerTV instalada tiene otra firma. Hay que desinstalarla primero.'
    Write-Host 'Se pierden el orden, las apps ocultas y los ajustes; el permiso y Home se vuelven a dar abajo.'
    Write-Host 'Para conservarlos: cancela, exporta en Ajustes → "Exportar copia", ejecuta scripts\backup.ps1 -Pull'
    Write-Host 'y, tras instalar, scripts\backup.ps1 -Push <archivo> y "Importar copia".'
    if (-not $ReplaceSigned -and -not (Ask-YesNo '¿Desinstalar la HeynerTV actual y seguir?')) {
        throw 'Cancelado. No se cambió nada.'
    }
    # Home a Projectivy antes de desinstalar: así el botón Home nunca queda sin launcher propio.
    & "$PSScriptRoot\use-projectivy.ps1" | Out-Null
    Write-Host (Invoke-AdbText @('uninstall', $Package)).Trim()
    $out = Invoke-AdbText @('install', $Apk)
    Write-Host $out.Trim()
}
if ($out -notmatch 'Success') { throw 'La instalación falló (ver arriba).' }

Invoke-AdbShell $serial "pm grant $Package $Permission" | Out-Null
Write-Host "Permiso $Permission concedido."

$activate = $ActivateHome
if (-not $ActivateHome -and -not $SkipHome) {
    $activate = Ask-YesNo '¿Quieres que el botón Home abra HeynerTV? (se deshace con use-projectivy.ps1)'
}
if ($activate) {
    & "$PSScriptRoot\use-tvhome.ps1"
} else {
    Write-Host 'Home no se tocó. Para activarlo luego: scripts\use-tvhome.ps1'
}

Invoke-AdbShell $serial "am start -n $Package/.MainActivity" | Out-Null
Write-Host 'Listo: HeynerTV instalada y abierta.'
