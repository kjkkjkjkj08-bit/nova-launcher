package com.novacity.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.novacity.launcher.data.Account
import com.novacity.launcher.data.AuthManager
import com.novacity.launcher.data.GameLauncher
import com.novacity.launcher.data.MeResult
import com.novacity.launcher.data.Prefs
import com.novacity.launcher.data.ResourceManager
import com.novacity.launcher.data.SampQuery
import com.novacity.launcher.ui.InstallState
import com.novacity.launcher.ui.LoadingScreen
import com.novacity.launcher.ui.MainScreen
import com.novacity.launcher.ui.MusicEffect
import com.novacity.launcher.ui.SettingsScreen
import com.novacity.launcher.ui.openUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Screen { Splash, Main, Settings, Connecting }

private val CONNECT_STAGES = listOf(
    "تهيئة اللاعب...",
    "الاتصال بالسيرفر...",
    "جاري الدخول...",
    "الدخول إلى المدينة...",
)

@Composable
fun NovaApp(newToken: String?, onTokenConsumed: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { Prefs(ctx) }
    val resources = remember { ResourceManager(ctx) }

    var screen by remember { mutableStateOf(Screen.Splash) }
    var musicOn by remember { mutableStateOf(prefs.musicOn) }
    var volume by remember { mutableFloatStateOf(prefs.volume) }
    var token by remember { mutableStateOf(prefs.token) }
    var account by remember { mutableStateOf<Account?>(null) }
    var resourcesReady by remember { mutableStateOf(resources.isReady()) }
    var install by remember { mutableStateOf<InstallState>(InstallState.Idle) }

    MusicEffect(enabled = musicOn, volume = volume)

    // توكن جديد راجع من Discord عبر الـ deep link
    LaunchedEffect(newToken) {
        if (!newToken.isNullOrBlank()) {
            prefs.token = newToken
            token = newToken
            onTokenConsumed()
        }
    }

    // جلب بيانات الحساب والتفعيل
    LaunchedEffect(token) {
        if (token.isBlank()) {
            account = null
        } else {
            when (val r = AuthManager.me(token)) {
                is MeResult.Ok -> account = r.account
                MeResult.Unauthorized -> {
                    prefs.token = ""
                    token = ""
                    account = null
                }
                is MeResult.Error -> { /* نبقي الحالة كما هي */ }
            }
        }
    }

    // عدد اللاعبين المباشر، يتحدث كل 5 ثواني
    val players by produceState<Pair<Int, Int>?>(initialValue = null) {
        while (true) {
            value = SampQuery.players(NovaConfig.SERVER_HOST, NovaConfig.SERVER_PORT)
            delay(5000)
        }
    }

    val startDownload: () -> Unit = {
        if (install !is InstallState.Running) {
            install = InstallState.Running("جاري التحميل", 0f)
            scope.launch {
                try {
                    resources.install { phase, fraction ->
                        install = InstallState.Running(phase, fraction)
                    }
                    resourcesReady = true
                    install = InstallState.Idle
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    install = InstallState.Failed(e.message ?: "حدث خطأ أثناء التحميل")
                }
            }
        }
    }

    when (screen) {
        Screen.Splash -> {
            LaunchedEffect(Unit) {
                delay(3000)
                screen = Screen.Main
            }
            LoadingScreen("جاري التحميل...", musicOn) {
                musicOn = !musicOn
                prefs.musicOn = musicOn
            }
        }

        Screen.Main -> MainScreen(
            players = players,
            account = account,
            resourcesReady = resourcesReady,
            install = install,
            onDownload = startDownload,
            onLogin = { openUrl(ctx, AuthManager.loginUrl()) },
            onLogout = {
                prefs.token = ""
                token = ""
                account = null
            },
            onPlay = { screen = Screen.Connecting },
            onSettings = { screen = Screen.Settings },
        )

        Screen.Settings -> {
            BackHandler { screen = Screen.Main }
            SettingsScreen(
                prefs = prefs,
                musicOn = musicOn,
                volume = volume,
                onMusicOn = { musicOn = it; prefs.musicOn = it },
                onVolume = { volume = it; prefs.volume = it },
                onBack = { screen = Screen.Main },
            )
        }

        Screen.Connecting -> {
            BackHandler { /* ما نسمح بالرجوع أثناء الدخول */ }
            var stage by remember { mutableIntStateOf(0) }
            LaunchedEffect(Unit) {
                for (i in CONNECT_STAGES.indices) {
                    stage = i
                    delay(1600)
                }
                GameLauncher.launch(ctx, prefs, resources.gameDir.absolutePath)
                screen = Screen.Main
            }
            LoadingScreen(CONNECT_STAGES[stage], musicOn) {
                musicOn = !musicOn
                prefs.musicOn = musicOn
            }
        }
    }
}
