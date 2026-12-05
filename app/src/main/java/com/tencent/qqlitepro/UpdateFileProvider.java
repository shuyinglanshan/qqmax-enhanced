package com.tencent.qqlitepro;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

/**
 * 最小化 FileProvider（仅用于把更新包 APK 交给系统安装器）。
 *
 * ================== 为什么不用 androidx.core.FileProvider ==================
 *
 * bug #7 的修复原本用了 androidx.core.content.FileProvider，
 * 但那会给模块引入 androidx.core 依赖。
 * 本模块是 Xposed 模块，UI 全部用原生 View 手写（不用任何 AndroidX 控件），
 * 为一个 FileProvider 引入整条 androidx.core 并不划算，
 * 因此这里按 FileProvider 的最小必要语义自己实现：
 *
 *   - 只暴露 **应用私有 filesDir 下的 update/ 目录**（白名单校验，
 *     防止被外部用 ../ 穿越读到其它私有文件）；
 *   - 实现 openFile / query（安装器会读 DISPLAY_NAME 和 SIZE）；
 *   - 不支持写入（安装器只需要读）。
 *
 * 安全性：
 *   exported=false + grantUriPermissions=true，
 *   只有拿到我们显式授权的 URI 的进程（系统安装器）才可读。
 *
 * URI 形式：content://com.tencent.qqlitepro.fileprovider/update/<文件名>
 */
public class UpdateFileProvider extends ContentProvider {

    public static final String AUTHORITY = "com.tencent.qqlitepro.fileprovider";
    /** 与 file_paths 等价的逻辑目录名 */
    private static final String SEGMENT = "update";

    private File updateDir() {
        // 注意：getContext() 在 Xposed 注入宿主进程时指向宿主 Context，
        // 但本 Provider 由模块自己的进程/包提供，getContext() 即模块自身。
        return new File(getContext().getFilesDir(), "update");
    }

    /**
     * 把私有文件转成可对外授权的 content:// URI。
     *
     * @throws IllegalArgumentException 文件不在 update 目录下
     */
    public static Uri uriFor(File file) {
        if (file == null) {
            throw new IllegalArgumentException("file == null");
        }
        String name = file.getName();
        if (name.contains("/") || name.contains("..")) {
            throw new IllegalArgumentException("非法文件名: " + name);
        }
        return Uri.parse("content://" + AUTHORITY + "/" + SEGMENT + "/" + name);
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public String getType(Uri uri) {
        return "application/vnd.android.package-archive";
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File f = resolve(uri);
        if (f == null || !f.isFile()) {
            throw new FileNotFoundException("不存在或越界: " + uri);
        }
        // 安装器只读；忽略请求的 mode，统一以只读打开
        return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        File f = resolve(uri);
        if (f == null || !f.isFile()) {
            return null;
        }
        // 安装器会读这两列来显示文件名/大小
        String[] cols = projection != null ? projection
                : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor c = new MatrixCursor(cols, 1);
        Object[] row = new Object[cols.length];
        for (int i = 0; i < cols.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(cols[i])) {
                row[i] = f.getName();
            } else if (OpenableColumns.SIZE.equals(cols[i])) {
                row[i] = f.length();
            } else {
                row[i] = null;
            }
        }
        c.addRow(row);
        return c;
    }

    /**
     * 解析并**严格校验** URI 指向的文件必须在 update 目录内。
     *
     * 关键：用 getCanonicalPath 比对，防止
     *   update/../../databases/xxx 这类穿越。
     */
    private File resolve(Uri uri) {
        try {
            if (uri == null) {
                return null;
            }
            java.util.List<String> seg = uri.getPathSegments();
            if (seg == null || seg.size() != 2 || !SEGMENT.equals(seg.get(0))) {
                return null;
            }
            String name = seg.get(1);
            if (name == null || name.isEmpty()
                    || name.contains("/") || name.contains("..")) {
                return null;
            }
            File dir = updateDir();
            File target = new File(dir, name);
            String base = dir.getCanonicalPath();
            String path = target.getCanonicalPath();
            if (!path.startsWith(base + File.separator)) {
                return null;   // 越界
            }
            return target;
        } catch (Throwable t) {
            return null;
        }
    }

    /* ---- 不支持写入 ---- */

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
