package ca.noban.metropolis.workshop;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 简单图片加载：内存 LruCache + 磁盘缓存 + 4 线程下载。 */
public class ImageLoader {
    private static ImageLoader inst;
    private final LruCache<String, Bitmap> mem;
    private final ExecutorService pool = Executors.newFixedThreadPool(4);
    private final Handler main = new Handler(Looper.getMainLooper());
    private File dir;

    private ImageLoader(android.content.Context ctx) {
        int max = (int) Math.min(Runtime.getRuntime().maxMemory() / 8, 28 * 1024 * 1024);
        mem = new LruCache<String, Bitmap>(max) {
            @Override protected int sizeOf(String k, Bitmap b) {
                return b.getByteCount();
            }
        };
        dir = new File(ctx.getCacheDir(), "img");
        if (!dir.exists()) dir.mkdirs();
    }

    public static synchronized ImageLoader get(android.content.Context c) {
        if (inst == null) inst = new ImageLoader(c.getApplicationContext());
        return inst;
    }

    public static String abs(String url) {
        if (url == null) return null;
        if (url.startsWith("http")) return url;
        if (url.startsWith("/")) return "https://noban.ca" + url;
        return url;
    }

    public void clearDisk() {
        File[] fs = dir.listFiles();
        if (fs != null) for (File f : fs) f.delete();
        mem.evictAll();
    }

    public void load(String rawUrl, ImageView iv) { load(rawUrl, iv, null); }

    public void load(String rawUrl, ImageView iv, final Runnable onFail) {
        final String url = abs(rawUrl);
        if (url == null) { if (onFail != null) onFail.run(); return; }
        iv.setTag(url);
        iv.setImageDrawable(null);
        Bitmap hit = mem.get(url);
        if (hit != null) {
            iv.setImageBitmap(hit);
            return;
        }
        final File cacheFile = new File(dir, Net.md5(url) + ".img");
        if (cacheFile.exists()) {
            Bitmap b = BitmapFactory.decodeFile(cacheFile.getAbsolutePath());
            if (b != null) {
                final Bitmap fb = scale(b, 900);
                mem.put(url, fb);
                if (url.equals(iv.getTag())) iv.setImageBitmap(fb);
                return;
            }
        }
        pool.execute(new Runnable() {
            @Override public void run() {
                Bitmap bm = null;
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                    c.setConnectTimeout(15000);
                    c.setReadTimeout(30000);
                    c.setRequestProperty("User-Agent", Net.UA);
                    if (c.getResponseCode() < 400) {
                        InputStream is = c.getInputStream();
                        byte[] data = Net.readAll(is);
                        BitmapFactory.Options o = new BitmapFactory.Options();
                        o.inJustDecodeBounds = true;
                        BitmapFactory.decodeByteArray(data, 0, data.length, o);
                        int sample = 1;
                        while (o.outWidth / (sample * 2) >= 720) sample *= 2;
                        BitmapFactory.Options o2 = new BitmapFactory.Options();
                        o2.inSampleSize = sample;
                        bm = BitmapFactory.decodeByteArray(data, 0, data.length, o2);
                        if (bm != null) {
                            try (FileOutputStream fos = new FileOutputStream(cacheFile)) {
                                fos.write(data);
                            } catch (Exception ignored) { }
                        }
                    }
                    c.disconnect();
                } catch (Exception ignored) { }
                final Bitmap res = bm == null ? null : scale(bm, 900);
                main.post(new Runnable() {
                    @Override public void run() {
                        if (res != null) {
                            mem.put(url, res);
                            if (url.equals(iv.getTag())) iv.setImageBitmap(res);
                        } else if (onFail != null && url.equals(iv.getTag())) {
                            onFail.run();
                        }
                    }
                });
            }
        });
    }

    private static Bitmap scale(Bitmap src, int maxW) {
        if (src.getWidth() <= maxW) return src;
        int h = Math.max(1, Math.round(src.getHeight() * (maxW / (float) src.getWidth())));
        return Bitmap.createScaledBitmap(src, maxW, h, true);
    }
}