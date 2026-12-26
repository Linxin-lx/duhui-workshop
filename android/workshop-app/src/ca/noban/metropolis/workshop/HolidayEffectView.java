package ca.noban.metropolis.workshop;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** 全屏节日氛围特效：圣诞/冬天下雪，春节花瓣，七夕爱心，秋天落叶，国庆星光，其他彩带。 */
public class HolidayEffectView extends View {
    private final String effect;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint s = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final long started = System.currentTimeMillis();
    private static final int N = 34;

    public HolidayEffectView(Context c, String id) {
        super(c);
        this.effect = HolidayTheme.motif(id);
        s.setStyle(Paint.Style.STROKE);
        s.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float t = ((System.currentTimeMillis() - started) % 12000L) / 12000f;
        for (int i = 0; i < N; i++) {
            float seed = ((i * 73 + 19) % 100) / 100f;
            float seed2 = ((i * 37 + 11) % 100) / 100f;
            float speed = 0.45f + seed * 0.55f;
            if ("snow".equals(effect)) {
                float y = ((seed2 + t * speed) % 1f) * (h + 30) - 15;
                float x = seed * w + (float) Math.sin((t * 6 + i) * Math.PI * 2) * 18f;
                float r = 1.6f + (i % 5) * 0.8f;
                p.setColor((i % 4 == 0 ? 0xCCFFFFFF : 0x99FFFFFF));
                c.drawCircle(x, y, r, p);
                if (i % 6 == 0) {
                    s.setColor(0x99FFFFFF); s.setStrokeWidth(1.2f);
                    for (int k = 0; k < 6; k++) {
                        double a = Math.PI / 3 * k;
                        c.drawLine(x, y, (float) (x + Math.cos(a) * r * 2.6f), (float) (y + Math.sin(a) * r * 2.6f), s);
                    }
                }
            } else if ("heart".equals(effect)) {
                float y = ((seed2 + t * speed) % 1f) * (h + 40) - 20;
                float x = seed * w + (float) Math.sin((t * 4 + i) * Math.PI * 2) * 14f;
                p.setColor(i % 3 == 0 ? 0xCCFF8FA3 : 0x99FFC2CC);
                drawHeart(c, x, y, 4f + (i % 4) * 1.4f);
            } else if ("leaf".equals(effect)) {
                float y = ((seed2 + t * speed) % 1f) * (h + 30) - 15;
                float x = seed * w + (float) Math.sin((t * 5 + i) * Math.PI * 2) * 26f;
                p.setColor(i % 3 == 0 ? 0xCCFFD166 : (i % 3 == 1 ? 0x99E58B5A : 0x998FD694));
                c.save(); c.rotate((t * 360 + i * 41) % 360, x, y);
                c.drawOval(new RectF(x - 6f, y - 2.5f, x + 6f, y + 2.5f), p);
                c.restore();
            } else if ("flower".equals(effect) || "balloon".equals(effect)) {
                if ("flower".equals(effect) || i % 2 == 0) {
                    float y = ((seed2 + t * speed) % 1f) * (h + 30) - 15;
                    float x = seed * w + (float) Math.sin((t * 5 + i) * Math.PI * 2) * 22f;
                    p.setColor(i % 2 == 0 ? 0xCCFFB3C1 : 0x99FFE8A3);
                    c.save(); c.rotate((t * 360 + i * 31) % 360, x, y);
                    c.drawOval(new RectF(x - 5f, y - 2f, x + 5f, y + 2f), p); c.restore();
                }
            } else if ("moon".equals(effect)) {
                float y = ((seed2 + t * speed * 0.5f) % 1f) * (h + 20) - 10;
                float x = seed * w;
                p.setColor(i % 2 == 0 ? 0xAAFFF3C4 : 0x77FFFFFF);
                c.drawCircle(x, y, 1.2f + (i % 3) * 0.7f, p);
            } else if ("star".equals(effect) || "ghost".equals(effect)) {
                float y = ((seed2 + t * speed * 0.7f) % 1f) * (h + 20) - 10;
                float x = seed * w + (float) Math.sin((t * 4 + i) * Math.PI * 2) * 12f;
                p.setColor("ghost".equals(effect) ? (i % 2 == 0 ? 0xAAFFD166 : 0x88FF9F43) : (i % 2 == 0 ? 0xCCFFD166 : 0x99FFFFFF));
                if ("ghost".equals(effect)) {
                    c.save(); c.rotate((t * 180 + i * 31) % 360, x, y);
                    c.drawOval(new RectF(x - 4f, y - 2f, x + 4f, y + 2f), p); c.restore();
                } else {
                    drawStar(c, x, y, 2.5f + (i % 3) * 1.2f);
                }
            } else if ("wave".equals(effect)) {
                // 水波光点
                float y = ((seed2 + t * speed * 0.3f) % 1f) * h;
                float x = seed * w;
                p.setColor(0x66B7E4C7); c.drawCircle(x, y, 1.5f + (i % 3) * 0.6f, p);
            } else {
                float y = ((seed2 + t * speed) % 1f) * (h + 30) - 15;
                float x = seed * w + (float) Math.sin((t * 5 + i) * Math.PI * 2) * 20f;
                int[] cols = {0xCCFFD166, 0xCCFF8FA3, 0xCC7BD3EA, 0xCC8FD694, 0xCCB39DDB};
                p.setColor(cols[i % cols.length]);
                c.save(); c.rotate((t * 360 + i * 37) % 360, x, y);
                c.drawRect(x - 3f, y - 1.5f, x + 3f, y + 1.5f, p); c.restore();
            }
        }
        postInvalidateDelayed(70);
    }

    private void drawHeart(Canvas c, float cx, float cy, float sz) {
        Path pth = new Path();
        pth.moveTo(cx, cy + sz * 0.9f);
        pth.cubicTo(cx - sz * 1.6f, cy - sz * 0.1f, cx - sz * 0.75f, cy - sz * 1.3f, cx, cy - sz * 0.4f);
        pth.cubicTo(cx + sz * 0.75f, cy - sz * 1.3f, cx + sz * 1.6f, cy - sz * 0.1f, cx, cy + sz * 0.9f);
        pth.close(); c.drawPath(pth, p);
    }

    private void drawStar(Canvas c, float cx, float cy, float r) {
        Path pth = new Path();
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + Math.PI * i / 5;
            float rr = (i % 2 == 0) ? r : r * 0.42f;
            float x = (float) (cx + Math.cos(a) * rr), y = (float) (cy + Math.sin(a) * rr);
            if (i == 0) pth.moveTo(x, y); else pth.lineTo(x, y);
        }
        pth.close(); c.drawPath(pth, p);
    }
}
