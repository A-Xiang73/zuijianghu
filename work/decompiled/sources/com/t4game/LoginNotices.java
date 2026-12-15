package com.t4game;

import android.R;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.alipay.sdk.sys.C0203a;
import com.igexin.download.Downloads;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.midlet.MIDlet;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public final class LoginNotices {
    private static final String BUILTIN = "{\"schema\":1,\"updates\":[{\"id\":\"login-notices-20261117\",\"publishedAt\":\"2026-11-17\",\"title\":\"登录公告上线\",\"content\":\"登录页面右上角新增公告入口，可查看最新更新和历史公告。后续更新将同步公告，并在游戏内全服播报。\"}]}";
    private static final int GOLD = -9071;
    private static final int INK = -1378817;
    static final int MAX_BYTES = 262144;
    private static final int MUTED = -5718066;
    static final String URL = "https://39.109.109.38/client-updates/notices.json";
    private static NoticeWindow active;
    private static ArrayList<Entry> saved;
    private static final AtomicBoolean OPENING = new AtomicBoolean();
    private static final AtomicBoolean FETCHING = new AtomicBoolean();

    /* renamed from: UI */
    private static final Handler f1576UI = new Handler(Looper.getMainLooper());

    private LoginNotices() {
    }

    static int buttonWidth() {
        return Math.max(64, Defaults.f1521sf.stringWidth("公告") + 24);
    }

    static int buttonHeight() {
        return Math.max(32, Defaults.f1521sf.getHeight() + 14);
    }

    static int buttonY() {
        return Defaults.imageMenuNoMoney.getHeight() + 8;
    }

    public static void draw(Graphics graphics) {
        int color = graphics.getColor();
        int clipX = graphics.getClipX();
        int clipY = graphics.getClipY();
        int clipWidth = graphics.getClipWidth();
        int clipHeight = graphics.getClipHeight();
        Font font = graphics.getFont();
        int buttonWidth = buttonWidth();
        int buttonHeight = buttonHeight();
        int i = (Defaults.CANVAS_W - buttonWidth) - 12;
        int buttonY = buttonY();
        graphics.setClip(0, 0, Defaults.CANVAS_W, Defaults.CANVAS_H);
        graphics.setColor(15057530);
        graphics.fillRoundRect(i, buttonY, buttonWidth, buttonHeight, 10, 10);
        graphics.setColor(1261145);
        graphics.fillRoundRect(i + 1, buttonY + 1, buttonWidth - 2, buttonHeight - 2, 8, 8);
        graphics.setFont(Defaults.f1521sf);
        graphics.setColor(16770470);
        graphics.drawString("公告", i + (buttonWidth / 2), buttonY + ((buttonHeight - Defaults.f1521sf.getHeight()) / 2), 17);
        graphics.setFont(font);
        graphics.setColor(color);
        graphics.setClip(clipX, clipY, clipWidth, clipHeight);
    }

    public static boolean pointer(final AuthenticateCommon authenticateCommon) {
        if (authenticateCommon.screenId != 1 || authenticateCommon.errActive || !PointerUtil.isReleased) {
            return false;
        }
        if (!PointerUtil.isPointerInArea((Defaults.CANVAS_W - r0) - 12, buttonY(), buttonWidth(), buttonHeight())) {
            return false;
        }
        final Activity activity = MIDlet.DEFAULT_ACTIVITY;
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed() && OPENING.compareAndSet(false, true)) {
            activity.runOnUiThread(new Runnable() { // from class: com.t4game.LoginNotices.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        if (!activity.isFinishing() && !activity.isDestroyed() && authenticateCommon.screenId == 1 && !authenticateCommon.errActive) {
                            if (LoginNotices.active != null) {
                                return;
                            }
                            NoticeWindow unused = LoginNotices.active = new NoticeWindow(activity);
                            LoginNotices.active.show();
                            LoginNotices.refresh(activity.getApplicationContext());
                        }
                    } catch (WindowManager.BadTokenException e) {
                        NoticeWindow unused2 = LoginNotices.active = null;
                        Log.w("ZJHNotices", "Login window ended before notice opened", e);
                    } finally {
                        LoginNotices.OPENING.set(false);
                    }
                }
            });
        }
        return true;
    }

    static final class Entry {
        final String content;
        final String date;

        /* renamed from: id */
        final String f1577id;
        final String title;

        Entry(String str, String str2, String str3, String str4) {
            this.f1577id = str;
            this.date = str2;
            this.title = str3;
            this.content = str4;
        }
    }

    static String text(JSONObject jSONObject, String str, int i) throws Exception {
        Object obj = jSONObject.get(str);
        if (obj instanceof String) {
            String str2 = (String) obj;
            if (str2.trim().length() != 0 && str2.length() <= i) {
                return str2;
            }
        }
        throw new IOException("invalid announcement " + str);
    }

    static ArrayList<Entry> parse(String str) throws Exception {
        if (str.getBytes(Charset.forName(C0203a.f443l)).length > 262144) {
            throw new IOException("announcements too large");
        }
        JSONObject jSONObject = new JSONObject(str);
        if (!(jSONObject.get("schema") instanceof Integer) || jSONObject.getInt("schema") != 1) {
            throw new IOException("announcement schema");
        }
        JSONArray jSONArray = jSONObject.getJSONArray("updates");
        if (jSONArray.length() == 0 || jSONArray.length() > 256) {
            throw new IOException("announcement count");
        }
        ArrayList<Entry> arrayList = new ArrayList<>();
        HashSet hashSet = new HashSet();
        String str2 = "9999";
        int i = 0;
        while (i < jSONArray.length()) {
            JSONObject jSONObject2 = jSONArray.getJSONObject(i);
            String text = text(jSONObject2, "id", 80);
            String text2 = text(jSONObject2, "publishedAt", 32);
            if (!text.matches("[a-zA-Z0-9][a-zA-Z0-9._-]{0,79}") || !hashSet.add(text) || !text2.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}( [0-9]{2}:[0-9]{2})?") || text2.compareTo(str2) > 0) {
                throw new IOException("announcement identity/order");
            }
            arrayList.add(new Entry(text, text2, text(jSONObject2, Downloads.COLUMN_TITLE, 60), text(jSONObject2, "content", 3000)));
            i++;
            str2 = text2;
        }
        return arrayList;
    }

    static String read(InputStream inputStream, long j) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[4096];
        while (true) {
            int read = inputStream.read(bArr);
            if (read != -1) {
                if (byteArrayOutputStream.size() + read > 262144 || SystemClock.elapsedRealtime() > j) {
                    break;
                }
                byteArrayOutputStream.write(bArr, 0, read);
            } else {
                return new String(byteArrayOutputStream.toByteArray(), Charset.forName(C0203a.f443l));
            }
        }
        throw new IOException("announcement response limit");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void display(final ArrayList<Entry> arrayList, final String str) {
        f1576UI.post(new Runnable() { // from class: com.t4game.LoginNotices.2
            @Override // java.lang.Runnable
            public void run() {
                if (arrayList != null) {
                    ArrayList unused = LoginNotices.saved = arrayList;
                }
                if (LoginNotices.active != null) {
                    if (LoginNotices.saved != null) {
                        LoginNotices.active.entries = LoginNotices.saved;
                    }
                    LoginNotices.active.status.setText(str);
                    LoginNotices.active.render();
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void refresh(final Context context) {
        if (FETCHING.compareAndSet(false, true)) {
            if (active != null) {
                active.status.setText("正在获取最新公告…");
            }
            new Thread(new Runnable() { // from class: com.t4game.LoginNotices.3
                /* JADX WARN: Code restructure failed: missing block: B:24:0x0092, code lost:
                
                    if (r7 != null) goto L45;
                 */
                /* JADX WARN: Code restructure failed: missing block: B:25:0x00cf, code lost:
                
                    com.t4game.LoginNotices.FETCHING.set(false);
                 */
                /* JADX WARN: Code restructure failed: missing block: B:26:0x00d7, code lost:
                
                    return;
                 */
                /* JADX WARN: Code restructure failed: missing block: B:28:0x00cc, code lost:
                
                    r7.disconnect();
                 */
                /* JADX WARN: Code restructure failed: missing block: B:43:0x00ca, code lost:
                
                    if (r7 == null) goto L46;
                 */
                /* JADX WARN: Not initialized variable reg: 7, insn: 0x00d9: MOVE (r4 I:??[OBJECT, ARRAY]) = (r7 I:??[OBJECT, ARRAY]), block:B:58:0x00d9 */
                @Override // java.lang.Runnable
                /*
                    Code decompiled incorrectly, please refer to instructions dump.
                    To view partially-correct add '--show-bad-code' argument
                */
                public void run() {
                    /*
                        r11 = this;
                        java.lang.String r0 = "catalog"
                        java.lang.String r1 = "zjh_update_notices"
                        java.lang.String r2 = "ZJHNotices"
                        r3 = 0
                        r4 = 0
                        android.content.Context r5 = r1     // Catch: java.lang.Throwable -> Lbc java.lang.Exception -> Lbe
                        android.content.SharedPreferences r5 = r5.getSharedPreferences(r1, r3)     // Catch: java.lang.Throwable -> Lbc java.lang.Exception -> Lbe
                        java.lang.String r5 = r5.getString(r0, r4)     // Catch: java.lang.Throwable -> Lbc java.lang.Exception -> Lbe
                        if (r5 == 0) goto L25
                        java.util.ArrayList r5 = com.t4game.LoginNotices.parse(r5)     // Catch: java.lang.Exception -> L1e java.lang.Throwable -> Lbc
                        java.lang.String r6 = "正在获取最新公告…"
                        com.t4game.LoginNotices.access$400(r5, r6)     // Catch: java.lang.Exception -> L1e java.lang.Throwable -> Lbc
                    L1d:
                        goto L25
                    L1e:
                        r5 = move-exception
                        java.lang.String r6 = "Ignoring invalid cached announcements"
                        android.util.Log.w(r2, r6, r5)     // Catch: java.lang.Throwable -> Lbc java.lang.Exception -> Lbe
                        goto L1d
                    L25:
                        long r5 = android.os.SystemClock.elapsedRealtime()     // Catch: java.lang.Throwable -> Lbc java.lang.Exception -> Lbe
                        r7 = 15000(0x3a98, double:7.411E-320)
                        long r5 = r5 + r7
                        java.net.URL r7 = new java.net.URL     // Catch: java.lang.Throwable -> Lbc java.lang.Exception -> Lbe
                        java.lang.String r8 = "https://39.109.109.38/client-updates/notices.json"
                        r7.<init>(r8)     // Catch: java.lang.Throwable -> Lbc java.lang.Exception -> Lbe
                        java.net.URLConnection r7 = r7.openConnection()     // Catch: java.lang.Throwable -> Lbc java.lang.Exception -> Lbe
                        java.net.HttpURLConnection r7 = (java.net.HttpURLConnection) r7     // Catch: java.lang.Throwable -> Lbc java.lang.Exception -> Lbe
                        r8 = 5000(0x1388, float:7.006E-42)
                        r7.setConnectTimeout(r8)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        r7.setReadTimeout(r8)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        r7.setInstanceFollowRedirects(r3)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        r7.setUseCaches(r3)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        java.lang.String r8 = "Accept"
                        java.lang.String r9 = "application/json"
                        r7.setRequestProperty(r8, r9)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        int r8 = r7.getResponseCode()     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        r9 = 200(0xc8, float:2.8E-43)
                        if (r8 != r9) goto La1
                        int r9 = r7.getContentLength()     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        r10 = 262144(0x40000, float:3.67342E-40)
                        if (r9 > r10) goto La1
                        java.io.InputStream r8 = r7.getInputStream()     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        java.lang.String r5 = com.t4game.LoginNotices.read(r8, r5)     // Catch: java.lang.Throwable -> L95
                        if (r8 == 0) goto L6b
                        r8.close()     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                    L6b:
                        java.util.ArrayList r6 = com.t4game.LoginNotices.parse(r5)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        android.content.Context r8 = r1     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        android.content.SharedPreferences r1 = r8.getSharedPreferences(r1, r3)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        android.content.SharedPreferences$Editor r1 = r1.edit()     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        android.content.SharedPreferences$Editor r0 = r1.putString(r0, r5)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        boolean r0 = r0.commit()     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        if (r0 != 0) goto L88
                        java.lang.String r1 = "Announcement cache write failed"
                        android.util.Log.w(r2, r1)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                    L88:
                        if (r0 == 0) goto L8d
                        java.lang.String r0 = "更新公告"
                        goto L8f
                    L8d:
                        java.lang.String r0 = "已获取最新公告；本地保存失败，下次需联网查看。"
                    L8f:
                        com.t4game.LoginNotices.access$400(r6, r0)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        if (r7 == 0) goto Lcf
                        goto Lcc
                    L95:
                        r0 = move-exception
                        if (r8 == 0) goto La0
                        r8.close()     // Catch: java.lang.Throwable -> L9c
                        goto La0
                    L9c:
                        r1 = move-exception
                        r0.addSuppressed(r1)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                    La0:
                        throw r0     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                    La1:
                        java.io.IOException r0 = new java.io.IOException     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        java.lang.StringBuilder r1 = new java.lang.StringBuilder     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        r1.<init>()     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        java.lang.String r5 = "announcement HTTP response "
                        java.lang.StringBuilder r1 = r1.append(r5)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        java.lang.StringBuilder r1 = r1.append(r8)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        java.lang.String r1 = r1.toString()     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        r0.<init>(r1)     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                        throw r0     // Catch: java.lang.Exception -> Lba java.lang.Throwable -> Ld8
                    Lba:
                        r0 = move-exception
                        goto Lc0
                    Lbc:
                        r0 = move-exception
                        goto Lda
                    Lbe:
                        r0 = move-exception
                        r7 = r4
                    Lc0:
                        java.lang.String r1 = "Announcements unavailable"
                        android.util.Log.w(r2, r1, r0)     // Catch: java.lang.Throwable -> Ld8
                        java.lang.String r0 = "暂时无法获取最新公告，以下为已保存内容。可点击刷新重试。"
                        com.t4game.LoginNotices.access$400(r4, r0)     // Catch: java.lang.Throwable -> Ld8
                        if (r7 == 0) goto Lcf
                    Lcc:
                        r7.disconnect()
                    Lcf:
                        java.util.concurrent.atomic.AtomicBoolean r0 = com.t4game.LoginNotices.access$500()
                        r0.set(r3)
                        return
                    Ld8:
                        r0 = move-exception
                        r4 = r7
                    Lda:
                        if (r4 == 0) goto Ldf
                        r4.disconnect()
                    Ldf:
                        java.util.concurrent.atomic.AtomicBoolean r1 = com.t4game.LoginNotices.access$500()
                        r1.set(r3)
                        throw r0
                    */
                    throw new UnsupportedOperationException("Method not decompiled: com.t4game.LoginNotices.RunnableC05483.run():void");
                }
            }, "zjh-update-notices").start();
        }
    }

    private static final class NoticeWindow extends Dialog {
        final LinearLayout body;
        ArrayList<Entry> entries;
        final Button history;
        boolean historyMode;
        final Button latest;
        final ScrollView scroll;
        String selected;
        final TextView status;

        NoticeWindow(final Activity activity) {
            super(activity);
            requestWindowFeature(1);
            try {
                this.entries = LoginNotices.saved == null ? LoginNotices.parse(LoginNotices.BUILTIN) : LoginNotices.saved;
                LinearLayout column = column();
                column.setPadding(m1659dp(20), m1659dp(16), m1659dp(20), m1659dp(12));
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setColor(-15717310);
                gradientDrawable.setCornerRadius(m1659dp(14));
                gradientDrawable.setStroke(m1659dp(1), -4613279);
                column.setBackground(gradientDrawable);
                LinearLayout linearLayout = new LinearLayout(activity);
                linearLayout.setGravity(16);
                TextView label = label("江湖公告", 22, LoginNotices.GOLD);
                label.setTypeface(null, 1);
                linearLayout.addView(label, new LinearLayout.LayoutParams(0, -2, 1.0f));
                Button button = button("关闭");
                button.setContentDescription("关闭公告，返回登录");
                button.setOnClickListener(new View.OnClickListener() { // from class: com.t4game.LoginNotices.NoticeWindow.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        NoticeWindow.this.dismiss();
                    }
                });
                linearLayout.addView(button);
                column.addView(linearLayout);
                LinearLayout linearLayout2 = new LinearLayout(activity);
                this.latest = button("最新更新");
                this.history = button("历史公告");
                Button button2 = button("刷新");
                this.latest.setOnClickListener(new View.OnClickListener() { // from class: com.t4game.LoginNotices.NoticeWindow.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        NoticeWindow.this.historyMode = false;
                        NoticeWindow.this.selected = null;
                        NoticeWindow.this.render();
                    }
                });
                this.history.setOnClickListener(new View.OnClickListener() { // from class: com.t4game.LoginNotices.NoticeWindow.3
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        NoticeWindow.this.historyMode = true;
                        NoticeWindow.this.selected = null;
                        NoticeWindow.this.render();
                    }
                });
                button2.setOnClickListener(new View.OnClickListener() { // from class: com.t4game.LoginNotices.NoticeWindow.4
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        LoginNotices.refresh(activity.getApplicationContext());
                    }
                });
                linearLayout2.addView(this.latest, new LinearLayout.LayoutParams(0, m1659dp(46), 1.0f));
                linearLayout2.addView(this.history, new LinearLayout.LayoutParams(0, m1659dp(46), 1.0f));
                linearLayout2.addView(button2);
                column.addView(linearLayout2);
                this.status = label("正在获取最新公告…", 12, LoginNotices.MUTED);
                this.status.setPadding(0, m1659dp(6), 0, m1659dp(8));
                column.addView(this.status);
                this.scroll = new ScrollView(activity);
                this.scroll.setFillViewport(true);
                this.body = column();
                this.scroll.addView(this.body);
                column.addView(this.scroll, new LinearLayout.LayoutParams(-1, 0, 1.0f));
                setContentView(column);
                setCanceledOnTouchOutside(true);
                setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.t4game.LoginNotices.NoticeWindow.5
                    @Override // android.content.DialogInterface.OnDismissListener
                    public void onDismiss(DialogInterface dialogInterface) {
                        if (LoginNotices.active == NoticeWindow.this) {
                            NoticeWindow unused = LoginNotices.active = null;
                        }
                    }
                });
                render();
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }

        /* renamed from: dp */
        int m1659dp(int i) {
            return Math.round(i * getContext().getResources().getDisplayMetrics().density);
        }

        LinearLayout column() {
            LinearLayout linearLayout = new LinearLayout(getContext());
            linearLayout.setOrientation(1);
            return linearLayout;
        }

        TextView label(String str, int i, int i2) {
            TextView textView = new TextView(getContext());
            textView.setText(str);
            textView.setTextSize(i);
            textView.setTextColor(i2);
            return textView;
        }

        Button button(String str) {
            Button button = new Button(getContext());
            button.setText(str);
            button.setTextSize(14.0f);
            button.setTextColor(LoginNotices.INK);
            button.setMinWidth(m1659dp(64));
            button.setMinimumWidth(m1659dp(64));
            button.setMinHeight(m1659dp(44));
            button.setMinimumHeight(m1659dp(44));
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(-14660762);
            gradientDrawable.setCornerRadius(m1659dp(7));
            gradientDrawable.setStroke(m1659dp(1), -11370862);
            button.setBackground(gradientDrawable);
            button.setPadding(m1659dp(12), m1659dp(5), m1659dp(12), m1659dp(5));
            return button;
        }

        @Override // android.app.Dialog
        public void show() {
            super.show();
            DisplayMetrics displayMetrics = getContext().getResources().getDisplayMetrics();
            getWindow().setBackgroundDrawableResource(R.color.transparent);
            getWindow().setLayout(Math.min(displayMetrics.widthPixels - m1659dp(32), m1659dp(MessageCommands.COLLECT_SOUL_VIEW)), Math.round(displayMetrics.heightPixels * 0.88f));
        }

        void render() {
            Entry entry;
            this.body.removeAllViews();
            this.latest.setTextColor(this.historyMode ? LoginNotices.MUTED : LoginNotices.GOLD);
            this.history.setTextColor(this.historyMode ? LoginNotices.GOLD : LoginNotices.MUTED);
            this.latest.setSelected(!this.historyMode);
            this.history.setSelected(this.historyMode);
            if (!this.historyMode) {
                entry = this.entries.get(0);
            } else if (this.selected != null) {
                Iterator<Entry> it = this.entries.iterator();
                Entry entry2 = null;
                while (it.hasNext()) {
                    Entry next = it.next();
                    if (next.f1577id.equals(this.selected)) {
                        entry2 = next;
                    }
                }
                entry = entry2;
            } else {
                entry = null;
            }
            if (entry != null) {
                TextView label = label(entry.title, 20, LoginNotices.GOLD);
                label.setTypeface(null, 1);
                this.body.addView(label);
                TextView label2 = label(entry.date, 12, LoginNotices.MUTED);
                label2.setPadding(0, m1659dp(6), 0, m1659dp(14));
                this.body.addView(label2);
                TextView label3 = label(entry.content, 16, LoginNotices.INK);
                label3.setLineSpacing(m1659dp(5), 1.0f);
                label3.setTextIsSelectable(true);
                this.body.addView(label3);
                if (this.historyMode) {
                    Button button = button("返回历史列表");
                    button.setOnClickListener(new View.OnClickListener() { // from class: com.t4game.LoginNotices.NoticeWindow.6
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            NoticeWindow.this.selected = null;
                            NoticeWindow.this.render();
                        }
                    });
                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, m1659dp(44));
                    layoutParams.topMargin = m1659dp(18);
                    this.body.addView(button, layoutParams);
                }
            } else {
                Iterator<Entry> it2 = this.entries.iterator();
                while (it2.hasNext()) {
                    final Entry next2 = it2.next();
                    Button button2 = button(next2.title + Defaults.CUTSTRING + next2.date);
                    button2.setGravity(19);
                    button2.setAllCaps(false);
                    button2.setOnClickListener(new View.OnClickListener() { // from class: com.t4game.LoginNotices.NoticeWindow.7
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            NoticeWindow.this.selected = next2.f1577id;
                            NoticeWindow.this.render();
                        }
                    });
                    LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
                    layoutParams2.bottomMargin = m1659dp(8);
                    this.body.addView(button2, layoutParams2);
                }
            }
            this.scroll.scrollTo(0, 0);
        }
    }
}
