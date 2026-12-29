package com.novacity.launcher.data

import android.net.Uri
import com.novacity.launcher.NovaConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class Account(val username: String, val activated: Boolean)

sealed class MeResult {
    data class Ok(val account: Account) : MeResult()
    object Unauthorized : MeResult()
    data class Error(val message: String) : MeResult()
}

/**
 * تسجيل الدخول بـ Discord يتم عبر الباك اند الخاص بك:
 *  1) اللانشر يفتح رابط Discord OAuth في المتصفح.
 *  2) Discord يرجع للباك اند: {API}/auth/callback
 *  3) الباك اند يبدل الكود بتوكن ويحول المتصفح إلى: novacity://discord-auth?token=XXXX
 *  4) اللانشر يحفظ التوكن ويسأل: GET {API}/me   (Authorization: Bearer XXXX)
 *     والرد المتوقع: {"username":"name","activated":true}
 */
object AuthManager {

    fun loginUrl(): String =
        Uri.parse("https://discord.com/oauth2/authorize").buildUpon()
            .appendQueryParameter("client_id", NovaConfig.DISCORD_CLIENT_ID)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("redirect_uri", "${NovaConfig.API_BASE_URL}/auth/callback")
            .appendQueryParameter("scope", "identify")
            .build()
            .toString()

    suspend fun me(token: String): MeResult = withContext(Dispatchers.IO) {
        try {
            val conn = URL("${NovaConfig.API_BASE_URL}/me").openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.setRequestProperty("Authorization", "Bearer $token")
            try {
                val code = conn.responseCode
                if (code == 401 || code == 403) return@withContext MeResult.Unauthorized
                if (code != 200) return@withContext MeResult.Error("HTTP $code")
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                MeResult.Ok(
                    Account(
                        username = json.optString("username", "?"),
                        activated = json.optBoolean("activated", false),
                    )
                )
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            MeResult.Error(e.message ?: "network")
        }
    }
}
