package com.xfqiu.floatball.core

/** 关闭优先于授权状态。即使系统屏蔽了通知，也要能撤销之前的入口。 */
enum class NotificationAction { CANCEL, BLOCKED, KEEP, POST }

fun notificationAction(
    enabled: Boolean,
    allowed: Boolean,
    posted: Boolean
): NotificationAction = when {
    !enabled -> NotificationAction.CANCEL
    !allowed -> NotificationAction.BLOCKED
    posted -> NotificationAction.KEEP
    else -> NotificationAction.POST
}
