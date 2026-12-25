package ca.noban.metropolis.workshop;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

/** 极简文件共享 Provider：把应用缓存里的模型文件以 content:// 授权给 MT、文件管理器等外部应用打开。 */
public class FileShareProvider extends ContentProvider {
    public static final String AUTHORITY = "ca.noban.metropolis.workshop.files";

    public static Uri uriFor(File f) {
        return Uri.parse("content://" + AUTHORITY + "/" + Uri.encode(f.getAbsolutePath()));
    }

    private File resolve(Uri uri) throws FileNotFoundException {
        String p = uri.getLastPathSegment();
        if (p == null) throw new FileNotFoundException("bad uri");
        File f = new File(p);
        try {
            String path = f.getCanonicalPath();
            String[] roots = new String[0];
            if (getContext() != null) {
                java.util.List<String> r = new java.util.ArrayList<String>();
                if (getContext().getCacheDir() != null) r.add(getContext().getCacheDir().getCanonicalPath());
                if (getContext().getExternalCacheDir() != null) r.add(getContext().getExternalCacheDir().getCanonicalPath());
                if (getContext().getExternalFilesDir(null) != null) r.add(getContext().getExternalFilesDir(null).getCanonicalPath());
                roots = r.toArray(new String[0]);
            }
            boolean ok = false;
            for (String root : roots) {
                if (path.equals(root) || path.startsWith(root + "/")) { ok = true; break; }
            }
            if (!ok) throw new FileNotFoundException("not allowed");
        } catch (FileNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new FileNotFoundException("bad path");
        }
        if (!f.isFile()) throw new FileNotFoundException("no file");
        return f;
    }

    @Override public boolean onCreate() { return true; }

    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File f = resolve(uri);
        return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        try {
            File f = resolve(uri);
            String[] cols = projection != null ? projection : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
            MatrixCursor c = new MatrixCursor(cols);
            Object[] row = new Object[cols.length];
            for (int i = 0; i < cols.length; i++) {
                if (OpenableColumns.DISPLAY_NAME.equals(cols[i])) row[i] = f.getName();
                else if (OpenableColumns.SIZE.equals(cols[i])) row[i] = f.length();
                else row[i] = null;
            }
            c.addRow(row);
            return c;
        } catch (Exception e) {
            return null;
        }
    }

    @Override public String getType(Uri uri) {
        try {
            String n = resolve(uri).getName().toLowerCase();
            if (n.endsWith(".glb")) return "model/gltf-binary";
            if (n.endsWith(".zip")) return "application/zip";
            if (n.endsWith(".apk")) return "application/vnd.android.package-archive";
            return "application/octet-stream";
        } catch (Exception e) { return "*/*"; }
    }

    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { return 0; }
}
