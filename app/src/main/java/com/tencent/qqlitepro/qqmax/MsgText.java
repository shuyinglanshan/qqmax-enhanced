package com.tencent.qqlitepro.qqmax;

import java.util.List;

/**
 * Text extraction from a host MsgRecord (M2.6-sync shared helper
 * for RepeatSend and LocalFavs).
 *
 * A record's content lives in its `elements` list; each element
 * dispatches on elementType (host MsgElement convention, the same
 * one the module's own code uses): 1 = text (TextElement.content),
 * 2 = picture, 3 = file, 4 = PTT voice, 5 = video, 8 = face.
 * extractText returns the concatenated text of the text elements
 * ("" when the message carries no text); describe() returns a
 * one-line human summary, falling back to bracketed type labels
 * so non-text messages still get a meaningful line.
 */
public final class MsgText {
    private MsgText() {}

    /**
     * 「➕1 复读」专用：抽取可复读的内容。
     *
     * ===== 为什么要单独一个方法 =====
     *
     * extractText 只认 elementType==1（纯文本），
     * 所以纯表情消息、文本+表情混合消息都拿不到内容，
     * ➕1复读 会直接报「这条消息没有可复读的文字」。
     *
     * 这里按元素逐个还原，做到「是什么就复读什么」：
     *
     *   textElement.content  → 原样保留（已含 \x14 表情码，
     *                    复读要的是**一模一样**的文本，
     *                    不能在这里把表情换成 [表情]）
     *   faceElement           → QQ 系统表情的本地 id（faceIndex），
     *                    还原成 \x14{id}\x14 编码塞进文本，
     *                    这样发出去和原消息完全一致
     *   marketFaceElement     → 动态/商城表情，没有文本表示，
     *                    按不支持处理（复读成名字会变成一串乱码）
     *   其他（图片/文件/语音/视频）→ 无法用文本复读，
     *                    返回 null 让调用方提示不支持
     *
     * ===== 为什么不按 elementType 分支 =====
     *
     * 宿主 elementType 编号在不同 QQ 版本间并不稳定
     * （本项目 SettingsInjector 里已记录实测差异：
     *   11 = marketFaceElement 动态表情、19 = 录音、21 = 表情气泡…），
     * 按编号判类型会把表情消息误判成「不支持」。
     * 因此这里与 SettingsInjector 保持一致：**先按字段名识别**，
     * elementType 只在字段全空时做兜底。
     *
     * @return 可复读的文本；消息含不可复读元素时返回 null
     */
    public static String extractRepeatable(Object record) {
        if (record == null) {
            return null;
        }
        try {
            Object elements = Refl.getField(record, "elements");
            if (!(elements instanceof List)) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            boolean hasContent = false;
            for (Object el : (List<?>) elements) {
                if (el == null) {
                    continue;
                }
                /* ---- 1) 文本：字段名优先 ---- */
                Object textEl = Refl.getField(el, "textElement");
                if (textEl != null) {
                    String content = Refl.getString(textEl, "content");
                    if (content != null) {
                        sb.append(content);
                        hasContent = true;
                    }
                    continue;
                }
                /* ---- 2) 系统表情：还原成 \x14{id}\x14 ---- */
                Object faceEl = Refl.getField(el, "faceElement");
                if (faceEl != null) {
                    int faceId = Refl.getInt(faceEl, "faceIndex", 0);
                    if (faceId <= 0) {
                        faceId = Refl.getInt(faceEl, "faceId", 0);
                    }
                    if (faceId > 0) {
                        sb.append('\u0014');
                        sb.append(faceId);
                        sb.append('\u0014');
                        hasContent = true;
                    }
                    continue;
                }
                /* ---- 3) 动态/商城表情：文本通道无法还原 ---- */
                if (Refl.getField(el, "marketFaceElement") != null) {
                    return null;
                }
                /*
                 * ---- 4) 兜底：字段都没取到，才看 elementType ----
                 * 1 = 文本（理论上上面已命中），其余一律判不支持。
                 */
                int type = Refl.getInt(el, "elementType", 0);
                if (type != 1) {
                    /*
                     * 图片/文件/语音/视频：文本通道无法复读。
                     * 返回 null，由调用方给出明确提示。
                     */
                    return null;
                }
            }
            return hasContent ? sb.toString() : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * 「有没有实际内容」的判断，供 ➕1复读 使用。
     *
     * 不能直接用 String.trim().isEmpty()：QQ 表情编码是
     * {@code \x14 + id + \x14}，其中 \x14 的码点 20 小于空格 32，
     * trim() 会把它当空白剥掉 —— 纯表情消息会被误判成空消息。
     *
     * 这里只剥掉真正的空白与表情标记，剩下的算有效内容。
     */
    public static boolean hasRepeatableContent(String s) {
        if (s == null) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\u0014' || c <= ' ') {
                continue;
            }
            return true;
        }
        return false;
    }

    public static String extractText(Object record) {
        if (record == null) return "";
        StringBuilder sb = new StringBuilder();
        Object elements = Refl.getField(record, "elements");
        if (elements instanceof List) {
            for (Object el : (List<?>) elements) {
                if (el == null) continue;
                if (Refl.getInt(el, "elementType", 0) != 1) continue;
                Object textEl = Refl.getField(el, "textElement");
                if (textEl == null) continue;
                String content = Refl.getString(textEl, "content");
                if (content != null) sb.append(content);
            }
        }
        /*
         * 系统表情在文本里是 \x14 + 3 位数字 + \x14 的编码，
         * 直接返回会把裸控制字符带给 UI / 日志。
         * 这里统一走 EmojiCodec 转成可读文本：
         *   · 能取到系统表情资源 → 有对应 Span（这里只要文本，取占位符）
         *   · 资源没就绪 → Twemoji 码点或 [表情]
         *   · 零宽字符 → 剥离
         */
        return com.tencent.qqlitepro.qqmax.EmojiCodec.toPlainText(sb.toString());
    }

    /** One-line summary: the text itself when present, else a
     *  bracketed label per element type ("[图片]" etc.). */
    public static String describe(Object record) {
        String text = extractText(record);
        if (text.length() > 0) return text;
        if (record == null) return "[消息]";
        Object elements = Refl.getField(record, "elements");
        if (elements instanceof List) {
            StringBuilder sb = new StringBuilder();
            for (Object el : (List<?>) elements) {
                if (el == null) continue;
                switch (Refl.getInt(el, "elementType", 0)) {
                    case 2: sb.append("[图片]"); break;
                    case 3: {
                        Object fileEl = Refl.getField(el, "fileElement");
                        String name = fileEl == null ? null
                                : Refl.getString(fileEl, "fileName");
                        sb.append("[文件");
                        if (name != null && name.length() > 0) {
                            sb.append(" ").append(name);
                        }
                        sb.append("]");
                        break;
                    }
                    case 4: sb.append("[语音]"); break;
                    case 5: sb.append("[视频]"); break;
                    case 8: sb.append("[表情]"); break;
                    default: break;
                }
            }
            if (sb.length() > 0) return sb.toString();
        }
        return "[消息]";
    }

    /** Sender display name for a record: group card, then nick,
     *  then the raw sender uid. Never empty when any exists. */
    public static String senderName(Object record) {
        if (record == null) return "";
        String[] fields = {"sendMemberName", "sendNickName",
                "senderNick", "senderUid"};
        for (String f : fields) {
            String v = Refl.getString(record, f);
            if (v != null && v.length() > 0) return v;
        }
        return "";
    }
}
