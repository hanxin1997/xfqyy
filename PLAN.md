# 通知栏回桌面

下拉通知栏，点击「返回桌面」。点桌面图标可管理常驻通知开关和系统通知设置。

## 运行方式

- HomeNotification 通过 NotificationManager 发布一条静音的 ongoing 通知。系统持有指向 ACTION_MAIN 和 CATEGORY_HOME 的不可变 PendingIntent，点击直接打开桌面。应用无需前台服务、轮询或无障碍授权。
- 保留包名 com.xfqiu.floatball、偏好文件 ink_float_ball、键 keep_alive、渠道 ink_float_ball_resident_v2 和通知编号 1001。全新安装默认开启。覆盖安装须使用相同签名，旧版关闭的开关保持关闭。
- 系统发送开机或本包更新广播时，StartupReceiver 按开关补发。通知被屏蔽时保留开关选择，返回应用时再检查。Android 13 及以上由系统按 targetSdk 30 的兼容规则触发通知授权。
- 部分电纸书会限制自启动或清除普通通知，Android 14 起用户也可能划掉常驻通知。强行停止后需重新打开应用。通知丢失时打开应用可补发。

## 验证

使用 JDK 17、Android SDK 34 和 Gradle 8.7 执行 `gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`。

1. 首次打开并允许通知，进入阅读器后连续两次点击通知，每次都应回桌面且只保留一条通知。
2. 退出配置页，让系统回收缓存进程后点击通知，确认仍能回桌面。对比同一设备、相同待机时长的 CPU 时间和耗电。
3. 关闭开关后检查通知立即消失，重启和同签名升级后保持关闭。开启时分别验证开机和升级恢复。
4. 禁用应用通知或单独屏蔽渠道后返回，应提示检查权限。恢复授权后返回应补发，反复打开配置页不增加通知。
5. Android 7 验证无渠道路径，Android 11 电纸书验证休眠唤醒，Android 13 及以上验证拒绝授权与重新授权。
