package com.xfqiu.floatball.core

import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationPolicyTest {
    @Test
    fun turningOffAlwaysCancels() {
        for (allowed in listOf(true, false)) {
            for (posted in listOf(true, false)) {
                assertEquals(NotificationAction.CANCEL, notificationAction(false, allowed, posted))
            }
        }
    }

    @Test
    fun blockedChannelNeverPosts() {
        assertEquals(NotificationAction.BLOCKED, notificationAction(true, false, false))
        assertEquals(NotificationAction.BLOCKED, notificationAction(true, false, true))
    }

    @Test
    fun restoresMissingNotificationWithoutRefreshingExistingOne() {
        assertEquals(NotificationAction.POST, notificationAction(true, true, false))
        assertEquals(NotificationAction.KEEP, notificationAction(true, true, true))
    }
}
