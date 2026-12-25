package ca.noban.metropolis.workshop;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/** 工坊资源没有封面图时的替补图标：道路 / 建筑 / 模板 / 城市，极简线条风。 */
public class GlyphDrawable extends Drawable {
    public static final int ROAD = 0, BUILDING = 1, TEMPLATE = 2, CITY = 3;
    private final int type, accent, ink;
    private final boolean dark;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GlyphDrawable(int type, int accent, int ink, boolean dark) {
        this.type = type; this.accent = accent; this.ink = ink; this.dark = dark;
    }

    private static int a(int color, int alpha) { return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24); }

    @Override public void draw(Canvas c) {
        RectF b = new RectF(getBounds());
        if (b.width() <= 0 || b.height() <= 0) return;
        int base = dark ? 0xFF1B212B : 0xFFEEF1F5;
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(b.left, b.top, b.right, b.bottom,
                new int[]{base, blend(base, accent, dark ? 0.16f : 0.10f)}, new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(b, p);
        p.setShader(null);

        float cx = b.centerX(), cy = b.centerY();
        float s = Math.min(b.width(), b.height());
        // 柔和的角落光晕
        p.setShader(new android.graphics.RadialGradient(cx - s * 0.25f, cy - s * 0.28f, s * 0.85f,
                new int[]{a(accent, dark ? 0x40 : 0x30), 0x00000000}, new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(b, p);
        p.setShader(null);

        float lw = Math.max(2.2f, s * 0.038f);
        int soft = a(accent, dark ? 0xE0 : 0xC8);
        int line = a(ink, dark ? 0xCC : 0xAA);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);

        if (type == ROAD) {
            Path road = new Path();
            road.moveTo(cx - s * 0.30f, cy + s * 0.28f);
            road.lineTo(cx - s * 0.11f, cy - s * 0.30f);
            road.lineTo(cx + s * 0.11f, cy - s * 0.30f);
            road.lineTo(cx + s * 0.30f, cy + s * 0.28f);
            road.close();
            p.setStyle(Paint.Style.FILL);
            p.setColor(a(accent, dark ? 0x66 : 0x4A));
            c.drawPath(road, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(lw);
            p.setColor(soft);
            c.drawPath(road, p);
            // 中央虚线
            p.setColor(line);
            for (int i = 0; i < 4; i++) {
                float t = i / 4f;
                float y = cy - s * 0.23f + t * s * 0.40f;
                c.drawLine(cx, y, cx, y + s * 0.045f * (1 + t * 1.6f), p);
            }
            // 两侧路缘线
            p.setColor(a(ink, 0x66));
            p.setStrokeWidth(lw * 0.65f);
            c.drawLine(cx - s * 0.24f, cy + s * 0.24f, cx - s * 0.085f, cy - s * 0.26f, p);
            c.drawLine(cx + s * 0.24f, cy + s * 0.24f, cx + s * 0.085f, cy - s * 0.26f, p);
        } else if (type == TEMPLATE) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(lw);
            p.setColor(soft);
            float x0 = cx - s * 0.29f, y0 = cy - s * 0.24f, w = s * 0.58f, h = s * 0.48f;
            c.drawRoundRect(new RectF(x0, y0, x0 + w, y0 + h), s * 0.06f, s * 0.06f, p);
            p.setColor(line);
            p.setStrokeWidth(lw * 0.8f);
            c.drawLine(cx, y0, cx, y0 + h, p);
            c.drawLine(x0, cy, x0 + w, cy, p);
            // 右上格的示意块
            p.setStyle(Paint.Style.FILL);
            p.setColor(a(accent, dark ? 0x99 : 0x77));
            c.drawRoundRect(new RectF(cx + s * 0.05f, cy - s * 0.17f, cx + s * 0.22f, cy - s * 0.05f), s * 0.02f, s * 0.02f, p);
        } else if (type == CITY) {
            float baseY = cy + s * 0.25f;
            float[] ws = {0.10f, 0.14f, 0.09f, 0.15f, 0.11f};
            float[] hs = {0.22f, 0.42f, 0.30f, 0.54f, 0.28f};
            float x = cx - s * 0.34f;
            p.setStyle(Paint.Style.FILL);
            for (int i = 0; i < 5; i++) {
                float ww = s * ws[i], hh = s * hs[i];
                p.setColor(a(accent, dark ? 0xAA : 0x88));
                c.drawRoundRect(new RectF(x, baseY - hh, x + ww, baseY), s * 0.02f, s * 0.02f, p);
                x += ww + s * 0.032f;
            }
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(lw * 0.75f);
            p.setColor(line);
            c.drawLine(cx - s * 0.37f, baseY, cx + s * 0.37f, baseY, p);
        } else {
            // 建筑：一高一低两栋，带窗线
            float baseY = cy + s * 0.27f;
            p.setStyle(Paint.Style.FILL);
            p.setColor(a(accent, dark ? 0x88 : 0x6A));
            c.drawRoundRect(new RectF(cx - s * 0.31f, cy - s * 0.01f, cx + s * 0.01f, baseY), s * 0.03f, s * 0.03f, p);
            c.drawRoundRect(new RectF(cx + s * 0.05f, cy - s * 0.26f, cx + s * 0.31f, baseY), s * 0.03f, s * 0.03f, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(lw * 0.7f);
            p.setColor(line);
            for (int i = 0; i < 3; i++) {
                float wy = cy + s * 0.06f + i * s * 0.07f;
                c.drawLine(cx - s * 0.25f, wy, cx - s * 0.05f, wy, p);
            }
            for (int i = 0; i < 4; i++) {
                float wy = cy - s * 0.18f + i * s * 0.11f;
                c.drawLine(cx + s * 0.11f, wy, cx + s * 0.25f, wy, p);
            }
            c.drawLine(cx - s * 0.37f, baseY, cx + s * 0.37f, baseY, p);
        }
    }

    private static int blend(int c1, int c2, float t) {
        int r = (int) (((c1 >> 16) & 255) * (1 - t) + ((c2 >> 16) & 255) * t);
        int g = (int) (((c1 >> 8) & 255) * (1 - t) + ((c2 >> 8) & 255) * t);
        int b = (int) ((c1 & 255) * (1 - t) + (c2 & 255) * t);
        return 0xFF000000 | (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.min(255, b);
    }

    @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
    @Override public void setColorFilter(ColorFilter cf) { p.setColorFilter(cf); }
    @Override public int getOpacity() { return android.graphics.PixelFormat.OPAQUE; }
}
