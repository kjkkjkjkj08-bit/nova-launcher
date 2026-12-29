package com.novacity.launcher.data

import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.novacity.launcher.NovaConfig

/**
 * نقطة الربط مع عميل اللعبة (SA-MP للموبايل).
 *
 * هذا اللانشر ما يحتوي على عميل اللعبة. العميل (المكتبات native مثل libsamp.so) لازم
 * تجيبه انت وتكون مرخص لك. بعد ما تدمجه في المشروع، حط اسم كلاس النشاط في
 * NovaConfig.GAME_ACTIVITY وعدل الـ extras حسب اللي يتوقعه العميل.
 */
object GameLauncher {

    fun launch(ctx: Context, prefs: Prefs, gameDir: String): Boolean {
        if (NovaConfig.GAME_ACTIVITY.isBlank()) {
            Toast.makeText(ctx, "عميل اللعبة غير مربوط بعد (GAME_ACTIVITY فاضي)", Toast.LENGTH_LONG).show()
            return false
        }
        return try {
            val intent = Intent().apply {
                setClassName(ctx, NovaConfig.GAME_ACTIVITY)
                putExtra("host", NovaConfig.SERVER_HOST)
                putExtra("port", NovaConfig.SERVER_PORT)
                putExtra("nickname", prefs.nick)
                putExtra("chat_lines", prefs.chatLines)
                putExtra("native_keyboard", prefs.nativeKeyboard)
                putExtra("game_dir", gameDir)
                putExtra("auth_token", prefs.token)
            }
            ctx.startActivity(intent)
            true
        } catch (e: Exception) {
            Toast.makeText(ctx, "تعذر تشغيل اللعبة: ${e.message}", Toast.LENGTH_LONG).show()
            false
        }
    }
}
