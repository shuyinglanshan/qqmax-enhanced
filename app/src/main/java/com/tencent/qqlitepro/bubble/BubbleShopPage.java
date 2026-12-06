package com.tencent.qqlitepro.bubble;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.tencent.qqlitepro.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 气泡商店（在线）。
 *
 * 数据来源：{@link BubbleShopApi}，服务端 24834 个主题包。
 *
 * ============ 版面规格：与「原版设置界面」逐项对齐 ============
 *
 * 基准是 SettingsInjector.navRow：
 *   标题 16sp / 副标题 12sp / 箭头 22sp / 内边距 20dp × 16dp
 *
 * 本页面使用同一套：
 *   标题栏 16sp + 右「关闭」13sp
 *   卡片主标题 14sp + 副标题 11sp（比 navRow 略小，因为卡片含缩略图）
 *   区块标题 12sp HINT（与 navRow 的副标题同字号）
 *
 * 之所以不直接用 16/12：卡片里要放 44dp 缩略图 + 2 行文字 + 按钮，
 * 160dp 宽的屏上 16sp 会挤到换行。缩小 2sp 换取可读性的同时，
 * 字号阶梯（12/13/14/16）与原版保持一致。
 *
 * ============ 交互（按文档第八章「搜索 UI 的坑」） ============
 *
 *  - 新搜索必须把 page 重置为 1
 *  - 关键词 URL 编码（BubbleShopApi 内部已处理）
 *  - 无结果给出明确提示 + 推荐热词，不显示空白
 *  - 空关键词不静默加载全量，提示「请输入关键词」
 *  - 搜索有 400ms 防抖
 *  - 下载失败要提示，429 按 retryAfter 等待
 */
public final class BubbleShopPage {

    /* 与原版一致的色板 */
    private static final int C_BG = 0xFF111316;
    private static final int C_CARD = 0xFF212526;
    private static final int C_TITLE = 0xFFF2F3F5;
    private static final int C_SUB = 0xFF9AA0A6;
    private static final int C_HINT = 0xFF8A8F98;
    private static final int C_ACCENT = 0xFF3B7CFF;
    private static final int C_OK = 0xFF4CAF50;
    private static final int C_WARN = 0xFFFF5A5F;
    private static final int C_PLACEHOLDER = 0xFF2A2D31;

    private static final int PAGE_SIZE = 20;

    private BubbleShopPage() {
    }

    /** 打开商店。onInstalled 在成功导入主题后回调（用于刷新气泡页）。 */
    public static void show(final Context ctx, final Runnable onInstalled) {
        final Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(1);
        dialog.setCanceledOnTouchOutside(true);

        final LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(C_BG);
        root.setPadding(dp(ctx, 4), dp(ctx, 4), dp(ctx, 4), dp(ctx, 4));

        /* ---------- 标题栏（无返回箭头，与原版一致） ---------- */
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(ctx, 20), dp(ctx, 14), dp(ctx, 12), dp(ctx, 10));

        TextView title = new TextView(ctx);
        title.setText("气泡商店");
        title.setTextColor(C_TITLE);
        title.setTextSize(16f);
        bar.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView close = new TextView(ctx);
        close.setText("关闭");
        close.setTextColor(C_ACCENT);
        close.setTextSize(13f);
        close.setGravity(Gravity.CENTER);
        close.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
        close.setClickable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    dialog.dismiss();
                } catch (Throwable ignored) {
                }
            }
        });
        bar.addView(close);
        root.addView(bar);

        /* ---------- 搜索区 ---------- */
        final Loader[] loaderRef = new Loader[1];
        root.addView(buildSearchRow(ctx, new SearchCallback() {
            @Override
            public void onSearch(String q) {
                if (loaderRef[0] != null) loaderRef[0].doSearch(q);
            }
        }));

        /* ---------- 内容（滚动） ---------- */
        final ScrollView sv = new ScrollView(ctx);
        sv.setFillViewport(true);
        final LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(ctx, 12), 0, dp(ctx, 12), dp(ctx, 12));
        sv.addView(body, new FrameLayout.LayoutParams(-1, -2));
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        /* ---------- 底部分页栏（固定，不随内容滚动） ---------- */
        final LinearLayout pager = new LinearLayout(ctx);
        pager.setOrientation(LinearLayout.HORIZONTAL);
        pager.setGravity(Gravity.CENTER_VERTICAL);
        pager.setPadding(dp(ctx, 12), dp(ctx, 6), dp(ctx, 12), dp(ctx, 6));
        pager.setVisibility(LinearLayout.GONE);
        root.addView(pager, new LinearLayout.LayoutParams(-1, -2));

        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            WindowManager.LayoutParams a = dialog.getWindow().getAttributes();
            a.width = ViewGroup.LayoutParams.MATCH_PARENT;
            a.height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setAttributes(a);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(C_BG));
        }
        dialog.show();

        /* 首次加载 */
        loaderRef[0] = new Loader(ctx, body, dialog, onInstalled, sv, pager);
        loaderRef[0].loadFirstPage();
    }

    /* ==================== 搜索栏 ==================== */

    /** 搜索回调 */
    private interface SearchCallback {
        void onSearch(String q);
    }

    /**
     * 搜索栏。
     *
     * 按文档「搜索 UI 的坑」：
     *  - 输入 400ms 防抖（避免每敲一个字发一次请求）
     *  - 回车立即搜索
     *  - 点「搜索」按钮立即搜索
     *  - 空关键词不静默加载全量，提示「请输入关键词」
     */
    private static View buildSearchRow(final Context ctx, final SearchCallback cb) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(ctx, 20), 0, dp(ctx, 20), dp(ctx, 8));

        final EditText input = new EditText(ctx);
        input.setHint("搜索：名称 / 标签");
        input.setHintTextColor(C_HINT);
        input.setTextColor(C_TITLE);
        input.setTextSize(13f);
        input.setSingleLine(true);
        input.setPadding(dp(ctx, 10), dp(ctx, 7), dp(ctx, 10), dp(ctx, 7));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(C_CARD);
        bg.setCornerRadius(dp(ctx, 9));
        input.setBackground(bg);
        row.addView(input, new LinearLayout.LayoutParams(0, -2, 1f));

        /* 防抖：每次输入取消上一个定时任务 */
        final Runnable[] pending = new Runnable[1];
        final android.os.Handler h =
                new android.os.Handler(android.os.Looper.getMainLooper());

        input.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(final android.text.Editable e) {
                if (pending[0] != null) h.removeCallbacks(pending[0]);
                pending[0] = new Runnable() {
                    @Override
                    public void run() {
                        String q = e.toString().trim();
                        if (q.isEmpty()) return;   // 清空不触发，避免加载全量
                        cb.onSearch(q);
                    }
                };
                h.postDelayed(pending[0], 400L);
            }
        });

        input.setOnEditorActionListener(
                new TextView.OnEditorActionListener() {
                    @Override
                    public boolean onEditorAction(TextView v, int actionId,
                                                  android.view.KeyEvent ev) {
                        String q = input.getText().toString().trim();
                        if (q.isEmpty()) {
                            toast(ctx, "请输入关键词");
                            return true;
                        }
                        if (pending[0] != null) h.removeCallbacks(pending[0]);
                        cb.onSearch(q);
                        return true;
                    }
                });

        final TextView go = new TextView(ctx);
        go.setText("搜索");
        go.setTextColor(C_ACCENT);
        go.setTextSize(13f);
        go.setGravity(Gravity.CENTER);
        go.setPadding(dp(ctx, 10), dp(ctx, 7), dp(ctx, 10), dp(ctx, 7));
        go.setClickable(true);
        go.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String q = input.getText().toString().trim();
                if (q.isEmpty()) {
                    // 文档要求：空关键词要提示，不要静默加载全量
                    toast(ctx, "请输入关键词");
                    return;
                }
                if (pending[0] != null) h.removeCallbacks(pending[0]);
                cb.onSearch(q);
            }
        });
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-2, -2);
        glp.leftMargin = dp(ctx, 6);
        row.addView(go, glp);
        return row;
    }


    /* ==================== 加载器（持有一页状态） ==================== */

    private static final class Loader {
        private final Context ctx;
        private final LinearLayout body;
        private final Dialog dialog;
        private final Runnable onInstalled;
        private final ScrollView sv;
        /** 底部分页栏（固定，不随内容滚动） */
        private final LinearLayout pager;

        /** 当前页（新搜索重置为 1） */
        private int page = 1;
        private String query = "";
        private int total = 0;
        private int pages = 0;
        private boolean loading = false;

        Loader(Context ctx, LinearLayout body, Dialog dialog,
               Runnable onInstalled, ScrollView sv, LinearLayout pager) {
            this.ctx = ctx;
            this.body = body;
            this.dialog = dialog;
            this.onInstalled = onInstalled;
            this.sv = sv;
            this.pager = pager;
        }

        void loadFirstPage() {
            page = 1;
            load(true);
        }

        /**
         * 执行搜索。
         *
         * 关键：**必须把 page 重置为 1**，
         * 否则在第 5 页搜索会从第 5 页开始查，容易得到空页（文档明确列为常见坑）。
         */
        void doSearch(String q) {
            this.query = q == null ? "" : q.trim();
            this.page = 1;
            load(true);
        }

        void loadMore() {
            if (loading || page >= pages) return;
            page++;
            load(false);
        }

        /** @param reset true = 清空当前列表重新渲染 */
        void load(final boolean reset) {
            if (loading) return;
            loading = true;
            if (reset) {
                body.removeAllViews();
                body.addView(hint(ctx, "加载中…"));
                sv.scrollTo(0, 0);
            }
            new Thread(new Runnable() {
                @Override
                public void run() {
                    final BubbleShopApi.Page p;
                    final String err;
                    try {
                        p = BubbleShopApi.list(query, page, PAGE_SIZE);
                        err = null;
                    } catch (final BubbleShopApi.ApiException e) {
                        post(new Runnable() {
                            @Override
                            public void run() {
                                loading = false;
                                if (reset) {
                                    body.removeAllViews();
                                    body.addView(hint(ctx, "加载失败：" + e.getMessage()));
                                    body.addView(retryButton(reset));
                                }
                                toast(ctx, e.getMessage());
                            }
                        });
                        return;
                    } catch (final Throwable t) {
                        post(new Runnable() {
                            @Override
                            public void run() {
                                loading = false;
                                if (reset) {
                                    body.removeAllViews();
                                    body.addView(hint(ctx, "加载失败：" + t));
                                    body.addView(retryButton(reset));
                                }
                            }
                        });
                        return;
                    }
                    post(new Runnable() {
                        @Override
                        public void run() {
                            loading = false;
                            total = p.total;
                            pages = p.pages;
                            render(p, reset);
                        }
                    });
                }
            }, "bubble-shop").start();
        }

        private void render(BubbleShopApi.Page p, boolean reset) {
            if (reset) {
                body.removeAllViews();

                /* 结果概览（原版 12sp HINT） */
                String head;
                if (query.isEmpty()) {
                    head = "共 " + p.total + " 款气泡";
                } else {
                    head = "「" + query + "」命中 " + p.total + " 个";
                }
                body.addView(hint(ctx, head));
            }

            if (p.items.isEmpty()) {
                body.addView(hint(ctx, query.isEmpty()
                        ? "暂时没有数据，请稍后重试"
                        : "没有找到「" + query + "」相关气泡"));
                /* 按文档要求：无结果时给推荐热词 */
                body.addView(hint(ctx, "试试这些热词："));
                body.addView(hotTagsRow());
                return;
            }

            for (BubbleShopApi.Item it : p.items) {
                body.addView(card(it));
            }

            /* 底部分页栏 */
            renderPager();
        }

        /**
         * 渲染底部分页栏：◀ 上一页  ·  第 N / M 页  ·  下一页 ▶
         *
         * 固定在页面底部（不在 ScrollView 内），
         * 翻页时只重载列表，不改变滚动容器结构。
         */
        private void renderPager() {
            pager.removeAllViews();
            if (pages <= 1) {
                pager.setVisibility(LinearLayout.GONE);
                return;
            }
            pager.setVisibility(LinearLayout.VISIBLE);

            TextView prev = pagerButton("◀ 上一页", page > 1);
            prev.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (page > 1 && !loading) {
                        page--;
                        load(true);
                    }
                }
            });
            pager.addView(prev, new LinearLayout.LayoutParams(0, -2, 1f));

            TextView info = new TextView(ctx);
            info.setText(page + " / " + pages);
            info.setTextSize(12f);
            info.setTextColor(C_SUB);
            info.setGravity(Gravity.CENTER);
            pager.addView(info);

            TextView next = pagerButton("下一页 ▶", page < pages);
            next.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (page < pages && !loading) {
                        page++;
                        load(true);
                    }
                }
            });
            pager.addView(next, new LinearLayout.LayoutParams(0, -2, 1f));
        }

        /** 分页按钮：不可用时置灰且不响应点击 */
        private TextView pagerButton(String text, boolean enabled) {
            TextView t = new TextView(ctx);
            t.setText(text);
            t.setTextSize(13f);
            t.setTextColor(enabled ? C_ACCENT : C_HINT);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, dp(ctx, 8), 0, dp(ctx, 8));
            t.setEnabled(enabled);
            return t;
        }

        private View retryButton(final boolean reset) {
            TextView t = new TextView(ctx);
            t.setText("重试");
            t.setTextSize(13f);
            t.setTextColor(C_ACCENT);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, dp(ctx, 10), 0, dp(ctx, 10));
            t.setClickable(true);
            t.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    load(true);
                }
            });
            return t;
        }

        /* ---------- 热词条 ---------- */

        private View hotTagsRow() {
            LinearLayout box = new LinearLayout(ctx);
            box.setOrientation(LinearLayout.VERTICAL);
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        final List<String[]> tags = BubbleShopApi.hotTags(12);
                        post(new Runnable() {
                            @Override
                            public void run() {
                                fillTags(box, tags);
                            }
                        });
                    } catch (Throwable ignored) {
                    }
                }
            }, "bubble-tags").start();
            return box;
        }

        private void fillTags(LinearLayout box, List<String[]> tags) {
            LinearLayout line = null;
            for (int i = 0; i < tags.size(); i++) {
                if (i % 3 == 0) {
                    line = new LinearLayout(ctx);
                    line.setOrientation(LinearLayout.HORIZONTAL);
                    line.setPadding(0, dp(ctx, 4), 0, 0);
                    box.addView(line);
                }
                final String tag = tags.get(i)[0];
                TextView chip = new TextView(ctx);
                chip.setText(tag);
                chip.setTextSize(12f);
                chip.setTextColor(C_ACCENT);
                chip.setGravity(Gravity.CENTER);
                chip.setPadding(dp(ctx, 8), dp(ctx, 5), dp(ctx, 8), dp(ctx, 5));
                GradientDrawable b = new GradientDrawable();
                b.setColor(0x223B7CFF);
                b.setCornerRadius(dp(ctx, 8));
                chip.setBackground(b);
                chip.setClickable(true);
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        query = tag;
                        loadFirstPage();
                    }
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
                lp.rightMargin = dp(ctx, 5);
                line.addView(chip, lp);
            }
        }

        /* ---------- 单个主题卡片 ---------- */

        private View card(final BubbleShopApi.Item it) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(C_CARD);
            bg.setCornerRadius(dp(ctx, 12));
            row.setBackground(bg);
            row.setPadding(dp(ctx, 10), dp(ctx, 10), dp(ctx, 10), dp(ctx, 10));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(ctx, 6);
            row.setLayoutParams(lp);

            /* 缩略图 44dp（与原版卡片尺寸一致） */
            final ImageView iv = new ImageView(ctx);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            GradientDrawable ph = new GradientDrawable();
            ph.setColor(C_PLACEHOLDER);
            ph.setCornerRadius(dp(ctx, 8));
            iv.setBackground(ph);
            row.addView(iv, new LinearLayout.LayoutParams(dp(ctx, 44), dp(ctx, 44)));

            String full = it.fullThumb();
            if (full != null) {
                loadThumb(iv, full, it.id);
            }

            /* 文字区 */
            LinearLayout mid = new LinearLayout(ctx);
            mid.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, -2, 1f);
            mlp.leftMargin = dp(ctx, 8);
            row.addView(mid, mlp);

            TextView name = new TextView(ctx);
            name.setText(it.name);
            name.setTextColor(C_TITLE);
            name.setTextSize(14f);
            name.setSingleLine(true);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            mid.addView(name);

            /* 标签前 3 个 + 大小 */
            StringBuilder sub = new StringBuilder();
            for (int i = 0; i < Math.min(3, it.tags.size()); i++) {
                if (sub.length() > 0) sub.append(" · ");
                sub.append(it.tags.get(i));
            }
            String size = it.sizeText();
            if (!size.isEmpty()) {
                if (sub.length() > 0) sub.append("  ");
                sub.append(size);
            }
            if (sub.length() == 0) sub.append(it.downloadCount + " 次下载");
            TextView subTv = new TextView(ctx);
            subTv.setText(sub.toString());
            subTv.setTextColor(C_HINT);
            subTv.setTextSize(11f);
            subTv.setSingleLine(true);
            subTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            mid.addView(subTv);

            /* 下载按钮 */
            TextView dl = new TextView(ctx);
            dl.setText("下载");
            dl.setTextSize(12f);
            dl.setTextColor(C_ACCENT);
            dl.setGravity(Gravity.CENTER);
            dl.setSingleLine(true);
            dl.setPadding(dp(ctx, 9), dp(ctx, 6), dp(ctx, 9), dp(ctx, 6));
            GradientDrawable db = new GradientDrawable();
            db.setColor(0x223B7CFF);
            db.setCornerRadius(dp(ctx, 9));
            dl.setBackground(db);
            dl.setClickable(true);
            final TextView btn = dl;
            dl.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    downloadAndInstall(it, btn);
                }
            });
            row.addView(dl);

            return row;
        }

        /* ---------- 下载并安装 ---------- */

        private void downloadAndInstall(final BubbleShopApi.Item it, final TextView btn) {
            btn.setText("下载中");
            btn.setEnabled(false);
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        final byte[] zip = BubbleShopApi.download(it);
                        /* 落盘到 bubble 根目录，再交给现有的 installZip 流程 */
                        File dir = new File(BubbleStorePage.BUBBLE_ROOT);
                        if (!dir.isDirectory()) dir.mkdirs();
                        String safe = sanitize(it.name);
                        final File f = new File(dir, safe + ".zip");
                        java.io.FileOutputStream fos = new java.io.FileOutputStream(f);
                        fos.write(zip);
                        fos.close();

                        final String themeId = safe;
                        final String err = BubbleTheme.installZip(ctx, themeId, f);
                        post(new Runnable() {
                            @Override
                            public void run() {
                                if (err == null) {
                                    BubbleTheme.setActive(ctx, themeId);
                                    /*
                                     * 再显式 invalidate 一次：setActive 内部已调，
                                     * 但这里是「下载→安装→启用」三连环，
                                     * 装包过程中若有过 getBubble 调用可能又填了缓存，
                                     * 补一次保证下一帧一定是新主题。
                                     */
                                    BubbleTheme.invalidate();
                                    btn.setText("已应用");
                                    btn.setTextColor(C_OK);
                                    /*
                                     * 已渲染的消息不会自动重绘（宿主 ItemDecoration
                                     * 与已绑定 cell 需要重新 bind 才会取新 Drawable）。
                                     * 明确告知用户如何立即看到效果，避免误以为没生效。
                                     */
                                    toast(ctx, "已应用「" + it.name
                                            + "」，返回聊天页即可看到新气泡");
                                    if (onInstalled != null) onInstalled.run();
                                } else {
                                    btn.setText("下载");
                                    btn.setEnabled(true);
                                    toast(ctx, "安装失败：" + err);
                                }
                            }
                        });
                    } catch (final BubbleShopApi.ApiException e) {
                        post(new Runnable() {
                            @Override
                            public void run() {
                                btn.setText("下载");
                                btn.setEnabled(true);
                                toast(ctx, e.getMessage());
                            }
                        });
                    } catch (final Throwable t) {
                        post(new Runnable() {
                            @Override
                            public void run() {
                                btn.setText("下载");
                                btn.setEnabled(true);
                                toast(ctx, "下载失败：" + t);
                            }
                        });
                    }
                }
            }, "bubble-dl").start();
        }

        /* ---------- 缩略图（带内存缓存） ---------- */

        private void loadThumb(final ImageView iv, final String url, final String id) {
            Bitmap cached = ThumbCache.get(id);
            if (cached != null) {
                iv.setImageBitmap(cached);
                return;
            }
            new Thread(new Runnable() {
                @Override
                public void run() {
                    final Bitmap bm = ThumbCache.fetch(id, url);
                    if (bm != null) {
                        post(new Runnable() {
                            @Override
                            public void run() {
                                iv.setImageBitmap(bm);
                            }
                        });
                    }
                }
            }, "bubble-thumb").start();
        }
    }

    /* ==================== 缩略图缓存 ==================== */

    /**
     * 缩略图内存缓存。
     *
     * 服务端已发 Cache-Control: max-age=604800 + ETag，但这里不引 OkHttp，
     * 用 HttpURLConnection 每次仍会建立连接。24834 张图，滚动时反复请求既慢又费流量。
     *
     * 策略：内存 LRU（上限约 200 张）+ 磁盘缓存（filesDir/bubble_thumb）。
     * 磁盘文件名用 id 的 hash，避免非法字符。
     */
    private static final class ThumbCache {
        private static final int MAX_MEM = 200;
        private static final Map<String, Bitmap> MEM =
                new java.util.LinkedHashMap<String, Bitmap>(64, 0.75f, true) {
                    @Override
                    protected boolean removeEldestEntry(Map.Entry<String, Bitmap> e) {
                        return size() > MAX_MEM;
                    }
                };

        static synchronized Bitmap get(String id) {
            return MEM.get(id);
        }

        static Bitmap fetch(String id, String url) {
            Bitmap bm = get(id);
            if (bm != null) return bm;

            /* 磁盘缓存 */
            File cacheDir = diskDir();
            File f = null;
            if (cacheDir != null) {
                f = new File(cacheDir, safeName(id) + ".img");
                if (f.isFile() && f.length() > 0) {
                    bm = BitmapFactory.decodeFile(f.getAbsolutePath());
                    if (bm != null) {
                        synchronized (ThumbCache.class) {
                            MEM.put(id, bm);
                        }
                        return bm;
                    }
                }
            }

            /* 网络 */
            java.net.HttpURLConnection c = null;
            try {
                c = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
                c.setConnectTimeout(10000);
                c.setReadTimeout(15000);
                c.setRequestProperty("User-Agent", "QQMax");
                if (c.getResponseCode() != 200) return null;
                java.io.InputStream is = c.getInputStream();
                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
                is.close();
                final byte[] data = bos.toByteArray();

                /* 采样解码：缩略图原图可能较大，按 44dp 显示只需要很小 */
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(data, 0, data.length, o);
                int sample = 1;
                int target = 160;
                while (o.outWidth / (sample * 2) >= target) sample *= 2;
                o.inJustDecodeBounds = false;
                o.inSampleSize = sample;
                bm = BitmapFactory.decodeByteArray(data, 0, data.length, o);

                if (bm != null) {
                    synchronized (ThumbCache.class) {
                        MEM.put(id, bm);
                    }
                    /* 写磁盘 */
                    if (f != null) {
                        try {
                            java.io.FileOutputStream fos = new java.io.FileOutputStream(f);
                            fos.write(data);
                            fos.close();
                        } catch (Throwable ignored) {
                        }
                    }
                }
                return bm;
            } catch (Throwable t) {
                return null;
            } finally {
                if (c != null) c.disconnect();
            }
        }

        private static File diskDir() {
            try {
                Context c = com.tencent.qqlitepro.util.Ctx.get();
                if (c == null) return null;
                File d = new File(c.getFilesDir(), "bubble_thumb");
                if (!d.isDirectory()) d.mkdirs();
                return d;
            } catch (Throwable t) {
                return null;
            }
        }

        private static String safeName(String id) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < id.length() && sb.length() < 40; i++) {
                char ch = id.charAt(i);
                sb.append(Character.isLetterOrDigit(ch) ? ch : '_');
            }
            return sb.toString();
        }
    }

    /* ==================== 工具 ==================== */

    /** 主题名转安全目录名（保留中文，只过滤非法字符） */
    private static String sanitize(String s) {
        if (s == null || s.isEmpty()) return "bubble_" + System.currentTimeMillis();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length() && sb.length() < 60; i++) {
            char c = s.charAt(i);
            boolean illegal = c == '/' || c == '\\' || c == ':' || c == '*'
                    || c == '?' || c == '"' || c == '<' || c == '>'
                    || c == '|' || c < 0x20 || c == 0x7f;
            sb.append(illegal ? '_' : c);
        }
        String out = sb.toString().trim();
        return out.isEmpty() ? "bubble_" + System.currentTimeMillis() : out;
    }

    /**
     * 统一提示文字：12sp / HINT —— 与 navRow 的副标题同字号。
     * 注意：必须用创建页面时的 Context，不能用 Ctx.get()
     * （后者可能为 null，且 Ctx 是宿主进程上下文，主题不匹配）。
     */
    private static TextView hint(Context ctx, String s) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextColor(C_HINT);
        t.setTextSize(12f);
        t.setLineSpacing(dp(ctx, 2), 1f);
        t.setPadding(0, dp(ctx, 8), 0, dp(ctx, 2));
        return t;
    }

    private static int dp(Context c, float v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    private static void post(Runnable r) {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(r);
    }

    private static void toast(Context c, String s) {
        try {
            android.widget.Toast.makeText(c, s, android.widget.Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }
}
