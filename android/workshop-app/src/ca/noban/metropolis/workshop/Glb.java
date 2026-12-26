package ca.noban.metropolis.workshop;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** 极简 GLB(glTF 2.0 二进制) 解析器：提取三角网格、顶点法线与材质底色，供原生 3D 预览使用。 */
public class Glb {

    public static class Prim {
        public FloatBuffer data;   // pos3 + normal3 + color4
        public int count;
    }

    public static class Model {
        public String name = "";
        public List<Prim> prims = new ArrayList<Prim>();
        public float cx, cy, cz, maxDim = 1f;
        public int triangles = 0;
    }

    public static Model parse(byte[] bytes, String name) throws Exception {
        if (bytes == null || bytes.length < 20) throw new Exception("不是有效的 GLB 文件");
        ByteBuffer bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int magic = bb.getInt();
        if (magic != 0x46546C67) throw new Exception("不是 GLB 格式");
        bb.getInt(); // version
        bb.getInt(); // total length
        String jsonStr = null;
        int binStart = -1, binLen = 0;
        while (bb.remaining() >= 8) {
            int clen = bb.getInt();
            int ctype = bb.getInt();
            if (clen < 0 || clen > bb.remaining()) break;
            if (ctype == 0x4E4F534A) {
                byte[] jb = new byte[clen];
                bb.get(jb);
                jsonStr = new String(jb, StandardCharsets.UTF_8);
            } else if (ctype == 0x004E4942) {
                binStart = bb.position();
                binLen = clen;
                bb.position(binStart + clen);
            } else {
                bb.position(bb.position() + clen);
            }
        }
        if (jsonStr == null) throw new Exception("GLB 缺少 JSON 块");
        JSONObject root = new JSONObject(jsonStr);
        JSONArray accessors = root.optJSONArray("accessors");
        JSONArray bufferViews = root.optJSONArray("bufferViews");
        JSONArray meshes = root.optJSONArray("meshes");
        JSONArray nodes = root.optJSONArray("nodes");
        JSONArray materials = root.optJSONArray("materials");
        JSONArray scenes = root.optJSONArray("scenes");
        if (accessors == null || bufferViews == null || meshes == null) throw new Exception("GLB 内容为空");

        Model model = new Model();
        model.name = name == null ? "" : name;
        float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
        float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

        if (nodes != null) {
            int sceneIdx = root.optInt("scene", 0);
            List<Integer> roots = new ArrayList<Integer>();
            if (scenes != null && sceneIdx < scenes.length()) {
                JSONArray sn = scenes.getJSONObject(sceneIdx).optJSONArray("nodes");
                if (sn != null) for (int i = 0; i < sn.length(); i++) roots.add(sn.getInt(i));
            }
            if (roots.isEmpty()) {
                for (int i = 0; i < nodes.length(); i++) {
                    if (!hasParent(nodes, i)) roots.add(i);
                }
            }
            for (int r : roots) traverse(r, identity(), nodes, meshes, materials, accessors, bufferViews, bytes, binStart, binLen, model, min, max, 0);
        } else {
            for (int m = 0; m < meshes.length(); m++) addMesh(meshes.getJSONObject(m), identity(), materials, accessors, bufferViews, bytes, binStart, binLen, model, min, max);
        }

        if (model.prims.isEmpty()) throw new Exception("模型里没有可显示的三角面");
        model.cx = (min[0] + max[0]) * 0.5f;
        model.cy = (min[1] + max[1]) * 0.5f;
        model.cz = (min[2] + max[2]) * 0.5f;
        float dx = max[0] - min[0], dy = max[1] - min[1], dz = max[2] - min[2];
        model.maxDim = Math.max(0.001f, Math.max(dx, Math.max(dy, dz)));
        return model;
    }

    private static boolean hasParent(JSONArray nodes, int idx) {
        for (int i = 0; i < nodes.length(); i++) {
            JSONArray ch = nodes.optJSONObject(i).optJSONArray("children");
            if (ch != null) for (int j = 0; j < ch.length(); j++) if (ch.optInt(j) == idx) return true;
        }
        return false;
    }

    private static void traverse(int idx, float[] parent, JSONArray nodes, JSONArray meshes, JSONArray materials,
                                 JSONArray accessors, JSONArray bufferViews, byte[] bytes, int binStart, int binLen,
                                 Model model, float[] min, float[] max, int depth) throws Exception {
        if (idx < 0 || idx >= nodes.length() || depth > 64 || model.triangles >= 20000) return;
        JSONObject node = nodes.getJSONObject(idx);
        float[] local = nodeMatrix(node);
        float[] world = mul(parent, local);
        int mesh = node.optInt("mesh", -1);
        if (mesh >= 0 && mesh < meshes.length()) {
            addMesh(meshes.getJSONObject(mesh), world, materials, accessors, bufferViews, bytes, binStart, binLen, model, min, max);
        }
        JSONArray ch = node.optJSONArray("children");
        if (ch != null) for (int i = 0; i < ch.length(); i++) traverse(ch.optInt(i), world, nodes, meshes, materials, accessors, bufferViews, bytes, binStart, binLen, model, min, max, depth + 1);
    }

    private static void addMesh(JSONObject mesh, float[] m, JSONArray materials, JSONArray accessors, JSONArray bufferViews,
                                byte[] bytes, int binStart, int binLen, Model model, float[] min, float[] max) throws Exception {
        JSONArray prims = mesh.optJSONArray("primitives");
        if (prims == null) return;
        for (int p = 0; p < prims.length(); p++) {
            JSONObject prim = prims.getJSONObject(p);
            int mode = prim.optInt("mode", 4);
            if (mode != 4 && mode != 5 && mode != 6) continue;
            JSONObject attrs = prim.optJSONObject("attributes");
            if (attrs == null || !attrs.has("POSITION")) continue;
            float[] pos = readVec3(accessors.getJSONObject(attrs.getInt("POSITION")), bufferViews, bytes, binStart, binLen);
            int vcount = pos.length / 3;
            float[] nor = null;
            if (attrs.has("NORMAL")) {
                try {
                    float[] n = readVec3(accessors.getJSONObject(attrs.getInt("NORMAL")), bufferViews, bytes, binStart, binLen);
                    if (n.length == pos.length) nor = n;
                } catch (Exception ignored) { }
            }
            int[] idx = null;
            if (prim.has("indices")) {
                idx = readIndices(accessors.getJSONObject(prim.getInt("indices")), bufferViews, bytes, binStart, binLen);
            } else {
                idx = new int[vcount];
                for (int i = 0; i < vcount; i++) idx[i] = i;
            }
            // 材质颜色
            float cr = 0.78f, cg = 0.82f, cb = 0.90f, ca = 1f;
            if (prim.has("material") && materials != null) {
                int mi = prim.getInt("material");
                if (mi >= 0 && mi < materials.length()) {
                    JSONObject mat = materials.getJSONObject(mi);
                    JSONObject pbr = mat.optJSONObject("pbrMetallicRoughness");
                    if (pbr != null && pbr.has("baseColorFactor")) {
                        JSONArray f = pbr.getJSONArray("baseColorFactor");
                        cr = (float) f.optDouble(0, 0.8); cg = (float) f.optDouble(1, 0.8);
                        cb = (float) f.optDouble(2, 0.8); ca = (float) f.optDouble(3, 1.0);
                    }
                    JSONArray em = mat.optJSONArray("emissiveFactor");
                    if (em != null) {
                        cr = Math.min(1f, cr + (float) em.optDouble(0, 0) * 0.35f);
                        cg = Math.min(1f, cg + (float) em.optDouble(1, 0) * 0.35f);
                        cb = Math.min(1f, cb + (float) em.optDouble(2, 0) * 0.35f);
                    }
                }
            }
            // 展开三角形：超大模型按步长抽稀到预览预算（最多 2 万面），避免 OOM 与卡死
            int triCount = mode == 4 ? idx.length / 3 : Math.max(0, idx.length - 2);
            if (triCount <= 0) continue;
            int budget = 20000 - model.triangles;
            if (budget <= 0) return;
            int step = (int) Math.ceil(triCount / (double) Math.max(1, budget));
            if (step < 1) step = 1;
            int keep = Math.min(budget, (triCount + step - 1) / step);
            if (keep <= 0) continue;
            float[] arr = new float[keep * 30];
            int outLen = 0;
            int accepted = 0;
            for (int t = 0; t < triCount && accepted < keep; t += step) {
                int i0, i1, i2;
                if (mode == 4) { i0 = idx[t * 3]; i1 = idx[t * 3 + 1]; i2 = idx[t * 3 + 2]; }
                else if (mode == 5) {
                    if (t % 2 == 0) { i0 = idx[t]; i1 = idx[t + 1]; i2 = idx[t + 2]; }
                    else { i0 = idx[t + 1]; i1 = idx[t]; i2 = idx[t + 2]; }
                } else { i0 = idx[0]; i1 = idx[t + 1]; i2 = idx[t + 2]; }
                if (i0 < 0 || i1 < 0 || i2 < 0 || i0 >= vcount || i1 >= vcount || i2 >= vcount) continue;
                float[] w0 = xform(m, pos, i0), w1 = xform(m, pos, i1), w2 = xform(m, pos, i2);
                float[] fn = normalOf(w0, w1, w2);
                int[] ids = {i0, i1, i2};
                float[][] ws = {w0, w1, w2};
                for (int k = 0; k < 3; k++) {
                    float[] w = ws[k];
                    int src = ids[k];
                    float nx, ny, nz;
                    if (nor != null) {
                        nx = m[0] * nor[src * 3] + m[4] * nor[src * 3 + 1] + m[8] * nor[src * 3 + 2];
                        ny = m[1] * nor[src * 3] + m[5] * nor[src * 3 + 1] + m[9] * nor[src * 3 + 2];
                        nz = m[2] * nor[src * 3] + m[6] * nor[src * 3 + 1] + m[10] * nor[src * 3 + 2];
                        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                        if (len < 1e-6f) { nx = fn[0]; ny = fn[1]; nz = fn[2]; }
                        else { nx /= len; ny /= len; nz /= len; }
                    } else { nx = fn[0]; ny = fn[1]; nz = fn[2]; }
                    arr[outLen++] = w[0]; arr[outLen++] = w[1]; arr[outLen++] = w[2];
                    arr[outLen++] = nx; arr[outLen++] = ny; arr[outLen++] = nz;
                    arr[outLen++] = cr; arr[outLen++] = cg; arr[outLen++] = cb; arr[outLen++] = ca;
                    for (int a = 0; a < 3; a++) {
                        if (w[a] < min[a]) min[a] = w[a];
                        if (w[a] > max[a]) max[a] = w[a];
                    }
                }
                accepted++;
            }
            if (outLen == 0) continue;
            Prim gp = new Prim();
            gp.count = outLen / 10;
            gp.data = FloatBuffer.wrap(arr, 0, outLen);
            model.prims.add(gp);
            model.triangles += gp.count / 3;
        }
    }

    private static float[] xform(float[] m, float[] pos, int i) {
        float x = pos[i * 3], y = pos[i * 3 + 1], z = pos[i * 3 + 2];
        return new float[]{
                m[0] * x + m[4] * y + m[8] * z + m[12],
                m[1] * x + m[5] * y + m[9] * z + m[13],
                m[2] * x + m[6] * y + m[10] * z + m[14]
        };
    }

    private static float[] normalOf(float[] a, float[] b, float[] c) {
        float ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2];
        float vx = c[0] - a[0], vy = c[1] - a[1], vz = c[2] - a[2];
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1e-8f) return new float[]{0, 1, 0};
        return new float[]{nx / len, ny / len, nz / len};
    }

    private static float[] readVec3(JSONObject acc, JSONArray views, byte[] bytes, int binStart, int binLen) throws Exception {
        int count = acc.getInt("count");
        if (count <= 0 || count > 600000) throw new Exception("顶点数量异常");
        int bvIdx = acc.getInt("bufferView");
        JSONObject bv = views.getJSONObject(bvIdx);
        int bvOff = bv.optInt("byteOffset", 0);
        int accOff = acc.optInt("byteOffset", 0);
        int stride = bv.optInt("byteStride", 0);
        if (stride == 0) stride = 12;
        int base = binStart + bvOff + accOff;
        if (base < 0 || (long) base + (long) (count - 1) * stride + 12L > bytes.length) throw new Exception("顶点数据越界");
        ByteBuffer bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        float[] out = new float[count * 3];
        for (int i = 0; i < count; i++) {
            int p = base + i * stride;
            out[i * 3] = bb.getFloat(p);
            out[i * 3 + 1] = bb.getFloat(p + 4);
            out[i * 3 + 2] = bb.getFloat(p + 8);
        }
        return out;
    }

    private static int[] readIndices(JSONObject acc, JSONArray views, byte[] bytes, int binStart, int binLen) throws Exception {
        int count = acc.getInt("count");
        if (count <= 0 || count > 1800000) throw new Exception("索引数量异常");
        int ct = acc.getInt("componentType");
        int bvIdx = acc.getInt("bufferView");
        JSONObject bv = views.getJSONObject(bvIdx);
        int base = binStart + bv.optInt("byteOffset", 0) + acc.optInt("byteOffset", 0);
        int size = ct == 5123 ? 2 : (ct == 5125 ? 4 : 1);
        int stride = bv.optInt("byteStride", 0);
        if (stride == 0) stride = size;
        if (base < 0 || (long) base + (long) (count - 1) * stride + size > bytes.length) throw new Exception("索引数据越界");
        ByteBuffer bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int[] out = new int[count];
        for (int i = 0; i < count; i++) {
            int p = base + i * stride;
            if (ct == 5123) out[i] = bb.getShort(p) & 0xFFFF;
            else if (ct == 5125) out[i] = bb.getInt(p);
            else out[i] = bb.get(p) & 0xFF;
        }
        return out;
    }

    private static float[] identity() {
        return new float[]{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
    }

    private static float[] nodeMatrix(JSONObject node) {
        JSONArray mat = node.optJSONArray("matrix");
        if (mat != null && mat.length() == 16) {
            float[] m = new float[16];
            for (int i = 0; i < 16; i++) m[i] = (float) mat.optDouble(i, 0);
            return m;
        }
        float tx = 0, ty = 0, tz = 0;
        JSONArray tr = node.optJSONArray("translation");
        if (tr != null) { tx = (float) tr.optDouble(0, 0); ty = (float) tr.optDouble(1, 0); tz = (float) tr.optDouble(2, 0); }
        float sx = 1, sy = 1, sz = 1;
        JSONArray sc = node.optJSONArray("scale");
        if (sc != null) { sx = (float) sc.optDouble(0, 1); sy = (float) sc.optDouble(1, 1); sz = (float) sc.optDouble(2, 1); }
        float qx = 0, qy = 0, qz = 0, qw = 1;
        JSONArray ro = node.optJSONArray("rotation");
        if (ro != null) { qx = (float) ro.optDouble(0, 0); qy = (float) ro.optDouble(1, 0); qz = (float) ro.optDouble(2, 0); qw = (float) ro.optDouble(3, 1); }
        float xx = qx * qx, yy = qy * qy, zz = qz * qz;
        float xy = qx * qy, xz = qx * qz, yz = qy * qz, wx = qw * qx, wy = qw * qy, wz = qw * qz;
        float[] m = new float[16];
        m[0] = (1 - 2 * (yy + zz)) * sx; m[1] = (2 * (xy + wz)) * sx; m[2] = (2 * (xz - wy)) * sx; m[3] = 0;
        m[4] = (2 * (xy - wz)) * sy; m[5] = (1 - 2 * (xx + zz)) * sy; m[6] = (2 * (yz + wx)) * sy; m[7] = 0;
        m[8] = (2 * (xz + wy)) * sz; m[9] = (2 * (yz - wx)) * sz; m[10] = (1 - 2 * (xx + yy)) * sz; m[11] = 0;
        m[12] = tx; m[13] = ty; m[14] = tz; m[15] = 1;
        return m;
    }

    private static float[] mul(float[] a, float[] b) {
        float[] o = new float[16];
        for (int c = 0; c < 4; c++) {
            for (int r = 0; r < 4; r++) {
                float s = 0;
                for (int k = 0; k < 4; k++) s += a[k * 4 + r] * b[c * 4 + k];
                o[c * 4 + r] = s;
            }
        }
        return o;
    }
}