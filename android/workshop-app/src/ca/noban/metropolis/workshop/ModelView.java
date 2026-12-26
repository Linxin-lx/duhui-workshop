package ca.noban.metropolis.workshop;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;

/** 纯 Canvas 软件 3D 预览：不依赖 OpenGL / GLSurfaceView，避免机型 GL 驱动导致闪退。 */
public class ModelView extends View {

    private Glb.Model model;
    private float rotX = 14f, rotY = 32f, zoom = 1f;
    private volatile boolean autoRotate = true;
    private volatile boolean dragging = false;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] proj = new float[16];
    private final float[] viewM = new float[16];
    private final float[] vp = new float[16];
    private final float[] rot = new float[16];
    private final float[] rotA = new float[16];
    private final float[] rotB = new float[16];

    // 扁平化后的三角网格数据
    private int triCount = 0;
    private float[] vx, vy, vz, nx, ny, nz;
    private int[] baseColor;
    private float[] triDepth;
    private int[] order;
    private float[] projX, projY, posOut;
    private int[] colOut;

    private float lastX, lastY, lastZoomDist;
    private long lastTick;
    private boolean tickRunning = false;

    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            if (!tickRunning) return;
            long now = System.currentTimeMillis();
            if (autoRotate && !dragging && model != null && isShown()) {
                float dt = Math.min(0.12f, (now - lastTick) / 1000f);
                rotY += dt * 18f;
                invalidate();
            }
            lastTick = now;
            handler.postDelayed(this, 80);
        }
    };

    public ModelView(Context c) {
        super(c);
        setLayerType(LAYER_TYPE_HARDWARE, null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFFFFFF);
    }

    private void buildMeshCache(Glb.Model m) {
        int total = 0;
        if (m != null) for (Glb.Prim p : m.prims) total += Math.max(0, p.count / 3);
        triCount = total;
        if (total == 0) { vx = null; return; }
        int vn = total * 3;
        vx = new float[vn]; vy = new float[vn]; vz = new float[vn];
        nx = new float[vn]; ny = new float[vn]; nz = new float[vn];
        baseColor = new int[vn];
        triDepth = new float[total];
        order = new int[total];
        projX = new float[vn];
        projY = new float[vn];
        posOut = new float[total * 6];
        colOut = new int[vn];
        int t = 0;
        for (Glb.Prim p : m.prims) {
            if (p == null || p.data == null) continue;
            int c = p.count / 3;
            for (int k = 0; k < c && t < total; k++, t++) {
                for (int j = 0; j < 3; j++) {
                    int vi = t * 3 + j;
                    int off = (k * 3 + j) * 10;
                    try {
                        vx[vi] = p.data.get(off);
                        vy[vi] = p.data.get(off + 1);
                        vz[vi] = p.data.get(off + 2);
                        nx[vi] = p.data.get(off + 3);
                        ny[vi] = p.data.get(off + 4);
                        nz[vi] = p.data.get(off + 5);
                        int col = Color.rgb(
                                clamp255(p.data.get(off + 6)),
                                clamp255(p.data.get(off + 7)),
                                clamp255(p.data.get(off + 8)));
                        baseColor[vi] = col;
                    } catch (Exception ignored) { baseColor[vi] = Color.rgb(200, 208, 225); }
                }
                order[t] = t;
            }
        }
    }

    private static int clamp255(float v) {
        int x = Math.round(v * 255f);
        return x < 0 ? 0 : (x > 255 ? 255 : x);
    }

    @Override protected void onDraw(Canvas canvas) {
        Glb.Model m = model;
        if (m == null || triCount == 0 || vx == null) return;
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        try {
            android.opengl.Matrix.setRotateM(rotA, 0, rotX, 1f, 0f, 0f);
            android.opengl.Matrix.setRotateM(rotB, 0, rotY, 0f, 1f, 0f);
            android.opengl.Matrix.multiplyMM(rot, 0, rotA, 0, rotB, 0);
            drawProjected(canvas, m, w, h);
        } catch (Throwable ignored) {
            // 任何绘制异常都不允许把应用带崩
        }
    }

    /** 纯 CPU 投影 + Canvas.drawVertices 绘制，不创建 OpenGL 上下文。 */
    private void drawProjected(Canvas canvas, Glb.Model m, int w, int h) {
        float sc = 1.72f / Math.max(0.001f, m.maxDim);
        float z = Math.max(0.55f, Math.min(3.2f, zoom));
        float d = 3.35f / z;
        float focal = 1f / (float) Math.tan(Math.toRadians(17.0));
        float cx = m.cx, cy = m.cy, cz = m.cz;
        float half = Math.min(w, h) * 0.5f;
        float ox = w * 0.5f;
        float oy = h * 0.5f + Math.min(w, h) * 0.06f;
        float r0 = rot[0], r1 = rot[1], r2 = rot[2];
        float r4 = rot[4], r5 = rot[5], r6 = rot[6];
        float r8 = rot[8], r9 = rot[9], r10 = rot[10];

        float lx = 0.45f, ly = 0.82f, lz = 0.55f;
        float ll = (float) Math.sqrt(lx * lx + ly * ly + lz * lz);
        lx /= ll; ly /= ll; lz /= ll;
        float l2x = -0.65f, l2y = 0.25f, l2z = -0.4f;
        float l2l = (float) Math.sqrt(l2x * l2x + l2y * l2y + l2z * l2z);
        l2x /= l2l; l2y /= l2l; l2z /= l2l;

        for (int t = 0; t < triCount; t++) {
            int i = t * 3;
            float zsum = 0;
            boolean ok = true;
            for (int j = 0; j < 3; j++) {
                int vi = i + j;
                float x = (vx[vi] - cx) * sc;
                float y = (vy[vi] - cy) * sc;
                float zz = (vz[vi] - cz) * sc;
                float xr = r0 * x + r4 * y + r8 * zz;
                float yr = r1 * x + r5 * y + r9 * zz;
                float zr = r2 * x + r6 * y + r10 * zz;
                float dep = d - zr;
                if (dep < 0.12f) { ok = false; break; }
                projX[i + j] = ox + xr * focal / dep * half;
                projY[i + j] = oy - yr * focal / dep * half;
                zsum += dep;
            }
            triDepth[t] = ok ? zsum / 3f : -1f;
            order[t] = t;
        }
        sortByDepth(0, triCount - 1);

        int outTri = 0;
        for (int oi = 0; oi < triCount; oi++) {
            int t = order[oi];
            if (triDepth[t] < 0) continue;
            int i = t * 3;
            float nxx = nx[i], nyy = ny[i], nzz = nz[i];
            float vnxx = r0 * nxx + r4 * nyy + r8 * nzz;
            float vnyy = r1 * nxx + r5 * nyy + r9 * nzz;
            float vnzz = r2 * nxx + r6 * nyy + r10 * nzz;
            float nl = (float) Math.sqrt(vnxx * vnxx + vnyy * vnyy + vnzz * vnzz);
            if (nl > 1e-5f) { vnxx /= nl; vnyy /= nl; vnzz /= nl; } else { vnxx = 0; vnyy = 1; vnzz = 0; }
            float d1 = Math.max(0f, vnxx * lx + vnyy * ly + vnzz * lz);
            float d2 = Math.max(0f, vnxx * l2x + vnyy * l2y + vnzz * l2z);
            float hemi = 0.5f + 0.5f * vnyy;
            float light = 0.44f + 0.22f * hemi + d1 * 0.80f + d2 * 0.20f;
            int c0 = baseColor[i];
            int rr = clamp255(((c0 >> 16) & 255) / 255f * light);
            int gg = clamp255(((c0 >> 8) & 255) / 255f * light);
            int bb = clamp255((c0 & 255) / 255f * light);
            int col = Color.argb(255, rr, gg, bb);
            posOut[outTri * 6] = projX[i]; posOut[outTri * 6 + 1] = projY[i];
            posOut[outTri * 6 + 2] = projX[i + 1]; posOut[outTri * 6 + 3] = projY[i + 1];
            posOut[outTri * 6 + 4] = projX[i + 2]; posOut[outTri * 6 + 5] = projY[i + 2];
            colOut[outTri * 3] = col; colOut[outTri * 3 + 1] = col; colOut[outTri * 3 + 2] = col;
            outTri++;
        }
        if (outTri == 0) return;
        int chunkTris = 3000;
        for (int start = 0; start < outTri; start += chunkTris) {
            int n = Math.min(chunkTris, outTri - start);
            try {
                canvas.drawVertices(Canvas.VertexMode.TRIANGLES,
                        n * 3, posOut, start * 6,
                        null, 0,
                        colOut, start * 3,
                        null, 0, 0, paint);
            } catch (Throwable ignored) { }
        }
    }

    private void sortByDepth(int left, int right) {
        if (left >= right) return;
        // 小数组用插入排序，避免递归过深
        if (right - left <= 24) {
            for (int i = left + 1; i <= right; i++) {
                int key = order[i];
                float kd = triDepth[key];
                int j = i - 1;
                while (j >= left && triDepth[order[j]] < kd) {
                    order[j + 1] = order[j];
                    j--;
                }
                order[j + 1] = key;
            }
            return;
        }
        float pivot = triDepth[order[(left + right) >>> 1]];
        int i = left, j = right;
        while (i <= j) {
            while (triDepth[order[i]] > pivot) i++;
            while (triDepth[order[j]] < pivot) j--;
            if (i <= j) {
                int tmp = order[i]; order[i] = order[j]; order[j] = tmp;
                i++; j--;
            }
        }
        if (left < j) sortByDepth(left, j);
        if (i < right) sortByDepth(i, right);
    }

    /** 兼容旧调用：纯软件预览不需要 GL 生命周期。 */
    public void onResume() { startTicker(); }
    public void onPause() { }

    public void setModel(Glb.Model m) {
        this.model = m;
        buildMeshCache(m);
        invalidate();
    }

    public void resetView() {
        rotX = 14f; rotY = 32f; zoom = 1f;
        invalidate();
    }

    public void setAutoRotate(boolean on) {
        autoRotate = on;
        if (on) startTicker();
    }

    public boolean isAutoRotate() { return autoRotate; }

    private void startTicker() {
        if (tickRunning) return;
        tickRunning = true;
        lastTick = System.currentTimeMillis();
        handler.removeCallbacks(ticker);
        handler.postDelayed(ticker, 80);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startTicker();
    }

    @Override protected void onDetachedFromWindow() {
        tickRunning = false;
        handler.removeCallbacks(ticker);
        super.onDetachedFromWindow();
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dragging = true;
                lastX = e.getX(); lastY = e.getY();
                lastZoomDist = 0;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            case MotionEvent.ACTION_POINTER_DOWN:
                lastZoomDist = dist(e);
                return true;
            case MotionEvent.ACTION_MOVE:
                if (e.getPointerCount() >= 2) {
                    float d = dist(e);
                    if (lastZoomDist > 0.01f) zoom = Math.max(0.55f, Math.min(3.2f, zoom * (d / lastZoomDist)));
                    lastZoomDist = d;
                } else {
                    float dx = e.getX() - lastX, dy = e.getY() - lastY;
                    rotY += dx * 0.55f;
                    rotX = Math.max(-80f, Math.min(80f, rotX + dy * 0.45f));
                    lastX = e.getX(); lastY = e.getY();
                }
                invalidate();
                return true;
            case MotionEvent.ACTION_POINTER_UP:
                lastZoomDist = 0;
                if (e.getPointerCount() >= 2) {
                    int keep = e.getActionIndex() == 0 ? 1 : 0;
                    lastX = e.getX(keep); lastY = e.getY(keep);
                }
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                lastZoomDist = 0;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                return true;
        }
        return true;
    }

    private float dist(MotionEvent e) {
        float dx = e.getX(0) - e.getX(1), dy = e.getY(0) - e.getY(1);
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
}
