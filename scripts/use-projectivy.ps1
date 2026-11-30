# Botón Home → Projectivy. Reemplaza el servicio de accesibilidad (queda solo el de Projectivy).
# Deshacer: .\scripts\use-tvhome.ps1
. "$PSScriptRoot\common.ps1"

$Service = 'com.spocky.projengmenu/com.spocky.projengmenu.services.ProjectivyAccessibilityService'   # = HomeTarget.Projectivy

$serial = & "$PSScriptRoot\connect.ps1" | Select-Object -Last 1
Invoke-AdbShell $serial "settings put secure enabled_accessibility_services $Service" | Out-Null
Invoke-AdbShell $serial 'settings put secure accessibility_enabled 1' | Out-Null

$value = Invoke-AdbShell $serial 'settings get secure enabled_accessibility_services'
$enabled = Invoke-AdbShell $serial 'settings get secure accessibility_enabled'
Write-Host "enabled_accessibility_services=$value"
Write-Host "accessibility_enabled=$enabled"
if ($value -ne $Service) { throw 'El valor final no coincide con el servicio de Projectivy.' }
Write-Host 'Listo: Home abre Projectivy.'
Write-Host 'Deshacer: .\scripts\use-tvhome.ps1'
