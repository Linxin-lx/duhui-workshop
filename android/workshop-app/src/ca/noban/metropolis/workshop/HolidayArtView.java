package ca.noban.metropolis.workshop;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** 节日主题装饰图形：每个节日绘制专属元素（雪花、灯笼、爱心、月亮、南瓜、烟花、气球、花瓣、海浪等）。 */
public class HolidayArtView extends View {
    private final String motif;
    private final int tint;
    private final boolean animate;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint s = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final long started = System.currentTimeMillis();

    public HolidayArtView(Context c, String festivalId, int tint, boolean animate) {
        super(c);
        this.motif = HolidayTheme.motif(festivalId);
        this.tint = tint;
        this.animate = animate;
        p.setAntiAlias(true);
        s.setAntiAlias(true);
        s.setStyle(Paint.Style.STROKE);
        s.setStrokeCap(Paint.Cap.ROUND);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    private void col(int alpha) { p.setColor((tint & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24)); }
    private void stroke(int alpha, float w) { s.setColor((tint & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24)); s.setStrokeWidth(w); }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float t = animate ? ((System.currentTimeMillis() - started) % 6000L) / 6000f : 0f;
        float drift = (float) Math.sin(t * Math.PI * 2) * h * 0.04f;
        switch (motif) {
            case "snow": drawSnow(c, w, h, t, drift); break;
            case "lantern": drawLanterns(c, w, h, t, drift); break;
            case "heart": drawHearts(c, w, h, t); break;
            case "moon": drawMoon(c, w, h, t, drift); break;
            case "ghost": drawHalloween(c, w, h, t, drift); break;
            case "star": drawStars(c, w, h, t, drift); break;
            case "balloon": drawBalloons(c, w, h, t, drift); break;
            case "flower": drawFlowers(c, w, h, t); break;
            case "leaf": drawLeaves(c, w, h, t, drift); break;
            case "wave": drawWave(c, w, h, t); break;
            case "firework": drawFireworks(c, w, h, t); break;
            default: drawConfetti(c, w, h, t);
        }
        if (animate) postInvalidateDelayed(90);
    }

    private void drawSnow(Canvas c, int w, int h, float t, float drift) {
        // 远处雪坡
        col(38); Path hill = new Path(); hill.moveTo(0, h); hill.quadTo(w * 0.25f, h * 0.72f, w * 0.55f, h * 0.92f); hill.quadTo(w * 0.8f, h * 0.7f, w, h * 0.86f); hill.lineTo(w, h); hill.close(); c.drawPath(hill, p);
        // 雪花
        for (int i = 0; i < 14; i++) {
            float rx = ((i * 73) % 100) / 100f, ry = ((i * 37 + 11) % 90) / 100f;
            float x = w * (0.35f + rx * 0.6f), y = h * ry + (float) Math.sin((t + i * 0.17f) * Math.PI * 2) * h * 0.05f;
            float r = 4f + (i % 4) * 2.2f;
            col(70 + (i % 3) * 35); c.drawCircle(x, y, r * 0.38f, p);
            if (i % 3 == 0) {
                stroke(150, 1.4f);
                for (int k = 0; k < 6; k++) {
                    double a = Math.PI / 3 * k;
                    c.drawLine(x, y, (float) (x + Math.cos(a) * r * 2f), (float) (y + Math.sin(a) * r * 2f), s);
                }
            }
        }
        // 大雪花
        float bx = w * 0.82f, by = h * 0.34f + drift; stroke(95, 2.2f);
        for (int k = 0; k < 6; k++) {
            double a = Math.PI / 3 * k;
            float ex = (float) (bx + Math.cos(a) * h * 0.27f), ey = (float) (by + Math.sin(a) * h * 0.27f);
            c.drawLine(bx, by, ex, ey, s);
            c.drawLine(ex, ey, (float) (ex - Math.cos(a - 0.6) * 8), (float) (ey - Math.sin(a - 0.6) * 8), s);
            c.drawLine(ex, ey, (float) (ex - Math.cos(a + 0.6) * 8), (float) (ey - Math.sin(a + 0.6) * 8), s);
        }
    }

    private void drawLanterns(Canvas c, int w, int h, float t, float drift) {
        // 三盏悬挂灯笼
        for (int i = 0; i < 3; i++) {
            float x = w * (0.58f + i * 0.14f);
            float top = h * (0.02f + (i % 2) * 0.10f);
            float ly = top + h * (0.2f + 0.03f * i) + drift * (0.3f + i * 0.2f);
            float rx = h * (0.11f - i * 0.012f), ry = h * 0.15f;
            stroke(130, 2f); c.drawLine(x, 0, x, top + ry * 0.1f, s);
            col(120); c.drawOval(new RectF(x - rx, ly, x + rx, ly + ry * 2), p);
            stroke(160, 1.8f); c.drawLine(x - rx * 0.55f, ly + ry, x + rx * 0.55f, ly + ry, s);
            // 灯骨
            c.drawLine(x, ly, x, ly + ry * 2, s);
            c.drawOval(new RectF(x - rx * 0.45f, ly, x + rx * 0.45f, ly + ry * 2), s);
            // 流苏
            stroke(120, 2f); c.drawLine(x, ly + ry * 2, x, ly + ry * 2 + h * 0.12f, s);
        }
        // 远处烟花点
        for (int i = 0; i < 9; i++) {
            float x = w * (0.1f + (i * 29 % 80) / 100f), y = h * (0.15f + (i * 17 % 60) / 100f);
            col(90); c.drawCircle(x, y, 2f + i % 2, p);
        }
    }

    private void drawHearts(Canvas c, int w, int h, float t) {
        for (int i = 0; i < 10; i++) {
            float x = w * (0.42f + ((i * 41) % 52) / 100f), y = h * (0.12f + ((i * 33) % 74) / 100f);
            float sz = h * (0.045f + (i % 3) * 0.022f);
            float floatY = (float) Math.sin((t + i * 0.13f) * Math.PI * 2) * h * 0.03f;
            col(55 + (i % 4) * 26);
            drawHeart(c, x, y + floatY, sz, p);
        }
    }

    private void drawHeart(Canvas c, float cx, float cy, float sz, Paint paint) {
        Path pth = new Path();
        pth.moveTo(cx, cy + sz * 0.9f);
        pth.cubicTo(cx - sz * 1.6f, cy - sz * 0.1f, cx - sz * 0.75f, cy - sz * 1.25f, cx, cy - sz * 0.4f);
        pth.cubicTo(cx + sz * 0.75f, cy - sz * 1.25f, cx + sz * 1.6f, cy - sz * 0.1f, cx, cy + sz * 0.9f);
        pth.close(); c.drawPath(pth, paint);
    }

    private void drawMoon(Canvas c, int w, int h, float t, float drift) {
        float cx = w * 0.82f, cy = h * 0.38f + drift;
        col(105); c.drawCircle(cx, cy, h * 0.26f, p);
        col(135); c.drawCircle(cx + h * 0.04f, cy - h * 0.04f, h * 0.17f, p);
        // 云
        col(55);
        Path cl = new Path(); cl.moveTo(w * 0.48f, h * 0.7f); cl.quadTo(w * 0.58f, h * 0.52f, w * 0.7f, h * 0.66f); cl.quadTo(w * 0.78f, h * 0.56f, w * 0.92f, h * 0.72f); cl.lineTo(w * 0.48f, h * 0.72f); cl.close(); c.drawPath(cl, p);
        // 星星
        for (int i = 0; i < 12; i++) {
            float x = w * (0.5f + ((i * 37) % 48) / 100f), y = h * (0.08f + ((i * 23) % 70) / 100f);
            col(100 + (i % 3) * 35); c.drawCircle(x, y, 1.6f + i % 2, p);
        }
    }

    private void drawHalloween(Canvas c, int w, int h, float t, float drift) {
        // 南瓜
        float px = w * 0.84f, py = h * 0.68f + drift * 0.4f;
        col(125); c.drawOval(new RectF(px - h * 0.22f, py - h * 0.17f, px + h * 0.22f, py + h * 0.19f), p);
        col(165); c.drawOval(new RectF(px - h * 0.11f, py - h * 0.17f, px + h * 0.11f, py + h * 0.19f), p);
        // 南瓜柄
        stroke(160, 3f); c.drawLine(px, py - h * 0.17f, px + h * 0.03f, py - h * 0.26f, s);
        // 蝙蝠
        col(95);
        for (int i = 0; i < 4; i++) {
            float bx = w * (0.5f + i * 0.11f), by = h * (0.15f + (i % 2) * 0.16f) + drift;
            Path bat = new Path();
            bat.moveTo(bx, by);
            bat.quadTo(bx - h * 0.07f, by - h * 0.09f, bx - h * 0.14f, by - h * 0.02f);
            bat.quadTo(bx - h * 0.09f, by - h * 0.02f, bx - h * 0.06f, by + h * 0.03f);
            bat.quadTo(bx - h * 0.03f, by, bx, by + h * 0.04f);
            bat.quadTo(bx + h * 0.03f, by, bx + h * 0.06f, by + h * 0.03f);
            bat.quadTo(bx + h * 0.09f, by - h * 0.02f, bx + h * 0.14f, by - h * 0.02f);
            bat.quadTo(bx + h * 0.07f, by - h * 0.09f, bx, by);
            bat.close(); c.drawPath(bat, p);
        }
    }

    private void drawStars(Canvas c, int w, int h, float t, float drift) {
        // 放射星光 + 彩带
        float cx = w * 0.82f, cy = h * 0.42f;
        stroke(105, 2f);
        for (int k = 0; k < 12; k++) {
            double a = Math.PI * 2 * k / 12 + t * 0.4;
            float r1 = h * 0.10f, r2 = h * (0.25f + (k % 3) * 0.06f);
            c.drawLine((float) (cx + Math.cos(a) * r1), (float) (cy + Math.sin(a) * r1), (float) (cx + Math.cos(a) * r2), (float) (cy + Math.sin(a) * r2), s);
        }
        col(120);
        for (int i = 0; i < 5; i++) {
            float x = w * (0.52f + i * 0.08f), y = h * (0.14f + (i % 3) * 0.2f) + drift * (0.2f + i * 0.1f);
            drawStar(c, x, y, h * 0.06f, p);
        }
    }

    private void drawStar(Canvas c, float cx, float cy, float r, Paint paint) {
        Path pth = new Path();
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + Math.PI * i / 5;
            float rr = (i % 2 == 0) ? r : r * 0.42f;
            float x = (float) (cx + Math.cos(a) * rr), y = (float) (cy + Math.sin(a) * rr);
            if (i == 0) pth.moveTo(x, y); else pth.lineTo(x, y);
        }
        pth.close(); c.drawPath(pth, paint);
    }

    private void drawBalloons(Canvas c, int w, int h, float t, float drift) {
        for (int i = 0; i < 5; i++) {
            float x = w * (0.52f + i * 0.095f), y = h * (0.28f + (i % 3) * 0.14f) + (float) Math.sin((t + i * 0.2f) * Math.PI * 2) * h * 0.03f;
            float r = h * (0.12f - (i % 2) * 0.015f);
            col(85 + (i % 3) * 30);
            c.drawOval(new RectF(x - r * 0.78f, y - r, x + r * 0.78f, y + r), p);
            stroke(100, 1.5f); c.drawLine(x, y + r, x + (i % 2 == 0 ? 4 : -4), y + r + h * 0.22f, s);
        }
    }

    private void drawFlowers(Canvas c, int w, int h, float t) {
        for (int i = 0; i < 6; i++) {
            float cx = w * (0.5f + ((i * 37) % 50) / 100f), cy = h * (0.18f + ((i * 29) % 68) / 100f);
            float r = h * (0.07f + (i % 3) * 0.025f);
            col(70 + (i % 3) * 30);
            for (int k = 0; k < 5; k++) {
                double a = Math.PI * 2 * k / 5 + i;
                c.drawCircle((float) (cx + Math.cos(a) * r * 0.55f), (float) (cy + Math.sin(a) * r * 0.55f), r * 0.48f, p);
            }
            col(140); c.drawCircle(cx, cy, r * 0.26f, p);
        }
    }

    private void drawLeaves(Canvas c, int w, int h, float t, float drift) {
        for (int i = 0; i < 11; i++) {
            float x = w * (0.45f + ((i * 31) % 55) / 100f), y = h * (0.1f + ((i * 41) % 80) / 100f) + (float) Math.sin((t + i * 0.1f) * Math.PI * 2) * h * 0.05f;
            float r = h * (0.045f + (i % 3) * 0.02f);
            col(55 + (i % 4) * 26);
            c.save(); c.rotate((i * 47) % 360, x, y);
            c.drawOval(new RectF(x - r * 1.6f, y - r * 0.6f, x + r * 1.6f, y + r * 0.6f), p);
            c.restore();
        }
    }

    private void drawWave(Canvas c, int w, int h, float t) {
        // 海浪 + 粽子
        for (int row = 0; row < 3; row++) {
            stroke(55 + row * 30, 2.5f);
            Path pth = new Path();
            float base = h * (0.55f + row * 0.13f);
            pth.moveTo(w * 0.45f, base);
            for (int x = 0; x <= 20; x++) {
                float px = w * (0.45f + 0.55f * x / 20f);
                float py = base + (float) Math.sin(x * 0.55f + t * 6 + row) * h * 0.05f;
                pth.lineTo(px, py);
            }
            c.drawPath(pth, s);
        }
        float cx = w * 0.8f, cy = h * 0.36f;
        col(105);
        Path z = new Path(); z.moveTo(cx, cy - h * 0.16f); z.lineTo(cx - h * 0.15f, cy + h * 0.11f); z.lineTo(cx + h * 0.15f, cy + h * 0.11f); z.close(); c.drawPath(z, p);
    }

    private void drawFireworks(Canvas c, int w, int h, float t) {
        float cx = w * 0.78f, cy = h * 0.4f;
        for (int burst = 0; burst < 2; burst++) {
            float bx = burst == 0 ? cx : w * 0.56f, by = burst == 0 ? cy : h * 0.3f;
            float rr = h * (burst == 0 ? 0.3f : 0.18f) * (0.65f + 0.35f * ((t + burst * 0.5f) % 1f));
            stroke(burst == 0 ? 120 : 80, 2f);
            for (int k = 0; k < 16; k++) {
                double a = Math.PI * 2 * k / 16;
                c.drawLine((float) (bx + Math.cos(a) * rr * 0.25f), (float) (by + Math.sin(a) * rr * 0.25f),
                        (float) (bx + Math.cos(a) * rr), (float) (by + Math.sin(a) * rr), s);
                col(burst == 0 ? 110 : 75);
                c.drawCircle((float) (bx + Math.cos(a) * rr), (float) (by + Math.sin(a) * rr), 2.2f, p);
            }
        }
    }

    private void drawConfetti(Canvas c, int w, int h, float t) {
        for (int i = 0; i < 18; i++) {
            float x = w * (0.4f + ((i * 37) % 58) / 100f);
            float y = (h * ((i * 23) % 100) / 100f + t * h * 0.1f) % h;
            col(60 + (i % 4) * 30);
            c.save(); c.rotate((i * 37 + (int) (t * 360)) % 360, x, y);
            c.drawRect(x, y, x + 5f + i % 3, y + 11f, p);
            c.restore();
        }
    }
}
