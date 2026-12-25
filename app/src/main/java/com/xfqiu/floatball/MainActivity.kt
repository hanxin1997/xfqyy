package com.xfqiu.floatball

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import com.xfqiu.floatball.core.Prefs

class MainActivity : Activity() {
    private lateinit var prefs: Prefs
    private lateinit var status: TextView
    private lateinit var accessibilityStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        prefs = Prefs.of(this)
        status = findViewById(R.id.notification_status)
        accessibilityStatus = findViewById(R.id.accessibility_status)
        val toggle = findViewById<Switch>(R.id.notification_enabled)
        // 开关表示用户意愿。系统临时屏蔽通知时保留意愿，授权返回后自动重试。
        toggle.isChecked = prefs.notificationEnabled
        toggle.setOnCheckedChangeListener { _, checked ->
            prefs.notificationEnabled = checked
            refresh()
        }
        findViewById<View>(R.id.open_notifications).setOnClickListener { openSettings() }
        findViewById<View>(R.id.open_accessibility).setOnClickListener { openAccessibilitySettings() }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val label = when (HomeNotification.sync(this, prefs.notificationEnabled)) {
            HomeNotification.State.OFF -> R.string.notification_state_disabled
            HomeNotification.State.BLOCKED -> R.string.notification_state_hidden
            HomeNotification.State.POSTED -> R.string.notification_state_posted
            HomeNotification.State.FAILED -> R.string.notification_failed
        }
        status.setText(label)
        accessibilityStatus.setText(
            if (BackAccessibilityService.isEnabled(this)) {
                R.string.accessibility_state_enabled
            } else {
                R.string.accessibility_state_disabled
            }
        )
    }

    private fun openSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val settings = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            if (runCatching { startActivity(settings) }.isSuccess) return
        }
        // 部分电纸书精简了系统通知设置页。
        val details = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
        if (runCatching { startActivity(details) }.isFailure) {
            Toast.makeText(this, R.string.settings_missing, Toast.LENGTH_LONG).show()
        }
    }

    private fun openAccessibilitySettings() {
        if (!openAccessibilityServiceSettings()) {
            Toast.makeText(this, R.string.settings_missing, Toast.LENGTH_LONG).show()
        }
    }

    /** 优先打开本服务详情，精简系统没有详情页时才退回无障碍总设置。 */
    private fun openAccessibilityServiceSettings(): Boolean {
        val component = ComponentName(this, BackAccessibilityService::class.java).flattenToString()
        val detail = Intent(ACCESSIBILITY_DETAILS_ACTION)
            .putExtra(ACCESSIBILITY_COMPONENT_EXTRA, component)
        if (runCatching { startActivity(detail) }.isSuccess) return true
        return runCatching { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }.isSuccess
    }

    companion object {
        private const val ACCESSIBILITY_DETAILS_ACTION = "android.settings.ACCESSIBILITY_DETAILS_SETTINGS"
        private const val ACCESSIBILITY_COMPONENT_EXTRA = "android.intent.extra.COMPONENT_NAME"
    }
}
