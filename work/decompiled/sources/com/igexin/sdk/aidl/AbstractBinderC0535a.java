package com.igexin.sdk.aidl;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;

/* renamed from: com.igexin.sdk.aidl.a */
/* loaded from: classes.dex */
public abstract class AbstractBinderC0535a extends Binder implements ICACallback {
    /* renamed from: a */
    public static ICACallback m1657a(IBinder iBinder) {
        if (iBinder == null) {
            return null;
        }
        IInterface queryLocalInterface = iBinder.queryLocalInterface("com.igexin.sdk.aidl.ICACallback");
        return (queryLocalInterface == null || !(queryLocalInterface instanceof ICACallback)) ? new C0536b(iBinder) : (ICACallback) queryLocalInterface;
    }

    @Override // android.os.Binder
    public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
        switch (i) {
            case 1:
                parcel.enforceInterface("com.igexin.sdk.aidl.ICACallback");
                boolean onAuthenticated = onAuthenticated(parcel.readString(), parcel.readString(), parcel.readString(), parcel.readLong());
                parcel2.writeNoException();
                parcel2.writeInt(onAuthenticated ? 1 : 0);
                return true;
            case 2:
                parcel.enforceInterface("com.igexin.sdk.aidl.ICACallback");
                boolean onError = onError(parcel.readInt());
                parcel2.writeNoException();
                parcel2.writeInt(onError ? 1 : 0);
                return true;
            case 1598968902:
                parcel2.writeString("com.igexin.sdk.aidl.ICACallback");
                return true;
            default:
                return super.onTransact(i, parcel, parcel2, i2);
        }
    }
}
