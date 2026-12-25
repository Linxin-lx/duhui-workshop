package ca.noban.metropolis.workshop;

import android.text.Html;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 解析 noban.ca 服务端渲染的 HTML 列表与详情。 */
public class Parsers {

    public static class WsCard {
        public String id, title, meta, countText, img, likes = "0", comments = "0", downloads = "0";
    }

    public static class CityCard {
        public String id, title, meta, img, count = "", likes = "0";
        public String authorText() { return meta == null ? "" : meta; }
    }

    public static class BldInfo {
        public String name = "", place = "", model = "", spec = "", code = "";
    }

    public static class Detail {
        public String id, title = "", author = "", ver = "", time = "", downloads = "", packageId = "", desc = "";
        public String downloadUrl = null, fileSize = "";
        public boolean isCity = false;
        public List<String> images = new ArrayList<String>();
        public List<BldInfo> buildings = new ArrayList<BldInfo>();
    }

    public static class Release {
        public String version = "", date = "", size = "", downloads = "", notes = "";
        public boolean latest = false;
        public String downloadPath = "";
    }

    /** 解析 /versions 版本列表。 */
    public static List<Release> parseReleases(String html) {
        List<Release> out = new ArrayList<Release>();
        Matcher sec = Pattern.compile("(?s)<section class=\"panel release\"[^>]*>(.*?)</section>").matcher(html);
        while (sec.find()) {
            String b = sec.group(1);
            Release r = new Release();
            r.version = clean(first(Pattern.compile("(?s)<h2[^>]*>\\s*v?([0-9A-Za-z.\\-]+)"), b, 1));
            if (r.version.isEmpty()) r.version = first(Pattern.compile("href=\"/download/([^\"]+)\""), b, 1);
            if (r.version.isEmpty()) continue;
            r.downloadPath = "/download/" + r.version;
            r.latest = b.contains("最新版");
            String meta = clean(first(Pattern.compile("(?s)<small class=\"muted\">(.*?)</small>"), b, 1));
            String[] parts = meta.split("\\s*·\\s*");
            if (parts.length > 0) r.date = parts[0];
            if (parts.length > 1) r.size = parts[1];
            if (parts.length > 2) r.downloads = parts[2];
            String notes = clean(first(Pattern.compile("(?s)<div class=\"notes[^\"]*\"[^>]*>(.*?)</div>"), b, 1));
            if (notes.length() > 150) notes = notes.substring(0, 150) + "…";
            r.notes = notes;
            out.add(r);
        }
        return out;
    }

    private static String clean(String s) {
        if (s == null) return "";
        String t = Html.fromHtml(s.replaceAll("\\s+", " "), Html.FROM_HTML_MODE_LEGACY).toString();
        return t.trim();
    }

    private static String first(Pattern p, String s, int group) {
        Matcher m = p.matcher(s);
        return m.find() ? m.group(group) : "";
    }

    public static List<WsCard> parseWorkshop(String html) {
        List<WsCard> out = new ArrayList<WsCard>();
        Pattern block = Pattern.compile("(?s)<article class=\"ws-card[^\"]*\">(.*?)</article>");
        Matcher mb = block.matcher(html);
        while (mb.find()) {
            String b = mb.group(1);
            WsCard c = new WsCard();
            c.id = first(Pattern.compile("href=\"/p/(\\d+)\""), b, 1);
            if (c.id.isEmpty()) continue;
            c.img = first(Pattern.compile("class=\"ws-pic\"[^>]*>\\s*<img[^>]+src=\"([^\"]+)\""), b, 1);
            if (c.img.isEmpty()) c.img = first(Pattern.compile("<img[^>]+src=\"([^\"]+)\""), b, 1);
            c.title = clean(first(Pattern.compile("(?s)<h3><a[^>]*>(.*?)</a></h3>"), b, 1));
            c.meta = clean(first(Pattern.compile("(?s)<small class=\"muted\">(.*?)</small>"), b, 1));
            c.countText = clean(first(Pattern.compile("(?s)<small class=\"ws-count\">(.*?)</small>"), b, 1));
            c.downloads = clean(first(Pattern.compile("⬇\\s*([^<]*)"), b, 1));
            c.comments = clean(first(Pattern.compile("💬\\s*([^<]*)"), b, 1));
            c.likes = clean(first(Pattern.compile("(?s)data-like=\"\\d+\".*?<span>(\\d+)</span>"), b, 1));
            out.add(c);
        }
        return out;
    }

    public static int maxPage(String html) {
        int max = 1;
        Matcher m = Pattern.compile("[?&]page=(\\d+)").matcher(html);
        while (m.find()) {
            try { max = Math.max(max, Integer.parseInt(m.group(1))); } catch (Exception ignored) { }
        }
        return max;
    }

    public static List<CityCard> parseCities(String html) {
        List<CityCard> out = new ArrayList<CityCard>();
        Pattern block = Pattern.compile("(?s)<article class=\"city[^\"]*\">(.*?)</article>");
        Matcher mb = block.matcher(html);
        while (mb.find()) {
            String b = mb.group(1);
            CityCard c = new CityCard();
            c.id = first(Pattern.compile("href=\"/p/(\\d+)\""), b, 1);
            if (c.id.isEmpty()) continue;
            c.img = first(Pattern.compile("<img[^>]+src=\"([^\"]+)\""), b, 1);
            c.title = clean(first(Pattern.compile("(?s)<div[^>]*>\\s*<b>(.*?)</b>"), b, 1));
            c.meta = clean(first(Pattern.compile("(?s)</b>\\s*<small>(.*?)</small>"), b, 1));
            c.count = clean(first(Pattern.compile("(?s)<span class=\"count\">(.*?)</span>"), b, 1));
            c.likes = clean(first(Pattern.compile("(?s)data-like=\"\\d+\".*?<span>(\\d+)</span>"), b, 1));
            out.add(c);
        }
        return out;
    }

    public static Detail parseDetail(String html, String id) {
        Detail d = new Detail();
        d.id = id;
        d.title = clean(first(Pattern.compile("(?s)<h1[^>]*>(.*?)</h1>"), html, 1));
        String metaBlock = first(Pattern.compile("(?s)<div class=\"meta\">(.*?)</div>"), html, 1);
        List<String> metas = new ArrayList<String>();
        Matcher mm = Pattern.compile("(?s)<span[^>]*>(.*?)</span>").matcher(metaBlock);
        while (mm.find()) metas.add(clean(mm.group(1)));
        if (!metas.isEmpty()) d.author = metas.get(0);
        for (int i = 1; i < metas.size(); i++) {
            String s = metas.get(i);
            if (s.startsWith("v")) d.ver = s;
            else if (s.contains("下载")) d.downloads = s;
            else if (s.contains("前") || s.contains("昨天") || s.contains("小时") || s.contains("天前")) d.time = s;
        }
        d.packageId = clean(first(Pattern.compile("包 id\\s*<code>(.*?)</code>"), html, 1));
        d.desc = clean(first(Pattern.compile("(?s)<div class=\"body\">(.*?)</div>"), html, 1));
        String gal = first(Pattern.compile("(?s)<div class=\"gallery[^\"]*\">(.*?)</div>"), html, 1);
        if (!gal.isEmpty()) {
            Matcher gm = Pattern.compile("<a[^>]+href=\"([^\"]+)\"[^>]*data-zoom").matcher(gal);
            while (gm.find()) d.images.add(gm.group(1));
            if (d.images.isEmpty()) {
                Matcher im = Pattern.compile("<img[^>]+src=\"([^\"]+)\"").matcher(gal);
                while (im.find()) d.images.add(im.group(1));
            }
        }
        d.downloadUrl = first(Pattern.compile("href=\"(/w/\\d+/download)\""), html, 1);
        if (d.downloadUrl.isEmpty()) d.downloadUrl = null;
        d.fileSize = clean(first(Pattern.compile("下载\\s*<small[^>]*>(.*?)</small>"), html, 1));
        d.isCity = d.downloadUrl == null;
        Matcher bm = Pattern.compile("(?s)<div class=\"ws-bld\">(.*?)</div>").matcher(html);
        while (bm.find()) {
            String b = bm.group(1);
            BldInfo bi = new BldInfo();
            bi.name = clean(first(Pattern.compile("(?s)<b[^>]*>(.*?)</b>"), b, 1));
            bi.place = clean(first(Pattern.compile("(?s)<small class=\"ws-place\">(.*?)</small>"), b, 1));
            bi.model = clean(first(Pattern.compile("(?s)<small class=\"ws-model\">(.*?)</small>"), b, 1));
            bi.code = clean(first(Pattern.compile("(?s)<code>(.*?)</code>"), b, 1));
            bi.spec = clean(first(Pattern.compile("(?s)<small class=\"muted\">(.*?)</small>"), b, 1));
            d.buildings.add(bi);
        }
        return d;
    }
}