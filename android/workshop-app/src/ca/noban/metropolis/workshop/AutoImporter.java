package ca.noban.metropolis.workshop;

import android.content.Context;
import android.os.Environment;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** 资产包下载解包 + 真正写入游戏 Mods 目录（自动导入）。 */
public class AutoImporter {

    public static final String GAME_PKG = "com.metropolisdev.metropolis";

    public static class ImportResult {
        public boolean ok = false;
        public String message = "";
        public File modDir = null;
        public int files = 0;
    }

    public static class Pack {
        public File extractedDir;   // 解包目录
        public File packRoot;       // 包根目录（含 buildings.json 等）
        public List<File> glbs = new ArrayList<File>();
        public String guessedId = "";
    }

    public static File modsDir() {
        return new File(Environment.getExternalStorageDirectory(), "Android/data/" + GAME_PKG + "/files/Mods");
    }

    public static File cachePackDir(Context ctx, String wsId) {
        return new File(new File(ctx.getCacheDir(), "packs"), wsId);
    }

    /** 下载 zip 并解包到缓存；已解包过则直接复用。 */
    public static Pack ensurePack(Context ctx, String wsId, String downloadPath, boolean force) throws IOException {
        File dir = cachePackDir(ctx, wsId);
        boolean cached = dir.isDirectory() && listGlbs(dir).size() > 0 && !force;
        if (!cached) {
            deleteRec(dir);
            if (!dir.mkdirs() && !dir.isDirectory()) throw new IOException("无法创建缓存目录");
            byte[] zip = Net.getBytes(Net.BASE + downloadPath);
            unzip(zip, dir);
        }
        Pack p = new Pack();
        p.extractedDir = dir;
        p.packRoot = findPackRoot(dir);
        p.glbs = listGlbs(dir);
        p.guessedId = guessPackId(p.packRoot);
        return p;
    }

    public static String guessPackId(File root) {
        if (root == null) return "";
        // 优先从 pack.json / buildings.json 顶层的 "id" 读取包 id
        for (String fn : new String[]{"pack.json", "buildings.json", "roads.json"}) {
            File f = new File(root, fn);
            if (f.isFile()) {
                try {
                    String s = new String(Net.readAll(new FileInputStream(f)), "UTF-8");
                    java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"id\"\\s*:\\s*\"([a-z0-9_.\\-]{2,64})\"").matcher(s);
                    if (m.find()) return m.group(1);
                } catch (Exception ignored) { }
            }
        }
        String name = root.getName();
        if (name.matches("[a-z0-9_.\\-]{2,64}") && !name.matches("\\d+") && !"models".equals(name)) return name;
        return "";
    }

    /** 找到真正包含 buildings.json / roads.json / models 的目录作为包根。 */
    public static File findPackRoot(File dir) {
        File[] fs = dir.listFiles();
        if (fs == null) return dir;
        List<File> dirs = new ArrayList<File>();
        boolean hasFile = false;
        for (File f : fs) {
            if (f.isDirectory()) dirs.add(f);
            else hasFile = true;
        }
        if (dirs.size() == 1 && !hasFile) return findPackRoot(dirs.get(0));
        return dir;
    }

    /** 直接检查一个已解包的目录（用于从 MT / 文件管理器导入的 zip）。 */
    public static Pack inspectDir(File dir) {
        Pack p = new Pack();
        p.extractedDir = dir;
        p.packRoot = findPackRoot(dir);
        p.glbs = listGlbs(dir);
        p.guessedId = guessPackId(p.packRoot);
        return p;
    }

    public static List<File> listGlbs(File root) {
        List<File> out = new ArrayList<File>();
        collectGlbs(root, out, 0);
        Collections.sort(out, new Comparator<File>() {
            @Override public int compare(File a, File b) {
                boolean ma = a.getPath().contains("/models/"), mb = b.getPath().contains("/models/");
                if (ma != mb) return ma ? -1 : 1;
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        return out;
    }

    private static void collectGlbs(File dir, List<File> out, int depth) {
        if (dir == null || depth > 6) return;
        File[] fs = dir.listFiles();
        if (fs == null) return;
        for (File f : fs) {
            if (f.isDirectory()) collectGlbs(f, out, depth + 1);
            else if (f.getName().toLowerCase().endsWith(".glb")) out.add(f);
        }
    }

    public static class LocalModel {
        public File glb;
        public String name = "";
        public String packId = "";
        public boolean fromMods = false;
    }

    private static String stripExt(String n) {
        int i = n.lastIndexOf('.');
        return i > 0 ? n.substring(0, i) : n;
    }

    private static String readPackName(File root) {
        File r = findPackRoot(root);
        if (r == null) return "";
        for (String fn : new String[]{"pack.json", "buildings.json"}) {
            File f = new File(r, fn);
            if (f.isFile()) {
                try {
                    String s = new String(Net.readAll(new FileInputStream(f)), "UTF-8");
                    java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"name\"\\s*:\\s*\"([^\"]{1,40})\"").matcher(s);
                    if (m.find()) return m.group(1);
                } catch (Exception ignored) { }
            }
        }
        return "";
    }

    /** 列出本地已下载 / 已导入 / 手动选择的 3D 模型，离线可预览。 */
    public static List<LocalModel> listLocalModels(Context ctx) {
        List<LocalModel> out = new ArrayList<LocalModel>();
        List<String> seenIds = new ArrayList<String>();
        // 1) 工坊缓存（详情页 3D 预览、一键导入时解包的）
        File base = new File(ctx.getCacheDir(), "packs");
        File[] ds = base.listFiles();
        if (ds != null) {
            for (File d : ds) {
                if (!d.isDirectory()) continue;
                List<File> gs = listGlbs(d);
                if (gs.isEmpty()) continue;
                String nm = readPackName(d);
                seenIds.add(d.getName());
                for (File g : gs) {
                    LocalModel m = new LocalModel();
                    m.glb = g; m.packId = d.getName();
                    m.name = nm.isEmpty() ? stripExt(g.getName()) : nm + " · " + stripExt(g.getName());
                    out.add(m);
                }
            }
        }
        // 2) 已导入到游戏 Mods 目录的（缓存被清理后仍可离线预览）
        File md = modsDir();
        File[] mds = md.isDirectory() ? md.listFiles() : null;
        if (mds != null) {
            for (File d : mds) {
                if (!d.isDirectory() || seenIds.contains(d.getName())) continue;
                List<File> gs = listGlbs(d);
                if (gs.isEmpty()) continue;
                String nm = readPackName(d);
                for (File g : gs) {
                    LocalModel m = new LocalModel();
                    m.glb = g; m.packId = d.getName(); m.fromMods = true;
                    m.name = (nm.isEmpty() ? d.getName() : nm) + " · " + stripExt(g.getName());
                    out.add(m);
                }
            }
        }
        // 3) 用户从手机里手动选择的 GLB
        File local = new File(ctx.getCacheDir(), "local_models");
        File[] ls = local.listFiles();
        if (ls != null) {
            for (File g : ls) {
                if (!g.isFile() || !g.getName().toLowerCase().endsWith(".glb")) continue;
                LocalModel m = new LocalModel();
                m.glb = g; m.packId = "本地文件"; m.name = stripExt(g.getName());
                out.add(0, m);
            }
        }
        return out;
    }

    /** 把解包后的包文件夹复制到游戏的 Mods 目录，同名旧版本会被替换。 */
    public static ImportResult importToGame(Pack pack, String hintId) {
        ImportResult r = new ImportResult();
        try {
            if (pack == null || pack.packRoot == null || !pack.packRoot.isDirectory()) {
                r.message = "资产包内容为空，无法导入";
                return r;
            }
            boolean hasManifest = new File(pack.packRoot, "buildings.json").isFile()
                    || new File(pack.packRoot, "roads.json").isFile()
                    || new File(pack.packRoot, "pack.json").isFile()
                    || new File(pack.packRoot, "templates").isDirectory()
                    || new File(pack.packRoot, "models").isDirectory();
            if (!hasManifest) {
                r.message = "资产包里没有 buildings.json / roads.json / models 等可导入内容";
                return r;
            }
            String id = hintId == null ? "" : hintId.trim();
            if (id.isEmpty()) id = pack.guessedId;
            if (id.isEmpty() || !id.matches("[a-z0-9_.\\-]{2,64}")) id = "workshop_" + System.currentTimeMillis();
            File target = new File(modsDir(), id);
            File parent = target.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) {
                r.message = "无法创建 Mods 目录（请授予「所有文件访问权限」）";
                return r;
            }
            if (target.exists()) deleteRec(target);
            if (!target.mkdirs() && !target.isDirectory()) {
                r.message = "无法写入 Mods 目录（权限不足）";
                return r;
            }
            copyRec(pack.packRoot, target);
            int count = countFiles(target);
            if (count == 0) {
                r.message = "资产包里没有可导入的文件";
                deleteRec(target);
                return r;
            }
            r.ok = true;
            r.modDir = target;
            r.files = count;
            r.message = "已导入到游戏：Mods/" + id + "（" + count + " 个文件）";
            return r;
        } catch (Exception e) {
            r.message = "导入失败：" + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
            return r;
        }
    }

    public static void unzip(byte[] zipBytes, File dest) throws IOException {
        ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes));
        ZipEntry e;
        String destPath = dest.getCanonicalPath();
        int entries = 0;
        byte[] buf = new byte[16384];
        while ((e = zis.getNextEntry()) != null) {
            String name = e.getName().replace('\\', '/');
            if (name.startsWith("__MACOSX/") || name.contains("/__MACOSX/")) continue;
            File out = new File(dest, name);
            String outPath = out.getCanonicalPath();
            if (!outPath.equals(destPath) && !outPath.startsWith(destPath + File.separator)) continue; // 防 zip-slip
            if (e.isDirectory()) {
                out.mkdirs();
            } else {
                File p = out.getParentFile();
                if (p != null) p.mkdirs();
                FileOutputStream fos = new FileOutputStream(out);
                int n;
                while ((n = zis.read(buf)) > 0) fos.write(buf, 0, n);
                fos.close();
                entries++;
            }
            zis.closeEntry();
        }
        zis.close();
        if (entries == 0) throw new IOException("压缩包是空的或格式不正确");
    }

    private static void copyRec(File src, File dst) throws IOException {
        if (src.isDirectory()) {
            if (!dst.exists()) dst.mkdirs();
            File[] fs = src.listFiles();
            if (fs != null) for (File f : fs) copyRec(f, new File(dst, f.getName()));
        } else {
            File p = dst.getParentFile();
            if (p != null) p.mkdirs();
            InputStream in = new FileInputStream(src);
            FileOutputStream out = new FileOutputStream(dst);
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            out.close();
        }
    }

    private static int countFiles(File dir) {
        int n = 0;
        File[] fs = dir.listFiles();
        if (fs == null) return 0;
        for (File f : fs) n += f.isDirectory() ? countFiles(f) : 1;
        return n;
    }

    public static void deleteRec(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] fs = f.listFiles();
            if (fs != null) for (File c : fs) deleteRec(c);
        }
        f.delete();
    }

    // ==================== 导入前检查 ====================
    public static class Inspection {
        public boolean hasError = false;
        public boolean hasWarn = false;
        public int errors = 0, warns = 0, passed = 0;
        public StringBuilder detail = new StringBuilder();
        public void err(String m) { hasError = true; errors++; detail.append("✕ 错误：").append(m).append("\n"); }
        public void warn(String m) { hasWarn = true; warns++; detail.append("! 警告：").append(m).append("\n"); }
        public void ok(String m) { passed++; detail.append("✓ ").append(m).append("\n"); }
        public String summary() {
            String head = errors > 0 ? ("未通过：" + errors + " 个错误" + (warns > 0 ? "，" + warns + " 个警告" : ""))
                    : (warns > 0 ? ("通过（有 " + warns + " 个警告）") : "检查通过");
            return head + "\n\n" + detail;
        }
    }

    public static String readTextPublic(File f) throws IOException { return readText(f); }

    private static String readText(File f) throws IOException {
        FileInputStream in = new FileInputStream(f);
        try {
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192]; int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            return new String(bos.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
        } finally { try { in.close(); } catch (Exception ignored) { } }
    }

    private static org.json.JSONObject readJson(File f, Inspection ins, String label) {
        if (!f.isFile()) return null;
        try {
            String txt = readText(f);
            if (txt.startsWith("\uFEFF")) txt = txt.substring(1);
            return new org.json.JSONObject(txt);
        } catch (Exception e) {
            ins.err(label + " JSON 解析失败：" + (e.getMessage() == null ? "格式错误" : e.getMessage()) + "（检查中文标点、多余逗号或注释）");
            return null;
        }
    }

    /** 导入前对解包目录做格式与规则检查，不修改任何文件。 */
    public static Inspection inspectPack(File root) {
        Inspection ins = new Inspection();
        if (root == null || !root.isDirectory()) { ins.err("资产包内容为空或解压失败"); return ins; }
        long totalSize = 0;
        File[] all = root.listFiles();
        if (all != null) for (File f : all) totalSize += dirSizeOf(f);
        if (totalSize > 30L * 1024 * 1024) ins.warn("包体积 " + (totalSize / 1048576) + " MB，超过 30 MB 上限，可能被官网退回");

        File packFile = new File(root, "pack.json");
        File buildingsFile = new File(root, "buildings.json");
        File roadsFile = new File(root, "roads.json");
        File tuningFile = new File(root, "tuning.json");
        File templatesDir = new File(root, "templates");
        File modelsDir = new File(root, "models");
        if (!packFile.isFile() && !buildingsFile.isFile() && !roadsFile.isFile() && !tuningFile.isFile()
                && !(templatesDir.isDirectory() && templatesDir.listFiles() != null && templatesDir.listFiles().length > 0)) {
            ins.err("没有找到 pack.json / buildings.json / roads.json / tuning.json / templates，无法导入");
            return ins;
        }

        String packId = root.getName();
        if (packFile.isFile()) {
            org.json.JSONObject pj = readJson(packFile, ins, "pack.json");
            if (pj != null) {
                String id = pj.optString("id", "");
                if (id.isEmpty()) ins.err("pack.json 缺少 id");
                else if (!id.matches("[a-z0-9_.\\-]{2,64}")) ins.err("pack.json 的 id 只能使用小写字母、数字、_ - .");
                else if (!id.equals(packId)) ins.err("文件夹名「" + packId + "」与 pack.json 的 id「" + id + "」不一致");
                else { packId = id; ins.ok("包 id：" + id); }
                if (pj.optString("name", "").isEmpty()) ins.warn("pack.json 没有填写 name（作品名称）");
                if (pj.optString("author", "").isEmpty()) ins.warn("pack.json 没有填写 author（作者）");
            }
        } else {
            ins.warn("没有 pack.json，将使用文件夹名作为包 id：" + packId);
        }

        if (buildingsFile.isFile()) {
            org.json.JSONObject bj = readJson(buildingsFile, ins, "buildings.json");
            if (bj != null) {
                String bid = bj.optString("id", "");
                if (!bid.equals(packId)) ins.warn("buildings.json 的 id（" + bid + "）与包 id（" + packId + "）不一致");
                org.json.JSONArray arr = bj.optJSONArray("buildings");
                if (arr == null) ins.err("buildings.json 缺少 buildings 数组");
                else {
                    ins.ok("buildings.json：" + arr.length() + " 种建筑");
                    for (int i = 0; i < arr.length(); i++) {
                        org.json.JSONObject b = arr.optJSONObject(i);
                        if (b == null) continue;
                        String name = b.optString("name", "#" + (i + 1));
                        String sid = b.optString("id", "");
                        if (!sid.startsWith(packId + ".")) ins.err("建筑「" + name + "」的 id 必须以「" + packId + ".」开头");
                        org.json.JSONArray fps = b.optJSONArray("footprints");
                        if (fps != null) {
                            for (int j = 0; j < fps.length(); j++) {
                                org.json.JSONObject fp = fps.optJSONObject(j);
                                if (fp == null) continue;
                                int w = fp.optInt("width", 0), dp = fp.optInt("depth", 0);
                                if (w < 1 || w > 12 || dp < 1 || dp > 8) ins.err("建筑「" + name + "」占地 " + w + "×" + dp + " 超出范围（宽 1–12、深 1–8 格）");
                            }
                        }
                        float h1 = (float) b.optDouble("heightL1", 0), h5 = (float) b.optDouble("heightL5", 0);
                        if (h1 < 3 || h1 > 400 || h5 < 3 || h5 > 400) ins.warn("建筑「" + name + "」高度建议在 3–400 米之间（当前 " + h1 + " / " + h5 + "）");
                        if (h5 > 0 && h1 > 0 && h5 < h1) ins.err("建筑「" + name + "」的 heightL5 不能小于 heightL1");
                        if (b.has("jobsPerPlot")) {
                            int jp = b.optInt("jobsPerPlot", 0);
                            if (jp < 0 || jp > 20) ins.err("建筑「" + name + "」的 jobsPerPlot 需在 0–20 之间");
                        }
                        String model = b.optString("model", "");
                        if (!model.isEmpty()) {
                            File mf = new File(root, model);
                            if (!mf.isFile() || !mf.getName().toLowerCase().endsWith(".glb")) {
                                ins.err("建筑「" + name + "」引用的模型不存在或不是 .glb：" + model);
                            } else {
                                if (mf.length() > 4L * 1024 * 1024) ins.warn("模型 " + model + " 超过 4 MB，可能被官网退回");
                                try {
                                    byte[] head = new byte[4];
                                    FileInputStream fin = new FileInputStream(mf);
                                    int n = fin.read(head); fin.close();
                                    if (n < 4 || head[0] != 'g' || head[1] != 'l' || head[2] != 'T' || head[3] != 'F')
                                        ins.err("模型 " + model + " 不是有效的 glTF 2.0 二进制 .glb（文件头不正确）");
                                } catch (Exception e) { ins.warn("模型 " + model + " 无法读取文件头"); }
                            }
                        }
                        String[] lods = {"modelLod1", "modelLod2"};
                        int lodCount = 0;
                        for (String k : lods) if (b.has(k)) lodCount++;
                        if (lodCount > 1) ins.warn("建筑「" + name + "」modelLods 最多 2 个，请检查");
                        int ml = b.optInt("modelLevel", 0);
                        if (ml != 0 && (ml < 1 || ml > 5)) ins.err("建筑「" + name + "」的 modelLevel 需在 1–5 之间");
                    }
                }
            }
        }

        if (roadsFile.isFile()) {
            org.json.JSONObject rj = readJson(roadsFile, ins, "roads.json");
            if (rj != null) {
                String rid = rj.optString("id", "");
                if (!rid.equals(packId)) ins.warn("roads.json 的 id（" + rid + "）与包 id（" + packId + "）不一致");
                org.json.JSONArray arr = rj.optJSONArray("roads");
                if (arr == null) ins.err("roads.json 缺少 roads 数组");
                else {
                    ins.ok("roads.json：" + arr.length() + " 种道路");
                    for (int i = 0; i < arr.length(); i++) {
                        org.json.JSONObject r = arr.optJSONObject(i);
                        if (r == null) continue;
                        String name = r.optString("name", "#" + (i + 1));
                        String sid = r.optString("id", "");
                        if (!sid.startsWith(packId + ".")) ins.err("道路「" + name + "」的 id 必须以「" + packId + ".」开头");
                        int lf = r.optInt("lanesForward", 1), lb = r.optInt("lanesBackward", 1);
                        if (lf < 1 || lf > 6) ins.err("道路「" + name + "」的 lanesForward 需为 1–6");
                        if (lb < 0 || lb > 6) ins.err("道路「" + name + "」的 lanesBackward 需为 0–6（0 为单行道）");
                        double mw = r.optDouble("median", 0);
                        if (mw < 0 || mw > 12) ins.err("道路「" + name + "」的 median 需为 0–12 米");
                        if (lb == 0 && mw > 0) ins.err("道路「" + name + "」是单行道，median 必须为 0");
                        double lvw = r.optDouble("laneWidth", 3.5);
                        if (lvw < 2.5 || lvw > 5) ins.warn("道路「" + name + "」的 laneWidth 建议 2.5–5 米");
                        double sw = r.optDouble("sidewalk", 0);
                        if (!(sw == 0 || (sw >= 1 && sw <= 8))) ins.warn("道路「" + name + "」的 sidewalk 应为 0 或 1–8 米");
                        double sp = r.optDouble("speedKmh", 50);
                        if (sp < 10 || sp > 160) ins.warn("道路「" + name + "」的 speedKmh 建议 10–160");
                    }
                }
            }
        }

        if (tuningFile.isFile()) {
            org.json.JSONObject tj = readJson(tuningFile, ins, "tuning.json");
            if (tj != null) {
                String tid = tj.optString("id", "");
                if (!tid.equals(packId)) ins.warn("tuning.json 的 id（" + tid + "）与包 id（" + packId + "）不一致");
                org.json.JSONObject nums = tj.optJSONObject("numbers");
                if (nums == null) ins.warn("tuning.json 里没有 numbers 对象，数值不会生效");
                else {
                    ins.ok("tuning.json：修改 " + nums.length() + " 项数值（需游戏 1.0.3+，重启生效）");
                    java.util.Iterator<String> it = nums.keys();
                    while (it.hasNext()) {
                        String k = it.next();
                        double v = nums.optDouble(k, Double.NaN);
                        double min = -1, max = -1;
                        if ("traffic.speed_scale".equals(k)) { min = 0.6; max = 1.4; }
                        else if ("economy.build_cost_scale".equals(k)) { min = 0.25; max = 4; }
                        else if ("services.capacity_scale".equals(k)) { min = 0.5; max = 2; }
                        else if ("services.range_scale".equals(k)) { min = 0.5; max = 2; }
                        else if ("traffic.headway_scale".equals(k)) { min = 0.6; max = 1.6; }
                        else if ("traffic.acceleration_scale".equals(k)) { min = 0.6; max = 1.6; }
                        else { ins.warn("tuning.json 里有未知数值项：" + k); continue; }
                        if (Double.isNaN(v) || v < min || v > max) ins.err("数值 " + k + " 超出范围（" + min + "–" + max + "）");
                    }
                }
            }
        }

        if (modelsDir.isDirectory()) {
            List<File> glbs = listGlbs(root);
            int bad = 0;
            for (File g : glbs) {
                if (g.getName().toLowerCase().endsWith(".glb")) {
                    try {
                        byte[] head = new byte[4];
                        FileInputStream fin = new FileInputStream(g);
                        int n = fin.read(head); fin.close();
                        if (n < 4 || head[0] != 'g' || head[1] != 'l' || head[2] != 'T' || head[3] != 'F') bad++;
                    } catch (Exception ignored) { bad++; }
                }
            }
            if (bad > 0) ins.err("有 " + bad + " 个模型不是有效的 glTF 2.0 二进制 .glb");
            else if (!glbs.isEmpty()) ins.ok("模型文件：" + glbs.size() + " 个 .glb，文件头均正常");
        }
        return ins;
    }

    private static long dirSizeOf(File f) {
        if (f == null) return 0;
        if (f.isFile()) return f.length();
        long n = 0; File[] fs = f.listFiles();
        if (fs != null) for (File x : fs) n += dirSizeOf(x);
        return n;
    }
}
