package com.alipay.sdk.app;

/* renamed from: com.alipay.sdk.app.o */
/* loaded from: classes.dex */
public enum EnumC0157o {
    SUCCEEDED(9000, "处理成功"),
    FAILED(4000, "系统繁忙，请稍后再试"),
    CANCELED(6001, "用户取消"),
    NETWORK_ERROR(6002, "网络连接异常"),
    PARAMS_ERROR(4001, "参数错误"),
    DOUBLE_REQUEST(5000, "重复请求"),
    PAY_WAITTING(8000, "支付结果确认中");


    /* renamed from: h */
    private int f229h;

    /* renamed from: i */
    private String f230i;

    EnumC0157o(int i, String str) {
        this.f229h = i;
        this.f230i = str;
    }

    /* renamed from: b */
    private void m237b(int i) {
        this.f229h = i;
    }

    /* renamed from: a */
    public final int m238a() {
        return this.f229h;
    }

    /* renamed from: a */
    private void m236a(String str) {
        this.f230i = str;
    }

    /* renamed from: b */
    public final String m239b() {
        return this.f230i;
    }

    /* renamed from: a */
    public static EnumC0157o m235a(int i) {
        switch (i) {
            case 4001:
                return PARAMS_ERROR;
            case 5000:
                return DOUBLE_REQUEST;
            case 6001:
                return CANCELED;
            case 6002:
                return NETWORK_ERROR;
            case 8000:
                return PAY_WAITTING;
            case 9000:
                return SUCCEEDED;
            default:
                return FAILED;
        }
    }
}
