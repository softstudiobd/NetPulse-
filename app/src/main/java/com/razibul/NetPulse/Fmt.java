package com.razibul.NetPulse;

import java.util.Locale;

final class Fmt {
    private Fmt() {}

    /** Returns {number, unit}. bps is bytes per second. */
    static String[] speed(float bps, boolean bits) {
        if (bits) {
            float b = bps * 8f;
            if (b < 1000f) return new String[]{String.valueOf((int) b), "bps"};
            if (b < 1000000f) return new String[]{String.valueOf((int) (b / 1000f)), "Kbps"};
            if (b < 1000000000f) return new String[]{dec(b / 1000000f), "Mbps"};
            return new String[]{dec(b / 1000000000f), "Gbps"};
        }
        if (bps < 1024f) return new String[]{String.valueOf((int) bps), "B/s"};
        if (bps < 1048576f) return new String[]{String.valueOf((int) (bps / 1024f)), "KB/s"};
        if (bps < 1073741824f) return new String[]{dec(bps / 1048576f), "MB/s"};
        return new String[]{dec(bps / 1073741824f), "GB/s"};
    }

    /** Short form like 512B, 834K, 2.4M (used on the two-line status icon). */
    static String compact(float bps, boolean bits) {
        float v = bits ? bps * 8f : bps;
        float k = bits ? 1000f : 1024f;
        if (v < 1000f) return ((int) v) + (bits ? "b" : "B");
        float kv = v / k;
        if (kv < 1000f) return ((int) kv) + "K";
        float mv = kv / k;
        if (mv < 1000f) return dec(mv) + "M";
        return dec(mv / k) + "G";
    }

    /**
     * Fixed-unit speed: {number, unit}. unit: 0 = auto (same as speed()), 1 = B/bps,
     * 2 = KB/Kbps, 3 = MB/Mbps, 4 = GB/Gbps. The fixed unit is a MINIMUM: the value
     * never scales down below it, but if it reaches the divisor (1024 bytes / 1000 bits)
     * the display steps up — KB selected + 5 MB/s shows "5.0 MB/s".
     */
    static String[] speedFixed(float bps, boolean bits, int unit) {
        return speedFixed(bps, bits, unit, false);
    }

    /** Effective unit for a fixed-unit render: step up while the value in the
     *  current unit reaches the divisor. Never steps down below the selected unit. */
    private static int effectiveUnit(float bps, boolean bits, int unit) {
        float v = bits ? bps * 8f : bps;
        float k = bits ? 1000f : 1024f;
        float div = 1f;
        for (int i = 1; i < unit; i++) div *= k;
        int eff = unit;
        while (eff < 4 && v / div >= k) { eff++; div *= k; }
        return eff;
    }

    /** Same as speedFixed(), but shortUnits=true gives compact units ("K/s" instead of "KB/s"). */
    static String[] speedFixed(float bps, boolean bits, int unit, boolean shortUnits) {
        if (shortUnits) {
            String[] f = speedFixed(bps, bits, unit);
            String u = f[1];
            if (bits) {
                if (u.equals("bps")) return new String[]{f[0], "b"};
                if (u.equals("Kbps")) return new String[]{f[0], "Kb"};
                if (u.equals("Mbps")) return new String[]{f[0], "Mb"};
                if (u.equals("Gbps")) return new String[]{f[0], "Gb"};
            } else {
                if (u.equals("B/s")) return new String[]{f[0], "B"};
                if (u.equals("KB/s")) return new String[]{f[0], "K/s"};
                if (u.equals("MB/s")) return new String[]{f[0], "M/s"};
                if (u.equals("GB/s")) return new String[]{f[0], "G/s"};
            }
            return f;
        }
        if (unit <= 0 || unit > 4) return speed(bps, bits);
        unit = effectiveUnit(bps, bits, unit);
        if (bits) {
            float b = bps * 8f;
            if (unit == 1) return new String[]{String.valueOf((int) b), "bps"};
            if (unit == 2) return new String[]{dec(b / 1000f), "Kbps"};
            if (unit == 3) return new String[]{dec(b / 1000000f), "Mbps"};
            return new String[]{dec(b / 1000000000f), "Gbps"};
        }
        if (unit == 1) return new String[]{String.valueOf((int) bps), "B/s"};
        if (unit == 2) return new String[]{dec(bps / 1024f), "KB/s"};
        if (unit == 3) return new String[]{dec(bps / 1048576f), "MB/s"};
        return new String[]{dec(bps / 1073741824f), "GB/s"};
    }

    /** Fixed-unit compact form for the status icon (unit 0 = auto, same as compact()).
     *  KB uses dec() like MB/GB, so a slow speed never collapses to "0K": 75 B/s -> "0.1K".
     *  The fixed unit is a minimum: it steps up like speedFixed() when the value
     *  reaches the divisor (KB + 5 MB/s -> "5.0M"). */
    static String compactFixed(float bps, boolean bits, int unit) {
        if (unit <= 0 || unit > 4) return compact(bps, bits);
        unit = effectiveUnit(bps, bits, unit);
        float v = bits ? bps * 8f : bps;
        float k = bits ? 1000f : 1024f;
        if (unit == 1) return ((int) v) + (bits ? "b" : "B");
        if (unit == 2) return dec(v / k) + "K";
        if (unit == 3) return dec(v / (k * k)) + "M";
        return dec(v / (k * k * k)) + "G";
    }

    /** Data amounts, decimal units like carriers use: 834 KB, 12.4 MB, 3.21 GB. */
    static String bytes(long b) {
        if (b < 1000L) return b + " B";
        double v = b / 1000.0;
        if (v < 1000.0) return String.format(Locale.US, v < 100 ? "%.1f KB" : "%.0f KB", v);
        v /= 1000.0;
        if (v < 1000.0) return String.format(Locale.US, v < 100 ? "%.1f MB" : "%.0f MB", v);
        v /= 1000.0;
        if (v < 1000.0) return String.format(Locale.US, "%.2f GB", v);
        return String.format(Locale.US, "%.2f TB", v / 1000.0);
    }

    /** 5 -> "5", 2.5 -> "2.5" */
    static String gb(float g) {
        return g == (int) g ? String.valueOf((int) g) : String.format(Locale.US, "%.1f", g);
    }

    private static String dec(float v) {
        return v < 10f ? String.format(Locale.US, "%.1f", v) : String.valueOf((int) v);
    }
}
