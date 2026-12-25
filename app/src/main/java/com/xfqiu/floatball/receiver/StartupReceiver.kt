package com.xfqiu.floatball.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.xfqiu.floatball.HomeNotification
import com.xfqiu.floatball.core.Prefs

/** 仅在系统开机或原包升级后补发一次，关闭时不创建渠道。 */
class StartupReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                if (Prefs.of(context).notificationEnabled) {
                    HomeNotification.sync(context, enabled = true, replace = true)
                }
            }
        }
    }
}
