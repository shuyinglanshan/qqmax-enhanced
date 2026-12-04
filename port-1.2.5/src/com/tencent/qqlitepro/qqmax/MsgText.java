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
        return sb.toString();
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
