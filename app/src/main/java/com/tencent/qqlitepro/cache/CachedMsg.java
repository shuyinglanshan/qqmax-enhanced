package com.tencent.qqlitepro.cache;

/* JADX INFO: loaded from: classes.dex */
public class CachedMsg {
    public java.lang.String elementTypes;
    public java.lang.String elementsJson;
    public java.lang.String msgId;
    public int msgType;
    public java.lang.String peerUid;
    public boolean recalled;
    public java.lang.String senderUid;
    public java.lang.String summary;
    public long timestamp;

    /*
     * ===== 消息镜像按 seq 合并 / 历史分块排序 需要的字段 =====
     *
     * 原来只有 msgId（雪花 ID，全局唯一但**不连续**）和
     * timestamp（秒级，同一秒内多条会并列）。
     * 这两者都无法稳定地表达「消息在会话里的先后顺序」，
     * 所以镜像写进文件再读回来时，多条消息的排序会乱。
     *
     * msgSeq 是内核给每个会话内**单调递增**的序号，
     * 正是用来做「按 seq 合并」「历史分块排序」的正确键：
     *   · 同一条消息重复缓存 → msgSeq 相同 → 直接覆盖，不产生重复
     *   · 不同段的镜像合到一起 → 按 msgSeq 排序即为真实时间顺序
     */
    public long msgSeq;

    /** 会话类型（1 单聊 / 2 群聊），分块时用来隔离不同会话 */
    public int chatType;
}
