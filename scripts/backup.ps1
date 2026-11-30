# Copia de seguridad del orden y los ajustes de HeynerTV (Ajustes → "Exportar copia" / "Importar copia").
# Uso:  powershell -ExecutionPolicy Bypass -File scripts\backup.ps1 -Pull
#           trae la copia exportada en la TV a backups\ (con fecha en el nombre)
#       powershell -ExecutionPolicy Bypass -File scripts\backup.ps1 -Push backups\heynertv-backup.txt
#           la deja en la TV; luego, en Ajustes, "Importar copia"
param(
    [switch]$Pull,
    [string]$Push = ''
)

. "$PSScriptRoot\common.ps1"

$Remote = '/sdcard/Android/data/dev.heyner.tvhome/files/heynertv-backup.txt'

if ($Pull -eq [bool]$Push) { throw 'Usa -Pull o -Push <archivo> (uno de los dos).' }

$serial = & "$PSScriptRoot\connect.ps1" | Select-Object -Last 1

if ($Pull) {
    $dir = Join-Path $ProjectRoot 'backups'
    New-Item -ItemType Directory -Force -Path $dir | Out-Null
    $dest = Join-Path $dir ("heynertv-backup-{0}.txt" -f (Get-Date -Format 'yyyyMMdd-HHmmss'))
    & $Adb -s $serial pull $Remote $dest
    if ($LASTEXITCODE -ne 0) { throw 'No hay copia en la TV. Antes: Ajustes → "Exportar copia".' }
    Write-Host "Copia guardada en $dest"
} else {
    if (-not (Test-Path -LiteralPath $Push)) { throw "No existe $Push" }
    & $Adb -s $serial push $Push $Remote
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo copiar a la TV (¿HeynerTV está instalada y se abrió una vez?).' }
    Write-Host 'Copia en la TV. Ahora, en Ajustes de HeynerTV → "Importar copia".'
}
