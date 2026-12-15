package com.t4game;

import android.os.SystemClock;

/* loaded from: classes.dex */
final class RealmSelection {
    private static final long RENEW_AT_MILLIS = 50000;
    private boolean awaitingReply;
    private MainMenu continuationMenu;
    private TcpNetwork loginSocket;
    private boolean mayContinue;
    private long requestedAt;
    private String selectedAccount;
    private String selectedId;
    private String[][] verifiedList;

    RealmSelection() {
    }

    static void accepted(T4game t4game, int i, String[][] strArr, int i2) {
        RealmSelection realmSelection = t4game.realmSelection;
        if (realmSelection == null || realmSelection != current()) {
            return;
        }
        boolean z = i == -1 && realmSelection.awaitingReply && realmSelection.loginSocket == Authenticate.getNetWorkInstance();
        realmSelection.awaitingReply = false;
        if (!z) {
            strArr = null;
        }
        realmSelection.verifiedList = strArr;
        realmSelection.mayContinue = z && i2 == 9 && realmSelection.selectedAccount != null && realmSelection.selectedAccount.equals(Defaults.userInfo[2]);
    }

    private static RealmSelection current() {
        IAuthenticate iAuthenticate = Authenticate.attct;
        if (iAuthenticate instanceof T4game) {
            return ((T4game) iAuthenticate).realmSelection;
        }
        return null;
    }

    private void forgetSelection() {
        this.mayContinue = false;
        this.continuationMenu = null;
        this.selectedId = null;
        this.selectedAccount = null;
    }

    private boolean fresh() {
        long elapsedRealtime = SystemClock.elapsedRealtime() - this.requestedAt;
        return elapsedRealtime >= 0 && elapsedRealtime < RENEW_AT_MILLIS && this.loginSocket == Authenticate.getNetWorkInstance();
    }

    static void leaving(MainMenu mainMenu, int i) {
        RealmSelection current = current();
        if (i == 6 || current == null || current.continuationMenu != mainMenu) {
            return;
        }
        current.forgetSelection();
    }

    static void loginSent(T4game t4game) {
        RealmSelection realmSelection = new RealmSelection();
        realmSelection.requestedAt = SystemClock.elapsedRealtime();
        realmSelection.loginSocket = Authenticate.getNetWorkInstance();
        realmSelection.awaitingReply = realmSelection.loginSocket != null;
        t4game.realmSelection = realmSelection;
    }

    static boolean needsLogin(String[][] strArr) {
        RealmSelection current = current();
        return (current == null || strArr == null || strArr != current.verifiedList || Defaults.isGuest || Defaults.isUserQuickLogin || current.fresh()) ? false : true;
    }

    static void rejected(T4game t4game) {
        t4game.realmSelection = null;
    }

    static void remember(MainMenu mainMenu, String str, String str2) {
        RealmSelection current = current();
        if (current != null && current.awaitingReply && current.fresh()) {
            current.continuationMenu = mainMenu;
            current.selectedId = str;
            current.selectedAccount = str2;
        }
    }

    static int takeSelection(MainMenu mainMenu, String[][] strArr) {
        RealmSelection current = current();
        if (current != null && current.continuationMenu == mainMenu) {
            String str = current.selectedId;
            boolean z = current.mayContinue && current.verifiedList == strArr && current.fresh();
            current.forgetSelection();
            if (z && str != null && strArr != null && !Defaults.isUserQuickLogin && !Defaults.isSelectFilsetServerQuickLogin) {
                for (int i = 0; i < strArr.length; i++) {
                    String[] strArr2 = strArr[i];
                    if (strArr2 != null && strArr2.length >= 6 && str.equals(strArr2[0]) && "".equals(strArr2[5])) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }
}
