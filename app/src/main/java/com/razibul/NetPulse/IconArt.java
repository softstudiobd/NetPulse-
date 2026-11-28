package com.razibul.NetPulse;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;

/**
 * Draws the status-bar icon. The system shows a notification small icon in one colour (it only uses the
 * alpha channel), so everything here is drawn in white on a transparent bitmap that is 96 px tall.
 * The same drawing is used by the service (real icon) and by the in-app live preview.
 *
 * Width: the canvas is 96 px tall and its width follows the user's Icon Width setting (72/96/144/192).
 * A wider canvas renders wider in the status bar on most phones; on some Samsung versions the system
 * shrinks a wide icon back into a square slot instead — the setting is reversible, try it and keep
 * what looks best. Colour and any width are always available in the overlay mode (see Overlay).
 */
final class IconArt {
    private IconArt() {}

    static final int SIZE = 96;
    static final String[] FONTS = {"sans-serif-condensed", "sans-serif", "monospace", "sans-serif-black"};

    /** Arrow heights in px for Small / Normal / Large. */
    static final int[] ARROW_H = {8, 11, 14};

    /**
     * Typeface for the user's font + weight. Weight: 0 = Thin (sans-serif-light), 1 = Normal,
     * 2 = Bold, 3 = Heavy (sans-serif-black, never fake-bolded — fake bold smudges tiny glyphs).
     * Shared with the overlay so the icon and the coloured status-bar text look the same.
     */
    static Typeface typefaceFor(SharedPreferences p) {
        int w = Prefs.weight(p);
        if (w == 0) return Typeface.create("sans-serif-light", Typeface.NORMAL);
        if (w == 3) return Typeface.create("sans-serif-black", Typeface.NORMAL);
        int font = Math.max(0, Math.min(FONTS.length - 1, p.getInt("font", 0)));
        return Typeface.create(FONTS[font], w == 2 ? Typeface.BOLD : Typeface.NORMAL);
    }

    static Bitmap draw(SharedPreferences p, float d, float u) {
        boolean bits = p.getBoolean("bits", false);
        int show = p.getInt("show", Prefs.SHOW_BOTH);
        int style = p.getInt("iconStyle", Prefs.STYLE_DUAL);
        int unit = Prefs.unitMode(p);
        boolean arrows = p.getBoolean("arrows", true);
        boolean upFirst = p.getBoolean("upFirst", false);
        boolean shortUnits = Prefs.shortUnits(p);
        float scale = Math.max(60, Math.min(250, p.getInt("iconScale", 100))) / 100f;
        int w = Prefs.iconWidthPx(p);
        float spacing = Prefs.spacing(p) / 100f;
        int arrowH = ARROW_H[Prefs.arrowSize(p)];

        Bitmap bmp = Bitmap.createBitmap(w, SIZE, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bmp);
        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(Color.WHITE);
        tp.setTypeface(typefaceFor(p));
        tp.setLetterSpacing(spacing);

        if (show == Prefs.SHOW_BOTH && style == Prefs.STYLE_DUAL) {
            float vTop = upFirst ? u : d, vBot = upFirst ? d : u;
            boolean downTop = !upFirst;
            float avail = arrows ? w - (arrowH + 5f) : w - 2f;
            tp.setTextAlign(Paint.Align.RIGHT);
            float x = w - 1f;
            // ONE fixed size for every value (B / K / M): it never changes with the speed
            fit(tp, "888K", 46f * scale, 66f, avail);
            cv.drawText(Fmt.compactFixed(vTop, bits, unit), x, 44f, tp);
            cv.drawText(Fmt.compactFixed(vBot, bits, unit), x, 92f, tp);
            if (arrows) {
                arrow(cv, tp, 1f, 26f, downTop, arrowH);
                arrow(cv, tp, 1f, 74f, !downTop, arrowH);
            }
        } else {
            float v = show == Prefs.SHOW_UP ? u : show == Prefs.SHOW_TOTAL ? d + u : d;
            String[] f = Fmt.speedFixed(v, bits, unit, shortUnits);
            tp.setTextAlign(Paint.Align.CENTER);
            fit(tp, "8888", 58f * scale, 70f, w - 4f);
            cv.drawText(f[0], w / 2f, 56f, tp);
            fit(tp, "MB/s", 32f * scale, 38f, w - 4f);
            cv.drawText(f[1], w / 2f, 92f, tp);
        }
        return bmp;
    }

    /**
     * Size depends only on font + the user's size setting, never on the value. The height grows with the
     * setting up to what physically fits in the 96 px icon ({@code maxSize}); if the widest sample is wider
     * than the icon, the glyphs are squeezed horizontally (keeping the height) instead of shrinking.
     * Letter spacing is already on the Paint, so measureText() accounts for it.
     */
    private static void fit(Paint tp, String widest, float size, float maxSize, float maxW) {
        size = Math.min(size, maxSize);
        tp.setTextScaleX(1f);
        tp.setTextSize(size);
        float w = tp.measureText(widest);
        if (w > maxW && w > 0f) {
            float sx = maxW / w;
            if (sx >= 0.55f) {
                tp.setTextScaleX(sx);
            } else {
                tp.setTextScaleX(0.55f);
                tp.setTextSize(size * sx / 0.55f);
            }
        }
    }

    private static void arrow(Canvas cv, Paint p, float x, float cy, boolean down, int h) {
        Path path = new Path();
        float w = h + 2f;
        if (down) {
            path.moveTo(x, cy - h / 2f);
            path.lineTo(x + w, cy - h / 2f);
            path.lineTo(x + w / 2f, cy + h / 2f);
        } else {
            path.moveTo(x, cy + h / 2f);
            path.lineTo(x + w, cy + h / 2f);
            path.lineTo(x + w / 2f, cy - h / 2f);
        }
        path.close();
        cv.drawPath(path, p);
    }
}
