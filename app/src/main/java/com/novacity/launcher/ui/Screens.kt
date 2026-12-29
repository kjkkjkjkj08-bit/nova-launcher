package com.novacity.launcher.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novacity.launcher.NovaConfig
import com.novacity.launcher.data.Account
import com.novacity.launcher.data.Prefs

sealed class InstallState {
    object Idle : InstallState()
    data class Running(val phase: String, val fraction: Float) : InstallState()
    data class Failed(val message: String) : InstallState()
}

fun openUrl(ctx: Context, url: String) {
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
    }
}

// ───────────────────────── شاشة التحميل / الاتصال ─────────────────────────

@Composable
fun LoadingScreen(status: String, musicOn: Boolean, onToggleMusic: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Slideshow()

        NovaLogo(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp)
                .height(96.dp)
        )

        Column(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .width(320.dp)
        ) {
            GlassCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Sky)
                            .clickable(onClick = onToggleMusic),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(if (musicOn) "❚❚" else "▶", color = Ink, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("موسيقى التحميل", color = Color.White, fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))
                        EqualizerBars(musicOn)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(status, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = Sky,
                trackColor = Color.White.copy(alpha = 0.2f),
            )
        }
    }
}

// ───────────────────────── الواجهة الرئيسية ─────────────────────────

@Composable
fun MainScreen(
    players: Pair<Int, Int>?,
    account: Account?,
    resourcesReady: Boolean,
    install: InstallState,
    onDownload: () -> Unit,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
    onPlay: () -> Unit,
    onSettings: () -> Unit,
) {
    val ctx = LocalContext.current
    val online = players?.first
    val canPlay = resourcesReady && account?.activated == true

    Box(Modifier.fillMaxSize()) {
        Slideshow()

        // أعلى اليسار: حساب Discord + الإعدادات
        Row(
            Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GlassCard(Modifier.widthIn(min = 240.dp), onClick = if (account == null) onLogin else null) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f, fill = false)) {
                        if (account == null) {
                            Text("تسجيل الدخول عبر Discord", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("اربط حسابك للعب", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                        } else {
                            Text(account.username, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                if (account.activated) "الحساب مفعل ✓" else "الحساب غير مفعل",
                                color = if (account.activated) Color(0xFF66E08A) else Color(0xFFFF8A80),
                                fontSize = 12.sp,
                            )
                        }
                    }
                    if (account != null) {
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "خروج",
                            color = Sky,
                            fontSize = 13.sp,
                            modifier = Modifier.clickable(onClick = onLogout),
                        )
                    }
                }
            }
            GlassCard(onClick = onSettings) {
                Text("⚙ الإعدادات", color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp))
            }
        }

        // أعلى اليمين: عدد اللاعبين
        GlassCard(Modifier.align(Alignment.TopEnd).padding(16.dp)) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (online != null) Color(0xFF3DDC84) else Color(0xFF9E9E9E))
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    if (online != null) "$online لاعب متصل" else "غير متاح",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
        }

        // الوسط: موارد اللعبة
        if (!resourcesReady) {
            GlassCard(Modifier.align(Alignment.Center).widthIn(max = 420.dp)) {
                Column(
                    Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("موارد اللعبة مطلوبة للدخول", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    when (install) {
                        is InstallState.Running -> {
                            Text("${install.phase}  ${(install.fraction * 100).toInt()}%", color = Color.White)
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { install.fraction },
                                modifier = Modifier.fillMaxWidth(),
                                color = Sky,
                                trackColor = Color.White.copy(alpha = 0.2f),
                            )
                        }
                        is InstallState.Failed -> {
                            Text(install.message, color = Color(0xFFFF8A80), textAlign = TextAlign.Center)
                            Spacer(Modifier.height(10.dp))
                            SkyButton("إعادة المحاولة", onClick = onDownload)
                        }
                        InstallState.Idle -> SkyButton("تحميل موارد اللعبة", onClick = onDownload)
                    }
                }
            }
        }

        // أسفل اليسار: السوشيال
        Row(
            Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            listOf(
                "Discord" to NovaConfig.DISCORD_URL,
                "Instagram" to NovaConfig.INSTAGRAM_URL,
                "YouTube" to NovaConfig.YOUTUBE_URL,
            ).forEach { (label, url) ->
                GlassCard(onClick = { openUrl(ctx, url) }) {
                    Text(label, color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp))
                }
            }
        }

        // أسفل اليمين: السيرفر + العب الآن
        Column(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .width(300.dp)
        ) {
            Text("السيرفر الرئيسي", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(NovaConfig.SERVER_NAME, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(Modifier.height(6.dp))
                    val max = players?.second?.takeIf { it > 0 } ?: NovaConfig.MAX_PLAYERS
                    Text("${online ?: 0} / $max", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { ((online ?: 0).toFloat() / max).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF3DDC84),
                        trackColor = Color.White.copy(alpha = 0.2f),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            SkyButton("العب الآن", Modifier.fillMaxWidth(), enabled = canPlay, onClick = onPlay)
            if (!canPlay) {
                Spacer(Modifier.height(6.dp))
                Text(
                    when {
                        account == null -> "سجل الدخول عبر Discord أولاً"
                        !account.activated -> "حسابك غير مفعل"
                        else -> "حمل موارد اللعبة أولاً"
                    },
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

// ───────────────────────── الإعدادات ─────────────────────────

@Composable
fun SettingsScreen(
    prefs: Prefs,
    musicOn: Boolean,
    volume: Float,
    onMusicOn: (Boolean) -> Unit,
    onVolume: (Float) -> Unit,
    onBack: () -> Unit,
) {
    var nick by remember { mutableStateOf(prefs.nick) }
    var chatLines by remember { mutableIntStateOf(prefs.chatLines) }
    var nativeKb by remember { mutableStateOf(prefs.nativeKeyboard) }

    Box(Modifier.fillMaxSize()) {
        Slideshow()
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("←", color = Color.White, fontSize = 26.sp, modifier = Modifier.clickable(onClick = onBack).padding(end = 16.dp))
                Text("الإعدادات", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))

            SectionLabel("الاسم")
            OutlinedTextField(
                value = nick,
                onValueChange = { nick = it; prefs.nick = it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))
            SectionLabel("عدد أسطر الشات")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(5, 10, 15, 20).forEach { n ->
                    FilterChip(
                        selected = chatLines == n,
                        onClick = { chatLines = n; prefs.chatLines = n },
                        label = { Text("$n") },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            SettingRow("استخدام كيبورد الجهاز", nativeKb) { nativeKb = it; prefs.nativeKeyboard = it }
            Spacer(Modifier.height(10.dp))
            SettingRow("موسيقى اللانشر", musicOn) { onMusicOn(it) }

            Spacer(Modifier.height(10.dp))
            SectionLabel("مستوى الصوت")
            Slider(
                value = volume,
                onValueChange = onVolume,
                modifier = Modifier.widthIn(max = 420.dp),
                colors = SliderDefaults.colors(thumbColor = Sky, activeTrackColor = Sky),
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = Sky, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
}

@Composable
private fun SettingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    GlassCard(Modifier.fillMaxWidth().widthIn(max = 520.dp)) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Switch(
                checked = checked,
                onCheckedChange = onChange,
                colors = SwitchDefaults.colors(checkedTrackColor = Sky, checkedThumbColor = Ink),
            )
        }
    }
}
