package com.xfqiu.floatball

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.xfqiu.floatball.core.accessibilityServiceEnabled

/** 仅响应第二条通知发起的系统返回操作。 */
class BackAccessibilityService : AccessibilityService() {
    private var connected = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        connected = true
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        connected = false
        if (instance === this) instance = null
        super.onDestroy()
    }

    private fun performBack(): Boolean {
        val performed = performGlobalAction(GLOBAL_ACTION_BACK)
        if (!performed) {
            Log.w(TAG, "系统未能执行返回操作")
        }
        return performed
    }

    companion object {
        private const val TAG = "BackAccessibility"
        @Volatile
        private var instance: BackAccessibilityService? = null

        fun invokeBack(): Boolean = instance?.takeIf { it.connected }?.performBack() ?: false

        fun isEnabled(context: Context): Boolean {
            val accessibilityEnabled = Settings.Secure.getInt(
                context.contentResolver,
                Settings.Secure.ACCESSIBILITY_ENABLED,
                0
            ) == 1
            if (!accessibilityEnabled) return false

            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )
            val serviceName = ComponentName(context, BackAccessibilityService::class.java).flattenToString()
            return accessibilityServiceEnabled(enabledServices, serviceName)
        }
    }
}
