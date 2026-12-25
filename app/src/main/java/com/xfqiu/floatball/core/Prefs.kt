package com.xfqiu.floatball.core

import android.content.Context
import android.content.SharedPreferences

/** 沿用旧版文件名和开关键，升级时保留原有选择。 */
class Prefs private constructor(private val preferences: SharedPreferences) {

    var notificationEnabled: Boolean
        get() = preferences.getBoolean(KEY_NOTIFICATION_ENABLED, true)
        set(value) = preferences.edit().putBoolean(KEY_NOTIFICATION_ENABLED, value).apply()

    companion object {
        private const val FILE_NAME = "ink_float_ball"
        private const val KEY_NOTIFICATION_ENABLED = "keep_alive"

        fun of(context: Context): Prefs =
            Prefs(context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE))
    }
}
