package com.t4game;

import android.app.ProgressDialog;
import android.os.Message;
import android.widget.Toast;
import com.alipay.sdk.app.PayTask;
import com.t4game.jianghv.C0561R;
import com.t4game.jianghv.alipay.IAliPayMessage;
import com.t4game.mmorpg.dreamgame.Constants;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import j2ab.android.alipay.BaseHelper;
import j2ab.android.alipay.DataManager_AliPay;
import j2ab.android.app.J2ABMIDletActivity;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class T4gameRecharge implements IRecharge, IAliPayMessage {
    public static final byte DIALOG_ALI_PAY_RECHARGE = 121;
    public static final short DIALOG_QUERYCHANGE = 120;
    public static final short DIALOG_RECHARGE = -1;
    private static int amount;
    private static String goodDesc;
    private static String goodName;
    private static String orderInfo;
    int MaxInput;
    int PKId;
    public Recharge attct;
    public String[] chargeMoney;
    public short dialogId;
    private String pageAction;
    private String pageDescription;
    private String smsUrl;
    private String smstxt;

    /* renamed from: ui */
    public GameUI f1646ui;
    public static byte NOLOADING = 0;
    public static byte ONLOADING = 1;
    public static byte LOADINGBACK = 2;
    private RechargeForm formcont = null;
    private byte viewStateOfDialog = 0;
    public String worldAlertMessage = null;
    public String query_msg = "";
    public String query_log = "";
    String view_infor = "充值成功！";
    byte state = 1;
    String url = "";
    private ProgressDialog mProgress = null;
    public String[] ServiceIntro = null;
    public String[] ServiceList = null;
    public int[] ServiceListId = null;
    private boolean istag = false;
    int money = 0;
    private String[][] TWItemList = {new String[]{"10元(12天币)"}, new String[]{"30元(36天币)"}, new String[]{"50元(61天币)"}, new String[]{"100元(123天币)"}, new String[]{"300元(370天币)"}, new String[]{"500元(620天币)"}, new String[]{"1000元(1245天币)"}, new String[]{"2000元(2500天币)"}};
    final String Card = "CARD";
    final String SMS = "SMS";
    final String Mobile = "CMCC_JAVA_DOWN";
    final String NewMobile = "CMCC_NEW_PLT";
    final String Wap = "WAP";
    final String BANK_TRANSFER = "BANK_TRANSFER";
    final String ONLINE_BANKING = "ONLINE_BANKING";
    final String ALIPAY = "ALIPAY";
    final String UMPAY = "UMPAY";
    String RechargeType = "";
    public String chargeType = "";
    public String chargeMsg = "";

    public T4gameRecharge(Recharge recharge) {
        this.attct = recharge;
    }

    private void Query(String str, String str2, int i, int i2, Graphics graphics, int i3) {
        switch (i) {
            case Constants.KJAVA_BAORUAN /* 60976 */:
            case Constants.KJAVA_BAORUAN_SINA /* 60977 */:
            case Constants.ANDROID_UC /* 61075 */:
            case Constants.ANDROID_9YOU /* 61076 */:
            case Constants.KJAVA_9YOU /* 61078 */:
            case Constants.KJAVA_UC /* 61079 */:
            case Constants.KJAVA_DANGLE /* 61104 */:
            case Constants.ANDROID_DANGLE /* 61105 */:
            case Constants.ANDROID_BAORUAN /* 61153 */:
            case Constants.KJAVA_BAORUAN_ZHANJIANG /* 61154 */:
            case Constants.KJAVA_UC_YUJIAN /* 61358 */:
                switch (i3) {
                    case 0:
                        initQueryChange_Channel(str, str2, i);
                        break;
                    case 1:
                        onPressedOfQueryChange_Channel(i2, i);
                        break;
                    case 2:
                        draw_Query_Change_Channel(graphics, i);
                        break;
                }
            default:
                switch (i3) {
                    case 0:
                        initQueryChange(str, str2);
                        break;
                    case 1:
                        onPressedOfQueryChange(i2);
                        break;
                    case 2:
                        draw_Query_Change(graphics);
                        break;
                }
        }
    }

    private void Recharges(String str, String[] strArr, String str2, int i, int i2, Graphics graphics, int i3) {
        switch (i) {
            case Constants.KJAVA_BAORUAN /* 60976 */:
            case Constants.KJAVA_BAORUAN_SINA /* 60977 */:
            case Constants.ANDROID_UC /* 61075 */:
            case Constants.ANDROID_9YOU /* 61076 */:
            case Constants.KJAVA_9YOU /* 61078 */:
            case Constants.KJAVA_UC /* 61079 */:
            case Constants.KJAVA_DANGLE /* 61104 */:
            case Constants.ANDROID_DANGLE /* 61105 */:
            case Constants.ANDROID_BAORUAN /* 61153 */:
            case Constants.KJAVA_BAORUAN_ZHANJIANG /* 61154 */:
            case Constants.KJAVA_UC_YUJIAN /* 61358 */:
                switch (i3) {
                    case 0:
                        initRechargeUIByBin_Channel(str, strArr, str2, i);
                        break;
                    case 1:
                        onPressedOfRechargeState(i2, i);
                        break;
                    case 2:
                        draw_RECHARGE_STATE_Channel(graphics, i);
                        break;
                }
            default:
                switch (i3) {
                    case 0:
                        initRechargeUIByBin(str, strArr, str2);
                        break;
                    case 1:
                        onPressedOfRechargeState(i2);
                        break;
                    case 2:
                        drawAliPayRecharge(graphics);
                        break;
                }
        }
    }

    private void drawAliPayRecharge(Graphics graphics) {
        UtilGraphics.paintFloatingDailog("用户充值", graphics);
        if (this.f1646ui == null) {
            return;
        }
        this.f1646ui.draw(graphics);
        if (this.viewStateOfDialog != 0) {
            UtilGraphics.paintAlert(graphics, this.view_infor, (byte) 1);
        }
    }

    private void draw_Query_Change(Graphics graphics) {
        UtilGraphics.paintDialog_SplitFloating_H2(graphics, "天币兑换查询", 150);
        UtilGraphics.paintCommand((byte) 4, (byte) 1, graphics);
        if (this.f1646ui != null) {
            this.f1646ui.draw(graphics);
            PointerUtil.isReactNumInput = true;
            PointerUtil.inputX = getUI_InputBox(3).f1685x;
            PointerUtil.inputY = getUI_InputBox(3).f1686y;
            PointerUtil.inputW = getUI_InputBox(3).f1684w;
            PointerUtil.inputH = getUI_InputBox(3).f1679h;
        }
    }

    private void draw_Query_Change_Channel(Graphics graphics, int i) {
        UtilGraphics.paintDialog_SplitFloating_H2(graphics, "充值查询", 150);
        UtilGraphics.paintCommand((byte) 0, (byte) 1, graphics);
        if (this.f1646ui != null) {
            this.f1646ui.draw(graphics);
        }
    }

    private void draw_RECHARGE_STATE(Graphics graphics) {
        UtilGraphics.paintDialog_SplitFloating_H2(graphics, "用户充值", 150);
        if (this.f1646ui == null) {
            return;
        }
        this.f1646ui.draw(graphics);
        if (this.viewStateOfDialog != 0) {
            UtilGraphics.paintAlert(graphics, this.view_infor, (byte) 1);
        }
    }

    private void draw_RECHARGE_STATE_Channel(Graphics graphics, int i) {
        UtilGraphics.paintDialog_SplitFloating_H2(graphics, "用户充值", 150);
        if (this.f1646ui == null) {
            return;
        }
        this.f1646ui.draw(graphics);
        if (this.viewStateOfDialog != 0) {
            UtilGraphics.paintAlert(graphics, this.view_infor, (byte) 1);
        }
    }

    private UI_CommandButtom getUI_CommandButtom(int i) {
        return (UI_CommandButtom) this.f1646ui.getUI((byte) i);
    }

    private UI_TitleBar getUI_TitleBar(int i) {
        return (UI_TitleBar) this.f1646ui.getUI((byte) i);
    }

    private void onPressedOfAliPayRecharge(int i) {
        J2ABMIDletActivity.setChannelAuthenticate(this);
        if (this.f1646ui != null) {
            this.f1646ui.keyEvent(i);
        }
        if (i == -7) {
            this.attct.setState((byte) 3, false);
            return;
        }
        if ((i == -6 || i == -5) && !this.istag) {
            this.istag = true;
            switch (getUI_List(1).GetCommand()) {
                case 0:
                    DataManager_AliPay.getInstance().setAmount(10);
                    DataManager_AliPay.getInstance().setGoodDesc("10元(12天币)");
                    break;
                case 1:
                    DataManager_AliPay.getInstance().setAmount(30);
                    DataManager_AliPay.getInstance().setGoodDesc("30元(36天币)");
                    break;
                case 2:
                    DataManager_AliPay.getInstance().setAmount(50);
                    DataManager_AliPay.getInstance().setGoodDesc("50元(61天币)");
                    break;
                case 3:
                    DataManager_AliPay.getInstance().setAmount(100);
                    DataManager_AliPay.getInstance().setGoodDesc("100元(123天币)");
                    break;
                case 4:
                    DataManager_AliPay.getInstance().setAmount(300);
                    DataManager_AliPay.getInstance().setGoodDesc("300元(370天币)");
                    break;
                case 5:
                    DataManager_AliPay.getInstance().setAmount(500);
                    DataManager_AliPay.getInstance().setGoodDesc("500元(620天币)");
                    break;
                case 6:
                    DataManager_AliPay.getInstance().setAmount(1000);
                    DataManager_AliPay.getInstance().setGoodDesc("1000元(1245天币)");
                    break;
                case 7:
                    DataManager_AliPay.getInstance().setAmount(2000);
                    DataManager_AliPay.getInstance().setGoodDesc("2000元(2500天币)");
                    break;
            }
            final int amount2 = DataManager_AliPay.getInstance().getAmount();
            final String goodsName = DataManager_AliPay.getInstance().getGoodsName();
            final String goodsDesc = DataManager_AliPay.getInstance().getGoodsDesc();
            J2ABMIDletActivity.DEFAULT_ACTIVITY.getHandler().post(new Runnable() { // from class: com.t4game.T4gameRecharge.3
                @Override // java.lang.Runnable
                public void run() {
                    if (!J2ABMIDletActivity.checkInfo()) {
                        BaseHelper.showDialog(J2ABMIDletActivity.DEFAULT_ACTIVITY, "提示", "缺少partner或者seller，请在src/j2ab/android/app/PartnerConfig.java中增加。", C0561R.drawable.infoicon);
                        System.out.println("J2ABMIDletActivity.DEFAULT_ACTIVITY");
                    } else {
                        String outTradeNo = J2ABMIDletActivity.getOutTradeNo();
                        T4gameRecharge.this.attct.setLoadingState(T4gameRecharge.ONLOADING);
                        T4gameRecharge.this.sendSecretKey_AliPay_Message(outTradeNo, goodsName, goodsDesc, amount2);
                    }
                }
            });
        }
    }

    private void onPressedOfQueryChange(int i) {
        if (this.f1646ui == null) {
            if (i == -7) {
                this.attct.setState((byte) 3, true);
                return;
            }
            return;
        }
        this.f1646ui.keyEvent(i);
        if (i != -6 && i != -5) {
            if (i == -7) {
                this.attct.setState((byte) 3, true);
                return;
            } else {
                if (i == -5 && this.f1646ui.getAction().type == 2) {
                    showFormContr(2);
                    return;
                }
                return;
            }
        }
        String str = getUI_InputBox(3).ShowString;
        if (UtilString.empty(str)) {
            this.attct.addMsg("请输入要兑换的天币数！");
            return;
        }
        int parseInt = Integer.parseInt(str);
        if (parseInt > this.MaxInput) {
            this.attct.addMsg("貌似没那么多天币哦！");
        } else if (parseInt <= 0) {
            this.attct.addMsg("要想充值请到充值界面！");
        } else {
            SendRecharge_Consume_Message(parseInt);
        }
    }

    private void onPressedOfQueryChange_Channel(int i, int i2) {
        if (this.f1646ui == null) {
            if (i == -7) {
                this.attct.setState((byte) 3, true);
            }
        } else {
            this.f1646ui.keyEvent(i);
            if (i == -7 || i == -6 || i == -5) {
                this.attct.setState((byte) 3, true);
            }
        }
    }

    private void onPressedOfRechargeState(int i) {
        if (this.f1646ui == null) {
            this.attct.setState((byte) 10, true);
            return;
        }
        UI_InputBox[] uI_InputBoxArr = new UI_InputBox[4];
        if (this.RechargeType.equals("CARD")) {
            for (int i2 = 0; i2 < uI_InputBoxArr.length; i2++) {
                uI_InputBoxArr[i2] = getUI_InputBox(i2 + 5);
            }
        }
        if (this.viewStateOfDialog != 0) {
            if (this.viewStateOfDialog == 1) {
                if (i == -7 || i == -5 || i == -6) {
                    this.viewStateOfDialog = (byte) 0;
                    this.attct.setState((byte) 3, false);
                    if (this.RechargeType.equals("CARD")) {
                        for (int i3 = 0; i3 < uI_InputBoxArr.length; i3++) {
                            uI_InputBoxArr[i3].ShowString = "";
                            uI_InputBoxArr[i3].clearInput();
                        }
                        return;
                    }
                    return;
                }
                return;
            }
            if (this.viewStateOfDialog == 2) {
                if (i == -7 || i == -6 || i == -5) {
                    this.viewStateOfDialog = (byte) 0;
                    if (this.RechargeType.equals("CARD")) {
                        for (int i4 = 1; i4 < uI_InputBoxArr.length; i4++) {
                            uI_InputBoxArr[i4].ShowString = "";
                            uI_InputBoxArr[i4].clearInput();
                        }
                        return;
                    }
                    return;
                }
                return;
            }
            return;
        }
        this.f1646ui.keyEvent(i);
        if (i == -6) {
            if (this.RechargeType.equals("CARD")) {
                if (UtilString.empty(uI_InputBoxArr[1].ShowString)) {
                    this.attct.addMsg("请输入卡号！");
                } else if (UtilString.empty(uI_InputBoxArr[2].ShowString)) {
                    this.attct.addMsg("请输入充值卡密码！");
                } else if (UtilString.empty(uI_InputBoxArr[3].ShowString)) {
                    this.attct.addMsg("请输入充值金额！");
                } else {
                    SendRecharge_Card_Message(uI_InputBoxArr[0].ShowString, uI_InputBoxArr[1].ShowString, uI_InputBoxArr[2].ShowString, uI_InputBoxArr[3].ShowString);
                }
            } else if (this.RechargeType.equals("CMCC_NEW_PLT") || this.RechargeType.equals("WAP")) {
                SendRecharge_New_Mobile_PLT_Message(getUI_ChoiceBox(1).GetCommand()[0]);
            } else {
                String str = getUI_InputBox(1).ShowString;
                if (UtilString.empty(str) || str.equals("0")) {
                    this.attct.addMsg("请输入发送短信数目");
                } else {
                    if (SendRecharge_SMS_Message(Integer.parseInt(str)) == 0) {
                        this.attct.addMsg("短信已经发送,请查看回复短信进行后继操作");
                    } else {
                        this.attct.addMsg("充值短信发送失败，请重新发送！");
                    }
                    this.attct.setState((byte) 3, false);
                }
            }
        } else if (i == -7) {
            this.attct.setState((byte) 3, false);
        } else if (i == 35) {
            if (this.RechargeType.equals("CARD") && this.f1646ui.focus == 5) {
                uI_InputBoxArr[this.f1646ui.focus - 5].inputType = (byte) (1 - uI_InputBoxArr[this.f1646ui.focus - 5].inputType);
                if (uI_InputBoxArr[this.f1646ui.focus - 5].inputType == 0) {
                    GameCanvasController.getInputText().setMunLock();
                } else {
                    GameCanvasController.getInputText().clearMunLock();
                }
            }
        } else if (i == -5 && this.f1646ui.getUI(this.f1646ui.focus).type == 2) {
            showFormContr(1);
        }
        if (this.f1646ui != null) {
            this.f1646ui.clearAction();
        }
    }

    private void onPressedOfRechargeState(int i, int i2) {
        if (this.f1646ui == null) {
            this.attct.setState((byte) 10, true);
            return;
        }
        UI_InputBox[] uI_InputBoxArr = new UI_InputBox[3];
        if (this.RechargeType.equals("CARD")) {
            for (int i3 = 0; i3 < uI_InputBoxArr.length; i3++) {
                uI_InputBoxArr[i3] = getUI_InputBox(i3 + 4);
            }
        }
        if (this.viewStateOfDialog != 0) {
            if (this.viewStateOfDialog != 1) {
                if (this.viewStateOfDialog == 2 && i == -7) {
                    this.viewStateOfDialog = (byte) 0;
                    if (this.RechargeType.equals("CARD")) {
                        for (int i4 = 1; i4 < uI_InputBoxArr.length; i4++) {
                            uI_InputBoxArr[i4].ShowString = "";
                            uI_InputBoxArr[i4].clearInput();
                        }
                        return;
                    }
                    return;
                }
                return;
            }
            if (i == -7 || i == -5 || i == -6) {
                this.viewStateOfDialog = (byte) 0;
                this.attct.setState((byte) 3, false);
                if (this.RechargeType.equals("CARD")) {
                    for (int i5 = 0; i5 < uI_InputBoxArr.length; i5++) {
                        uI_InputBoxArr[i5].ShowString = "";
                        uI_InputBoxArr[i5].clearInput();
                    }
                    return;
                }
                return;
            }
            return;
        }
        this.f1646ui.keyEvent(i);
        if (i == -6) {
            if (this.RechargeType.equals("CARD")) {
                if (UtilString.empty(uI_InputBoxArr[0].ShowString)) {
                    this.attct.addMsg("请输入卡号！");
                } else if (UtilString.empty(uI_InputBoxArr[1].ShowString)) {
                    this.attct.addMsg("请输入充值卡密码！");
                } else if (UtilString.empty(uI_InputBoxArr[2].ShowString)) {
                    this.attct.addMsg("请输入充值金额！");
                } else {
                    int i6 = -1;
                    switch (i2) {
                        case Constants.KJAVA_BAORUAN /* 60976 */:
                        case Constants.KJAVA_BAORUAN_SINA /* 60977 */:
                        case Constants.ANDROID_BAORUAN /* 61153 */:
                        case Constants.KJAVA_BAORUAN_ZHANJIANG /* 61154 */:
                            i6 = MessageCommands.BAORUAN_PAY_MESSAGE;
                            break;
                        case Constants.ANDROID_UC /* 61075 */:
                        case Constants.ANDROID_9YOU /* 61076 */:
                        case Constants.KJAVA_9YOU /* 61078 */:
                        case Constants.KJAVA_UC /* 61079 */:
                            i6 = MessageCommands.YEEPAY_PAY_MESSAGE;
                            break;
                        case Constants.KJAVA_DANGLE /* 61104 */:
                        case Constants.ANDROID_DANGLE /* 61105 */:
                            i6 = MessageCommands.DANEL_BUY_COIN_MESSAGE;
                            break;
                        case Constants.KJAVA_UC_YUJIAN /* 61358 */:
                            i6 = MessageCommands.UC_BUY_COIN_MESSAGE;
                            break;
                    }
                    if (i6 == -1) {
                        System.out.println("不发送充值消息");
                        return;
                    } else if (i2 == 61358) {
                        Send_UC_JAVA_Recharge_Card_Message(uI_InputBoxArr[0].ShowString, uI_InputBoxArr[1].ShowString, uI_InputBoxArr[2].ShowString, i6);
                    } else {
                        SendRecharge_Card_Message(uI_InputBoxArr[0].ShowString, uI_InputBoxArr[1].ShowString, uI_InputBoxArr[2].ShowString, i6);
                    }
                }
            } else if (this.RechargeType.equals("CMCC_NEW_PLT") || this.RechargeType.equals("WAP")) {
                SendRecharge_New_Mobile_PLT_Message(getUI_ChoiceBox(1).GetCommand()[0]);
            } else {
                String str = getUI_InputBox(1).ShowString;
                if (UtilString.empty(str) || str.equals("0")) {
                    this.attct.addMsg("请输入发送短信数目");
                } else {
                    if (SendRecharge_SMS_Message(Integer.parseInt(str)) == 0) {
                        this.attct.addMsg("短信已经发送,请查看回复短信进行后继操作");
                    } else {
                        this.attct.addMsg("充值短信发送失败，请重新发送！");
                    }
                    this.attct.setState((byte) 3, false);
                }
            }
        } else if (i == -7) {
            this.attct.setState((byte) 3, false);
        } else if (i == 35) {
            if (this.RechargeType.equals("CARD") && this.f1646ui.focus == 5) {
                uI_InputBoxArr[this.f1646ui.focus - 5].inputType = (byte) (1 - uI_InputBoxArr[this.f1646ui.focus - 5].inputType);
                if (uI_InputBoxArr[this.f1646ui.focus - 5].inputType == 0) {
                    GameCanvasController.getInputText().setMunLock();
                } else {
                    GameCanvasController.getInputText().clearMunLock();
                }
            }
        } else if (i == -5 && this.f1646ui.getUI(this.f1646ui.focus).type == 2) {
            showFormContr(1);
        }
        if (this.f1646ui != null) {
            this.f1646ui.clearAction();
        }
    }

    private void onPressedOfUMPAYRecharge(int i) {
        if (this.f1646ui != null) {
            this.f1646ui.keyEvent(i);
        }
        if (i == -7) {
            this.attct.setState((byte) 3, false);
            return;
        }
        if ((i == -6 || i == -5) && !this.istag) {
            this.istag = true;
            short GetCommand = getUI_List(1).GetCommand();
            if (GetCommand >= 0 && GetCommand < this.attct.f1612gs.gameWorld.chargeInfoList.length) {
                this.money = Integer.valueOf(this.attct.f1612gs.gameWorld.chargeInfoList[GetCommand][0]).intValue();
            }
            SendRecharge_UMPAYOrderNo(this.money, this.PKId);
        }
    }

    private void processSecretAliPayResult() {
        this.attct.setLoadingState(NOLOADING);
        switch (this.attct.readBuffer.getInt()) {
            case 0:
                processToastValue("充值失败");
                break;
            case 1:
                processToastValue("正在充值");
                break;
            case 2:
                processToastValue("充值成功");
                break;
            default:
                processToastValue("充值失败");
                break;
        }
    }

    private void processToastValue(final String str) {
        J2ABMIDletActivity.DEFAULT_ACTIVITY.getHandler().post(new Runnable() { // from class: com.t4game.T4gameRecharge.2
            @Override // java.lang.Runnable
            public void run() {
                Toast.makeText(J2ABMIDletActivity.DEFAULT_ACTIVITY, str, 1).show();
            }
        });
    }

    private void query(int i) {
        Query("", "", this.attct.f1612gs.gameWorld.Channel_ID, i, null, 1);
    }

    private void query(String str, String str2) {
        Query(str, str2, this.attct.f1612gs.gameWorld.Channel_ID, 0, null, 0);
    }

    private void query(Graphics graphics) {
        Query("", "", this.attct.f1612gs.gameWorld.Channel_ID, 0, graphics, 2);
    }

    private void recharges(int i) {
        Recharges("", null, "", this.attct.f1612gs.gameWorld.Channel_ID, i, null, 1);
    }

    private void recharges(String str, String[] strArr, String str2) {
        Recharges(str, strArr, str2, this.attct.f1612gs.gameWorld.Channel_ID, 0, null, 0);
    }

    private void recharges(Graphics graphics) {
        Recharges("", null, "", this.attct.f1612gs.gameWorld.Channel_ID, 0, graphics, 2);
    }

    private void setDialog(short s) {
        this.dialogId = s;
        switch (s) {
            case MessageCommands.NPC_QUEST_TALK_MESSAGE /* 121 */:
                initAliPayRechage();
                break;
        }
    }

    private void showFormContr(int i) {
        this.formcont = null;
        this.formcont = new RechargeForm(i, this);
        Display.getDisplay(GameMIDlet.getInstance()).setCurrent(this.formcont);
    }

    public boolean SendRecharge_Card_Message(String str, String str2, String str3, int i) {
        this.attct.setLoadingState(ONLOADING);
        this.attct.sendBuffer.clearSend();
        this.attct.sendBuffer.putInt(this.PKId);
        this.attct.sendBuffer.putString(str3);
        this.attct.sendBuffer.putString(str);
        this.attct.sendBuffer.putString(str2);
        return this.attct.network.SendData(i, this.attct.sendBuffer.toBuffer());
    }

    @Override // com.t4game.IRecharge
    public boolean SendRecharge_Card_Message(String str, String str2, String str3, String str4) {
        this.attct.setLoadingState(ONLOADING);
        this.attct.sendBuffer.clearSend();
        if (str.equals("")) {
            this.attct.sendBuffer.putString(Defaults.userInfo[0]);
        } else {
            this.attct.sendBuffer.putString(str);
        }
        this.attct.sendBuffer.putString(str2);
        this.attct.sendBuffer.putString(str3);
        this.attct.sendBuffer.putString(str4);
        this.attct.sendBuffer.putInt(this.PKId);
        return this.attct.network.SendData(MessageCommands.SKYMONEY_CHARGE_UP_MESSAGE, this.attct.sendBuffer.toBuffer());
    }

    @Override // com.t4game.IRecharge
    public boolean SendRecharge_Consume_Message(int i) {
        this.attct.setLoadingState(ONLOADING);
        this.attct.sendBuffer.clearSend();
        this.attct.sendBuffer.putInt(i);
        return this.attct.network.SendData(290, this.attct.sendBuffer.toBuffer());
    }

    public boolean SendRecharge_New_Mobile_PLT_Message(byte b) {
        String str;
        this.attct.setLoadingState(ONLOADING);
        this.attct.sendBuffer.clearSend();
        IoBuffer ioBuffer = this.attct.sendBuffer;
        String str2 = this.RechargeType;
        if ("WAP".equals(str2) && (str = this.pageAction) != null) {
            str2 = str;
        }
        ioBuffer.putString(str2);
        this.attct.sendBuffer.putByte(b);
        return this.attct.network.SendData(MessageCommands.RECHARGE_NEW_MOBILE_PLT_MESSAGE, this.attct.sendBuffer.toBuffer());
    }

    public byte SendRecharge_SMS_Message(int i) {
        if (i <= 0) {
            return (byte) 2;
        }
        return new SendSms().sendMessage(this.smsUrl, this.smstxt, i);
    }

    public boolean SendRecharge_UMPAYOrderNo(int i, int i2) {
        this.attct.setLoadingState(ONLOADING);
        this.attct.sendBuffer.clearSend();
        this.attct.sendBuffer.putInt(i2);
        this.attct.sendBuffer.putInt(i);
        return this.attct.network.SendData(MessageCommands.UMP_APPLY_ORDER_MSG, this.attct.sendBuffer.toBuffer());
    }

    public boolean Send_UC_JAVA_Recharge_Card_Message(String str, String str2, String str3, int i) {
        this.attct.setLoadingState(ONLOADING);
        this.attct.sendBuffer.clearSend();
        this.attct.sendBuffer.putString(Defaults.CHANNELS);
        this.attct.sendBuffer.putInt(this.PKId);
        this.attct.sendBuffer.putString(String.valueOf((int) Defaults.HEAD_SERVERID));
        this.attct.sendBuffer.putString(str);
        this.attct.sendBuffer.putString(str2);
        this.attct.sendBuffer.putString(str3);
        return this.attct.network.SendData(i, this.attct.sendBuffer.toBuffer());
    }

    @Override // com.t4game.IRecharge
    public void draw(Graphics graphics) {
        switch (this.dialogId) {
            case -1:
                recharges(graphics);
                break;
            case 120:
                query(graphics);
                break;
        }
    }

    public UI_ChoiceBox getUI_ChoiceBox(int i) {
        return (UI_ChoiceBox) this.f1646ui.getUI((byte) i);
    }

    public UI_FunctionItem getUI_FunctionItem(int i) {
        return (UI_FunctionItem) this.f1646ui.getUI((byte) i);
    }

    public UI_InputBox getUI_InputBox(int i) {
        return (UI_InputBox) this.f1646ui.getUI((byte) i);
    }

    public UI_List getUI_List(int i) {
        return (UI_List) this.f1646ui.getUI((byte) i);
    }

    public UI_TextBox getUI_TextBox(int i) {
        return (UI_TextBox) this.f1646ui.getUI((byte) i);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r2v8, types: [int] */
    public void initAliPayRechage() {
        if (this.f1646ui != null) {
            this.f1646ui.release();
            this.f1646ui = null;
        }
        this.f1646ui = new GameUI();
        this.f1646ui.init("/data/ui/TWCharge.bin");
        getUI_TitleBar(0).content[0] = "                          可通过天币兑换元宝(1天币=1元宝)";
        UI_List uI_List = getUI_List(1);
        uI_List.setTitle(new String[]{"请选择兑换的数量"});
        int length = this.TWItemList.length;
        for (int i = 0; i < length; i++) {
            ListItem listItem = new ListItem(uI_List);
            String str = this.TWItemList[i][0];
            for (byte b = 0; b < uI_List.getColumn(); b++) {
                listItem.Init(null, new int[]{16777215}, new String[]{str}, null, -1, -1, null, false);
                uI_List.addChoice(new ListItem[]{listItem});
            }
        }
        this.f1646ui.autoLayout();
        this.f1646ui.setFocus((byte) 1);
    }

    public void initQueryChange(String str, String str2) {
        this.f1646ui = new GameUI();
        this.f1646ui.init("/data/ui/QueryChange.bin");
        getUI_TextBox(0).setString(str);
        getUI_TextBox(1).setString(str2);
        getUI_InputBox(3).inputType = (byte) 0;
        getUI_FunctionItem(2).showText = "请输入要兑换的天币数:";
        getUI_CommandButtom(4).showText = "提交";
        this.f1646ui.autoLayout();
    }

    public void initQueryChange_Channel(String str, String str2, int i) {
        this.f1646ui = new GameUI();
        this.f1646ui.init("/data/ui/QueryChange_Channel.bin");
        getUI_TextBox(0).setString(str);
        getUI_TextBox(1).setString(str2);
        this.f1646ui.autoLayout();
    }

    public void initRechargeUIByBin(String str, String[] strArr, String str2) {
        if (this.f1646ui != null) {
            this.f1646ui = null;
        }
        this.f1646ui = new GameUI();
        this.f1646ui.commandType = (byte) 2;
        if (str.equals("SMS")) {
            this.f1646ui.init("/data/ui/sms_recharge.bin");
            getUI_InputBox(1).inputType = (byte) 0;
            getUI_TextBox(0).setString(str2);
            getUI_FunctionItem(2).showText = "发送短信条数:";
            getUI_CommandButtom(3).showText = "充值";
            this.f1646ui.autoLayout();
        } else if (str.equals("CARD")) {
            this.f1646ui.init("/data/ui/card_recharge.bin");
            getUI_TextBox(0).setString(str2);
            getUI_FunctionItem(1).showText = "帐号:";
            getUI_FunctionItem(2).showText = "卡号:";
            getUI_FunctionItem(3).showText = "密码:";
            getUI_FunctionItem(4).showText = "面额:";
            getUI_InputBox(5).setString(Defaults.userInfo[0], true);
            getUI_CommandButtom(9).showText = "充值";
            this.f1646ui.autoLayout();
        } else if (str.equals("CMCC_NEW_PLT") || str.equals("WAP")) {
            this.f1646ui.init("/data/ui/NewMobile_recharge.bin");
            this.f1646ui.autoLayout();
            getUI_CommandButtom(2).showText = "查看提示";
            getUI_TextBox(0).setString(str2);
            getUI_ChoiceBox(1).setChoice(strArr, null);
        } else if (str.equals("UMPAY")) {
            initSeletRechageList();
        }
        this.viewStateOfDialog = (byte) 0;
    }

    public void initRechargeUIByBin_Channel(String str, String[] strArr, String str2, int i) {
        if (this.f1646ui != null) {
            this.f1646ui = null;
        }
        this.f1646ui = new GameUI();
        this.f1646ui.commandType = (byte) 2;
        if (str.equals("SMS")) {
            this.f1646ui.init("/data/ui/sms_recharge.bin");
            getUI_InputBox(1).inputType = (byte) 0;
            getUI_TextBox(0).setString(str2);
            getUI_FunctionItem(2).showText = "发送短信条数:";
            getUI_CommandButtom(3).showText = "充值";
            this.f1646ui.autoLayout();
        } else if (str.equals("CARD")) {
            this.f1646ui.init("/data/ui/card_recharge_Channel.bin");
            getUI_TextBox(0).setString(str2);
            getUI_FunctionItem(1).showText = "卡号:";
            getUI_FunctionItem(2).showText = "密码:";
            getUI_FunctionItem(3).showText = "面额:";
            getUI_CommandButtom(7).showText = "充值";
            getUI_InputBox(6).leng = (byte) 3;
            this.f1646ui.autoLayout();
        } else if (str.equals("CMCC_NEW_PLT") || str.equals("WAP")) {
            this.f1646ui.init("/data/ui/NewMobile_recharge.bin");
            this.f1646ui.autoLayout();
            getUI_CommandButtom(2).showText = "充值";
            getUI_TextBox(0).setString(str2);
            getUI_ChoiceBox(1).setChoice(strArr, null);
        }
        this.viewStateOfDialog = (byte) 0;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r2v11, types: [int] */
    public void initSeletRechageList() {
        if (this.f1646ui != null) {
            this.f1646ui.release();
            this.f1646ui = null;
        }
        this.f1646ui = new GameUI();
        this.f1646ui.init("/data/ui/TWCharge.bin");
        getUI_TitleBar(0).content[0] = "";
        UI_List uI_List = getUI_List(1);
        uI_List.setTitle(new String[]{"请选择兑换的数量"});
        if (this.attct.f1612gs.gameWorld.chargeInfoList != null) {
            int length = this.attct.f1612gs.gameWorld.chargeInfoList.length;
            for (int i = 0; i < length; i++) {
                ListItem listItem = new ListItem(uI_List);
                String str = this.attct.f1612gs.gameWorld.chargeInfoList[i][2];
                for (byte b = 0; b < uI_List.getColumn(); b++) {
                    listItem.Init(null, new int[]{16777215}, new String[]{str}, null, -1, -1, null, false);
                    uI_List.addChoice(new ListItem[]{listItem});
                }
            }
        }
        this.f1646ui.autoLayout();
        this.f1646ui.setFocus((byte) 1);
    }

    @Override // com.t4game.IRecharge
    public int pointer() {
        int i;
        int pointEvent = this.f1646ui != null ? this.f1646ui.pointEvent() : -1000;
        switch (this.dialogId) {
            case -1:
                if (this.f1646ui != null) {
                    pointEvent = this.f1646ui.pointEvent();
                }
                String str = this.chargeType;
                if (str.equals("SMS")) {
                    i = 3;
                } else if (str.equals("CARD")) {
                    switch (this.attct.f1612gs.gameWorld.Channel_ID) {
                        case Constants.KJAVA_BAORUAN /* 60976 */:
                        case Constants.KJAVA_BAORUAN_SINA /* 60977 */:
                        case Constants.ANDROID_UC /* 61075 */:
                        case Constants.ANDROID_9YOU /* 61076 */:
                        case Constants.KJAVA_9YOU /* 61078 */:
                        case Constants.KJAVA_UC /* 61079 */:
                        case Constants.KJAVA_DANGLE /* 61104 */:
                        case Constants.ANDROID_DANGLE /* 61105 */:
                        case Constants.ANDROID_BAORUAN /* 61153 */:
                        case Constants.KJAVA_BAORUAN_ZHANJIANG /* 61154 */:
                        case Constants.KJAVA_UC_YUJIAN /* 61358 */:
                            i = 7;
                            break;
                        default:
                            i = 9;
                            break;
                    }
                } else if (str.equals("CMCC_NEW_PLT") || str.equals("WAP")) {
                    i = 2;
                } else if (str.equals("ALIPAY")) {
                    if (this.f1646ui != null) {
                        this.f1646ui.pointEvent();
                    }
                    i = 7;
                } else {
                    i = -1;
                }
                if (!str.endsWith("ALIPAY") && PointerUtil.isPointerInArea(getUI_CommandButtom(i).f1685x, PointerUtil.releaseX, getUI_CommandButtom(i).f1686y, PointerUtil.releaseY, getUI_CommandButtom(i).f1684w, getUI_CommandButtom(i).f1679h)) {
                    return -6;
                }
                break;
            case 120:
                if (PointerUtil.pointerInput()) {
                    showFormContr(2);
                }
                if (PointerUtil.isPointerInArea(getUI_CommandButtom(4).f1685x, PointerUtil.releaseX, getUI_CommandButtom(4).f1686y, PointerUtil.releaseY, getUI_CommandButtom(4).f1684w, getUI_CommandButtom(4).f1679h)) {
                    return -6;
                }
                break;
        }
        return pointEvent;
    }

    public void processChargeList_Message(String str) {
        byte b = 0;
        String string = this.attct.readBuffer.getString();
        String string2 = this.attct.readBuffer.getString();
        this.pageAction = string2;
        String uiType = PaymentBrowser.uiType(string2);
        this.RechargeType = uiType;
        this.chargeType = uiType;
        if (this.attct.readBuffer.getInt() != 0) {
            this.attct.addMsg(string);
            return;
        }
        this.pageDescription = string;
        CardRechargeUi.describe(string);
        if (uiType.equals("CARD_KEY")) {
            CardRechargeUi.open(this);
            return;
        }
        String[] strArr = null;
        if (uiType.equals("SMS")) {
            this.smstxt = this.attct.readBuffer.getString();
            this.smsUrl = this.attct.readBuffer.getString();
            this.chargeType = uiType;
            this.chargeMoney = null;
            this.chargeMsg = str;
            recharges(uiType, null, str);
            setDialog((short) -1);
            return;
        }
        if (uiType.equals("CARD")) {
            this.PKId = this.attct.readBuffer.getInt();
            int i = this.attct.readBuffer.getByte();
            if (i > 0) {
                strArr = new String[i];
                while (b < i) {
                    strArr[b] = this.attct.readBuffer.getString();
                    b = (byte) (b + 1);
                }
            }
            this.chargeType = uiType;
            this.chargeMoney = strArr;
            this.chargeMsg = str;
            recharges(uiType, strArr, str);
            setDialog((short) -1);
            return;
        }
        if (uiType.equals("CMCC_NEW_PLT") || uiType.equals("WAP")) {
            int i2 = this.attct.readBuffer.getByte();
            if (i2 > 0) {
                String[] strArr2 = new String[i2];
                while (b < i2) {
                    strArr2[b] = this.attct.readBuffer.getString();
                    b = (byte) (b + 1);
                }
                this.chargeType = uiType;
                this.chargeMoney = strArr2;
                if ("WAP".equals(uiType)) {
                    str = this.pageDescription;
                }
                this.chargeMsg = str;
                recharges(uiType, strArr2, str);
                setDialog((short) -1);
                return;
            }
            return;
        }
        if (uiType.equals("BANK_TRANSFER") || uiType.equals("ONLINE_BANKING")) {
            Util.OpenIE(GameMIDlet.getInstance(), this.attct.readBuffer.getString());
        } else if (uiType.equals("ALIPAY")) {
            this.PKId = this.attct.readBuffer.getInt();
            this.attct.readBuffer.getByte();
            setDialog(Constants.NPC_FUNCTION_BUSINESS_MAKE_MATERIAL);
        } else if (uiType.equals("UMPAY")) {
            this.PKId = this.attct.readBuffer.getInt();
            this.attct.readBuffer.getByte();
            recharges(uiType, null, str);
        }
    }

    @Override // com.t4game.IRecharge
    public void processLoadingBack(byte b) {
        switch (b) {
            case 1:
                setDialog((short) 120);
                break;
            case 2:
                if (!this.RechargeType.equals("BANK_TRANSFER") && !this.RechargeType.equals("ONLINE_BANKING")) {
                    setDialog((short) -1);
                    break;
                }
                break;
        }
    }

    @Override // com.t4game.IRecharge
    public void processMessage(int i) {
        switch (i) {
            case MessageCommands.SKYMONEY_CHARGE_UP_MESSAGE /* 289 */:
                processRecharge_Card_Message();
                break;
            case 290:
                processRecharge_Consume_Message();
                break;
            case MessageCommands.RECHARGE_NEW_MOBILE_PLT_MESSAGE /* 299 */:
                processRecharge_New_Mobile_PLT_Message();
                break;
            case MessageCommands.BAORUAN_PAY_MESSAGE /* 603 */:
            case MessageCommands.YEEPAY_PAY_MESSAGE /* 623 */:
            case MessageCommands.DANEL_BUY_COIN_MESSAGE /* 629 */:
            case MessageCommands.UC_BUY_COIN_MESSAGE /* 649 */:
                processRecharge_Card_Message_Channel();
                break;
            case MessageCommands.GET_ALIPAY_ENCYPT_MESSAGE /* 651 */:
                processSecretValu();
                break;
            case MessageCommands.ALIPAY_CHARGEUP_MESSAGE /* 653 */:
                processSecretAliPayResult();
                break;
            case MessageCommands.UMP_APPLY_ORDER_MSG /* 709 */:
                processOrderNo();
                break;
        }
    }

    public void processOrderNo() {
        this.state = this.attct.readBuffer.getByte();
        this.url = this.attct.readBuffer.getString();
        this.attct.setLoadingState(NOLOADING);
        if (this.state == 1) {
            PaymentBrowser.open(this, this.url);
        } else {
            this.attct.addMsg("申请订单失败" + this.url);
        }
    }

    public void processRecharge_Card_Message() {
        this.attct.setLoadingState(NOLOADING);
        if (this.attct.readBuffer.getByte() == 1) {
            this.viewStateOfDialog = (byte) 1;
            this.view_infor = "充值信息已经提交，请稍候到“查询&兑换元宝”中查看结果！";
        } else {
            this.viewStateOfDialog = (byte) 2;
            this.view_infor = this.attct.readBuffer.getString();
        }
    }

    public void processRecharge_Card_Message_Channel() {
        this.attct.setLoadingState(NOLOADING);
        if (this.attct.readBuffer.getByte() == 1) {
            this.viewStateOfDialog = (byte) 1;
            this.view_infor = this.attct.readBuffer.getString();
        } else {
            this.viewStateOfDialog = (byte) 2;
            this.view_infor = this.attct.readBuffer.getString();
        }
    }

    public void processRecharge_Consume_Message() {
        this.attct.setLoadingState(LOADINGBACK);
        if (this.attct.readBuffer.getByte() == 1) {
            this.worldAlertMessage = this.attct.readBuffer.getString();
            try {
                ((UI_TextBox) this.f1646ui.getUI((byte) 0)).setString(this.worldAlertMessage);
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        } else {
            this.worldAlertMessage = this.attct.readBuffer.getString();
        }
        this.attct.addMsg(this.worldAlertMessage);
    }

    public void processRecharge_New_Mobile_PLT_Message() {
        if ("CARD_KEY".equals(this.RechargeType)) {
            CardRechargeUi.result(this);
            return;
        }
        this.attct.setLoadingState(NOLOADING);
        if (this.attct.readBuffer.getByte() == 1) {
            this.viewStateOfDialog = (byte) 1;
            this.view_infor = "服务器出错，请重新尝试!";
        } else {
            this.viewStateOfDialog = (byte) 2;
            this.view_infor = this.attct.readBuffer.getString();
        }
    }

    public void processSecretValu() {
        this.attct.setLoadingState(NOLOADING);
        switch (this.attct.readBuffer.getByte()) {
            case 1:
                final String string = this.attct.readBuffer.getString();
                new Thread(new Runnable() { // from class: com.t4game.T4gameRecharge.1
                    @Override // java.lang.Runnable
                    public void run() {
                        String pay = new PayTask(J2ABMIDletActivity.DEFAULT_ACTIVITY).pay(string, true);
                        Message message = new Message();
                        message.what = 1;
                        message.obj = pay;
                        J2ABMIDletActivity.DEFAULT_ACTIVITY.mHandler.sendMessage(message);
                    }
                }).start();
                break;
        }
    }

    @Override // com.t4game.IRecharge
    public void processServiveListMessage(byte b, String str) {
        if (b == 1) {
            String string = this.attct.readBuffer.getString();
            String string2 = this.attct.readBuffer.getString();
            this.MaxInput = this.attct.readBuffer.getInt();
            this.query_msg = string;
            this.query_log = string2;
            query(string, string2);
            return;
        }
        if (b == 2) {
            processChargeList_Message(str);
        } else if (b == 3) {
            String string3 = this.attct.readBuffer.getString();
            String string4 = this.attct.readBuffer.getString();
            this.MaxInput = this.attct.readBuffer.getInt();
            query(string3, string4);
        }
    }

    @Override // com.t4game.IRecharge
    public void processkeyEvent(int i) {
        switch (this.dialogId) {
            case -1:
                String str = this.chargeType;
                if (!str.equals("ALIPAY")) {
                    if (!str.equals("UMPAY")) {
                        recharges(i);
                        break;
                    } else {
                        this.istag = false;
                        onPressedOfUMPAYRecharge(i);
                        break;
                    }
                } else {
                    this.istag = false;
                    onPressedOfAliPayRecharge(i);
                    break;
                }
            case 120:
                query(i);
                break;
        }
    }

    @Override // com.t4game.IRecharge
    public void release() {
        if (this.f1646ui != null) {
            this.f1646ui.release();
        }
        this.attct = null;
        this.worldAlertMessage = null;
        this.viewStateOfDialog = (byte) 0;
        this.smstxt = null;
        this.smsUrl = null;
        this.chargeMoney = null;
    }

    public void releaseServiceList() {
        this.ServiceIntro = null;
        this.ServiceList = null;
        this.ServiceListId = null;
    }

    @Override // com.t4game.IRecharge
    public boolean sendAliPay_Message(String str, String str2, String str3, String str4, String str5) {
        this.attct.setLoadingState(ONLOADING);
        this.attct.sendBuffer.clearSend();
        this.attct.sendBuffer.putInt(this.PKId);
        this.attct.sendBuffer.putString(str);
        this.attct.sendBuffer.putString(str2);
        this.attct.sendBuffer.putString(str3);
        this.attct.sendBuffer.putString(str4);
        this.attct.sendBuffer.putString(str5);
        return this.attct.network.SendData(MessageCommands.ALIPAY_CHARGEUP_MESSAGE, this.attct.sendBuffer.toBuffer());
    }

    @Override // com.t4game.jianghv.alipay.IAliPayMessage
    public void sendAliPay_MessageAuthenticat(String str, String str2, String str3, String str4, String str5) {
        sendAliPay_Message(str, str2, str3, str4, str5);
    }

    @Override // com.t4game.IRecharge
    public boolean sendSecretKey_AliPay_Message(String str, String str2, String str3, int i) {
        this.attct.setLoadingState(ONLOADING);
        this.attct.sendBuffer.clearSend();
        this.attct.sendBuffer.putInt(this.PKId);
        this.attct.sendBuffer.putString(str);
        this.attct.sendBuffer.putString(str2);
        this.attct.sendBuffer.putString(str3);
        this.attct.sendBuffer.putInt(i);
        return this.attct.network.SendData(MessageCommands.GET_ALIPAY_ENCYPT_MESSAGE, this.attct.sendBuffer.toBuffer());
    }

    public void showAlert(String str, int i) {
        this.attct.showAlert(str, i);
    }

    public void showCanvas() {
        this.attct.showCanvas();
    }

    public void stopMainRun() {
        this.attct.stopMainRun();
    }
}
