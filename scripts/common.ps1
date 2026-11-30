# Funciones compartidas por los scripts. Se carga con: . "$PSScriptRoot\common.ps1"

$ErrorActionPreference = 'Stop'

$ProjectRoot = Split-Path -Parent $PSScriptRoot

function Get-AdbPath {
    $cmd = Get-Command adb -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    $sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
    if (Test-Path $sdk) { return $sdk }
    throw 'No se encontro adb. Instala Android platform-tools.'
}

$Adb = Get-AdbPath

# Devuelve el serial a usar: el parámetro, $env:CHROMECAST o el primer dispositivo conectado.
function Resolve-Device([string]$Device) {
    if ($Device) { return $Device }
    if ($env:CHROMECAST) { return $env:CHROMECAST }
    $lines = & $Adb devices | Select-Object -Skip 1 | Where-Object { $_ -match '\tdevice$' }
    if (-not $lines) { throw 'No hay dispositivos conectados. Activa Depuracion inalambrica y ejecuta adb connect.' }
    return ($lines | Select-Object -First 1).Split("`t")[0]
}

function Invoke-AdbShell([string]$Device, [string]$Command) {
    $out = & $Adb -s $Device shell $Command
    if ($LASTEXITCODE -ne 0) { throw "Fallo en el dispositivo: $Command" }
    return $out
}
