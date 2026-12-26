package ca.noban.metropolis.workshop;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 轻量网络层：GET / multipart POST，自动管理 Cookie 与重定向。 */
public class Net {
    public static final String BASE = "https://noban.ca";
    public static final String UA = "MetropolisWorkshopApp/1.2 (Android)";

    static {
        CookieHandler.setDefault(new CookieManager(null, CookiePolicy.ACCEPT_ALL));
    }

    public static class Resp {
        public int code;
        public String url;
        public String body;
    }

    public static class Part {
        public String field, filename, mime;
        public byte[] data;
        public Part(String field, String filename, String mime, byte[] data) {
            this.field = field; this.filename = filename; this.mime = mime; this.data = data;
        }
    }

    public static Resp get(String url) throws IOException {
        return request("GET", url, null, null);
    }

    public static String getText(String url) throws IOException {
        Resp r = get(url);
        if (r.code >= 400) throw new IOException("HTTP " + r.code);
        return r.body == null ? "" : r.body;
    }

    public static Resp postForm(String url, Map<String, String> fields) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : fields.entrySet()) {
            if (sb.length() > 0) sb.append('&');
            sb.append(java.net.URLEncoder.encode(e.getKey(), "UTF-8")).append('=')
              .append(java.net.URLEncoder.encode(e.getValue() == null ? "" : e.getValue(), "UTF-8"));
        }
        return request("POST", url, "application/x-www-form-urlencoded; charset=UTF-8", sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static Resp postMultipart(String url, Map<String, String> fields, List<Part> files) throws IOException {
        String boundary = "----MetropolisBoundary" + System.currentTimeMillis();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        StringBuilder head = new StringBuilder();
        for (Map.Entry<String, String> e : fields.entrySet()) {
            head.append("--").append(boundary).append("\r\n");
            head.append("Content-Disposition: form-data; name=\"").append(e.getKey()).append("\"\r\n\r\n");
            head.append(e.getValue() == null ? "" : e.getValue()).append("\r\n");
        }
        out.write(head.toString().getBytes(StandardCharsets.UTF_8));
        for (Part p : files) {
            String ph = "--" + boundary + "\r\n" +
                    "Content-Disposition: form-data; name=\"" + p.field + "\"; filename=\"" + p.filename + "\"\r\n" +
                    "Content-Type: " + p.mime + "\r\n\r\n";
            out.write(ph.getBytes(StandardCharsets.UTF_8));
            out.write(p.data);
            out.write("\r\n".getBytes(StandardCharsets.UTF_8));
        }
        out.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        return request("POST", url, "multipart/form-data; boundary=" + boundary, out.toByteArray());
    }

    private static Resp request(String method, String urlStr, String contentType, byte[] body) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(urlStr).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(15000);
        c.setReadTimeout(60000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", UA);
        c.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9");
        c.setRequestProperty("Accept", "*/*");
        if (contentType != null) c.setRequestProperty("Content-Type", contentType);
        if (body != null) {
            c.setDoOutput(true);
            c.setFixedLengthStreamingMode(body.length);
            OutputStream os = c.getOutputStream();
            os.write(body);
            os.close();
        }
        Resp r = new Resp();
        r.code = c.getResponseCode();
        r.url = c.getURL().toString();
        InputStream is = r.code >= 400 ? c.getErrorStream() : c.getInputStream();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        if (is != null) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
            is.close();
        }
        r.body = new String(bos.toByteArray(), StandardCharsets.UTF_8);
        c.disconnect();
        return r;
    }

    /** 下载二进制内容（跟随重定向），用于资产包 zip。 */
    public static byte[] getBytes(String urlStr) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(urlStr).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(90000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", UA);
        int code = c.getResponseCode();
        if (code >= 400) {
            c.disconnect();
            throw new IOException("HTTP " + code);
        }
        byte[] data = readAll(c.getInputStream());
        c.disconnect();
        return data;
    }

    public static byte[] readAll(InputStream is) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
        is.close();
        return bos.toByteArray();
    }

    public static File downloadToCache(String urlStr, String filename) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(urlStr).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(60000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", UA);
        int code = c.getResponseCode();
        if (code >= 400) throw new IOException("HTTP " + code);
        String cd = c.getHeaderField("Content-Disposition");
        if (cd != null && cd.contains("filename=")) {
            String fn = cd.substring(cd.indexOf("filename=") + 9).replace("\"", "").trim();
            if (fn.length() > 0) filename = fn;
        }
        InputStream is = c.getInputStream();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
        is.close();
        c.disconnect();
        return null;
    }

    public static String md5(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] d = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(s.hashCode());
        }
    }
}