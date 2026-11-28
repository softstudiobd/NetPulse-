package com.razibul.NetPulse;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.SystemClock;

final class Prefs {
    private Prefs() {}

    static final int SHOW_DOWN = 0, SHOW_UP = 1, SHOW_BOTH = 2, SHOW_TOTAL = 3;
    static final int STYLE_DUAL = 0, STYLE_BIG = 1;
    static final int T_HEAT = 8, T_RAINBOW = 9, T_CUSTOM = 10, T_EMBER = 11;

    /** Ember Orange — the Soft Studio accent. Appended at index 11 so themes 0-10 keep their meaning. */
    static final int EMBER = 0xFFFF6B1A;

    /** Fixed speed units for the notification icon and gauge: 0 = auto, 1 = B, 2 = KB, 3 = MB, 4 = GB. */
    static final int UNIT_AUTO = 0, UNIT_B = 1, UNIT_KB = 2, UNIT_MB = 3, UNIT_GB = 4;

    /** Refresh choices in milliseconds (0.5 s costs more battery — it is opt-in only). */
    static final int[] REFRESH_MS = {500, 1000, 2000, 3000, 5000};

    /** Watchdog heartbeat choices in milliseconds. Doze may delay beats; the 15-minute job is the backstop. */
    static final long[] BEAT_MS = {60_000L, 120_000L, 300_000L, 600_000L};

    static final int[] COLORS = {
            0xFFB6FF3B, // neon lime
            0xFF00E5FF, // cyber cyan
            0xFFFF2E93, // hot pink
            0xFFFF8A3D, // sunset
            0xFFFFFFFF, // ice white
            0xFFFFD54A, // gold
            0xFF7CFFCB, // aurora
            0xFFB388FF  // violet
    };

    /** The meter is ON by default; the user can switch it off in the app. */
    static boolean enabled(Context c) {
        return sp(c).getBoolean("enabled", true);
    }

    static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("netpulse", Context.MODE_PRIVATE);
    }

    /** Text colour for the current theme. bps = bytes per second (used by the Heat theme). */
    static int color(SharedPreferences p, float bps) {
        int t = p.getInt("theme", 1);
        if (t >= 0 && t < COLORS.length) return COLORS[t];
        if (t == T_EMBER) return EMBER;
        if (t == T_HEAT) {
            if (bps < 50f * 1024f) return 0xFF4DA3FF;
            if (bps < 1024f * 1024f) return 0xFF3DFF8A;
            if (bps < 5f * 1024f * 1024f) return 0xFFFFE03D;
            return 0xFFFF4D4D;
        }
        if (t == T_RAINBOW) {
            float hue = (float) ((SystemClock.uptimeMillis() / 20L) % 360L);
            return Color.HSVToColor(new float[]{hue, 0.75f, 1f});
        }
        return Color.HSVToColor(new float[]{p.getInt("hue", 200), 0.85f, 1f});
    }

    /** Refresh interval in ms. Migrates the old "refresh" (seconds, 1-3) to the new "refreshIdx" once. */
    static int refreshMs(SharedPreferences p) {
        if (p.contains("refreshIdx")) {
            int i = Math.max(0, Math.min(REFRESH_MS.length - 1, p.getInt("refreshIdx", 1)));
            return REFRESH_MS[i];
        }
        int sec = Math.max(1, Math.min(3, p.getInt("refresh", 1)));
        int idx = sec == 1 ? 1 : sec == 2 ? 2 : 3;
        p.edit().putInt("refreshIdx", idx).putInt("refresh", sec).apply();
        return REFRESH_MS[idx];
    }

    /** Stored refresh index (0-4) for the settings UI. */
    static int refreshIdx(SharedPreferences p) {
        refreshMs(p);   // runs the migration above on first read
        return Math.max(0, Math.min(REFRESH_MS.length - 1, p.getInt("refreshIdx", 1)));
    }

    /** Fixed unit mode for the notification icon and gauge (UNIT_AUTO/B/KB/MB/GB). */
    static int unitMode(SharedPreferences p) {
        return Math.max(0, Math.min(4, p.getInt("unitMode", UNIT_AUTO)));
    }

    /** Hide-when-idle threshold in KB/s (both directions below this = idle). */
    static float idleKb(SharedPreferences p) {
        float v = p.getFloat("idleKb", 1f);
        if (v < 0.5f) return 0.5f;
        if (v > 10f) return 10f;
        return v;
    }

    /** Watchdog heartbeat interval in ms. */
    static long beatMs(SharedPreferences p) {
        int i = Math.max(0, Math.min(BEAT_MS.length - 1, p.getInt("beatIdx", 0)));
        return BEAT_MS[i];
    }

    /** Stored watchdog beat index (0-3) for the settings UI. */
    static int beatIdx(SharedPreferences p) {
        return Math.max(0, Math.min(BEAT_MS.length - 1, p.getInt("beatIdx", 0)));
    }

    /** First data-plan alert level in percent (50-95, default 80). */
    static int alertA(SharedPreferences p) {
        return Math.max(50, Math.min(95, p.getInt("alertA", 80)));
    }

    /** Second data-plan alert level in percent (90-100, default 100 = limit reached). */
    static int alertB(SharedPreferences p) {
        return Math.max(90, Math.min(100, p.getInt("alertB", 100)));
    }

    // ---- v4.5: icon studio ----

    /** Status-icon canvas width: 0 = narrow (72px), 1 = normal (96), 2 = wide (144), 3 = extra wide (192). */
    static int iconWidth(SharedPreferences p) {
        return Math.max(0, Math.min(3, p.getInt("iconWidth", 1)));
    }

    /** Canvas width in px for the icon-width setting. Height is always 96. */
    static int iconWidthPx(SharedPreferences p) {
        return new int[]{72, 96, 144, 192}[iconWidth(p)];
    }

    /**
     * Font weight: 0 = Thin, 1 = Normal, 2 = Bold, 3 = Heavy. Migrates the old "bold" toggle once:
     * bold on -> Bold, bold off -> Normal. Afterwards the "bold" key is ignored.
     */
    static int weight(SharedPreferences p) {
        if (!p.contains("weight") && p.contains("bold")) {
            int w = p.getBoolean("bold", true) ? 2 : 1;
            p.edit().putInt("weight", w).apply();
            return w;
        }
        return Math.max(0, Math.min(3, p.getInt("weight", 2)));
    }

    /** Letter spacing in hundredths of an em: -6 (-0.06) .. +12 (+0.12). Default 0. */
    static int spacing(SharedPreferences p) {
        return Math.max(-6, Math.min(12, p.getInt("spacing", 0)));
    }

    /** Dual-style arrow size: 0 = small, 1 = normal, 2 = large. */
    static int arrowSize(SharedPreferences p) {
        return Math.max(0, Math.min(2, p.getInt("arrowSize", 1)));
    }

    /** Short units ("K/s" instead of "KB/s") in the icon and the app's speed readouts. */
    static boolean shortUnits(SharedPreferences p) {
        return p.getBoolean("shortUnits", false);
    }

    /**
     * Icon text colour: -1 = follow the Accent theme, otherwise an ARGB colour. The colour shows in
     * the overlay text, the in-app preview (when the overlay is on) and the notification shade accent.
     * The real status-bar icon itself is always white — Android draws it in one system colour.
     */
    static int iconColor(SharedPreferences p) {
        return p.getInt("iconColor", -1);
    }

    /** The colour the icon text is drawn in: the chosen icon colour, or the Accent theme colour. */
    static int iconColour(SharedPreferences p, float bps) {
        int c = iconColor(p);
        return c == -1 ? color(p, bps) : c;
    }
}
