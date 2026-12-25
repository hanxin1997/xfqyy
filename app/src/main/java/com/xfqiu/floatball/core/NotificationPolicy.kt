package com.xfqiu.floatball.core

/** 关闭优先于授权状态。即使系统屏蔽了通知，也要能撤销之前的入口。 */
enum class NotificationAction { CANCEL, BLOCKED, KEEP, POST }

/** 按完整组件名匹配系统保存的无障碍服务列表。 */
fun accessibilityServiceEnabled(enabledServices: String?, componentName: String): Boolean =
    enabledServices
        ?.split(':')
        ?.any { it == componentName }
        ?: false

fun notificationAction(
    enabled: Boolean,
    allowed: Boolean,
    homePosted: Boolean,
    backPosted: Boolean
): NotificationAction = when {
    !enabled -> NotificationAction.CANCEL
    !allowed -> NotificationAction.BLOCKED
    homePosted && backPosted -> NotificationAction.KEEP
    else -> NotificationAction.POST
}
