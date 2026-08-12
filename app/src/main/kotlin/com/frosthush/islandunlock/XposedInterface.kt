package com.frosthush.islandunlock

import android.util.Log
import com.frosthush.islandunlock.BuildConfig
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam

/**
 * Xposed 模块入口：仅在 SystemUI 进程内解锁 HyperOS 焦点通知白名单。
 * 前提：LSPosed 中启用本模块，作用域勾选「系统界面 (com.android.systemui)」。
 */
class XposedInterface : IXposedHookLoadPackage {
    @Throws(Throwable::class)
    override fun handleLoadPackage(loadPackageParam: LoadPackageParam) {
        if (!loadPackageParam.isFirstApplication) return
        if (loadPackageParam.packageName == BuildConfig.APPLICATION_ID) return

        if (loadPackageParam.packageName == "com.android.systemui") {
            Log.i(TAG, "loaded into SystemUI, calling SystemUIFocusHook")
            SystemUIFocusHook(loadPackageParam.classLoader).startHook()
        }
    }

    companion object {
        private const val TAG = "FrostIsland"
    }
}
