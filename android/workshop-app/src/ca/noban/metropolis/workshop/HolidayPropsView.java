package ca.noban.metropolis.workshop;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** 首页节日横幅底部的节日摆件：每个节日绘制一组可辨识的立体感小摆件。 */
public class HolidayPropsView extends View {
    private final String id;
    private final boolean animate;
    private final int style; // 0=整排；1=页头散落（可越界）；2=卡片角落散落（可越界）
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint s = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final long started = System.currentTimeMillis();

    public HolidayPropsView(Context c, String festivalId, boolean animate) {
        this(c, festivalId, animate, 0);
    }

    public HolidayPropsView(Context c, String festivalId, boolean animate, int style) {
        super(c);
        this.id = festivalId == null ? "" : festivalId;
        this.animate = animate;
        this.style = style;
        markDirty();
        p.setAntiAlias(true);
        s.setAntiAlias(true);
        s.setStyle(Paint.Style.STROKE);
        s.setStrokeCap(Paint.Cap.ROUND);
    }

    private void markDirty() { setLayerType(LAYER_TYPE_SOFTWARE, null); }
    private void fill(int color) { p.setStyle(Paint.Style.FILL); p.setColor(color); }
    private void line(int color, float w) { s.setColor(color); s.setStrokeWidth(w); }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float t = animate ? ((System.currentTimeMillis() - started) % 5000L) / 5000f : 0f;
        float bob = (float) Math.sin(t * Math.PI * 2) * h * 0.025f;
        if (style == 1) { drawScatterHeader(c, w, h, t, bob); if (animate) postInvalidateDelayed(100); return; }
        if (style == 2) { drawScatterCard(c, w, h, t, bob); if (animate) postInvalidateDelayed(100); return; }
        // 摆件底座 / 雪地
        fill(0x22FFFFFF);
        c.drawOval(new RectF(w * 0.04f, h * 0.84f, w * 0.96f, h * 1.02f), p);

        if ("xmas".equals(id) || "xmasEve".equals(id)) {
            drawTree(c, w * 0.17f, h * 0.90f, h * 0.80f, bob);
            drawGift(c, w * 0.36f, h * 0.90f, h * 0.36f, 0xFFE5484D, 0xFFFFD166, bob * 0.5f);
            drawGift(c, w * 0.49f, h * 0.90f, h * 0.28f, 0xFF2F9E44, 0xFFFFD166, -bob * 0.4f);
            drawSnowman(c, w * 0.72f, h * 0.90f, h * 0.56f, bob);
            drawGift(c, w * 0.90f, h * 0.90f, h * 0.30f, 0xFF7BD3EA, 0xFFFFD166, -bob * 0.3f);
        } else if ("spring".equals(id) || "chuxi".equals(id) || "lantern".equals(id) || "laba".equals(id) || "xiaonian".equals(id)) {
            drawLantern(c, w * 0.12f, h * 0.02f, h * 0.72f, bob);
            drawLantern(c, w * 0.30f, h * 0.00f, h * 0.58f, -bob);
            drawFu(c, w * 0.48f, h * 0.56f, h * 0.44f, bob * 0.6f);
            drawFirecrackers(c, w * 0.66f, h * 0.26f, h * 0.64f);
            drawLantern(c, w * 0.84f, h * 0.04f, h * 0.62f, bob * 0.7f);
            drawGift(c, w * 0.95f, h * 0.90f, h * 0.26f, 0xFFE5484D, 0xFFFFD166, 0);
        } else if ("midautumn".equals(id)) {
            drawMoon(c, w * 0.12f, h * 0.30f, h * 0.26f, bob);
            drawRabbit(c, w * 0.36f, h * 0.90f, h * 0.56f);
            drawMooncake(c, w * 0.56f, h * 0.90f, h * 0.32f, bob);
            drawMooncake(c, w * 0.72f, h * 0.90f, h * 0.26f, -bob);
            drawMooncake(c, w * 0.89f, h * 0.90f, h * 0.30f, bob * 0.5f);
        } else if ("halloween".equals(id) || "halloeve".equals(id)) {
            drawPumpkin(c, w * 0.15f, h * 0.90f, h * 0.40f, bob);
            drawGhostProp(c, w * 0.40f, h * 0.36f, h * 0.50f, bob);
            drawPumpkin(c, w * 0.64f, h * 0.90f, h * 0.30f, -bob);
            drawPumpkin(c, w * 0.84f, h * 0.90f, h * 0.26f, bob * 0.6f);
            drawBats(c, w * 0.72f, h * 0.18f, h * 0.18f);
        } else if ("valentine".equals(id) || "qixi".equals(id) || "mothers".equals(id) || "womens".equals(id)) {
            drawHeartProp(c, w * 0.12f, h * 0.42f, h * 0.28f, 0xFFFF8FA3, bob);
            drawHeartProp(c, w * 0.29f, h * 0.28f, h * 0.20f, 0xFFFFC2CC, -bob);
            drawHeartProp(c, w * 0.45f, h * 0.44f, h * 0.24f, 0xFFFF6B81, bob * 0.7f);
            drawGift(c, w * 0.65f, h * 0.90f, h * 0.38f, 0xFFFF8FA3, 0xFFFFFFFF, 0);
            drawFlowerProp(c, w * 0.86f, h * 0.88f, h * 0.44f, 0xFFFFD166, bob);
        } else if ("national".equals(id) || "party".equals(id) || "army".equals(id)) {
            drawFlag(c, w * 0.16f, h * 0.90f, h * 0.74f, bob);
            drawBigStars(c, w * 0.48f, h * 0.38f, h * 0.23f, bob);
            drawRibbon(c, w * 0.66f, h * 0.72f, w * 0.44f, h * 0.16f, 0xFFFFD166, -bob);
            drawBigStars(c, w * 0.86f, h * 0.42f, h * 0.17f, -bob);
        } else if ("children".equals(id)) {
            drawBalloon(c, w * 0.13f, h * 0.38f, h * 0.26f, 0xFFFFD166, h * 0.42f, bob);
            drawBalloon(c, w * 0.31f, h * 0.28f, h * 0.22f, 0xFFFF8FA3, h * 0.48f, -bob);
            drawBalloon(c, w * 0.49f, h * 0.38f, h * 0.20f, 0xFF7BD3EA, h * 0.44f, bob * 0.6f);
            drawBalloon(c, w * 0.66f, h * 0.32f, h * 0.18f, 0xFFB39DDB, h * 0.46f, -bob * 0.6f);
            drawGift(c, w * 0.85f, h * 0.90f, h * 0.34f, 0xFF7BD3EA, 0xFFFFD166, 0);
        } else if ("dragon".equals(id)) {
            drawDragonBoat(c, w * 0.48f, h * 0.78f, w * 0.66f, h * 0.26f, bob);
            drawZongzi(c, w * 0.12f, h * 0.88f, h * 0.30f);
            drawZongzi(c, w * 0.88f, h * 0.88f, h * 0.28f);
            drawZongzi(c, w * 0.97f, h * 0.88f, h * 0.22f);
        } else if ("teachers".equals(id)) {
            drawBooks(c, w * 0.16f, h * 0.90f, h * 0.50f);
            drawFlowerProp(c, w * 0.42f, h * 0.90f, h * 0.48f, 0xFFFF8FA3, bob);
            drawFlowerProp(c, w * 0.64f, h * 0.90f, h * 0.38f, 0xFFFFD166, -bob);
            drawFlowerProp(c, w * 0.86f, h * 0.90f, h * 0.44f, 0xFFFFC2CC, bob * 0.5f);
        } else if ("arbor".equals(id) || "qingming".equals(id) || "chongyang".equals(id) || "thanks".equals(id)) {
            drawTree(c, w * 0.18f, h * 0.90f, h * 0.68f, bob);
            drawLeafProp(c, w * 0.42f, h * 0.34f, h * 0.20f, 0xFFFFD166, bob);
            drawLeafProp(c, w * 0.58f, h * 0.52f, h * 0.17f, 0xFF8FD694, -bob);
            drawLeafProp(c, w * 0.72f, h * 0.32f, h * 0.16f, 0xFFFFB86B, bob * 0.6f);
            drawGift(c, w * 0.88f, h * 0.90f, h * 0.32f, 0xFFE58B5A, 0xFFFFD166, 0);
        } else if ("singles".equals(id)) {
            drawGift(c, w * 0.14f, h * 0.90f, h * 0.40f, 0xFFFF8FA3, 0xFFFFFFFF, bob);
            drawGift(c, w * 0.36f, h * 0.90f, h * 0.32f, 0xFF7BD3EA, 0xFFFFD166, -bob);
            drawShoppingBag(c, w * 0.62f, h * 0.90f, h * 0.48f, bob);
            drawShoppingBag(c, w * 0.86f, h * 0.90f, h * 0.40f, -bob * 0.6f);
        } else if ("winter".equals(id)) {
            drawSnowman(c, w * 0.18f, h * 0.90f, h * 0.68f, bob);
            drawTree(c, w * 0.48f, h * 0.90f, h * 0.68f, -bob);
            drawGift(c, w * 0.70f, h * 0.90f, h * 0.34f, 0xFFE5484D, 0xFFFFD166, 0);
            drawGift(c, w * 0.88f, h * 0.90f, h * 0.28f, 0xFF2F9E44, 0xFFFFD166, bob * 0.5f);
        } else {
            // 元旦 / 劳动节 / 青年节 / 其他：烟花 + 礼花 + 礼盒摆件
            drawFireworkProp(c, w * 0.16f, h * 0.40f, h * 0.26f, t);
            drawFireworkProp(c, w * 0.40f, h * 0.34f, h * 0.20f, t + 0.4f);
            drawFireworkProp(c, w * 0.62f, h * 0.40f, h * 0.22f, t + 0.7f);
            drawGift(c, w * 0.80f, h * 0.90f, h * 0.34f, 0xFFFFD166, 0xFFE5484D, bob);
            drawGift(c, w * 0.94f, h * 0.90f, h * 0.26f, 0xFF7BD3EA, 0xFFFFFFFF, -bob * 0.5f);
        }
        if (animate) postInvalidateDelayed(100);
    }

    /** 页头散落摆件：不排成一行，大小错落，部分越出页头上/下/右边界。 */
    private void drawScatterHeader(Canvas c, float w, float h, float t, float bob) {
        if ("xmas".equals(id) || "xmasEve".equals(id)) {
            drawTree(c, w * 0.81f, h * 1.02f, h * 0.80f, bob);                 // 树顶轻微越出上边
            drawSnowman(c, w * 0.70f, h * 1.03f, h * 0.38f, -bob * 0.6f);       // 半身越出下边
            drawGift(c, w * 0.97f, h * 1.06f, h * 0.28f, 0xFFE5484D, 0xFFFFD166, -bob * 0.4f); // 右侧越界
        } else if ("winter".equals(id)) {
            drawSnowman(c, w * 0.80f, h * 1.06f, h * 0.72f, bob);
            drawTree(c, w * 0.93f, h * 1.02f, h * 0.94f, -bob * 0.5f);
            drawGift(c, w * 0.06f, h * 1.06f, h * 0.28f, 0xFFE5484D, 0xFFFFD166, 0);
        } else if ("spring".equals(id) || "chuxi".equals(id) || "lantern".equals(id) || "laba".equals(id) || "xiaonian".equals(id)) {
            drawLantern(c, w * 0.86f, -h * 0.16f, h * 0.78f, bob);             // 灯笼越出上边
            drawLantern(c, w * 0.69f, -h * 0.05f, h * 0.58f, -bob);
            drawFu(c, w * 0.83f, h * 0.80f, h * 0.42f, bob * 0.6f);
            drawFirecrackers(c, w * 0.97f, h * 0.10f, h * 0.72f);
        } else if ("midautumn".equals(id)) {
            drawMoon(c, w * 0.82f, h * 0.20f, h * 0.30f, bob);
            drawRabbit(c, w * 0.94f, h * 1.06f, h * 0.48f);
            drawMooncake(c, w * 0.63f, h * 1.06f, h * 0.27f, -bob);
        } else if ("halloween".equals(id) || "halloeve".equals(id)) {
            drawGhostProp(c, w * 0.84f, h * 0.20f, h * 0.68f, bob);
            drawPumpkin(c, w * 0.95f, h * 1.07f, h * 0.34f, -bob * 0.5f);
            drawPumpkin(c, w * 0.68f, h * 1.08f, h * 0.24f, bob * 0.4f);
            drawBats(c, w * 0.78f, h * 0.10f, h * 0.20f);
        } else if ("valentine".equals(id) || "qixi".equals(id) || "mothers".equals(id) || "womens".equals(id)) {
            drawHeartProp(c, w * 0.94f, h * 0.28f, h * 0.24f, 0xFFFF8FA3, bob);
            drawHeartProp(c, w * 0.79f, h * 0.16f, h * 0.18f, 0xFFFFC2CC, -bob);
            drawHeartProp(c, w * 0.88f, h * 0.58f, h * 0.16f, 0xFFFF6B81, bob * 0.6f);
            drawGift(c, w * 0.93f, h * 1.06f, h * 0.32f, 0xFFFF8FA3, 0xFFFFFFFF, 0);
            drawFlowerProp(c, w * 0.06f, h * 1.06f, h * 0.30f, 0xFFFFD166, bob);
        } else if ("national".equals(id) || "party".equals(id) || "army".equals(id)) {
            drawFlag(c, w * 0.86f, h * 1.08f, h * 1.12f, bob);                 // 旗杆越出上边
            drawBigStars(c, w * 0.70f, h * 0.24f, h * 0.20f, -bob);
            drawRibbon(c, w * 0.83f, h * 0.78f, w * 0.24f, h * 0.16f, 0xFFFFD166, -bob);
            drawBigStars(c, w * 0.95f, h * 0.40f, h * 0.14f, bob * 0.5f);
        } else if ("children".equals(id)) {
            drawBalloon(c, w * 0.84f, h * 0.15f, h * 0.22f, 0xFFFFD166, h * 0.46f, bob);
            drawBalloon(c, w * 0.94f, h * 0.28f, h * 0.18f, 0xFFFF8FA3, h * 0.42f, -bob);
            drawBalloon(c, w * 0.70f, h * 0.20f, h * 0.15f, 0xFF7BD3EA, h * 0.40f, bob * 0.6f);
        } else if ("dragon".equals(id)) {
            drawDragonBoat(c, w * 0.82f, h * 0.66f, w * 0.30f, h * 0.58f, bob);
            drawZongzi(c, w * 0.95f, h * 1.07f, h * 0.28f);
            drawZongzi(c, w * 0.66f, h * 1.07f, h * 0.23f);
        } else if ("teachers".equals(id)) {
            drawFlowerProp(c, w * 0.88f, h * 1.06f, h * 0.40f, 0xFFFF8FA3, bob);
            drawFlowerProp(c, w * 0.73f, h * 1.05f, h * 0.28f, 0xFFFFD166, -bob);
        } else if ("arbor".equals(id) || "qingming".equals(id) || "chongyang".equals(id) || "thanks".equals(id)) {
            drawTree(c, w * 0.86f, h * 1.02f, h * 0.94f, bob);
            drawLeafProp(c, w * 0.71f, h * 0.26f, h * 0.16f, 0xFFFFD166, -bob);
            drawLeafProp(c, w * 0.94f, h * 0.44f, h * 0.14f, 0xFF8FD694, bob * 0.6f);
        } else if ("singles".equals(id)) {
            drawShoppingBag(c, w * 0.86f, h * 1.05f, h * 0.62f, bob);
            drawGift(c, w * 0.93f, h * 1.07f, h * 0.28f, 0xFF7BD3EA, 0xFFFFD166, 0);
            drawGift(c, w * 0.68f, h * 1.06f, h * 0.24f, 0xFFFF8FA3, 0xFFFFFFFF, -bob);
        } else {
            drawFireworkProp(c, w * 0.85f, h * 0.16f, h * 0.26f, t);
            drawFireworkProp(c, w * 0.70f, h * 0.30f, h * 0.18f, t + 0.4f);
            drawGift(c, w * 0.94f, h * 1.07f, h * 0.32f, 0xFFFFD166, 0xFFE5484D, bob);
        }
    }

    /** 下载卡角落散落摆件：树顶探出卡片上边，礼盒越出底边，雪人半挂在右边缘外。 */
    private void drawScatterCard(Canvas c, float w, float h, float t, float bob) {
        final float D = getResources().getDisplayMetrics().density;
        float d = D * 0.01f;
        if ("xmas".equals(id) || "xmasEve".equals(id)) {
            drawTree(c, w * 0.53f, 23f * D, 47f * D, bob);                 // 树顶探出卡片上边
            drawSnowman(c, w * 1.02f, h * 1.01f, 38f * D, -bob * 0.5f);    // 右下边缘半挂
            drawGift(c, w * 0.055f, h * 1.035f, 32f * D, 0xFFE5484D, 0xFFFFD166, 0);
            drawGift(c, w * 0.955f, h * 1.04f, 36f * D, 0xFF2F9E44, 0xFFFFD166, -bob * 0.4f);
            drawGift(c, w * 0.81f, h * 1.05f, 24f * D, 0xFF7BD3EA, 0xFFFFD166, bob * 0.3f);
        } else if ("winter".equals(id)) {
            drawTree(c, w * 0.55f, 18f * D, 44f * D, bob);
            drawSnowman(c, w * 1.02f, h * 1.01f, 40f * D, -bob * 0.5f);
            drawGift(c, w * 0.06f, h * 1.04f, 30f * D, 0xFF2F9E44, 0xFFFFD166, 0);
        } else if ("spring".equals(id) || "chuxi".equals(id) || "lantern".equals(id) || "laba".equals(id) || "xiaonian".equals(id)) {
            drawLantern(c, w * 0.54f, -22f * D, 54f * D, bob);             // 灯笼吊出卡片上沿
            drawLantern(c, w * 0.78f, -8f * D, 38f * D, -bob);
            drawFu(c, w * 0.96f, h * 0.82f, 38f * D, bob * 0.5f);
            drawGift(c, w * 0.06f, h * 1.04f, 30f * D, 0xFFE5484D, 0xFFFFD166, 0);
        } else if ("midautumn".equals(id)) {
            drawMoon(c, w * 0.85f, 8f * D, 26f * D, bob);
            drawRabbit(c, w * 1.01f, h * 0.88f, 40f * D);
            drawMooncake(c, w * 0.06f, h * 1.045f, 28f * D, 0);
            drawMooncake(c, w * 0.92f, h * 1.05f, 24f * D, -bob);
        } else if ("halloween".equals(id) || "halloeve".equals(id)) {
            drawGhostProp(c, w * 0.82f, 12f * D, 40f * D, bob);
            drawPumpkin(c, w * 1.01f, h * 0.90f, 34f * D, -bob * 0.5f);
            drawPumpkin(c, w * 0.07f, h * 1.05f, 28f * D, 0);
            drawBats(c, w * 0.60f, 4f * D, 26f * D);
        } else if ("valentine".equals(id) || "qixi".equals(id) || "mothers".equals(id) || "womens".equals(id)) {
            drawHeartProp(c, w * 0.86f, 4f * D, 24f * D, 0xFFFF8FA3, bob);
            drawHeartProp(c, w * 0.55f, -4f * D, 18f * D, 0xFFFFC2CC, -bob);
            drawFlowerProp(c, w * 1.01f, h * 0.88f, 38f * D, 0xFFFF8FA3, bob * 0.5f);
            drawGift(c, w * 0.06f, h * 1.04f, 30f * D, 0xFFFF8FA3, 0xFFFFFFFF, 0);
        } else if ("national".equals(id) || "party".equals(id) || "army".equals(id)) {
            drawFlag(c, w * 0.90f, h * 0.88f, 72f * D, bob);
            drawBigStars(c, w * 0.70f, 8f * D, 18f * D, -bob);
            drawRibbon(c, w * 0.20f, 4f * D, 72f * D, 16f * D, 0xFFFFD166, bob);
        } else if ("children".equals(id)) {
            drawBalloon(c, w * 0.84f, 0f, 18f * D, 0xFFFFD166, 36f * D, bob);
            drawBalloon(c, w * 0.95f, 10f * D, 14f * D, 0xFFFF8FA3, 30f * D, -bob);
            drawGift(c, w * 0.06f, h * 1.04f, 30f * D, 0xFF7BD3EA, 0xFFFFD166, 0);
        } else if ("dragon".equals(id)) {
            drawDragonBoat(c, w * 0.82f, h * 0.88f, 96f * D, 38f * D, bob);
            drawZongzi(c, w * 0.06f, h * 1.05f, 28f * D);
            drawZongzi(c, w * 0.95f, h * 1.05f, 26f * D);
        } else if ("teachers".equals(id)) {
            drawBooks(c, w * 0.06f, h * 1.04f, 30f * D);
            drawFlowerProp(c, w * 1.01f, h * 0.88f, 36f * D, 0xFFFF8FA3, bob);
        } else if ("arbor".equals(id) || "qingming".equals(id) || "chongyang".equals(id) || "thanks".equals(id)) {
            drawTree(c, w * 0.94f, h * 0.86f, 52f * D, bob);
            drawLeafProp(c, w * 0.55f, 2f * D, 18f * D, 0xFFFFD166, -bob);
            drawGift(c, w * 0.06f, h * 1.04f, 30f * D, 0xFFE58B5A, 0xFFFFD166, 0);
        } else if ("singles".equals(id)) {
            drawShoppingBag(c, w * 1.01f, h * 0.90f, 38f * D, bob);
            drawGift(c, w * 0.06f, h * 1.04f, 30f * D, 0xFFFF8FA3, 0xFFFFFFFF, 0);
        } else {
            drawFireworkProp(c, w * 0.82f, 2f * D, 24f * D, t);
            drawFireworkProp(c, w * 0.55f, 8f * D, 17f * D, t + 0.4f);
            drawGift(c, w * 0.06f, h * 1.04f, 30f * D, 0xFFFFD166, 0xFFE5484D, 0);
        }
    }

    private void drawTree(Canvas c, float cx, float base, float hh, float bob) {
        float top = base - hh + bob;
        // 树干
        fill(0xFF7A4A2A); c.drawRect(cx - hh * 0.06f, base - hh * 0.16f, cx + hh * 0.06f, base, p);
        // 三层树冠
        int[] greens = {0xFF1B7F4B, 0xFF2F9E44, 0xFF43B35A};
        for (int i = 0; i < 3; i++) {
            float yb = base - hh * (0.14f + i * 0.22f);
            float w = hh * (0.34f - i * 0.055f);
            Path t = new Path(); t.moveTo(cx, top + i * hh * 0.13f); t.lineTo(cx - w, yb); t.lineTo(cx + w, yb); t.close();
            fill(greens[i]); c.drawPath(t, p);
        }
        // 彩球
        int[] cols = {0xFFFFD166, 0xFFE5484D, 0xFF7BD3EA, 0xFFFFFFFF};
        for (int i = 0; i < 7; i++) {
            fill(cols[i % cols.length]);
            c.drawCircle(cx + (float) Math.sin(i * 1.7f) * hh * 0.16f, base - hh * (0.28f + (i % 4) * 0.14f), hh * 0.032f, p);
        }
        // 树顶星
        fill(0xFFFFD166); drawStar(c, cx, top - hh * 0.02f, hh * 0.085f);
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

    private void drawGift(Canvas c, float cx, float base, float sz, int box, int ribbon, float bob) {
        float left = cx - sz * 0.5f, top = base - sz + bob;
        fill(box); c.drawRoundRect(new RectF(left, top + sz * 0.22f, left + sz, base), sz * 0.08f, sz * 0.08f, p);
        fill(box); c.drawRoundRect(new RectF(left - sz * 0.04f, top, left + sz + sz * 0.04f, top + sz * 0.26f), sz * 0.06f, sz * 0.06f, p);
        fill(ribbon); c.drawRect(cx - sz * 0.055f, top, cx + sz * 0.055f, base, p);
        c.drawRect(left, top + sz * 0.44f, left + sz, top + sz * 0.53f, p);
        // 蝴蝶结
        fill(ribbon);
        c.drawOval(new RectF(cx - sz * 0.25f, top - sz * 0.12f, cx - sz * 0.02f, top + sz * 0.06f), p);
        c.drawOval(new RectF(cx + sz * 0.02f, top - sz * 0.12f, cx + sz * 0.25f, top + sz * 0.06f), p);
    }

    private void drawSnowman(Canvas c, float cx, float base, float sz, float bob) {
        fill(0xFFFFFFFF); c.drawCircle(cx, base - sz * 0.30f + bob, sz * 0.30f, p); c.drawCircle(cx, base - sz * 0.68f + bob, sz * 0.22f, p);
        fill(0xFFE5484D); c.drawRect(cx - sz * 0.18f, base - sz * 0.88f + bob, cx + sz * 0.18f, base - sz * 0.80f + bob, p);
        c.drawRect(cx - sz * 0.14f, base - sz * 1.12f + bob, cx + sz * 0.14f, base - sz * 0.88f + bob, p);
        fill(0xFF333333); c.drawCircle(cx - sz * 0.07f, base - sz * 0.72f + bob, sz * 0.025f, p); c.drawCircle(cx + sz * 0.07f, base - sz * 0.72f + bob, sz * 0.025f, p);
        fill(0xFFFF8A3D); Path n = new Path(); n.moveTo(cx, base - sz * 0.67f + bob); n.lineTo(cx + sz * 0.16f, base - sz * 0.62f + bob); n.lineTo(cx, base - sz * 0.60f + bob); n.close(); c.drawPath(n, p);
        fill(0xFF222222); c.drawCircle(cx, base - sz * 0.48f + bob, sz * 0.025f, p); c.drawCircle(cx, base - sz * 0.38f + bob, sz * 0.025f, p);
    }

    private void drawLantern(Canvas c, float cx, float top, float sz, float bob) {
        float rw = sz * 0.34f, rh = sz * 0.40f, cy = top + sz * 0.28f + bob;
        line(0xFFFFD166, sz * 0.06f); c.drawLine(cx, 0, cx, cy - rh, s);
        fill(0xFFFFD166); c.drawRoundRect(new RectF(cx - rw * 0.42f, cy - rh - sz * 0.04f, cx + rw * 0.42f, cy - rh + sz * 0.02f), sz * 0.02f, sz * 0.02f, p);
        fill(0xFFE5484D); c.drawOval(new RectF(cx - rw, cy - rh, cx + rw, cy + rh), p);
        fill(0xFFB91C1C); c.drawOval(new RectF(cx - rw * 0.55f, cy - rh, cx + rw * 0.55f, cy + rh), p);
        fill(0xFFFFD166); c.drawRoundRect(new RectF(cx - rw * 0.42f, cy + rh - sz * 0.02f, cx + rw * 0.42f, cy + rh + sz * 0.06f), sz * 0.02f, sz * 0.02f, p);
        line(0xFFFFD166, sz * 0.045f); c.drawLine(cx, cy + rh + sz * 0.06f, cx, cy + rh + sz * 0.24f, s);
    }

    private void drawFu(Canvas c, float cx, float base, float sz, float bob) {
        float cy = base - sz * 0.44f + bob; Path d = new Path();
        d.moveTo(cx, cy - sz * 0.5f); d.lineTo(cx + sz * 0.5f, cy); d.lineTo(cx, cy + sz * 0.5f); d.lineTo(cx - sz * 0.5f, cy); d.close();
        fill(0xFFE5484D); c.drawPath(d, p);
        line(0xFFFFD166, sz * 0.04f); c.drawPath(d, s);
        fill(0xFFFFD166); p.setTextSize(sz * 0.50f); p.setTextAlign(Paint.Align.CENTER); p.setFakeBoldText(true);
        c.drawText("福", cx, cy + sz * 0.18f, p);
        p.setTextAlign(Paint.Align.LEFT); p.setFakeBoldText(false);
    }

    private void drawFirecrackers(Canvas c, float cx, float top, float sz) {
        line(0xFFFFD166, sz * 0.04f); c.drawLine(cx, 0, cx, top + sz * 0.1f, s);
        for (int i = 0; i < 5; i++) {
            fill(i % 2 == 0 ? 0xFFE5484D : 0xFFFFD166);
            c.save(); c.rotate((i - 2) * 14, cx, top + sz * 0.08f);
            c.drawRoundRect(new RectF(cx - sz * 0.06f, top + sz * 0.06f + i * sz * 0.10f, cx + sz * 0.06f, top + sz * 0.17f + i * sz * 0.10f), sz * 0.02f, sz * 0.02f, p);
            c.restore();
        }
    }

    private void drawMoon(Canvas c, float cx, float cy, float r, float bob) {
        fill(0xFFFFE8A3); c.drawCircle(cx, cy + bob, r, p);
        fill(0xFFFFF3C4); c.drawCircle(cx - r * 0.25f, cy - r * 0.25f + bob, r * 0.22f, p);
        fill(0xFFE8C56A); c.drawCircle(cx + r * 0.35f, cy + r * 0.2f + bob, r * 0.14f, p);
    }

    private void drawRabbit(Canvas c, float cx, float base, float sz) {
        fill(0xFFFFFFFF);
        c.drawOval(new RectF(cx - sz * 0.26f, base - sz * 0.46f, cx + sz * 0.26f, base), p);
        c.drawCircle(cx, base - sz * 0.56f, sz * 0.18f, p);
        c.drawOval(new RectF(cx - sz * 0.16f, base - sz * 0.95f, cx - sz * 0.04f, base - sz * 0.58f), p);
        c.drawOval(new RectF(cx + sz * 0.04f, base - sz * 0.95f, cx + sz * 0.16f, base - sz * 0.58f), p);
        fill(0xFFFFB3C1);
        c.drawOval(new RectF(cx - sz * 0.12f, base - sz * 0.88f, cx - sz * 0.07f, base - sz * 0.64f), p);
        c.drawOval(new RectF(cx + sz * 0.07f, base - sz * 0.88f, cx + sz * 0.12f, base - sz * 0.64f), p);
        fill(0xFF333333); c.drawCircle(cx - sz * 0.07f, base - sz * 0.58f, sz * 0.022f, p); c.drawCircle(cx + sz * 0.07f, base - sz * 0.58f, sz * 0.022f, p);
        fill(0xFFFF8FA3); c.drawCircle(cx, base - sz * 0.53f, sz * 0.025f, p);
    }

    private void drawMooncake(Canvas c, float cx, float base, float sz, float bob) {
        fill(0xFFD99A3D); c.drawRoundRect(new RectF(cx - sz * 0.52f, base - sz * 0.42f + bob, cx + sz * 0.52f, base + bob), sz * 0.14f, sz * 0.14f, p);
        fill(0xFFF3C677); c.drawOval(new RectF(cx - sz * 0.40f, base - sz * 0.50f + bob, cx + sz * 0.40f, base - sz * 0.22f + bob), p);
        line(0xFFB97A2B, sz * 0.03f); c.drawRect(cx - sz * 0.22f, base - sz * 0.40f + bob, cx + sz * 0.22f, base - sz * 0.32f + bob, s);
    }

    private void drawPumpkin(Canvas c, float cx, float base, float r, float bob) {
        float cy = base - r * 0.78f + bob;
        fill(0xFFE67E22); c.drawOval(new RectF(cx - r, cy - r * 0.78f, cx + r, cy + r * 0.78f), p);
        fill(0xFFF39C12); c.drawOval(new RectF(cx - r * 0.48f, cy - r * 0.80f, cx + r * 0.48f, cy + r * 0.80f), p);
        fill(0xFF2F9E44); c.drawRect(cx - r * 0.08f, cy - r * 1.05f, cx + r * 0.08f, cy - r * 0.75f, p);
        fill(0xFF332200); Path e1 = new Path(); e1.moveTo(cx - r * 0.48f, cy - r * 0.10f); e1.lineTo(cx - r * 0.20f, cy - r * 0.22f); e1.lineTo(cx - r * 0.16f, cy + r * 0.02f); e1.close(); c.drawPath(e1, p);
        Path e2 = new Path(); e2.moveTo(cx + r * 0.48f, cy - r * 0.10f); e2.lineTo(cx + r * 0.20f, cy - r * 0.22f); e2.lineTo(cx + r * 0.16f, cy + r * 0.02f); e2.close(); c.drawPath(e2, p);
        Path m = new Path(); m.moveTo(cx - r * 0.34f, cy + r * 0.26f); m.lineTo(cx - r * 0.18f, cy + r * 0.40f); m.lineTo(cx - r * 0.06f, cy + r * 0.26f); m.lineTo(cx + r * 0.06f, cy + r * 0.40f); m.lineTo(cx + r * 0.18f, cy + r * 0.26f); m.lineTo(cx + r * 0.34f, cy + r * 0.40f); m.lineTo(cx + r * 0.34f, cy + r * 0.48f); m.lineTo(cx - r * 0.34f, cy + r * 0.48f); m.close(); c.drawPath(m, p);
    }

    private void drawGhostProp(Canvas c, float cx, float cy, float sz, float bob) {
        fill(0xE6FFFFFF);
        c.drawCircle(cx, cy + bob, sz * 0.26f, p);
        c.drawRect(cx - sz * 0.26f, cy + bob, cx + sz * 0.26f, cy + sz * 0.46f + bob, p);
        for (int i = 0; i < 3; i++) c.drawCircle(cx - sz * 0.18f + i * sz * 0.18f, cy + sz * 0.46f + bob, sz * 0.09f, p);
        fill(0xFF333333); c.drawCircle(cx - sz * 0.09f, cy - sz * 0.03f + bob, sz * 0.04f, p); c.drawCircle(cx + sz * 0.09f, cy - sz * 0.03f + bob, sz * 0.04f, p);
        fill(0xFF333333); c.drawOval(new RectF(cx - sz * 0.05f, cy + sz * 0.08f + bob, cx + sz * 0.05f, cy + sz * 0.18f + bob), p);
    }

    private void drawBats(Canvas c, float cx, float cy, float sz) {
        fill(0xCC222222);
        for (int i = 0; i < 2; i++) {
            float bx = cx + (i == 0 ? 0 : sz * 0.8f), by = cy + (i == 0 ? 0 : sz * 0.5f);
            Path b = new Path(); b.moveTo(bx, by);
            b.quadTo(bx - sz * 0.4f, by - sz * 0.4f, bx - sz * 0.6f, by - sz * 0.05f);
            b.quadTo(bx - sz * 0.35f, by - sz * 0.08f, bx - sz * 0.2f, by + sz * 0.15f);
            b.quadTo(bx - sz * 0.08f, by, bx, by + sz * 0.18f);
            b.quadTo(bx + sz * 0.08f, by, bx + sz * 0.2f, by + sz * 0.15f);
            b.quadTo(bx + sz * 0.35f, by - sz * 0.08f, bx + sz * 0.6f, by - sz * 0.05f);
            b.quadTo(bx + sz * 0.4f, by - sz * 0.4f, bx, by); b.close(); c.drawPath(b, p);
        }
    }

    private void drawHeartProp(Canvas c, float cx, float cy, float r, int color, float bob) {
        fill(color); Path ph = new Path();
        float y = cy + bob;
        ph.moveTo(cx, y + r * 0.85f);
        ph.cubicTo(cx - r * 1.45f, y - r * 0.10f, cx - r * 0.70f, y - r * 1.20f, cx, y - r * 0.38f);
        ph.cubicTo(cx + r * 0.70f, y - r * 1.20f, cx + r * 1.45f, y - r * 0.10f, cx, y + r * 0.85f);
        ph.close(); c.drawPath(ph, p);
    }

    private void drawFlowerProp(Canvas c, float cx, float base, float sz, int petal, float bob) {
        line(0xFF2F9E44, sz * 0.08f); c.drawLine(cx, base, cx, base - sz * 0.65f + bob, s);
        float cy = base - sz * 0.68f + bob;
        fill(petal);
        for (int i = 0; i < 5; i++) { double a = i * Math.PI * 2 / 5; c.drawCircle((float) (cx + Math.cos(a) * sz * 0.14f), (float) (cy + Math.sin(a) * sz * 0.14f), sz * 0.14f, p); }
        fill(0xFFFFD166); c.drawCircle(cx, cy, sz * 0.09f, p);
        fill(0xFF43B35A); c.drawOval(new RectF(cx + sz * 0.02f, base - sz * 0.36f, cx + sz * 0.24f, base - sz * 0.28f), p);
    }

    private void drawFlag(Canvas c, float cx, float base, float hh, float bob) {
        line(0xFFDDDDDD, hh * 0.045f); c.drawLine(cx - hh * 0.24f, base, cx - hh * 0.24f, base - hh, s);
        fill(0xFFE5484D); Path f = new Path();
        f.moveTo(cx - hh * 0.24f, base - hh + bob); f.lineTo(cx + hh * 0.30f, base - hh * 0.88f + bob); f.lineTo(cx + hh * 0.20f, base - hh * 0.62f + bob); f.lineTo(cx + hh * 0.34f, base - hh * 0.44f + bob); f.lineTo(cx - hh * 0.24f, base - hh * 0.50f + bob); f.close(); c.drawPath(f, p);
        fill(0xFFFFD166); drawStar(c, cx - hh * 0.08f, base - hh * 0.78f + bob, hh * 0.085f);
        drawStar(c, cx + hh * 0.04f, base - hh * 0.90f + bob, hh * 0.03f);
        drawStar(c, cx + hh * 0.12f, base - hh * 0.80f + bob, hh * 0.03f);
        drawStar(c, cx + hh * 0.13f, base - hh * 0.66f + bob, hh * 0.03f);
        drawStar(c, cx + hh * 0.04f, base - hh * 0.57f + bob, hh * 0.03f);
    }

    private void drawBigStars(Canvas c, float cx, float cy, float r, float bob) {
        fill(0xFFFFD166); drawStar(c, cx, cy + bob, r);
        fill(0xFFFFFFFF); drawStar(c, cx - r * 0.9f, cy - r * 0.8f - bob, r * 0.25f); drawStar(c, cx + r * 0.9f, cy - r * 0.5f + bob, r * 0.2f);
    }

    private void drawRibbon(Canvas c, float cx, float cy, float ww, float hh, int color, float bob) {
        fill(color); Path r = new Path();
        r.moveTo(cx - ww * 0.5f, cy + bob); r.quadTo(cx, cy - hh * 0.8f + bob, cx + ww * 0.5f, cy + bob);
        r.lineTo(cx + ww * 0.5f, cy + hh * 0.7f + bob); r.quadTo(cx, cy - hh * 0.1f + bob, cx - ww * 0.5f, cy + hh * 0.7f + bob); r.close(); c.drawPath(r, p);
    }

    private void drawBalloon(Canvas c, float cx, float cy, float r, int color, float len, float bob) {
        float y = cy + bob;
        line(0xCCFFFFFF, r * 0.04f); c.drawLine(cx, y + r * 1.1f, cx + r * 0.2f, y + r * 1.1f + len, s);
        fill(color); c.drawOval(new RectF(cx - r * 0.8f, y - r, cx + r * 0.8f, y + r), p);
        fill(0x55FFFFFF); c.drawOval(new RectF(cx - r * 0.45f, y - r * 0.65f, cx - r * 0.05f, y - r * 0.2f), p);
        fill(color); Path k = new Path(); k.moveTo(cx, y + r); k.lineTo(cx - r * 0.12f, y + r * 1.18f); k.lineTo(cx + r * 0.12f, y + r * 1.18f); k.close(); c.drawPath(k, p);
    }

    private void drawDragonBoat(Canvas c, float cx, float base, float ww, float hh, float bob) {
        fill(0xFF8B3E2F); Path hull = new Path();
        hull.moveTo(cx - ww * 0.5f, base - hh * 0.30f + bob); hull.quadTo(cx, base + hh * 0.20f + bob, cx + ww * 0.5f, base - hh * 0.34f + bob);
        hull.lineTo(cx + ww * 0.44f, base - hh * 0.10f + bob); hull.quadTo(cx, base + hh * 0.40f + bob, cx - ww * 0.44f, base - hh * 0.08f + bob); hull.close(); c.drawPath(hull, p);
        fill(0xFFE5484D); Path head = new Path(); head.moveTo(cx + ww * 0.44f, base - hh * 0.30f + bob); head.lineTo(cx + ww * 0.56f, base - hh * 0.72f + bob); head.lineTo(cx + ww * 0.34f, base - hh * 0.58f + bob); head.close(); c.drawPath(head, p);
        fill(0xFFFFD166); c.drawCircle(cx + ww * 0.46f, base - hh * 0.48f + bob, hh * 0.045f, p);
        line(0xFF6B2B20, hh * 0.06f); c.drawLine(cx - ww * 0.25f, base - hh * 0.32f + bob, cx + ww * 0.24f, base - hh * 0.32f + bob, s);
    }

    private void drawZongzi(Canvas c, float cx, float base, float sz) {
        fill(0xFF2F9E44); Path z = new Path(); z.moveTo(cx, base - sz); z.lineTo(cx - sz * 0.62f, base); z.lineTo(cx + sz * 0.62f, base); z.close(); c.drawPath(z, p);
        line(0xFFB7E4C7, sz * 0.05f); c.drawLine(cx - sz * 0.36f, base - sz * 0.35f, cx + sz * 0.36f, base - sz * 0.35f, s);
    }

    private void drawBooks(Canvas c, float cx, float base, float sz) {
        int[] cols = {0xFFE5484D, 0xFF2F66D8, 0xFF2F9E44};
        for (int i = 0; i < 3; i++) {
            fill(cols[i]); c.drawRoundRect(new RectF(cx - sz * 0.48f + i * sz * 0.05f, base - sz * (0.22f + i * 0.22f), cx + sz * 0.48f - i * sz * 0.05f, base - sz * (0.04f + i * 0.22f)), sz * 0.04f, sz * 0.04f, p);
            fill(0xFFFFFFFF); c.drawRect(cx - sz * 0.36f + i * sz * 0.05f, base - sz * (0.18f + i * 0.22f), cx + sz * 0.36f - i * sz * 0.05f, base - sz * (0.16f + i * 0.22f), p);
        }
    }

    private void drawLeafProp(Canvas c, float cx, float cy, float sz, int color, float bob) {
        fill(color); c.save(); c.rotate(-28 + (float) Math.sin(bob * 0.2f) * 12, cx, cy);
        Path l = new Path(); l.moveTo(cx - sz, cy); l.quadTo(cx, cy - sz * 0.7f, cx + sz, cy); l.quadTo(cx, cy + sz * 0.7f, cx - sz, cy); l.close(); c.drawPath(l, p);
        c.restore();
    }

    private void drawShoppingBag(Canvas c, float cx, float base, float sz, float bob) {
        float top = base - sz + bob;
        line(0xFFFFFFFF, sz * 0.06f); c.drawArc(new RectF(cx - sz * 0.26f, top - sz * 0.20f, cx + sz * 0.26f, top + sz * 0.26f), 180, 180, false, s);
        fill(0xFFFF8FA3); c.drawRoundRect(new RectF(cx - sz * 0.42f, top, cx + sz * 0.42f, base), sz * 0.05f, sz * 0.05f, p);
        fill(0xFFFFD166); c.drawCircle(cx, top + sz * 0.42f, sz * 0.12f, p);
    }

    private void drawFireworkProp(Canvas c, float cx, float cy, float r, float t) {
        float rr = r * (0.7f + 0.3f * ((t + 0.2f) % 1f));
        for (int k = 0; k < 14; k++) {
            double a = Math.PI * 2 * k / 14;
            int cc = k % 3 == 0 ? 0xFFFFD166 : (k % 3 == 1 ? 0xFFFF8FA3 : 0xFF7BD3EA);
            line(cc, r * 0.07f);
            c.drawLine((float) (cx + Math.cos(a) * rr * 0.3f), (float) (cy + Math.sin(a) * rr * 0.3f), (float) (cx + Math.cos(a) * rr), (float) (cy + Math.sin(a) * rr), s);
            fill(cc); c.drawCircle((float) (cx + Math.cos(a) * rr), (float) (cy + Math.sin(a) * rr), r * 0.055f, p);
        }
    }
}
