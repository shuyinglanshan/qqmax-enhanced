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
    /** filesDir/update */
    private static final String SEGMENT = "update";
    /** getExternalFilesDir()/update */
    private static final String SEGMENT_EXT = "extupdate";

    private File updateDir() {
        // 注意：getContext() 在 Xposed 注入宿主进程时指向宿主 Context，
        // 但本 Provider 由模块自己的进程/包提供，getContext() 即模块自身。
        return new File(getContext().getFilesDir(), SEGMENT);
    }

    /** getExternalFilesDir()/update（下载逻辑的第二级回退） */
    private File updateDirExt() {
        File ext = getContext().getExternalFilesDir(null);
        return ext == null ? null : new File(ext, SEGMENT);
    }

    /**
     * 把私有文件转成可对外授权的 content:// URI。
     *
     * 支持两个根目录（与下载逻辑的三级回退对应）：
     *   filesDir/update            → content://.../update/<name>
     *   getExternalFilesDir/update  → content://.../extupdate/<name>
     *
     * 第三个回退（Storage.dir 的公共目录）不在私有范围内，
     * 无法通过 FileProvider 提供，此时抛异常让调用方走 file:// 兜底。
     *
     * @throws IllegalArgumentException 文件不在受支持的私有 update 目录下
     */
    public static Uri uriFor(File file) {
        if (file == null) {
            throw new IllegalArgumentException("file == null");
        }
        String name = file.getName();
        if (name.contains("/") || name.contains("..")) {
            throw new IllegalArgumentException("非法文件名: " + name);
        }
        String seg = segmentOf(file);
        if (seg == null) {
            throw new IllegalArgumentException("不在 FileProvider 支持的目录内: " + file);
        }
        return Uri.parse("content://" + AUTHORITY + "/" + seg + "/" + name);
    }

    /** 判断文件属于哪个根，返回对应路径段；不在任何根下返回 null */
    private static String segmentOf(File file) {
        try {
            String path = file.getCanonicalPath();
            android.content.Context c = com.tencent.qqlitepro.util.Ctx.get();
            if (c != null) {
                File internal = new File(c.getFilesDir(), SEGMENT);
                if (path.startsWith(internal.getCanonicalPath() + File.separator)) {
                    return SEGMENT;
                }
                File ext = c.getExternalFilesDir(null);
                if (ext != null) {
                    File e2 = new File(ext, SEGMENT);
                    if (path.startsWith(e2.getCanonicalPath() + File.separator)) {
                        return SEGMENT_EXT;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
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
            if (seg == null || seg.size() != 2) {
                return null;
            }
            String which = seg.get(0);
            if (!SEGMENT.equals(which) && !SEGMENT_EXT.equals(which)) {
                return null;
            }
            String name = seg.get(1);
            if (name == null || name.isEmpty()
                    || name.contains("/") || name.contains("..")) {
                return null;
            }
            File dir = SEGMENT_EXT.equals(which) ? updateDirExt() : updateDir();
            if (dir == null) {
                return null;
            }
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
