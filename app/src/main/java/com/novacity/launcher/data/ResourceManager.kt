package com.novacity.launcher.data

import android.content.Context
import com.novacity.launcher.NovaConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipFile
import kotlin.coroutines.coroutineContext

/**
 * يحمل ملف المدينة (zip) ويفكه في:
 *   Android/data/<package>/files/game/
 * التحميل يكمل من حيث وقف لو انقطع.
 */
class ResourceManager(private val ctx: Context) {

    private val root: File get() = ctx.getExternalFilesDir(null) ?: ctx.filesDir
    val gameDir: File get() = File(root, "game")
    private val partFile: File get() = File(root, "game.zip.part")
    private val marker: File get() = File(gameDir, ".nova_ready")

    fun isReady(): Boolean = marker.exists()

    suspend fun install(onProgress: (phase: String, fraction: Float) -> Unit) =
        withContext(Dispatchers.IO) {
            gameDir.mkdirs()
            download(onProgress)
            extract(onProgress)
            partFile.delete()
            marker.writeText("ok")
        }

    private suspend fun download(onProgress: (String, Float) -> Unit) {
        var existing = if (partFile.exists()) partFile.length() else 0L
        val conn = (URL(NovaConfig.RESOURCES_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 30000
            instanceFollowRedirects = true
            if (existing > 0) setRequestProperty("Range", "bytes=$existing-")
        }
        try {
            val code = conn.responseCode
            if (code == 416) return // الملف مكتمل مسبقاً
            if (code != 200 && code != 206) throw IllegalStateException("خطأ في التحميل (HTTP $code)")
            if (conn.contentType?.startsWith("text/html") == true) {
                throw IllegalStateException("الرابط ليس رابط تحميل مباشر")
            }
            val append = code == 206
            if (!append) existing = 0L
            val length = conn.contentLengthLong
            val total = if (length > 0) existing + length else -1L
            var done = existing
            var last = -1f

            conn.inputStream.use { input ->
                FileOutputStream(partFile, append).use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        coroutineContext.ensureActive()
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        done += n
                        if (total > 0) {
                            val f = done.toFloat() / total
                            if (f - last >= 0.005f) {
                                last = f
                                onProgress("جاري تحميل الموارد", f)
                            }
                        }
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
    }

    private suspend fun extract(onProgress: (String, Float) -> Unit) {
        val canonRoot = gameDir.canonicalPath + File.separator
        ZipFile(partFile).use { zip ->
            val entries = zip.entries().toList()
            val total = entries.sumOf { maxOf(it.size, 0L) }.coerceAtLeast(1L)
            var done = 0L
            var last = -1f
            for (e in entries) {
                coroutineContext.ensureActive()
                val out = File(gameDir, e.name)
                // حماية من مسارات خبيثة داخل الـ zip
                if (!out.canonicalPath.startsWith(canonRoot)) {
                    throw SecurityException("مسار غير آمن داخل الملف: ${e.name}")
                }
                if (e.isDirectory) {
                    out.mkdirs()
                    continue
                }
                out.parentFile?.mkdirs()
                zip.getInputStream(e).use { input ->
                    FileOutputStream(out).use { o ->
                        val buf = ByteArray(64 * 1024)
                        while (true) {
                            coroutineContext.ensureActive()
                            val n = input.read(buf)
                            if (n < 0) break
                            o.write(buf, 0, n)
                            done += n
                            val f = (done.toFloat() / total).coerceAtMost(1f)
                            if (f - last >= 0.005f) {
                                last = f
                                onProgress("جاري فك الملفات", f)
                            }
                        }
                    }
                }
            }
        }
    }
}
