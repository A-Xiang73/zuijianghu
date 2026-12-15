package com.igexin.getuiext.service;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import com.alipay.sdk.packet.AbstractC0194d;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.data.C0507c;
import com.igexin.getuiext.data.Consts;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.getuiext.service.f */
/* loaded from: classes.dex */
class HandlerC0514f extends Handler {
    HandlerC0514f() {
    }

    @Override // android.os.Handler
    public void handleMessage(Message message) {
        C0506b c0506b;
        GetuiExtService getuiExtService;
        Intent intent = (Intent) message.obj;
        if (message.what == 11000) {
            return;
        }
        if (message.what != 11001 || intent == null) {
            if (message.what == 11002) {
                Bundle data = message.getData();
                GetuiExtService.sendBIData(data.getString("BIData"), data.getString(AbstractC0194d.f416p));
                return;
            } else {
                if (message.what != 11003 || (c0506b = (C0506b) GetuiExtService.appInfoMap.get(message.getData().getString("pkgName"))) == null) {
                    return;
                }
                if (c0506b.m1572l() == null) {
                    GetuiExtService.uploadBIData(c0506b, 5, false);
                    return;
                } else {
                    GetuiExtService.uploadBIData(c0506b, 6, true);
                    return;
                }
            }
        }
        String stringExtra = intent.getStringExtra("action");
        if (Consts.INCREMENT_ACTION_UPDATE.equals(stringExtra)) {
            String stringExtra2 = intent.getStringExtra("pkgName");
            String stringExtra3 = intent.getStringExtra("versionCode");
            boolean booleanExtra = intent.getBooleanExtra("manual", false);
            String stringExtra4 = intent.getStringExtra("taskid");
            String stringExtra5 = intent.getStringExtra("sendId");
            String stringExtra6 = intent.getStringExtra("context");
            JSONObject m1646a = GetuiExtService.updateUtil.m1646a(GetuiExtService.context, stringExtra2, stringExtra3);
            if (m1646a != null) {
                new AsyncTaskC0515g(this, stringExtra5, stringExtra6, stringExtra4, booleanExtra).execute(m1646a);
                return;
            }
            return;
        }
        if (Consts.INCREMENT_ACTION_SEND.equals(stringExtra)) {
            getuiExtService = GetuiExtService.f1406d;
            getuiExtService.showMessageWarn(GetuiExtService.context, intent);
            return;
        }
        if (!Consts.INCREMENT_ACTION_BIND.equals(stringExtra) || System.currentTimeMillis() - C0507c.f1395b < Consts.TIME_24HOUR) {
            return;
        }
        String stringExtra7 = intent.getStringExtra("cid");
        Consts.CID = stringExtra7;
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("action", stringExtra);
            jSONObject.put("cid", stringExtra7);
            jSONObject.put("app_id", Consts.APPID);
            jSONObject.put("pkgname", GetuiExtService.context.getPackageName());
            jSONObject.put("inc_version", Consts.VERSION);
            String sendData = GetuiExtService.sendData(Consts.DELIVER_URL, jSONObject.toString(), GetuiExtService.DEFAULT_RETRY_TIMES);
            if (sendData != null) {
                try {
                    if ("1".equals(new JSONObject(sendData).getString("result"))) {
                        long currentTimeMillis = System.currentTimeMillis();
                        long j = currentTimeMillis - C0507c.f1394a;
                        GetuiExtService.m1601c(currentTimeMillis);
                        if (j > 259200000) {
                            GetuiExtService.m1602d(currentTimeMillis);
                        }
                    }
                } catch (JSONException e) {
                }
            }
        } catch (JSONException e2) {
            e2.printStackTrace();
        }
    }
}
