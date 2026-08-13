# focus-unlock-module

移除 HyperOS 焦点通知白名单限制的通用 Xposed / LSPosed 模块。

HyperOS 对「焦点通知 / 超级岛」有应用白名单限制：普通应用即使按官方规范在通知中注入 `miui.focus.param` 参数，也不会被系统放行。启用本模块后，白名单限制被解除，未在白名单内的应用也可以超级岛 / 焦点通知形态展示通知。

## 适配版本

- 使用 LSPosed 现代 Xposed API（libxposed），`module.prop` 声明 `minApiVersion=101` / `targetApiVersion=101`。
- 需要 **LSPosed（API 101）** 及以上版本，即约 **LSPosed 1.10** 或更新；在 LSPosed 模块列表右上角显示为 `api101`（而非 legacy）。
- 适配 **Xiaomi HyperOS**（OS2 / OS3）的 SystemUI。

## 使用方法

1. 在 LSPosed 中启用本模块；
2. 作用域勾选「系统界面（com.android.systemui）」；
3. 按 LSPosed 提示重启 SystemUI（或重启手机）；
4. 之后任何应用发送带 `miui.focus.param` 的焦点通知即可正常上岛。

## 实现原理

在 SystemUI 进程中 Hook `miui.systemui.notification.NotificationSettingsManager`：

- `canShowFocus(Context, String)` —— 包名是否在「展示」白名单内；
- `canCustomFocus(String)` —— 包名是否在「自定义内容」白名单内。

两者强制返回 `true`，从而放行所有应用的焦点通知。Hook 使用 libxposed 的 `Hooker` 拦截器模型（`intercept` 直接返回 `true`），入口为 `XposedModule.onPackageReady`。

## 代码来源

本模块的 Hook 实现参考自以下项目（宽松或同许可，可直接复用）：

- [Hail（雹）](https://github.com/aistra0528/Hail)（GPL-3.0）：`SystemUIFocusHook`——hook 目标方法与本模块一致；
- [HyperIsland](https://github.com/1812z/HyperIsland)（MIT）：`UnlockAllFocusHook`——实现结构参考。

功能设计灵感来源于 [HyperCeiler](https://github.com/ReChronoRain/HyperCeiler)（AGPL-3.0）的「系统界面 - 移除焦点通知白名单」功能；本模块**未复制 HyperCeiler 的任何代码**，仅参考其公开的功能描述（hook 同一组系统方法），功能与实现思路本身不受版权限制。

## 许可

GPL-3.0

---

关于霜息（FrostHush）：[霜息](https://github.com/Yizhou147/FrostHush) 是一款安卓专注应用，通过 Shizuku 暂停所选应用帮助保持专注。霜息已内置与本模块等效的焦点通知白名单解锁能力（作为应用内模块），本仓库是独立出来的通用版本，供霜息之外的其他应用 / 项目使用。
