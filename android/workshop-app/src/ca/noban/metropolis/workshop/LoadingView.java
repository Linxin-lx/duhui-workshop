package ca.noban.metropolis.workshop;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** 简约加载动画：一圈细圆弧匀速旋转，颜色跟随主题强调色。 */
public class LoadingView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private float angle = 0f;
    private int color;

    public LoadingView(Context c, int color) {
        super(c);
        this.color = color;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setColor(int c) { color = c; invalidate(); }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float stroke = Math.max(2.2f, w * 0.085f);
        paint.setStrokeWidth(stroke);
        paint.setColor(0x22000000 | (color & 0x00FFFFFF));
        float pad = stroke / 2f + 0.5f;
        oval.set(pad, pad, w - pad, h - pad);
        canvas.drawArc(oval, 0, 360, false, paint);
        paint.setColor(color);
        canvas.drawArc(oval, angle, 96f, false, paint);
        angle = (angle + 7.5f) % 360f;
        postInvalidateOnAnimation();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        postInvalidateOnAnimation();
    }
}
