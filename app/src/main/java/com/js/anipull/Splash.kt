package com.js.anipull

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.animateLottieCompositionAsState
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// dev2.45 splash: JS's own Lottie (assets/anipull_splash.json,
// 1080x1920, 30fps, 48 frames = 1.6s) on cold start only, then the
// lockup flies into the home header while home fades in beneath —
// no cut, no duplicate. `played` is process-lifetime, so warm
// resume / config-change recreate never replays it.
object SplashGate {
    var played = false
    var headerHidden by mutableStateOf(false)
    var headerRect: Rect? = null
}

@Composable
fun SplashOverlay(homeAlpha: Animatable<Float, *>, onDone: () -> Unit) {
    val context = LocalContext.current
    val json = remember {
        runCatching {
            context.assets.open("anipull_splash.json").bufferedReader().readText()
        }.getOrNull()
    }
    val composition by rememberLottieComposition {
        LottieCompositionSpec.JsonString(json ?: "{}")
    }
    val progress by animateLottieCompositionAsState(composition, iterations = 1)
    val fly = remember { Animatable(0f) }
    var flying by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { SplashGate.headerHidden = true }
    // Fly when the Lottie lands; failsafe timeouts so a parse/play
    // failure can never trap the user on the splash.
    LaunchedEffect(composition) {
        if (composition == null) {
            delay(3000)
        } else {
            delay(1750)
        }
        flying = true
    }
    LaunchedEffect(progress) {
        if (progress >= 1f) flying = true
    }
    LaunchedEffect(flying) {
        if (!flying) return@LaunchedEffect
        launch { homeAlpha.animateTo(1f, tween(450, easing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f))) }
        fly.animateTo(1f, tween(450, easing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)))
        SplashGate.played = true
        SplashGate.headerHidden = false
        onDone()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0C).copy(alpha = 1f - fly.value))
            // Eat touches while the splash is up.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }
            },
    ) {
        val density = LocalDensity.current
        val screenW = with(density) { maxWidth.toPx() }
        val screenH = with(density) { maxHeight.toPx() }
        // Lottie full-screen, crop-centred (1080x1920 canvas);
        // fades out as the lockup flies and home fades in.
        Image(
            painter = rememberLottiePainter(composition = composition, progress = { progress }),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 1f - fly.value },
            contentScale = ContentScale.Crop,
        )
        if (flying) {
            // Overlay lockup at the Lottie's final lockup spot:
            // glyph ~19% of width, lockup centred at ~50% height
            // (measured from the Lottie final frame), then flown
            // to the real header rect (scale + centre lerp).
            val iconDp = maxWidth * 0.19f
            var lockupW by remember { mutableStateOf(0f) }
            var lockupH by remember { mutableStateOf(0f) }
            val target = SplashGate.headerRect
            val t = fly.value
            val startCx = screenW * 0.5f
            val startCy = screenH * 0.502f
            val endCx = target?.center?.x ?: startCx
            val endCy = target?.center?.y ?: startCy
            val endScale = if (target != null && lockupW > 0f) target.width / lockupW else 1f
            val cx = startCx + (endCx - startCx) * t
            val cy = startCy + (endCy - startCy) * t
            val scale = 1f + (endScale - 1f) * t
            LogoRow(
                iconSize = iconDp,
                nameSize = (iconDp.value * 0.60f).sp,
                modifier = Modifier
                    .onGloballyPositioned {
                        lockupW = it.size.width.toFloat()
                        lockupH = it.size.height.toFloat()
                    }
                    .offset {
                        IntOffset(
                            (cx - lockupW / 2f).roundToInt(),
                            (cy - lockupH / 2f).roundToInt(),
                        )
                    }
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                        // Crossfade in over the Lottie's final frame
                        // so the swap never pops.
                        alpha = (t / 0.25f).coerceIn(0f, 1f)
                    },
            )
        }
    }
}
