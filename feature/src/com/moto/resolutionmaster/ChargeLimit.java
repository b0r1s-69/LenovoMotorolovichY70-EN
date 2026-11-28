package com.moto.resolutionmaster;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Method;

/**
 * Battery charge limit: persistence plus the sysfs plumbing.
 *
 * Two mechanisms, tried in this order:
 *   1. a vendor "level" node (charge_stop_level / charge_control_limit) — hardware stops the
 *      charge itself, no polling needed;
 *   2. a boolean "charging enabled" node, toggled by ChargeLimitService as the battery crosses
 *      the threshold.
 *
 * All shell work goes through the app's own ShellHelper, so the existing root / Shizuku path
 * (and its logging) is reused instead of spawning a second privileged channel.
 */
public final class ChargeLimit {

    static final String PREFS = "charge_limit";
    static final String K_LIMIT = "limit";           // 0 = disabled
    static final String K_TOGGLE_NODE = "toggle_node_v2";
    static final String K_LEVEL_NODE = "level_node_v2";

    /** Boolean nodes: 1 = charging allowed, 0 = stopped (input_suspend is inverted). */
    static final String[] TOGGLE_NODES = {
            "/sys/class/power_supply/battery/battery_charging_enabled",
            "/sys/class/power_supply/battery/charging_enabled",
            "/sys/class/power_supply/battery/charge_disable",
            "/sys/class/power_supply/battery/input_suspend",
            "/sys/class/power_supply/battery/batt_slate_mode",
    };

    /**
     * Percentage nodes: the value is the charge level at which the charger stops.
     * charge_control_end_threshold is the standard power_supply attribute (percent) and is the one
     * Motorola's own 80% cap writes on this device. charge_control_limit is deliberately NOT listed:
     * it is a policy/current index (0..19 here), not a percentage.
     */
    static final String[] LEVEL_NODES = {
            "/sys/module/qpnp_adaptive_charge/parameters/upper_limit",
            "/sys/class/power_supply/battery/charge_control_end_threshold",
            "/sys/class/power_supply/battery/charge_stop_level",
            "/sys/class/power_supply/battery/battery_charge_limit",
    };

    /** Resume threshold that pairs with charge_control_end_threshold. */
    static final String START_NODE = "/sys/class/power_supply/battery/charge_control_start_threshold";

    /**
     * The mechanism Motorola itself uses on newer devices: qpnp_adaptive_charge.ko
     * ("Motorola QPNP adaptive charging") registers as ADAPTIVE_CHARGING_VOTER and takes a
     * percentage ceiling. Written at runtime by motorola.hardware.health-service. -1 disables it.
     */
    static final String ADAPTIVE_UPPER = "/sys/module/qpnp_adaptive_charge/parameters/upper_limit";
    static final String ADAPTIVE_LOWER = "/sys/module/qpnp_adaptive_charge/parameters/lower_limit";

    private ChargeLimit() {
    }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static int getLimit(Context c) {
        return prefs(c).getInt(K_LIMIT, 0);
    }

    static void setLimit(Context c, int pct) {
        prefs(c).edit().putInt(K_LIMIT, pct < 0 ? 0 : pct).apply();
    }

    // ---------------------------------------------------------------- shell

    /** stdout of a privileged command, or "" when it could not be run. */
    static String sh(Context c, String cmd) {
        try {
            Class<?> cls = Class.forName("com.moto.resolutionmaster.ShellHelper");
            Method m = cls.getMethod("runCommandWithOutput", Context.class, String.class);
            Object r = m.invoke(null, c, cmd);
            return r == null ? "" : r.toString();
        } catch (Throwable t) {
            return "";
        }
    }

    static boolean shRun(Context c, String cmd) {
        try {
            Class<?> cls = Class.forName("com.moto.resolutionmaster.ShellHelper");
            Method m = cls.getMethod("runCommand", Context.class, String.class);
            Object r = m.invoke(null, c, cmd);
            return (r instanceof Boolean) && (Boolean) r;
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean hasRoot(Context c) {
        return sh(c, "id").contains("uid=0");
    }

    /** True when at least one privileged channel answered at all. */
    static boolean hasPrivilege(Context c) {
        String out = sh(c, "id");
        return out.contains("uid=0") || out.contains("uid=2000");
    }

    static String findWritable(Context c, String[] candidates, String cacheKey) {
        SharedPreferences p = prefs(c);
        String cached = p.getString(cacheKey, "");
        if (cached != null && cached.length() > 0 && sh(c, "test -w " + cached + " && echo y").contains("y")) {
            return cached;
        }
        for (String node : candidates) {
            if (sh(c, "test -w " + node + " && echo y").contains("y")) {
                p.edit().putString(cacheKey, node).apply();
                return node;
            }
        }
        return null;
    }

    // ------------------------------------------------------------- control

    /**
     * Asks the hardware to stop at {@code pct} through a level node.
     * Returns true when a node accepted the value — no monitoring is then required.
     */
    static boolean applyLevelNode(Context c, int pct) {
        if (applyAdaptive(c, pct)) {
            return true;
        }
        String node = findWritable(c, LEVEL_NODES, K_LEVEL_NODE);
        if (node == null) {
            return false;
        }
        if (!shRun(c, "echo " + pct + " > " + node)) {
            return false;
        }
        boolean ok = sh(c, "cat " + node).trim().startsWith(String.valueOf(pct));
        if (ok && node.equals(ADAPTIVE_UPPER)) {
            int start = pct - 5;
            if (start < 5) {
                start = 5;
            }
            shRun(c, "echo " + start + " > " + ADAPTIVE_LOWER);
        }
        if (ok && node.endsWith("charge_control_end_threshold")) {
            int start = pct - 5;
            if (start < 5) {
                start = 5;
            }
            shRun(c, "echo " + start + " > " + START_NODE);
        }
        return ok;
    }

    /**
     * Writes the percentage cap to Motorola's adaptive-charging voter.
     * Order matters: upper_limit must stay above lower_limit, otherwise the driver rejects the
     * write and resets the parameter (measured: lower > upper => lower becomes -1).
     */
    static boolean applyAdaptive(Context c, int pct) {
        String node = findWritable(c, new String[]{ADAPTIVE_UPPER}, "adaptive_upper");
        if (node == null) {
            return false;
        }
        int cur;
        try {
            cur = Integer.parseInt(sh(c, "cat " + ADAPTIVE_LOWER).trim());
        } catch (Throwable t) {
            cur = -1;
        }
        if (cur >= pct) {
            shRun(c, "echo 5 > " + ADAPTIVE_LOWER);
        }
        if (!shRun(c, "echo " + pct + " > " + node)) {
            return false;
        }
        boolean ok = sh(c, "cat " + node).trim().startsWith(String.valueOf(pct));
        if (ok) {
            int start = pct - 5;
            if (start < 5) {
                start = 5;
            }
            shRun(c, "echo " + start + " > " + ADAPTIVE_LOWER);
        }
        return ok;
    }

    /** Puts the voter back to its neutral state: no ceiling, no resume point. */
    static void clearAdaptive(Context c) {
        if (findWritable(c, new String[]{ADAPTIVE_UPPER}, "adaptive_upper") == null) {
            return;
        }
        shRun(c, "echo 100 > " + ADAPTIVE_UPPER);
        shRun(c, "echo -1 > " + ADAPTIVE_LOWER);
    }

    /** Toggles charging through a boolean node. */
    static boolean setChargingEnabled(Context c, boolean enable) {
        String node = findWritable(c, TOGGLE_NODES, K_TOGGLE_NODE);
        if (node == null) {
            return false;
        }
        int value;
        if (node.endsWith("input_suspend") || node.endsWith("charge_disable")) {
            value = enable ? 0 : 1;   // inverted nodes: 1 means "stop"
        } else {
            value = enable ? 1 : 0;
        }
        return shRun(c, "echo " + value + " > " + node);
    }

    /** True when a level node is driving the limit itself (no service needed). */
    static boolean isHardwareMode(Context c, int pct) {
        String node = findWritable(c, LEVEL_NODES, K_LEVEL_NODE);
        if (node == null) {
            return false;
        }
        String cur = sh(c, "cat " + node).trim();
        return cur.startsWith(String.valueOf(pct));
    }

    /** Restores unrestricted charging and clears the stored limit. */
    static void clear(Context c) {
        setLimit(c, 0);
        clearAdaptive(c);
        String levelNode = findWritable(c, LEVEL_NODES, K_LEVEL_NODE);
        if (levelNode != null) {
            // -1 switches the adaptive-charging voter off; 100 is the neutral value elsewhere
            shRun(c, "echo " + (levelNode.equals(ADAPTIVE_UPPER) ? "-1" : "100") + " > " + levelNode);
        }
        if (findWritable(c, new String[]{ADAPTIVE_LOWER}, "lower_node") != null) {
            shRun(c, "echo -1 > " + ADAPTIVE_LOWER);
        }
        setChargingEnabled(c, true);
    }

    static String activeNode(Context c) {
        String toggle = findWritable(c, TOGGLE_NODES, K_TOGGLE_NODE);
        if (toggle != null) {
            return toggle;
        }
        return findWritable(c, LEVEL_NODES, K_LEVEL_NODE);
    }
}
