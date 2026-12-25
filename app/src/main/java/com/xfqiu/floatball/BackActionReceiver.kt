package com.xfqiu.floatball

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Handles the notification tap without placing an intermediate Activity above the current app. */
class BackActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_BACK) return
        if (BackAccessibilityService.isEnabled(context) && BackAccessibilityService.invokeBack()) return

        val prompt = Intent(context, BackActionActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(prompt)
    }

    companion object {
        const val ACTION_BACK = "com.xfqiu.floatball.action.GLOBAL_BACK"
    }
}
