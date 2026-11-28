#!/system/bin/sh
# Put the charging voter back to its neutral state so removing the module never leaves a cap.
P=/sys/module/qpnp_adaptive_charge/parameters
[ -w "$P/upper_limit" ] && echo 100 > "$P/upper_limit" 2>/dev/null
[ -w "$P/lower_limit" ] && echo -1  > "$P/lower_limit" 2>/dev/null
exit 0
