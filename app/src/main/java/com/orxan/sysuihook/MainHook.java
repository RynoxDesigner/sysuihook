package com.orxan.sysuihook;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;
import static de.robv.android.xposed.XposedHelpers.findAndHookMethod;

public class MainHook implements IXposedHookLoadPackage {
    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        if (!lpparam.packageName.equals("android")) return;

        XposedBridge.log("SYSUIHOOK: system_server'a yuklendi, test kancasi aktif");

        try {
            findAndHookMethod(
                "com.android.server.pm.PackageManagerService",
                lpparam.classLoader,
                "systemReady",
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        XposedBridge.log("SYSUIHOOK: systemReady cagrildi, kanca calisiyor");
                    }
                }
            );
        } catch (Throwable t) {
            XposedBridge.log("SYSUIHOOK: hook hatasi: " + t);
        }
    }
}
