#!/system/bin/sh
# Installer: make sure a config exists and everything is executable.
set_perm_recursive "$MODPATH" 0 0 0755 0644
set_perm "$MODPATH/bin/chargelimit" 0 0 0755
set_perm "$MODPATH/service.sh"      0 0 0755
set_perm "$MODPATH/action.sh"       0 0 0755
set_perm "$MODPATH/uninstall.sh"    0 0 0755
[ -f "$MODPATH/config.conf" ] || printf 'LIMIT=off\nAPPLY_ON_BOOT=1\n' > "$MODPATH/config.conf"
set_perm "$MODPATH/config.conf" 0 0 0644
ui_print "- Charge limit module: tap Action to cycle 80/85/90/95/off"
ui_print "- WebUI (KernelSU/Magisk module page) offers a slider and presets"
