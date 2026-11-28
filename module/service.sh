#!/system/bin/sh
# Apply the saved ceiling once the system is up.
MODDIR=${0%/*}
i=0
while [ "$(getprop sys.boot_completed)" != "1" ] && [ "$i" -lt 120 ]; do sleep 3; i=$((i+1)); done
sleep 5
"$MODDIR/bin/chargelimit" boot
