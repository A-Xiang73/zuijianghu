package com.t4game;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Build;
import android.text.InputFilter;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.t4game.MonthlyWire;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import j2ab.android.app.J2ABMIDletActivity;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.SSLSocketFactory;

/* loaded from: classes.dex */
public final class MonthlyAccessClient {
    private static MonthlyAccessClient current;
    private static final ExecutorService worker = new ThreadPoolExecutor(1, 1, 30, TimeUnit.SECONDS, new ArrayBlockingQueue(1), new ThreadPoolExecutor.AbortPolicy());
    private final Activity activity;
    private boolean busy;
    private final EditText code;
    private final TextView detail;
    private final AlertDialog dialog;
    private long expires;
    private final LinearLayout form;
    private final EditText name;
    private final Object owner = Authenticate.attct;
    private final EditText password;
    private final TextView status;
    private final Button submit;
    private boolean verified;
    private MonthlyWire wire;

    private MonthlyAccessClient(Activity activity) {
        this.activity = activity;
        ScrollView scrollView = new ScrollView(activity);
        this.form = new LinearLayout(activity);
        this.form.setOrientation(1);
        int i = (int) ((activity.getResources().getDisplayMetrics().density * 16.0f) + 0.5f);
        int i2 = i / 2;
        this.form.setPadding(i, i2, i, i2);
        scrollView.addView(this.form);
        this.status = new TextView(activity);
        this.status.setText("验证账号后可查询有效期、绑定或续费。");
        this.form.addView(this.status);
        this.name = input("游戏账号", 1, 64);
        this.name.setText(Defaults.userInfo[0]);
        this.password = input("账号密码", MessageCommands.ROLE_SKILL_DETAILS_MESSAGE, 128);
        this.code = input("月卡兑换码", MessageCommands.ROLE_SKILL_DETAILS_MESSAGE, 96);
        this.code.setVisibility(8);
        this.detail = new TextView(activity);
        this.detail.setVisibility(8);
        this.form.addView(this.detail);
        this.dialog = new AlertDialog.Builder(activity).setTitle("月卡绑定与续费").setView(scrollView).setPositiveButton("验证账号", (DialogInterface.OnClickListener) null).setNegativeButton("关闭", (DialogInterface.OnClickListener) null).create();
        this.dialog.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.t4game.MonthlyAccessClient$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnDismissListener
            public final void onDismiss(DialogInterface dialogInterface) {
                MonthlyAccessClient.this.m1678lambda$new$0$comt4gameMonthlyAccessClient(dialogInterface);
            }
        });
        this.dialog.getWindow().addFlags(8192);
        this.dialog.getWindow().setSoftInputMode(16);
        this.dialog.show();
        this.submit = this.dialog.getButton(-1);
        this.submit.setOnClickListener(new View.OnClickListener() { // from class: com.t4game.MonthlyAccessClient$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MonthlyAccessClient.this.m1679lambda$new$1$comt4gameMonthlyAccessClient(view);
            }
        });
    }

    /* renamed from: lambda$new$0$com-t4game-MonthlyAccessClient, reason: not valid java name */
    /* synthetic */ void m1678lambda$new$0$comt4gameMonthlyAccessClient(DialogInterface dialogInterface) {
        if (current == this) {
            current = null;
        }
        forget();
    }

    /* renamed from: lambda$new$1$com-t4game-MonthlyAccessClient, reason: not valid java name */
    /* synthetic */ void m1679lambda$new$1$comt4gameMonthlyAccessClient(View view) {
        send();
    }

    public static String[] prepend(String[] strArr, String str) {
        String[] strArr2 = new String[strArr.length + 1];
        strArr2[0] = str;
        System.arraycopy(strArr, 0, strArr2, 1, strArr.length);
        return strArr2;
    }

    public static void openLogin() {
        final J2ABMIDletActivity j2ABMIDletActivity = J2ABMIDletActivity.DEFAULT_ACTIVITY;
        if (j2ABMIDletActivity == null || j2ABMIDletActivity.isFinishing()) {
            return;
        }
        j2ABMIDletActivity.runOnUiThread(new Runnable() { // from class: com.t4game.MonthlyAccessClient$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                MonthlyAccessClient.lambda$openLogin$2(j2ABMIDletActivity);
            }
        });
    }

    static /* synthetic */ void lambda$openLogin$2(Activity activity) {
        if (!GameCanvasController.isAuthenticate || !(Authenticate.attct instanceof T4game)) {
            return;
        }
        if (Build.VERSION.SDK_INT < 24) {
            Toast.makeText(activity, "此设备系统版本暂不支持安全月卡连接。", 1).show();
            return;
        }
        if (current != null) {
            if (current.live()) {
                return;
            } else {
                current.dialog.dismiss();
            }
        }
        current = new MonthlyAccessClient(activity);
    }

    private EditText input(String str, int i, int i2) {
        EditText editText = new EditText(this.activity);
        editText.setSingleLine(true);
        editText.setInputType(i);
        editText.setHint(str);
        editText.setContentDescription(str);
        editText.setSaveEnabled(false);
        editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(i2)});
        this.form.addView(editText);
        return editText;
    }

    private boolean live() {
        return current == this && !this.activity.isFinishing() && !this.activity.isDestroyed() && J2ABMIDletActivity.DEFAULT_ACTIVITY == this.activity && GameCanvasController.isAuthenticate && this.owner == Authenticate.attct;
    }

    private void forget() {
        if (this.wire != null) {
            try {
                this.wire.close();
            } catch (IOException e) {
            }
            this.wire = null;
        }
        this.password.setText("");
        this.code.setText("");
    }

    private void send() {
        MonthlyAccessClient monthlyAccessClient;
        if (!this.busy && live()) {
            final boolean z = this.verified;
            final String trim = this.name.getText().toString().trim();
            final String obj = z ? "" : this.password.getText().toString();
            final String trim2 = z ? this.code.getText().toString().trim() : "";
            if (trim.isEmpty()) {
                monthlyAccessClient = this;
            } else {
                if ((z || !obj.isEmpty()) && !(z && trim2.isEmpty())) {
                    if (!z) {
                        if (this.wire != null) {
                            try {
                                this.wire.close();
                            } catch (IOException e) {
                            }
                        }
                        this.wire = new MonthlyWire();
                    }
                    final String append = z ? "" : DeviceIdentity.append("monthly");
                    final MonthlyWire monthlyWire = this.wire;
                    this.busy = true;
                    this.submit.setEnabled(false);
                    this.name.setEnabled(false);
                    this.password.setEnabled(false);
                    this.code.setEnabled(false);
                    this.status.setText(z ? "正在核实兑换码…" : "正在验证账号…");
                    try {
                        worker.execute(new Runnable() { // from class: com.t4game.MonthlyAccessClient$$ExternalSyntheticLambda3
                            @Override // java.lang.Runnable
                            public final void run() {
                                MonthlyAccessClient.this.m1682lambda$send$5$comt4gameMonthlyAccessClient(z, monthlyWire, trim, obj, trim2, append);
                            }
                        });
                        return;
                    } catch (RejectedExecutionException e2) {
                        m1680lambda$send$3$comt4gameMonthlyAccessClient(monthlyWire, null, z);
                        return;
                    }
                }
                monthlyAccessClient = this;
            }
            monthlyAccessClient.status.setText(z ? "请输入月卡兑换码。" : "请输入账号和密码。");
        }
    }

    /* renamed from: lambda$send$5$com-t4game-MonthlyAccessClient, reason: not valid java name */
    /* synthetic */ void m1682lambda$send$5$comt4gameMonthlyAccessClient(boolean z, MonthlyWire monthlyWire, String str, String str2, String str3, String str4) {
        final boolean z2;
        final MonthlyWire monthlyWire2;
        if (!z) {
            try {
                monthlyWire.connect("pay.zjh.open91.cc.cd", 29001, (SSLSocketFactory) SSLSocketFactory.getDefault());
            } catch (Exception e) {
                z2 = z;
                monthlyWire2 = monthlyWire;
                this.activity.runOnUiThread(new Runnable() { // from class: com.t4game.MonthlyAccessClient$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        MonthlyAccessClient.this.m1681lambda$send$4$comt4gameMonthlyAccessClient(monthlyWire2, z2);
                    }
                });
            }
        }
        z2 = z;
        monthlyWire2 = monthlyWire;
        try {
            final MonthlyWire.Result request = monthlyWire2.request(str, str2, str3, z2, str4);
            this.activity.runOnUiThread(new Runnable() { // from class: com.t4game.MonthlyAccessClient$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    MonthlyAccessClient.this.m1680lambda$send$3$comt4gameMonthlyAccessClient(monthlyWire2, request, z2);
                }
            });
        } catch (Exception e2) {
            this.activity.runOnUiThread(new Runnable() { // from class: com.t4game.MonthlyAccessClient$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    MonthlyAccessClient.this.m1681lambda$send$4$comt4gameMonthlyAccessClient(monthlyWire2, z2);
                }
            });
        }
    }

    /* renamed from: lambda$send$4$com-t4game-MonthlyAccessClient, reason: not valid java name */
    /* synthetic */ void m1681lambda$send$4$comt4gameMonthlyAccessClient(MonthlyWire monthlyWire, boolean z) {
        m1680lambda$send$3$comt4gameMonthlyAccessClient(monthlyWire, null, z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: finish, reason: merged with bridge method [inline-methods] */
    public void m1680lambda$send$3$comt4gameMonthlyAccessClient(MonthlyWire monthlyWire, MonthlyWire.Result result, boolean z) {
        if (!live() || this.wire != monthlyWire) {
            try {
                monthlyWire.close();
                return;
            } catch (IOException e) {
                return;
            }
        }
        this.busy = false;
        this.submit.setEnabled(true);
        this.password.setText("");
        if (result != null && result.mayRetryCard) {
            this.verified = true;
            this.status.setText("账号  " + this.name.getText().toString().trim());
            this.detail.setText(result.message);
            this.detail.setVisibility(0);
            this.code.requestFocus();
        } else if (result == null || result.state == 0) {
            try {
                monthlyWire.close();
            } catch (IOException e2) {
            }
            this.wire = null;
            this.verified = false;
            this.status.setText(result != null ? result.message : z ? "绑定结果待核实，请重新验证账号后用原卡查询。" : "安全连接未完成，请稍后再试。");
        } else {
            this.verified = true;
            this.expires = result.expiry;
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA);
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
            this.status.setText("账号  " + this.name.getText().toString().trim() + Defaults.CUTSTRING + (this.expires > 0 ? "有效至 " + simpleDateFormat.format(new Date(this.expires)) + "（北京时间）" : "当前无有效月卡"));
            String str = z ? result.message : "";
            if (result.pending > 0) {
                str = str + "\n待角色入账 " + String.format(Locale.ROOT, "%d.%02d", Long.valueOf(result.pending / 100), Long.valueOf(result.pending % 100)) + " 金元宝";
            }
            this.detail.setText(str.trim());
            this.detail.setVisibility(str.trim().isEmpty() ? 8 : 0);
            if (z) {
                this.code.setText("");
            }
        }
        if (!this.verified) {
            this.detail.setVisibility(8);
        }
        this.name.setVisibility(this.verified ? 8 : 0);
        this.name.setEnabled(!this.verified);
        this.password.setEnabled(!this.verified);
        this.code.setEnabled(this.verified);
        this.password.setVisibility(this.verified ? 8 : 0);
        this.code.setVisibility(this.verified ? 0 : 8);
        this.submit.setText(this.verified ? "绑定／续费" : "验证账号");
    }
}
