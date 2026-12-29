package com.novacity.launcher.ui

import android.media.MediaPlayer
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.novacity.launcher.NovaConfig
import com.novacity.launcher.R
import kotlinx.coroutines.delay

val Sky = Color(0xFF4FC3F7)
val SkyDark = Color(0xFF0288D1)
val Ink = Color(0xFF04101C)

@Composable
fun NovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Sky,
            onPrimary = Ink,
            secondary = SkyDark,
            background = Ink,
            surface = Ink,
        ),
        content = content,
    )
}

/** خلفية صور التحميل: تتبدل تلقائي كل 4.5 ثانية مع تلاشي ناعم. */
@Composable
fun Slideshow() {
    var index by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4500)
            index = (index + 1) % NovaConfig.LOADING_IMAGES.size
        }
    }
    Box(Modifier.fillMaxSize()) {
        Crossfade(targetState = index, animationSpec = tween(1400), label = "bg") { i ->
            Image(
                painter = painterResource(NovaConfig.LOADING_IMAGES[i]),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x55000000), Color(0xB002101F))))
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.White.copy(alpha = 0.14f))
            .border(1.dp, Color.White.copy(alpha = 0.25f), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        content = content,
    )
}

@Composable
fun NovaLogo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.nova_logo),
        contentDescription = "Nova",
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}

@Composable
fun SkyButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Sky,
            contentColor = Ink,
            disabledContainerColor = Color.White.copy(alpha = 0.15f),
            disabledContentColor = Color.White.copy(alpha = 0.5f),
        ),
    ) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun EqualizerBars(active: Boolean) {
    val transition = rememberInfiniteTransition(label = "eq")
    Row(
        Modifier.height(20.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        for (i in 0 until 6) {
            val h by transition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    tween(400 + i * 90, easing = LinearEasing),
                    RepeatMode.Reverse,
                ),
                label = "bar$i",
            )
            Box(
                Modifier
                    .width(4.dp)
                    .fillMaxHeight(if (active) h else 0.2f)
                    .background(Sky, RoundedCornerShape(2.dp))
            )
        }
    }
}

/** تشغيل موسيقى التحميل (تتوقف لما التطبيق يروح للخلفية). */
@Composable
fun MusicEffect(enabled: Boolean, volume: Float) {
    val ctx = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val player = remember {
        MediaPlayer.create(ctx, R.raw.loading_music)?.apply { isLooping = true }
    }
    var resumed by remember { mutableStateOf(true) }

    DisposableEffect(player) { onDispose { player?.release() } }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) resumed = false
            if (event == Lifecycle.Event.ON_RESUME) resumed = true
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(player, volume) { player?.setVolume(volume, volume) }
    LaunchedEffect(player, enabled, resumed) {
        if (player == null) return@LaunchedEffect
        if (enabled && resumed) {
            if (!player.isPlaying) player.start()
        } else if (player.isPlaying) {
            player.pause()
        }
    }
}
