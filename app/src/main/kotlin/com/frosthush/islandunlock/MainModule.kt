package com.frosthush.islandunlock

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface

/**
 * HyperOS 超级岛焦点通知白名单解锁（LSPosed 现代 Xposed API 101 / libxposed）。
 *
 * HyperOS 对"焦点通知/超级岛"有应用白名单限制，普通应用即使按官方规范在
 * 通知中注入 miui.focus.param 也不会被放行。本模块在 SystemUI 进程中把
 * NotificationSettingsManager.canShowFocus / canCustomFocus 的返回值强制替换为
 * true，使所有应用均可发送焦点通知，以超级岛形态展示。
 *
 * 参考雹（Hail）/HyperIsland/HyperCeiler 同款功能，改用 libxposed Hooker 拦截器模型。
 * 入口由 META-INF/xposed/java_init.list 声明，作用域见 META-INF/xposed/scope.list。
 */
@SuppressLint("PrivateApi", "BlockedPrivateApi")
class MainModule : XposedModule() {

    override fun onPackageReady(param: XposedModuleInterface.PackageReadyParam) {
        // 仅在 SystemUI 进程生效
        if (param.packageName != PACKAGE_SYSTEMUI) return
        try {
            val clazz = param.classLoader.loadClass(TARGET_CLASS)
            // canShowFocus(Context, String)：包名是否在「展示」白名单内
            try {
                val method = clazz.getMethod("canShowFocus", Context::class.java, String::class.java)
                hook(method).intercept(HookerReturnTrue())
                log(Log.INFO, TAG, "hooked canShowFocus")
            } catch (t: Throwable) {
                log(Log.ERROR, TAG, "hook canShowFocus failed", t)
            }
            // canCustomFocus(String)：包名是否在「自定义内容」白名单内
            try {
                val method = clazz.getMethod("canCustomFocus", String::class.java)
                hook(method).intercept(HookerReturnTrue())
                log(Log.INFO, TAG, "hooked canCustomFocus")
            } catch (t: Throwable) {
                log(Log.ERROR, TAG, "hook canCustomFocus failed", t)
            }
        } catch (t: Throwable) {
            log(Log.ERROR, TAG, "load $TARGET_CLASS failed", t)
        }
    }

    /** 拦截器：不调用原始方法，直接返回 true 表示放行 */
    private class HookerReturnTrue : XposedInterface.Hooker {
        override fun intercept(chain: XposedInterface.Chain): Any = true
    }

    private companion object {
        const val TAG = "FrostIsland"
        const val PACKAGE_SYSTEMUI = "com.android.systemui"
        const val TARGET_CLASS = "miui.systemui.notification.NotificationSettingsManager"
    }
}
