#!/usr/bin/env bash
# P9: mide arranque en frío, vuelta en caliente, fluidez y memoria de TvHome.
# Uso (Git Bash): scripts/p9-measure.sh <ip:puerto> [etiqueta]
# Nunca usa "am start -S" ni "am force-stop" (borran el servicio de Home).
# Para matar TvHome: se abre Ajustes (TvHome queda en segundo plano) y "am kill".
set -u
DEV="$1"; LABEL="${2:-medida}"
ADB="${ADB:-$(command -v adb || echo "$LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe")}"
A() { "$ADB" -s "$DEV" "$@"; }
export MSYS_NO_PATHCONV=1
PKG=dev.heyner.tvhome
ACT=$PKG/.MainActivity

A shell input keyevent WAKEUP
echo "== $LABEL =="

echo "-- Arranque en frío (TotalTime, ms) --"
for i in 1 2 3; do
  A shell am start -W -a android.settings.SETTINGS > /dev/null
  sleep 2
  A shell am kill $PKG
  sleep 1
  A shell am start -W -n $ACT | grep -E "LaunchState|TotalTime" | tr '\n' ' '; echo
  sleep 4
done

echo "-- Vuelta en caliente desde otra app (TotalTime, ms) --"
for i in 1 2 3; do
  A shell am start -W -a android.settings.SETTINGS > /dev/null
  sleep 2
  A shell am start -W -n $ACT | grep -E "LaunchState|TotalTime" | tr '\n' ' '; echo
  sleep 2
done

echo "-- Fluidez: fila 2 veces (7 DER + 7 IZQ, x2) --"
sleep 3
A shell dumpsys gfxinfo $PKG reset > /dev/null
for r in 1 2; do
  for i in 1 2 3 4 5 6 7; do A shell input keyevent DPAD_RIGHT; sleep 0.9; done
  for i in 1 2 3 4 5 6 7; do A shell input keyevent DPAD_LEFT; sleep 0.9; done
done
sleep 1.5
A shell dumpsys gfxinfo $PKG | grep -E "Total frames rendered|Janky frames:|50th percentile|90th percentile|99th percentile" | head -5
echo "-- Memoria tras recorrer todas las apps --"
A shell dumpsys meminfo $PKG | grep "TOTAL PSS"
echo "-- Estado del dispositivo --"
A shell cat /proc/meminfo | grep -E "MemAvailable|SwapTotal|SwapFree"
