package com.xfqiu.floatball.core

import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationPolicyTest {
    @Test
    fun turningOffAlwaysCancels() {
        for (allowed in listOf(true, false)) {
            for (homePosted in listOf(true, false)) {
                for (backPosted in listOf(true, false)) {
                    assertEquals(
                        NotificationAction.CANCEL,
                        notificationAction(false, allowed, homePosted, backPosted)
                    )
                }
            }
        }
    }

    @Test
    fun blockedChannelNeverPosts() {
        assertEquals(NotificationAction.BLOCKED, notificationAction(true, false, false, false))
        assertEquals(NotificationAction.BLOCKED, notificationAction(true, false, true, true))
    }

    @Test
    fun restoresEitherMissingNotificationAndKeepsBothWhenPresent() {
        assertEquals(NotificationAction.POST, notificationAction(true, true, false, false))
        assertEquals(NotificationAction.POST, notificationAction(true, true, true, false))
        assertEquals(NotificationAction.POST, notificationAction(true, true, false, true))
        assertEquals(NotificationAction.KEEP, notificationAction(true, true, true, true))
    }

    @Test
    fun matchesOnlyTheExactEnabledAccessibilityComponent() {
        val component = "com.xfqiu.floatball/.BackAccessibilityService"
        assertEquals(true, accessibilityServiceEnabled(component, component))
        assertEquals(
            true,
            accessibilityServiceEnabled("other.app/.Service:$component", component)
        )
        assertEquals(false, accessibilityServiceEnabled("com.xfqiu.floatball/.OtherService", component))
        assertEquals(false, accessibilityServiceEnabled("COM.xfqiu.floatball/.BackAccessibilityService", component))
        assertEquals(false, accessibilityServiceEnabled(null, component))
    }
}
