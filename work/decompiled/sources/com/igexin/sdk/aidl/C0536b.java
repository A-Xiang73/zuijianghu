package com.igexin.sdk.aidl;

import android.os.IBinder;
import android.os.Parcel;

/* renamed from: com.igexin.sdk.aidl.b */
/* loaded from: classes.dex */
class C0536b implements ICACallback {

    /* renamed from: a */
    private IBinder f1467a;

    C0536b(IBinder iBinder) {
        this.f1467a = iBinder;
    }

    @Override // android.os.IInterface
    public IBinder asBinder() {
        return this.f1467a;
    }

    @Override // com.igexin.sdk.aidl.ICACallback
    public boolean onAuthenticated(String str, String str2, String str3, long j) {
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            obtain.writeInterfaceToken("com.igexin.sdk.aidl.ICACallback");
            obtain.writeString(str);
            obtain.writeString(str2);
            obtain.writeString(str3);
            obtain.writeLong(j);
            this.f1467a.transact(1, obtain, obtain2, 0);
            obtain2.readException();
            return obtain2.readInt() != 0;
        } finally {
            obtain2.recycle();
            obtain.recycle();
        }
    }

    @Override // com.igexin.sdk.aidl.ICACallback
    public boolean onError(int i) {
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            obtain.writeInterfaceToken("com.igexin.sdk.aidl.ICACallback");
            obtain.writeInt(i);
            this.f1467a.transact(2, obtain, obtain2, 0);
            obtain2.readException();
            return obtain2.readInt() != 0;
        } finally {
            obtain2.recycle();
            obtain.recycle();
        }
    }
}
