# 通知栏快捷操作

下拉通知栏后可分别点击「返回桌面」或「返回上一个界面」。点桌面图标可管理常驻通知开关、无障碍服务和系统通知设置。

## 运行方式

- HomeNotification 通过 NotificationManager 发布两条静音的 ongoing 通知。桌面通知由指向 ACTION_MAIN 和 CATEGORY_HOME 的不可变 PendingIntent 直接交给系统处理。返回通知调用 BackAccessibilityService 的 GLOBAL_ACTION_BACK，需要用户在系统无障碍设置中启用服务。应用会优先通过 ACTION_ACCESSIBILITY_DETAILS_SETTINGS 直达本服务详情，精简系统不支持时再打开无障碍总设置。该服务不读取窗口内容，只在通知点击时执行返回操作。
- 保留包名 com.xfqiu.floatball、偏好文件 ink_float_ball、键 keep_alive、渠道 ink_float_ball_resident_v2 和桌面通知编号 1001。返回通知使用编号 1002。两条通知共用原渠道与开关。全新安装默认开启。覆盖安装须使用相同签名，旧版关闭的开关保持关闭。
- 系统发送开机或本包更新广播时，StartupReceiver 按开关补发。通知被屏蔽时保留开关选择，返回应用时再检查。Android 13 及以上由系统按 targetSdk 30 的兼容规则触发通知授权。
- 部分电纸书会限制自启动或清除普通通知，Android 14 起用户也可能划掉常驻通知。强行停止后需重新打开应用。通知丢失时打开应用可补发。

## 验证

使用 JDK 17、Android SDK 34 和 Gradle 8.7 执行 `gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`。

1. 首次打开并允许通知，确认同时出现「返回桌面」与「返回上一个界面」两条通知。分别连续点击两次，确认行为正确且通知仍保留。
2. 未启用无障碍时点击返回通知，应显示授权说明并可打开系统无障碍设置。启用后再次点击，应执行系统返回。关闭服务后再次点击，应重新显示授权说明。
3. 退出配置页，让系统回收缓存进程后分别点击通知。确认桌面入口仍可用，且启用无障碍时返回操作可用。对比同一设备、相同待机时长的 CPU 时间和耗电。
4. 关闭通知开关后检查两条通知立即消失，重启和同签名升级后保持关闭。开启时分别验证开机和升级恢复。
5. 禁用应用通知或屏蔽原通知渠道后返回，应提示检查权限。恢复授权后返回应补发两条通知，反复打开配置页不增加通知。
6. Android 7 验证无渠道路径，Android 11 电纸书验证休眠唤醒，Android 13 及以上验证拒绝通知授权与重新授权。
