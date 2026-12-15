package com.t4game;

/* loaded from: classes.dex */
public interface IAuthenticateForm {
    public static final byte FORM_TYPE_ACCOUNT_FROZEN = 27;
    public static final byte FORM_TYPE_ACCOUNT_UNFREEZE = 30;
    public static final byte FORM_TYPE_IDENTITY_BINDING = 26;
    public static final byte FORM_TYPE_INIT_SECURITY_PW = 28;
    public static final byte FORM_TYPE_LOGIN = 3;
    public static final byte FORM_TYPE_MAIL_BINDING = 24;
    public static final byte FORM_TYPE_MAIL_SLACKING = 25;
    public static final byte FORM_TYPE_MODIFY_PASSWORD = 5;
    public static final byte FORM_TYPE_PHONE_BINDING = 22;
    public static final byte FORM_TYPE_PHONE_SLACKING = 23;
    public static final byte FORM_TYPE_SEEK_PASSWORD = 21;
    public static final byte FORM_TYPE_SET_SECURITY_PW = 29;
    public static final byte FORM_TYPE_USER_REGIST = 4;
    public static final byte FORM_TYPE_USER_REGIST_UC = 18;

    void cancelCom();

    String[] getUserInfo();

    void setAccountFrozen(String str, String str2);

    void setAccountUnfreeze(String str, String str2);

    void setIdentityBinding(String str, String str2, String str3, String str4, byte b, String str5);

    void setLogin(String str, String str2);

    void setMailBinding(String str, String str2, String str3);

    void setMailSlacking(String str, String str2);

    void setModifyPassWord(String str, String str2, String str3, byte b);

    void setModifySercurityPW(String str, String str2, String str3, byte b);

    void setPhoneBinding(String str, String str2, String str3);

    void setPhoneSlacking(String str, String str2);

    void setSeekPassWord(String str, byte b);

    void setSetSecurityPW(String str, String str2, String str3);

    void setUserRegist(String str, String str2, String str3, byte b, String str4);

    void showCanvas();
}
