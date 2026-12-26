package ca.noban.metropolis.workshop;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.view.MotionEvent;

import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** 原生 OpenGL ES 2.0 的 3D 模型预览：自动旋转，单指拖动旋转，双指捏合缩放。 */
public class ModelView extends GLSurfaceView implements GLSurfaceView.Renderer {

    private Glb.Model model;
    private volatile float rotX = 14f, rotY = 32f, zoom = 1f;
    private volatile boolean autoRotate = true;
    private volatile boolean dragging = false;
    private long lastFrame;

    private int program, aPos, aNor, aCol;
    private int uM, uVP, uCenter, uScale;
    private final float[] proj = new float[16];
    private final float[] viewM = new float[16];
    private final float[] vp = new float[16];
    private final float[] rot = new float[16];
    private final float[] rotA = new float[16];
    private final float[] rotB = new float[16];
    private int w = 1, h = 1;

    private float lastX, lastY, lastDist;
    private static final String VS =
            "uniform mat4 uM; uniform mat4 uVP; uniform vec3 uCenter; uniform float uScale;\n" +
            "attribute vec3 aPos; attribute vec3 aNor; attribute vec4 aCol;\n" +
            "varying vec3 vNor; varying vec4 vCol;\n" +
            "void main(){\n" +
            "  vec3 p = (aPos - uCenter) * uScale;\n" +
            "  vec4 wp = uM * vec4(p, 1.0);\n" +
            "  gl_Position = uVP * wp;\n" +
            "  vNor = mat3(uM) * aNor;\n" +
            "  vCol = aCol;\n" +
            "}\n";
    private static final String FS =
            "precision mediump float;\n" +
            "varying vec3 vNor; varying vec4 vCol;\n" +
            "void main(){\n" +
            "  vec3 n = normalize(vNor);\n" +
            "  vec3 l1 = normalize(vec3(0.45, 0.82, 0.55));\n" +
            "  vec3 l2 = normalize(vec3(-0.65, 0.25, -0.4));\n" +
            "  float d1 = max(dot(n, l1), 0.0);\n" +
            "  float d2 = max(dot(n, l2), 0.0);\n" +
            "  float hemi = 0.5 + 0.5 * n.y;\n" +
            "  vec3 base = vCol.rgb;\n" +
            "  vec3 amb = mix(vec3(0.34, 0.36, 0.44), vec3(0.62, 0.64, 0.70), hemi);\n" +
            "  vec3 col = base * (amb + d1 * vec3(1.02, 0.98, 0.92) + d2 * vec3(0.28, 0.34, 0.48));\n" +
            "  col += vec3(0.18, 0.20, 0.26) * d1 * d1 * 0.35;\n" +
            "  gl_FragColor = vec4(min(col, vec3(1.15)), 1.0);\n" +
            "}\n";

    public ModelView(Context c) {
        super(c);
        setEGLContextClientVersion(2);
        setRenderer(this);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        setPreserveEGLContextOnPause(true);
    }

    @Override public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES20.glClearColor(0.925f, 0.945f, 0.992f, 1f);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDisable(GLES20.GL_CULL_FACE);
        program = buildProgram(VS, FS);
        aPos = GLES20.glGetAttribLocation(program, "aPos");
        aNor = GLES20.glGetAttribLocation(program, "aNor");
        aCol = GLES20.glGetAttribLocation(program, "aCol");
        uM = GLES20.glGetUniformLocation(program, "uM");
        uVP = GLES20.glGetUniformLocation(program, "uVP");
        uCenter = GLES20.glGetUniformLocation(program, "uCenter");
        uScale = GLES20.glGetUniformLocation(program, "uScale");
        lastFrame = System.currentTimeMillis();
    }

    @Override public void onSurfaceChanged(GL10 gl, int width, int height) {
        w = Math.max(1, width);
        h = Math.max(1, height);
        GLES20.glViewport(0, 0, w, h);
        float aspect = (float) w / (float) h;
        Matrix.perspectiveM(proj, 0, 34f, aspect, 0.1f, 60f);
    }

    @Override public void onDrawFrame(GL10 gl) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        Glb.Model m = model;
        if (m == null || m.prims.isEmpty() || program == 0) return;
        long now = System.currentTimeMillis();
        float dt = Math.min(0.1f, (now - lastFrame) / 1000f);
        lastFrame = now;
        if (autoRotate && !dragging) rotY += dt * 15f;

        float z = Math.max(0.55f, Math.min(3.2f, zoom));
        float eyeZ = 3.35f / z;
        Matrix.setLookAtM(viewM, 0, 0f, 0.28f, eyeZ, 0f, 0f, 0f, 0f, 1f, 0f);
        Matrix.multiplyMM(vp, 0, proj, 0, viewM, 0);
        Matrix.setRotateM(rotA, 0, rotX, 1f, 0f, 0f);
        Matrix.setRotateM(rotB, 0, rotY, 0f, 1f, 0f);
        Matrix.multiplyMM(rot, 0, rotB, 0, rotA, 0);

        GLES20.glUseProgram(program);
        GLES20.glUniformMatrix4fv(uM, 1, false, rot, 0);
        GLES20.glUniformMatrix4fv(uVP, 1, false, vp, 0);
        GLES20.glUniform3f(uCenter, m.cx, m.cy, m.cz);
        GLES20.glUniform1f(uScale, 1.72f / m.maxDim);
        for (Glb.Prim p : m.prims) {
            FloatBuffer fb = p.data;
            fb.position(0);
            GLES20.glEnableVertexAttribArray(aPos);
            GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 40, fb);
            fb.position(3);
            GLES20.glEnableVertexAttribArray(aNor);
            GLES20.glVertexAttribPointer(aNor, 3, GLES20.GL_FLOAT, false, 40, fb);
            fb.position(6);
            GLES20.glEnableVertexAttribArray(aCol);
            GLES20.glVertexAttribPointer(aCol, 4, GLES20.GL_FLOAT, false, 40, fb);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, p.count);
        }
        GLES20.glDisableVertexAttribArray(aPos);
        GLES20.glDisableVertexAttribArray(aNor);
        GLES20.glDisableVertexAttribArray(aCol);
    }

    public void setModel(Glb.Model m) {
        this.model = m;
        queueEvent(new Runnable() { @Override public void run() { lastFrame = System.currentTimeMillis(); } });
    }


    public void resetView() {
        rotX = 14f; rotY = 32f; zoom = 1f;
    }

    public void setAutoRotate(boolean on) {
        autoRotate = on;
    }

    public boolean isAutoRotate() { return autoRotate; }

    @Override public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dragging = true;
                lastX = e.getX(); lastY = e.getY();
                lastDist = 0;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            case MotionEvent.ACTION_POINTER_DOWN:
                lastDist = dist(e);
                return true;
            case MotionEvent.ACTION_MOVE:
                if (e.getPointerCount() >= 2) {
                    float d = dist(e);
                    if (lastDist > 0) {
                        zoom = Math.max(0.55f, Math.min(3.2f, zoom * (d / lastDist)));
                    }
                    lastDist = d;
                } else {
                    float dx = e.getX() - lastX, dy = e.getY() - lastY;
                    rotY += dx * 0.55f;
                    rotX = Math.max(-80f, Math.min(80f, rotX + dy * 0.45f));
                    lastX = e.getX(); lastY = e.getY();
                }
                return true;
            case MotionEvent.ACTION_POINTER_UP:
                lastDist = 0;
                if (e.getPointerCount() >= 2) {
                    int keep = e.getActionIndex() == 0 ? 1 : 0;
                    lastX = e.getX(keep); lastY = e.getY(keep);
                }
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                lastDist = 0;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                return true;
        }
        return true;
    }

    private float dist(MotionEvent e) {
        float dx = e.getX(0) - e.getX(1), dy = e.getY(0) - e.getY(1);
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    private static int buildProgram(String vs, String fs) {
        int v = compile(GLES20.GL_VERTEX_SHADER, vs);
        int f = compile(GLES20.GL_FRAGMENT_SHADER, fs);
        int p = GLES20.glCreateProgram();
        GLES20.glAttachShader(p, v);
        GLES20.glAttachShader(p, f);
        GLES20.glLinkProgram(p);
        GLES20.glDeleteShader(v);
        GLES20.glDeleteShader(f);
        return p;
    }

    private static int compile(int type, String src) {
        int s = GLES20.glCreateShader(type);
        GLES20.glShaderSource(s, src);
        GLES20.glCompileShader(s);
        return s;
    }
}