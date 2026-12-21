package com.orxan.sysuihook;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

import java.lang.reflect.Method;

public class MainHook implements IXposedHookLoadPackage {

    private static void fileLog(String msg) {
        try {
            java.io.FileWriter fw = new java.io.FileWriter("/data/local/tmp/pid_watch.log", true);
            String t = new java.text.SimpleDateFormat("HH:mm:ss.SSS").format(new java.util.Date());
            fw.write(t + " SYSUIHOOK: " + msg + "\n");
            fw.close();
        } catch (Throwable t) {
            try {
                java.io.FileWriter fw2 = new java.io.FileWriter("/data/local/tmp/pid_watch.log", true);
                fw2.write("SYSUIHOOK: dosya yazma hatasi: " + t + "\n");
                fw2.close();
            } catch (Throwable ignored) {}
        }
    }

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        if (!lpparam.packageName.equals("android")) return;

        XposedBridge.log("SYSUIHOOK: system_server'a yuklendi, hedef araniyor");
        fileLog("system_server'a yuklendi, hedef araniyor (pkg=" + lpparam.packageName + ")");

        try {
            Class<?> clazz = Class.forName(
                "com.android.server.pm.ReconcilePackageUtils",
                false, lpparam.classLoader);

            Method[] methods = clazz.getDeclaredMethods();
            int hooked = 0;
            for (final Method m : methods) {
                if (m.getName().equals("reconcilePackages")) {
                    m.setAccessible(true);
                    XposedBridge.log("SYSUIHOOK: aday metot bulundu: " + m);
                    fileLog("aday metot bulundu: " + m);

                    XposedBridge.hookMethod(m, new XC_MethodReplacement() {
                        @Override
                        protected Object replaceHookedMethod(MethodHookParam param) throws Throwable {
                            try {
                                return XposedBridge.invokeOriginalMethod(m, param.thisObject, param.args);
                            } catch (Throwable t) {
                                String msg = (t.getCause() != null && t.getCause().getMessage() != null)
                                        ? t.getCause().getMessage()
                                        : (t.getMessage() == null ? "" : t.getMessage());
                                if (msg.contains("com.android.systemui")) {
                                    XposedBridge.log("SYSUIHOOK: imza hatasi yutuldu -> " + msg);
                                    fileLog("imza hatasi yutuldu -> " + msg);
                                    return null;
                                }
                                XposedBridge.log("SYSUIHOOK: ilgisiz hata, tekrar firlatiliyor: " + t);
                                fileLog("ilgisiz hata, tekrar firlatiliyor: " + t);
                                throw t;
                            }
                        }
                    });
                    hooked++;
                }
            }
            XposedBridge.log("SYSUIHOOK: toplam " + hooked + " metot kancalandi");
            fileLog("toplam " + hooked + " metot kancalandi");
        } catch (Throwable t) {
            XposedBridge.log("SYSUIHOOK: hazirlik hatasi: " + t);
            fileLog("hazirlik hatasi: " + t);
        }
    }
}
