package com.frosthush.islandunlock

import android.content.Context
import android.util.Log
import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XposedHelpers

/**
 * HyperOS 超级岛焦点通知白名单解锁。
 *
 * HyperOS 对"焦点通知/超级岛"有应用白名单限制，普通应用即使按官方规范在
 * 通知中注入 miui.focus.param 也不会被放行。本 Hook 在 SystemUI 进程中
 * 拦截 [NotificationSettingsManager.canShowFocus]/[canCustomFocus] 并强制
 * 返回 true，使所有应用均可发送焦点通知，以超级岛形态展示。
 *
 * 实现参考雹（Hail）的 SystemUIFocusHook（其参考 HyperIsland 的
 * UnlockAllFocusHook，来源 HyperCeiler）。所有 hook 均被 try-catch 包裹，
 * 目标方法不存在时静默跳过，不影响 SystemUI。
 */
class SystemUIFocusHook(private val classLoader: ClassLoader) {
    fun startHook() {
        Log.i(TAG, "attempting to load $TARGET_CLASS")
        val clazz = runCatching { classLoader.loadClass(TARGET_CLASS) }.getOrNull()
        if (clazz == null) {
            Log.w(TAG, "target class not found: $TARGET_CLASS")
            return
        }
        hookReturnTrue(clazz, "canShowFocus", Context::class.java, String::class.java)
        hookReturnTrue(clazz, "canCustomFocus", String::class.java)
    }

    private fun hookReturnTrue(clazz: Class<*>, methodName: String, vararg params: Class<*>) {
        runCatching {
            XposedHelpers.findAndHookMethod(
                clazz, methodName, *params,
                object : XC_MethodReplacement() {
                    override fun replaceHookedMethod(param: MethodHookParam): Any = true
                }
            )
            Log.i(TAG, "hooked $methodName")
        }.onFailure { Log.e(TAG, "hook $methodName failed: ${it.message}") }
    }

    private companion object {
        const val TAG = "FrostIsland"
        const val TARGET_CLASS = "miui.systemui.notification.NotificationSettingsManager"
    }
}
