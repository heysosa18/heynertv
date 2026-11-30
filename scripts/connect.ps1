# Conecta con el Chromecast por ADB inalámbrico. El puerto cambia: se descubre con "adb mdns services".
# Uso:  .\scripts\connect.ps1                     (primer dispositivo que anuncie ADB inalámbrico)
#       .\scripts\connect.ps1 -Ip 192.168.1.50     (o define $env:TVHOME_IP)
#       $serial = & .\scripts\connect.ps1
param([string]$Ip = $env:TVHOME_IP)

. "$PSScriptRoot\common.ps1"

$mdns = & $Adb mdns services
$ipPattern = if ($Ip) { [regex]::Escape($Ip) } else { '\d{1,3}(?:\.\d{1,3}){3}' }
$pattern = '_adb-tls-connect\._tcp\s+(' + $ipPattern + ':\d+)'
$match = $mdns | Select-String -Pattern $pattern | Select-Object -First 1
if (-not $match) {
    throw "No se encontro el Chromecast ($Ip) en 'adb mdns services'. Revisa que Depuracion inalambrica este activa en el Chromecast."
}
$serial = $match.Matches[0].Groups[1].Value

$state = (& $Adb -s $serial get-state 2>$null)
if ($state -ne 'device') {
    $out = & $Adb connect $serial
    Write-Host $out
    $state = (& $Adb -s $serial get-state 2>$null)
}
if ($state -ne 'device') { throw "No se pudo conectar con $serial (estado: $state)." }

Write-Host "Conectado: $serial"
return $serial
