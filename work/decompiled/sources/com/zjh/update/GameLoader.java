package com.zjh.update;

import dalvik.system.DexClassLoader;
import java.net.URL;

/* loaded from: classes.dex */
public final class GameLoader extends DexClassLoader {
    public GameLoader(String str, String str2, ClassLoader classLoader) {
        super(str, str2, null, classLoader);
    }

    public static boolean gameClass(String str) {
        return (!str.startsWith("com.t4game.") || str.equals("com.t4game.jianghv.alipay.IAliPayMessage") || str.equals("com.t4game.jianghv.R") || str.startsWith("com.t4game.jianghv.R$")) ? false : true;
    }

    @Override // java.lang.ClassLoader
    protected synchronized Class<?> loadClass(String str, boolean z) throws ClassNotFoundException {
        if (!gameClass(str)) {
            return super.loadClass(str, z);
        }
        Class<?> findLoadedClass = findLoadedClass(str);
        if (findLoadedClass == null) {
            findLoadedClass = findClass(str);
        }
        if (z) {
            resolveClass(findLoadedClass);
        }
        return findLoadedClass;
    }

    @Override // java.lang.ClassLoader
    public URL getResource(String str) {
        URL findResource = findResource(str);
        return findResource != null ? findResource : getParent().getResource(str);
    }
}
