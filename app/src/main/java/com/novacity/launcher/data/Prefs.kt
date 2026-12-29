package com.novacity.launcher.data

import android.content.Context

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("nova", Context.MODE_PRIVATE)

    var nick: String
        get() = sp.getString("nick", "") ?: ""
        set(v) { sp.edit().putString("nick", v).apply() }

    var chatLines: Int
        get() = sp.getInt("chat_lines", 5)
        set(v) { sp.edit().putInt("chat_lines", v).apply() }

    var nativeKeyboard: Boolean
        get() = sp.getBoolean("native_kb", false)
        set(v) { sp.edit().putBoolean("native_kb", v).apply() }

    var musicOn: Boolean
        get() = sp.getBoolean("music_on", true)
        set(v) { sp.edit().putBoolean("music_on", v).apply() }

    var volume: Float
        get() = sp.getFloat("volume", 0.7f)
        set(v) { sp.edit().putFloat("volume", v).apply() }

    var token: String
        get() = sp.getString("token", "") ?: ""
        set(v) { sp.edit().putString("token", v).apply() }
}
