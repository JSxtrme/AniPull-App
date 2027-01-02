package com.js.anipull

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.ArcMode
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// dev2.46 splash. JS's Lottie (1080x1920, 30fps, 48f = 1.6s),
// cold start only. Three dev2.45 defects fixed:
// 1. Start eaten: system splash is themed black (themes.xml),
//    MainActivity keeps it on screen until the composition is
//    parsed, and progress only starts after the system splash
//    exits — frame 0 is never missed, no black gap.
// 2. Duplicate lockup: the fly reuses the poster shared-element
//    mechanics (SharedTransitionLayout + AnimatedContent, same
//    key both states, boundsTransformFor arc/easeInOutCubic).
//    ONE lockup element exists; the framework flies it from the
//    Lottie-final rect to the exact header rect. No crossfade.
// 3. Landing snap: target state is the real header LogoRow at
//    the real header rect (onGloballyPositioned), so landing
//    bounds == header bounds by construction; ease ends at
//    zero velocity, overlay removed the frame header shows.
// Poster-fly style curved arc (JS: straight lerp felt linear):
// same keyframes/ArcMode/easeInOutCubic mechanics as
// PosterBoundsTransform, ArcAbove so the lockup bows up-left
// along a curve into the header instead of a straight line.
@OptIn(ExperimentalSharedTransitionApi::class)
val SplashBoundsTransform: BoundsTransform = BoundsTransform { initialBounds, targetBounds ->
    keyframes {
        durationMillis = 600
        initialBounds at 0 using ArcMode.ArcAbove using CubicBezierEasing(0.65f, 0f, 0.35f, 1f)
        targetBounds at 600
    }
}

object SplashGate {
    var played = false
    var headerHidden by mutableStateOf(false)
    var headerRect: Rect? = null
    // Set by SplashOverlay once the Lottie composition parses;
    // MainActivity's keep-on-screen condition reads it.
    @Volatile var compositionReady = false
    // Flipped by MainActivity's splash exit listener (or
    // immediately on <API31 / warm / onboarding paths).
    var systemSplashExited by mutableStateOf(false)
}

@OptIn(ExperimentalSharedTransitionApi::class)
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
    val progress = remember { Animatable(0f) }
    var flying by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { SplashGate.headerHidden = true }
    LaunchedEffect(composition) {
        if (composition != null) SplashGate.compositionReady = true
    }
    // Play only after the system splash exits, from frame 0.
    // Failsafes: a parse failure or a missed exit callback can
    // never trap launch on the splash.
    LaunchedEffect(SplashGate.systemSplashExited, composition) {
        if (!SplashGate.systemSplashExited) return@LaunchedEffect
        if (composition == null) {
            delay(900)
            if (composition == null) flying = true
            return@LaunchedEffect
        }
        progress.animateTo(1f, tween(1600, easing = LinearEasing))
        flying = true
    }
    LaunchedEffect(Unit) {
        delay(4000)
        if (!flying) {
            SplashGate.systemSplashExited = true
            flying = true
        }
    }
    LaunchedEffect(flying) {
        if (!flying) return@LaunchedEffect
        launch {
            homeAlpha.animateTo(
                1f,
                tween(600, easing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)),
            )
        }
        delay(610)
        SplashGate.played = true
        SplashGate.headerHidden = false
        onDone()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            // Background fades with home beneath; the Lottie
            // canvas itself fades in the AnimatedContent exit.
            .background(Color(0xFF0A0A0C).copy(alpha = 1f - homeAlpha.value))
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
        // Crop mapping of the 1080x1920 Lottie canvas onto this
        // screen (ContentScale.Crop, centred) — the source
        // lockup must sit pixel-exact on the Lottie's final
        // lockup on ANY aspect ratio. Final-frame geometry from
        // the JSON layer transforms (CameraRig 105.936% x
        // UnitScale 92% = 0.9746): glyph 206.6 units wide,
        // lockup left 184.4 / right 887.8 / centre y 964.3,
        // gap 35.1, letters 461.7 wide (= 134.2px font at
        // MuseoModerno's 3.441em "Anipull" advance).
        val s0 = max(screenW / 1080f, screenH / 1920f)
        val offX = (screenW - 1080f * s0) / 2f
        val offY = (screenH - 1920f * s0) / 2f
        val srcCx = offX + 536.1f * s0
        val srcCy = offY + 964.3f * s0
        val srcIconDp = with(density) { (206.6f * s0).toDp() }
        val srcNameSp = with(density) { (134.2f * s0).toSp() }
        val srcGapDp = with(density) { (35.1f * s0).toDp() }
        val target = SplashGate.headerRect

        SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = flying,
                transitionSpec = {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(140))
                },
                label = "splashFly",
            ) { isFlying ->
                val sharedState = rememberSharedContentState(key = "splash-lockup")
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!isFlying) {
                        Image(
                            painter = rememberLottiePainter(
                                composition = composition,
                                progress = { progress.value },
                            ),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                        // Source lockup: invisible while the Lottie
                        // plays (the Lottie IS the lockup), exact
                        // final-frame rect. At fly start the
                        // framework takes this one element over.
                        LogoRow(
                            iconSize = srcIconDp,
                            nameSize = srcNameSp,
                            gap = srcGapDp,
                            modifier = Modifier
                                .sharedElement(
                                    sharedState,
                                    this@AnimatedContent,
                                    boundsTransform = SplashBoundsTransform,
                                )
                                .graphicsLayer { alpha = 0f }
                                .offset {
                                    IntOffset(
                                        (srcCx - 351.7f * s0).roundToInt(),
                                        (srcCy - 103.3f * s0).roundToInt(),
                                    )
                                },
                        )
                    } else {
                        // Target lockup: the real header LogoRow at
                        // the real header rect — landing == header.
                        LogoRow(
                            iconSize = 30.dp,
                            nameSize = 28.sp,
                            modifier = Modifier
                                .sharedElement(
                                    sharedState,
                                    this@AnimatedContent,
                                    boundsTransform = SplashBoundsTransform,
                                )
                                .offset {
                                    IntOffset(
                                        (target?.left ?: srcCx).roundToInt(),
                                        (target?.top ?: srcCy).roundToInt(),
                                    )
                                },
                        )
                    }
                }
            }
        }
    }
}
