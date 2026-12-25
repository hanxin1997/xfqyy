package com.xfqiu.floatball

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.xfqiu.floatball.core.NotificationAction
import com.xfqiu.floatball.core.notificationAction

/** 系统保管通知和桌面入口。点击时无需先启动本应用的进程。 */
object HomeNotification {
    // 沿用已发布版本的渠道和通知编号，保留用户偏好并避免重复入口。
    private const val CHANNEL_ID = "ink_float_ball_resident_v2"
    private const val ID = 1001

    enum class State { OFF, BLOCKED, POSTED, FAILED }

    fun sync(context: Context, enabled: Boolean, replace: Boolean = false): State {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return State.FAILED
        return try {
            val allowed = enabled && channelAllowed(context, manager) && manager.areNotificationsEnabled()
            // 升级时主动替换旧版本内容。普通返回设置页只补发缺失的通知。
            val posted = allowed && !replace && manager.activeNotifications.any {
                it.id == ID && it.tag == null
            }
            when (notificationAction(enabled, allowed, posted)) {
                NotificationAction.CANCEL -> {
                    manager.cancel(ID)
                    State.OFF
                }
                NotificationAction.BLOCKED -> State.BLOCKED
                NotificationAction.KEEP -> State.POSTED
                NotificationAction.POST -> {
                    post(context, manager)
                    State.POSTED
                }
            }
        } catch (error: RuntimeException) {
            Log.w("HomeNotification", "无法更新桌面通知", error)
            State.FAILED
        }
    }

    private fun channelAllowed(context: Context, manager: NotificationManager): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true
        val name = context.getString(R.string.notification_channel)
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing == null) {
            val channel = NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_LOW)
            channel.setShowBadge(false)
            channel.enableVibration(false)
            channel.setSound(null, null)
            manager.createNotificationChannel(channel)
        } else if (existing.name.toString() != name) {
            // 只改显示名，尊重已禁用或自定义过的渠道。
            existing.name = name
            manager.createNotificationChannel(existing)
        }
        return manager.getNotificationChannel(CHANNEL_ID)?.importance?.let {
            it != NotificationManager.IMPORTANCE_NONE
        } ?: false
    }

    // 调用前已检查系统通知开关与渠道。权限在两次调用间发生变化时由 sync 处理。
    @SuppressLint("MissingPermission")
    private fun post(context: Context, manager: NotificationManager) {
        val home = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_HOME)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val shortcut = PendingIntent.getActivity(
            context, 100, home, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context).setPriority(Notification.PRIORITY_LOW)
        }
        val notification = builder
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(context.getString(R.string.notification_text))
            .setContentIntent(shortcut)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .build()
        manager.notify(ID, notification)
    }
}
