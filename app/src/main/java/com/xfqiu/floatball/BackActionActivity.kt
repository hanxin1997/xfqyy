package com.xfqiu.floatball

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast

/** 将通知点击转成系统返回操作，或说明如何开启所需的无障碍服务。 */
class BackActionActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (BackAccessibilityService.isEnabled(this) && BackAccessibilityService.invokeBack()) {
            finish()
            return
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.accessibility_required_title)
            .setMessage(R.string.accessibility_required_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.open_accessibility_settings) { _, _ -> openAccessibilitySettings() }
            .setOnDismissListener { finish() }
            .show()
    }

    private fun openAccessibilitySettings() {
        val component = ComponentName(this, BackAccessibilityService::class.java).flattenToString()
        val detail = Intent(ACCESSIBILITY_DETAILS_ACTION)
            .putExtra(ACCESSIBILITY_COMPONENT_EXTRA, component)
        val opened = runCatching { startActivity(detail) }.isSuccess ||
            runCatching { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }.isSuccess
        if (!opened) {
            Toast.makeText(this, R.string.settings_missing, Toast.LENGTH_LONG).show()
        }
    }

    companion object {
        private const val ACCESSIBILITY_DETAILS_ACTION = "android.settings.ACCESSIBILITY_DETAILS_SETTINGS"
        private const val ACCESSIBILITY_COMPONENT_EXTRA = "android.intent.extra.COMPONENT_NAME"
    }
}
