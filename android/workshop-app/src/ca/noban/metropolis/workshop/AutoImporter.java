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
}