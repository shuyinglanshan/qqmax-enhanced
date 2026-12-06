package com.tencent.qqlitepro.hook;

/* JADX INFO: compiled from: D8$$SyntheticClass */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class SettingsInjector$$ExternalSyntheticLambda85 implements com.tencent.qqlitepro.hook.SettingsInjector.ThConsumer {
    public final /* synthetic */ android.content.Context f$0;

    public /* synthetic */ SettingsInjector$$ExternalSyntheticLambda85(android.content.Context context) {
        this.f$0 = context;
    }

    @Override // com.tencent.qqlitepro.hook.SettingsInjector.ThConsumer
    public final void accept(boolean z) {
        com.tencent.qqlitepro.util.Config.setSystemMediaPickerEnabled(this.f$0, z);
        /*
         * 切换后立即给反馈，并提示是否需要重启。
         * 这几个开关都作用于已安装的 hook，改完本进程内即时生效；
         * 但某些路径（已接管的选择器等）需要重进页面才看得出差别，
         * 因此给出明确提示，避免用户误以为"没生效"。
         */
        try {
            android.widget.Toast.makeText(this.f$0,
                    "系统媒体选择器已" + (z ? "开启" : "关闭"),
                    android.widget.Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }
}
