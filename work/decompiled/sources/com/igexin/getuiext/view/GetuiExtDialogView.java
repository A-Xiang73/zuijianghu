package com.igexin.getuiext.view;

import android.R;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.NinePatch;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.NinePatchDrawable;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.alipay.sdk.cons.C0180c;
import com.igexin.download.Downloads;
import com.igexin.download.SdkDownLoader;
import com.igexin.getuiext.data.C0505a;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.data.Consts;
import com.igexin.getuiext.p066a.C0504a;
import com.igexin.getuiext.service.GetuiExtService;
import com.igexin.getuiext.util.C0518b;
import com.igexin.getuiext.util.C0524h;
import com.t4game.Defaults;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class GetuiExtDialogView {
    public static TextView appNameTextView;

    /* renamed from: c */
    static Activity f1436c;
    public static ImageView clickDownImageView;
    public static LinearLayout clickDownLinearLayout;
    public static LinearLayout clickListLinearLayout;
    public static ImageView closeImageView;
    public static Context context;
    public static String filePath;
    public static Intent itent;
    public static ImageView logoImageView;
    public static TextView manageTextView;
    public static TextView needSizeTextView;
    public static TextView nextTextView;
    public static ProgressBar progressBar;
    public static TextView recInstall1;
    public static TextView recInstall2;
    public static TextView recInstall3;
    public static TextView recInstall4;
    public static ProgressBar recProgressBar1;
    public static ProgressBar recProgressBar2;
    public static ProgressBar recProgressBar3;
    public static ProgressBar recProgressBar4;
    public static TextView recommend1TextView;
    public static TextView recommend2TextView;
    public static TextView recommend3TextView;
    public static TextView recommend4TextView;
    public static ImageView recommendImageView1;
    public static ImageView recommendImageView2;
    public static ImageView recommendImageView3;
    public static ImageView recommendImageView4;
    public static TextView sizeTextView;
    public static TextView statusTextView1;
    public static TextView statusTextView2;
    public static TextView statusTextView3;
    public static TextView statusTextView4;
    public static TextView titleTextView;
    public static TextView updateMsg1TextView;
    public static TextView updateMsg2TextView;
    public static TextView updateMsgTextView;
    public static ImageView uploadImageView;
    public static TextView uploadStatusTextView;
    public static TextView versionTextView;
    public static TextView wifiTextView;

    /* renamed from: a */
    static boolean f1434a = false;

    /* renamed from: b */
    static String f1435b = "";

    /* renamed from: d */
    static int f1437d = 0;

    /* renamed from: g */
    private static int f1440g = 0;
    public static List applists = new ArrayList();

    /* renamed from: e */
    static List f1438e = new ArrayList();
    public static int downloadId = -1;
    public static Handler handler = null;

    /* renamed from: f */
    static View.OnClickListener f1439f = new ViewOnClickListenerC0533i();

    public static View ShowDialogView(Intent intent, boolean z, Activity activity, int i) {
        String str;
        NinePatchDrawable ninePatchDrawable;
        f1440g = 0;
        downloadId = i;
        handler = new HandlerC0525a();
        f1438e.clear();
        f1436c = activity;
        context = activity;
        f1435b = intent.getStringExtra("pkgname");
        itent = intent;
        LayoutInflater from = LayoutInflater.from(context);
        int resId = getResId(context, "increment_popup_dialog", "layout");
        if (resId == 0) {
            return null;
        }
        View inflate = from.inflate(resId, (ViewGroup) null);
        View findViewById = inflate.findViewById(getResId(context, "m_background", "id"));
        try {
            Bitmap decodeStream = BitmapFactory.decodeStream(context.getAssets().open("inc_bg.9.png"));
            byte[] ninePatchChunk = decodeStream.getNinePatchChunk();
            if (NinePatch.isNinePatchChunk(ninePatchChunk) && (ninePatchDrawable = new NinePatchDrawable(decodeStream, ninePatchChunk, new Rect(), null)) != null) {
                findViewById.setBackgroundDrawable(ninePatchDrawable);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        C0506b c0506b = (C0506b) GetuiExtService.appInfoMap.get(f1435b);
        titleTextView = (TextView) inflate.findViewById(getResId(context, "app_name_title", "id"));
        titleTextView.setText(String.format("%1$s正在升级...", intent.getStringExtra(C0180c.f349e)));
        appNameTextView = (TextView) inflate.findViewById(getResId(context, "app_name", "id"));
        appNameTextView.setText(intent.getStringExtra(C0180c.f349e));
        versionTextView = (TextView) inflate.findViewById(getResId(context, "app_version", "id"));
        versionTextView.setText(String.format("版本:%1$s", intent.getStringExtra("versionName")));
        uploadStatusTextView = (TextView) inflate.findViewById(getResId(context, "upload_status", "id"));
        uploadStatusTextView.setText("更新");
        long longExtra = intent.getLongExtra("fullSize", 0L);
        long longExtra2 = intent.getLongExtra("diffSize", 0L);
        sizeTextView = (TextView) inflate.findViewById(getResId(context, "app_size", "id"));
        sizeTextView.setText(String.format("大小:%1$s", String.format("%.2f", Float.valueOf(longExtra / 1048576.0f)) + "M"));
        if (longExtra2 > 0) {
            sizeTextView.getPaint().setFlags(17);
            needSizeTextView = (TextView) inflate.findViewById(getResId(context, "app_need_size", "id"));
            needSizeTextView.setVisibility(0);
            needSizeTextView.setText(String.format("只需:%1$s", String.format("%.2f", Float.valueOf(longExtra2 / 1048576.0f)) + "M"));
            try {
                ImageView imageView = (ImageView) inflate.findViewById(getResId(context, "app_logo_province", "id"));
                imageView.setVisibility(0);
                imageView.setImageBitmap(BitmapFactory.decodeStream(context.getAssets().open("inc_province.png")));
            } catch (IOException e2) {
            }
        }
        String[] split = intent.getStringExtra(Downloads.COLUMN_DESCRIPTION).split("<br>");
        if (split != null && split.length > 0) {
            updateMsgTextView = (TextView) inflate.findViewById(getResId(context, "update_msg", "id"));
            updateMsgTextView.setText("更新说明:");
            updateMsg1TextView = (TextView) inflate.findViewById(getResId(context, "update_msg1", "id"));
            updateMsg1TextView.setText(split[0].toString());
            updateMsg2TextView = (TextView) inflate.findViewById(getResId(context, "update_msg2", "id"));
            if (split.length > 1) {
                updateMsg2TextView.setText(split[1].toString());
            }
        }
        logoImageView = (ImageView) inflate.findViewById(getResId(context, "app_logo", "id"));
        Bitmap imageFromAssetsFile = GetuiExtService.getInstance().getImageFromAssetsFile("inc-default.png");
        if (imageFromAssetsFile != null) {
            logoImageView.setImageBitmap(imageFromAssetsFile);
        } else {
            logoImageView.setImageResource(R.drawable.sym_def_app_icon);
        }
        refreshAppLogoImage(0, intent.getStringExtra("appIcon"), logoImageView);
        try {
            uploadImageView = (ImageView) inflate.findViewById(getResId(context, "click_upload", "id"));
            uploadImageView.setImageBitmap(BitmapFactory.decodeStream(context.getAssets().open("inc_update.png")));
            closeImageView = (ImageView) inflate.findViewById(getResId(context, "close", "id"));
            closeImageView.setImageBitmap(BitmapFactory.decodeStream(context.getAssets().open("inc_icon_close.png")));
            clickDownImageView = (ImageView) inflate.findViewById(getResId(context, "click_down_img", "id"));
            clickDownImageView.setImageBitmap(BitmapFactory.decodeStream(context.getAssets().open("inc_click_down.png")));
            clickDownLinearLayout = (LinearLayout) inflate.findViewById(getResId(context, "click_down", "id"));
            clickDownLinearLayout.setBackgroundDrawable(Drawable.createFromStream(context.getAssets().open("inc_more.png"), null));
            clickListLinearLayout = (LinearLayout) inflate.findViewById(getResId(context, "down_click_linearLayout", "id"));
            clickListLinearLayout.setBackgroundDrawable(Drawable.createFromStream(context.getAssets().open("inc_bg2.png"), null));
        } catch (IOException e3) {
            e3.printStackTrace();
        }
        ((TextView) inflate.findViewById(getResId(context, "other_operation", "id"))).setText("还可以进行以下操作：");
        manageTextView = (TextView) inflate.findViewById(getResId(context, "manage_app", "id"));
        try {
            manageTextView.setBackgroundDrawable(new BitmapDrawable(BitmapFactory.decodeStream(context.getAssets().open("inc_btn_normal.png"))));
        } catch (IOException e4) {
            e4.printStackTrace();
        }
        manageTextView.setText("管理此应用");
        wifiTextView = (TextView) inflate.findViewById(getResId(context, "wifi_download", "id"));
        try {
            wifiTextView.setBackgroundDrawable(new BitmapDrawable(BitmapFactory.decodeStream(context.getAssets().open("inc_btn_focus.png"))));
        } catch (IOException e5) {
            e5.printStackTrace();
        }
        wifiTextView.setText("WiFi下下载");
        nextTextView = (TextView) inflate.findViewById(getResId(context, "next_time", "id"));
        nextTextView.setText("下次再说");
        nextTextView.getPaint().setFlags(9);
        progressBar = (ProgressBar) inflate.findViewById(getResId(context, "app_progress", "id"));
        if (z) {
            try {
                uploadImageView.setImageBitmap(BitmapFactory.decodeStream(context.getAssets().open("inc_pause.png")));
                uploadStatusTextView.setText("暂停");
                f1440g = 1;
            } catch (IOException e6) {
            }
        }
        uploadImageView.setOnClickListener(new ViewOnClickListenerC0526b(z, c0506b));
        closeImageView.setOnClickListener(new ViewOnClickListenerC0527c(c0506b));
        manageTextView.setOnClickListener(new ViewOnClickListenerC0528d(c0506b));
        wifiTextView.setOnClickListener(new ViewOnClickListenerC0529e(c0506b));
        clickDownLinearLayout.setOnClickListener(new ViewOnClickListenerC0530f());
        nextTextView.setOnClickListener(new ViewOnClickListenerC0531g(c0506b));
        int size = applists.size();
        if (size > 0) {
            TextView textView = (TextView) inflate.findViewById(getResId(context, "maybe", "id"));
            if (textView != null) {
                textView.setVisibility(0);
                textView.setText("您可能还喜欢如下应用：");
            }
            if (size > 4) {
                size = 4;
            }
            BitmapDrawable bitmapDrawable = null;
            try {
                bitmapDrawable = new BitmapDrawable(BitmapFactory.decodeStream(context.getAssets().open("inc_setup_bg.png")));
            } catch (IOException e7) {
            }
            int i2 = 0;
            String str2 = "";
            while (i2 < size) {
                switch (i2) {
                    case 0:
                        inflate.findViewById(getResId(context, "recommend_lin1", "id")).setVisibility(0);
                        recommendImageView1 = (ImageView) inflate.findViewById(getResId(context, "recommend_logo1", "id"));
                        if (imageFromAssetsFile != null) {
                            recommendImageView1.setImageBitmap(imageFromAssetsFile);
                        } else {
                            recommendImageView1.setImageResource(R.drawable.sym_def_app_icon);
                        }
                        refreshAppLogoImage(i2 + 1, ((C0506b) applists.get(i2)).m1556d(), recommendImageView1);
                        recommend1TextView = (TextView) inflate.findViewById(getResId(context, "recommend1", "id"));
                        recommend1TextView.setText(((C0506b) applists.get(i2)).m1544a());
                        statusTextView1 = (TextView) inflate.findViewById(getResId(context, "status1", "id"));
                        recInstall1 = (TextView) inflate.findViewById(getResId(context, "rec_install1", "id"));
                        if (bitmapDrawable != null) {
                            recInstall1.setBackgroundDrawable(bitmapDrawable);
                        }
                        recInstall1.setText("点击安装");
                        recProgressBar1 = (ProgressBar) inflate.findViewById(getResId(context, "recommend_pro1", "id"));
                        C0534j c0534j = new C0534j();
                        c0534j.f1450b = (C0506b) applists.get(i2);
                        c0534j.f1451c = recommendImageView1;
                        c0534j.f1453e = statusTextView1;
                        c0534j.f1452d = recInstall1;
                        c0534j.f1454f = recProgressBar1;
                        f1438e.add(c0534j);
                        recommendImageView1.setOnClickListener(f1439f);
                        ((C0506b) applists.get(i2)).m1554c(i2 + 1);
                        break;
                    case 1:
                        inflate.findViewById(getResId(context, "recommend_lin2", "id")).setVisibility(0);
                        recommendImageView2 = (ImageView) inflate.findViewById(getResId(context, "recommend_logo2", "id"));
                        if (imageFromAssetsFile != null) {
                            recommendImageView2.setImageBitmap(imageFromAssetsFile);
                        } else {
                            recommendImageView2.setImageResource(R.drawable.sym_def_app_icon);
                        }
                        refreshAppLogoImage(i2 + 1, ((C0506b) applists.get(i2)).m1556d(), recommendImageView2);
                        recommend2TextView = (TextView) inflate.findViewById(getResId(context, "recommend2", "id"));
                        recommend2TextView.setText(((C0506b) applists.get(i2)).m1544a());
                        statusTextView2 = (TextView) inflate.findViewById(getResId(context, "status2", "id"));
                        recInstall2 = (TextView) inflate.findViewById(getResId(context, "rec_install2", "id"));
                        if (bitmapDrawable != null) {
                            recInstall2.setBackgroundDrawable(bitmapDrawable);
                        }
                        recInstall2.setText("点击安装");
                        recProgressBar2 = (ProgressBar) inflate.findViewById(getResId(context, "recommend_pro2", "id"));
                        C0534j c0534j2 = new C0534j();
                        c0534j2.f1450b = (C0506b) applists.get(i2);
                        c0534j2.f1451c = recommendImageView2;
                        c0534j2.f1453e = statusTextView2;
                        c0534j2.f1452d = recInstall2;
                        c0534j2.f1454f = recProgressBar2;
                        f1438e.add(c0534j2);
                        recommendImageView2.setOnClickListener(f1439f);
                        ((C0506b) applists.get(i2)).m1554c(i2 + 1);
                        break;
                    case 2:
                        inflate.findViewById(getResId(context, "recommend_lin3", "id")).setVisibility(0);
                        recommendImageView3 = (ImageView) inflate.findViewById(getResId(context, "recommend_logo3", "id"));
                        if (imageFromAssetsFile != null) {
                            recommendImageView3.setImageBitmap(imageFromAssetsFile);
                        } else {
                            recommendImageView3.setImageResource(R.drawable.sym_def_app_icon);
                        }
                        refreshAppLogoImage(i2 + 1, ((C0506b) applists.get(i2)).m1556d(), recommendImageView3);
                        recommend3TextView = (TextView) inflate.findViewById(getResId(context, "recommend3", "id"));
                        recommend3TextView.setText(((C0506b) applists.get(i2)).m1544a());
                        statusTextView3 = (TextView) inflate.findViewById(getResId(context, "status3", "id"));
                        recInstall3 = (TextView) inflate.findViewById(getResId(context, "rec_install3", "id"));
                        if (bitmapDrawable != null) {
                            recInstall3.setBackgroundDrawable(bitmapDrawable);
                        }
                        recInstall3.setText("点击安装");
                        recProgressBar3 = (ProgressBar) inflate.findViewById(getResId(context, "recommend_pro3", "id"));
                        C0534j c0534j3 = new C0534j();
                        c0534j3.f1450b = (C0506b) applists.get(i2);
                        c0534j3.f1451c = recommendImageView3;
                        c0534j3.f1453e = statusTextView3;
                        c0534j3.f1452d = recInstall3;
                        c0534j3.f1454f = recProgressBar3;
                        f1438e.add(c0534j3);
                        recommendImageView3.setOnClickListener(f1439f);
                        ((C0506b) applists.get(i2)).m1554c(i2 + 1);
                        break;
                    case 3:
                        inflate.findViewById(getResId(context, "recommend_lin4", "id")).setVisibility(0);
                        recommendImageView4 = (ImageView) inflate.findViewById(getResId(context, "recommend_logo4", "id"));
                        if (imageFromAssetsFile != null) {
                            recommendImageView4.setImageBitmap(imageFromAssetsFile);
                        } else {
                            recommendImageView4.setImageResource(R.drawable.sym_def_app_icon);
                        }
                        refreshAppLogoImage(i2 + 1, ((C0506b) applists.get(i2)).m1556d(), recommendImageView4);
                        recommend4TextView = (TextView) inflate.findViewById(getResId(context, "recommend4", "id"));
                        recommend4TextView.setText(((C0506b) applists.get(i2)).m1544a());
                        statusTextView4 = (TextView) inflate.findViewById(getResId(context, "status4", "id"));
                        recInstall4 = (TextView) inflate.findViewById(getResId(context, "rec_install4", "id"));
                        if (bitmapDrawable != null) {
                            recInstall4.setBackgroundDrawable(bitmapDrawable);
                        }
                        recInstall4.setText("点击安装");
                        recProgressBar4 = (ProgressBar) inflate.findViewById(getResId(context, "recommend_pro4", "id"));
                        C0534j c0534j4 = new C0534j();
                        c0534j4.f1450b = (C0506b) applists.get(i2);
                        c0534j4.f1451c = recommendImageView4;
                        c0534j4.f1453e = statusTextView4;
                        c0534j4.f1452d = recInstall4;
                        c0534j4.f1454f = recProgressBar4;
                        f1438e.add(c0534j4);
                        recommendImageView4.setOnClickListener(f1439f);
                        ((C0506b) applists.get(i2)).m1554c(i2 + 1);
                        break;
                }
                if (i2 >= 4 || ((C0506b) applists.get(i2)).m1570k() == null || ((C0506b) applists.get(i2)).m1570k().equals("")) {
                    str = str2;
                } else {
                    GetuiExtService.appInfoMap.put(((C0506b) applists.get(i2)).m1570k(), applists.get(i2));
                    str = str2.equals("") ? GetuiExtService.getBIData((C0506b) applists.get(i2), 1, false) : str2 + Defaults.CUTSTRING + GetuiExtService.getBIData((C0506b) applists.get(i2), 1, false);
                }
                i2++;
                str2 = str;
            }
            if (!str2.equals("")) {
                GetuiExtService.sendBIMessage(str2, Consts.BITYPE_RECOMMEND);
            }
        } else {
            inflate.findViewById(getResId(context, "maybe", "id")).setVisibility(8);
        }
        return inflate;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: b */
    public static void m1653b(Context context2, int i, String str, C0506b c0506b, boolean z) {
        if (z) {
            String m1644c = C0524h.m1644c(context2, c0506b.m1570k(), str);
            if (m1644c.equals(c0506b.m1564h()) || m1644c.equals(c0506b.m1562g())) {
                sendBroadcastInstall(i, str, c0506b, z);
            } else {
                Toast.makeText(context2, "安装包信息缺失，下次再试试！", 1).show();
            }
        } else {
            sendBroadcastInstall(i, str, c0506b, z);
        }
        ((NotificationManager) context2.getSystemService("notification")).cancel(C0518b.m1619a(i));
    }

    public static void changeInstallStatus(String str) {
        if (itent == null) {
            return;
        }
        try {
            if (str.equals(itent.getStringExtra(C0180c.f349e))) {
                uploadImageView.setImageBitmap(BitmapFactory.decodeStream(context.getAssets().open("inc_open.png")));
                uploadStatusTextView.setText("打开");
                f1440g = 4;
            } else {
                for (C0534j c0534j : f1438e) {
                    if (str.equals(c0534j.f1450b.m1570k())) {
                        c0534j.f1453e.setText("打开");
                        c0534j.f1449a = 4;
                    }
                }
            }
        } catch (IOException e) {
        }
    }

    public static void continueDownloadService(int i, C0506b c0506b, boolean z) {
        Intent intent = new Intent(Consts.INCREMENT_ACTION_DOWNLOAD_NOTI_CLICK);
        intent.putExtra("action", "run");
        intent.putExtra("id", i);
        context.sendBroadcast(intent);
        if (c0506b != null) {
            if (z) {
                GetuiExtService.uploadBIData(c0506b, 9, z);
            } else {
                GetuiExtService.uploadBIData(c0506b, 7, z);
            }
        }
    }

    public static Bitmap getHttpBitmap(String str) {
        Bitmap bitmap = null;
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
            httpURLConnection.setConnectTimeout(6000);
            httpURLConnection.setDoInput(true);
            httpURLConnection.setUseCaches(false);
            InputStream inputStream = httpURLConnection.getInputStream();
            bitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();
            return bitmap;
        } catch (Exception e) {
            return bitmap;
        }
    }

    public static int getResId(Context context2, String str, String str2) {
        return context2.getResources().getIdentifier(str, str2, context2.getApplicationInfo().packageName);
    }

    public static void pauseDownloadService(int i, C0506b c0506b, boolean z) {
        Intent intent = new Intent(Consts.INCREMENT_ACTION_DOWNLOAD_NOTI_CLICK);
        intent.putExtra("action", "pause");
        intent.putExtra("id", i);
        context.sendBroadcast(intent);
        if (c0506b != null) {
            if (z) {
                GetuiExtService.uploadBIData(c0506b, 8, z);
            } else {
                GetuiExtService.uploadBIData(c0506b, 6, z);
            }
        }
    }

    public static void refreshAppLogoImage(int i, String str, ImageView imageView) {
        new AsyncTaskC0532h(str, i).execute(new Void[0]);
    }

    public static void refreshDownloadSatus(int i, String str) {
        if (downloadId == i) {
            try {
                if ("pause".equals(str)) {
                    f1440g = 2;
                    uploadImageView.setImageBitmap(BitmapFactory.decodeStream(context.getAssets().open("inc_start.png")));
                    uploadStatusTextView.setText("继续");
                } else {
                    f1440g = 1;
                    uploadStatusTextView.setText("暂停");
                    uploadImageView.setImageBitmap(BitmapFactory.decodeStream(context.getAssets().open("inc_pause.png")));
                }
                return;
            } catch (IOException e) {
                return;
            }
        }
        for (C0534j c0534j : f1438e) {
            if (c0534j.f1455g == i) {
                if ("pause".equals(str)) {
                    c0534j.f1449a = 2;
                    c0534j.f1453e.setText("暂停");
                } else {
                    c0534j.f1449a = 1;
                    c0534j.f1453e.setText("正在下载");
                }
            }
        }
    }

    public static void sendBroadcastInstall(int i, String str, C0506b c0506b, boolean z) {
        Intent intent = new Intent(Consts.INCREMENT_ACTION);
        intent.putExtra("action", Consts.INCREMENT_ACTION_INSTALL);
        intent.putExtra("filepath", str);
        intent.putExtra("downloadId", i);
        intent.putExtra("verifyCode", Consts.verifyCode);
        context.sendBroadcast(intent);
        if (c0506b != null) {
            if (z) {
                GetuiExtService.uploadBIData(c0506b, 6, z);
            } else {
                GetuiExtService.uploadBIData(c0506b, 5, z);
            }
        }
    }

    public static int startDownloadService(C0506b c0506b, boolean z) {
        if (c0506b.m1568j() == null) {
            c0506b.m1563g(Consts.FULL);
        }
        String m1544a = c0506b.m1544a();
        String m1556d = c0506b.m1556d();
        String m1566i = c0506b.m1566i();
        SdkDownLoader instantiate = SdkDownLoader.getInstantiate(context);
        instantiate.setDownloadDir("/libs/tmp/");
        C0505a c0505a = new C0505a(m1566i, m1544a, m1556d);
        int newTask = instantiate.newTask(c0505a.m1541a(), c0505a.m1542b(), c0505a.m1543c(), z, Consts.DOWNLOAD_HANDLER_OWNER);
        GetuiExtService.DownLoadFormOriginalUrl(c0506b);
        if (GetuiExtService.basicDataHelper != null) {
            new C0504a(GetuiExtService.basicDataHelper).m1539a(newTask, c0506b);
        }
        return newTask;
    }

    public static void startOpenApp(String str) {
        context.startActivity(context.getPackageManager().getLaunchIntentForPackage(str));
    }

    public static void updateProcessBarStatus(int i, int i2, String str) {
        if (itent == null) {
            return;
        }
        C0506b c0506b = (C0506b) GetuiExtService.notificationInfoMap.get(Integer.valueOf(i));
        String stringExtra = itent.getStringExtra(C0180c.f349e);
        if (c0506b != null) {
            if (c0506b.m1544a().equals(stringExtra)) {
                progressBar.setProgress(i2);
                filePath = str;
                if (i2 == 100) {
                    try {
                        uploadImageView.setImageBitmap(BitmapFactory.decodeStream(context.getAssets().open("inc_setup.png")));
                        uploadStatusTextView.setText("安装");
                        f1440g = 3;
                        return;
                    } catch (IOException e) {
                        return;
                    }
                }
                return;
            }
            for (C0534j c0534j : f1438e) {
                if (c0506b.m1570k().equals(c0534j.f1450b.m1570k())) {
                    c0534j.f1454f.setProgress(i2);
                    c0534j.f1455g = i;
                    if (i2 == 100) {
                        c0534j.f1449a = 3;
                        c0534j.f1456h = str;
                        c0534j.f1453e.setText("安装");
                        return;
                    }
                    return;
                }
            }
        }
    }
}
