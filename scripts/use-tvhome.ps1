# Botón Home → TvHome. Reemplaza el servicio de accesibilidad (queda solo el de TvHome).
# Deshacer: .\scripts\use-projectivy.ps1
. "$PSScriptRoot\common.ps1"

$Service = 'dev.heyner.tvhome/dev.heyner.tvhome.home.HomeButtonService'   # = HomeTarget.TvHome

$serial = & "$PSScriptRoot\connect.ps1" | Select-Object -Last 1
Invoke-AdbShell $serial "settings put secure enabled_accessibility_services $Service" | Out-Null
Invoke-AdbShell $serial 'settings put secure accessibility_enabled 1' | Out-Null

$value = Invoke-AdbShell $serial 'settings get secure enabled_accessibility_services'
$enabled = Invoke-AdbShell $serial 'settings get secure accessibility_enabled'
Write-Host "enabled_accessibility_services=$value"
Write-Host "accessibility_enabled=$enabled"
if ($value -ne $Service) { throw 'El valor final no coincide con el servicio de TvHome.' }
Write-Host 'Listo: Home abre TvHome.'
Write-Host 'Deshacer: .\scripts\use-projectivy.ps1'
