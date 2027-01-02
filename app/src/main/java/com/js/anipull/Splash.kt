package com.js.anipull

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import kotlinx.coroutines.delay

// dev2.47 splash. JS decision: fly-to-header dropped, header
// logo static like pre-dev2.45. JS's Lottie (1080x1920, 30fps,
// 48f = 1.6s) plays cold-start only, start to end, then the
// overlay fades out revealing home. Progress starts only after
// the system splash exits AND the composition is parsed (plus
// a short settle delay), so frame 0 is never eaten.
object SplashGate {
    var played = false
    // Set by SplashOverlay once the Lottie composition parses;
    // MainActivity's keep-on-screen condition reads it.
    @Volatile var compositionReady = false
    // Flipped by MainActivity's splash exit listener (or
    // immediately on <API31 / warm / onboarding paths).
    var systemSplashExited by mutableStateOf(false)
}

@Composable
fun SplashOverlay(onDone: () -> Unit) {
    val context = LocalContext.current
    val json = remember {
        runCatching {
            context.assets.open("anipull_splash.json").bufferedReader().readText()
        }.getOrNull()
    }
    val composition by rememberLottieComposition {
        LottieCompositionSpec.JsonString(json ?: "{}")
    }
    val progress = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }
    var finishing by remember { mutableStateOf(false) }

    LaunchedEffect(composition) {
        if (composition != null) SplashGate.compositionReady = true
    }
    // Play only after the system splash exits, from frame 0.
    // Failsafes: a parse failure or a missed exit callback can
    // never trap launch on the splash.
    LaunchedEffect(SplashGate.systemSplashExited, composition) {
        if (!SplashGate.systemSplashExited || finishing) return@LaunchedEffect
        if (composition == null) {
            delay(900)
            if (composition == null) finishing = true
            return@LaunchedEffect
        }
        // Let the exit frame settle so frame 0 is on screen
        // before progress moves.
        delay(120)
        progress.animateTo(1f, tween(1600, easing = LinearEasing))
        finishing = true
    }
    LaunchedEffect(Unit) {
        delay(4000)
        if (!finishing) {
            SplashGate.systemSplashExited = true
            finishing = true
        }
    }
    LaunchedEffect(finishing) {
        if (!finishing) return@LaunchedEffect
        overlayAlpha.animateTo(0f, tween(250, easing = LinearEasing))
        SplashGate.played = true
        onDone()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(Color(0xFF0A0A0C))
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }
            },
    ) {
        Image(
            painter = rememberLottiePainter(
                composition = composition,
                progress = { progress.value },
            ),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}
