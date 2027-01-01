package com.js.anipull

// dev2.41: Nuvio-style long-press poster overlay + disintegration.
// Motion values adapted from NuvioMobile (GPL-3.0,
// PosterZoomActionOverlay / DisintegrationEffect), reimplemented
// for Anipull: expand spring no-bounce stiffness 340, collapse
// 460, menu spring damping 0.8 / stiffness 420, 36dp blur +
// 45% black scrim (260ms), poster flies from its grid bounds to
// centre, options cascade scale 0.62->1. Remove = ash
// disintegration, 1500ms FastOutSlowIn, capped tile grid.
// dev2.42: source card hidden by caller (empty slot, no
// duplicate) and the REAL app content behind blurs via hoisted
// scrim Animatable read in graphicsLayer phase — no poster-colour
// smear backdrop, no recomposition per frame.

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private val ExpandSpring = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 340f, visibilityThreshold = 0.0005f)
private val CollapseSpring = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 460f, visibilityThreshold = 0.0005f)
private val MenuSpring = spring<Float>(dampingRatio = 0.8f, stiffness = 420f)

// dev2.44: root pointer state fed by AppInner's Initial-pass
// observer — position in root coords, never consumed.
class HoldPointerState {
    var position by mutableStateOf<Offset?>(null)
    var down by mutableStateOf(false)
}

@Composable
fun LongPressOverlay(
    title: ApiTitle,
    anchor: Rect?,
    scrim: Animatable<Float, *>,
    pointer: HoldPointerState,
    hapticsOn: Boolean,
    isSaved: Boolean,
    onDismiss: () -> Unit,
    onSaveToggle: () -> Unit,
    onShare: () -> Unit,
    onDetails: () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    val menu = remember { Animatable(0f) }
    var closing by remember { mutableStateOf(false) }
    var disintegrating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        launch { scrim.animateTo(1f, tween(260, easing = FastOutSlowInEasing)) }
        launch { delay(60); menu.animateTo(1f, MenuSpring) }
        progress.animateTo(1f, ExpandSpring)
    }

    fun close(after: () -> Unit) {
        if (closing) return
        closing = true
        scope.launch {
            launch { menu.animateTo(0f, tween(140)) }
            launch { scrim.animateTo(0f, tween(260, easing = FastOutSlowInEasing)) }
            progress.animateTo(0f, CollapseSpring)
            after()
        }
    }

    fun saveAction() {
        if (isSaved) {
            if (!disintegrating && !closing) {
                disintegrating = true
                scope.launch {
                    launch { menu.animateTo(0f, tween(160)) }
                    launch { scrim.animateTo(0f, tween(900, easing = FastOutSlowInEasing)) }
                }
            }
        } else close(onSaveToggle)
    }
    fun detailsAction() = close(onDetails)
    fun shareAction() = close(onShare)

    // dev2.44 hold-drag-release: finger still down from the
    // long-press; dragging over an option highlights it, lifting
    // on it triggers it. Lifting elsewhere just disarms — menu
    // stays open for a normal tap.
    val optionBounds = remember { arrayOfNulls<Rect>(3) }
    var hovered by remember { mutableStateOf<Int?>(null) }
    var dragArmed by remember { mutableStateOf(pointer.down) }
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(pointer.position, pointer.down) {
        if (!dragArmed || closing || disintegrating) return@LaunchedEffect
        if (pointer.down) {
            val pos = pointer.position
            val hit = if (pos != null && menu.value > 0.6f) {
                optionBounds.indexOfFirst { it != null && it.contains(pos) }.takeIf { it >= 0 }
            } else null
            if (hit != hovered) {
                hovered = hit
                if (hit != null && hapticsOn) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
        } else {
            dragArmed = false
            val hit = hovered
            hovered = null
            when (hit) {
                0 -> saveAction()
                1 -> detailsAction()
                2 -> shareAction()
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val screenW = with(density) { maxWidth.toPx() }
        val screenH = with(density) { maxHeight.toPx() }
        val posterW = minOf(screenW * 0.52f, with(density) { 220.dp.toPx() })
        val posterH = posterW * 1.5f
        val target = Rect(
            left = (screenW - posterW) / 2f,
            top = screenH * 0.16f,
            right = (screenW + posterW) / 2f,
            bottom = screenH * 0.16f + posterH,
        )
        val start = anchor?.takeIf { it.width > 0f && it.height > 0f }
            ?: Rect(target.left, target.top + posterH * 0.4f, target.right, target.bottom + posterH * 0.4f)

        // Scrim only — the blur is on the real content behind
        // (caller, driven by this same scrim Animatable).
        Box(
            Modifier.fillMaxSize()
                .graphicsLayer { alpha = scrim.value.coerceIn(0f, 1f) }
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(enabled = !disintegrating) { close(onDismiss) },
        )

        // Flying poster.
        Box(
            Modifier
                .offset {
                    val p = progress.value.coerceIn(0f, 1f)
                    IntOffset(
                        (start.left + (target.left - start.left) * p).roundToInt(),
                        (start.top + (target.top - start.top) * p).roundToInt(),
                    )
                }
                .size(
                    width = with(density) { (start.width + (target.width - start.width) * progress.value.coerceIn(0f, 1f)).toDp() },
                    height = with(density) { (start.height + (target.height - start.height) * progress.value.coerceIn(0f, 1f)).toDp() },
                )
                .graphicsLayer {
                    val radius = 16f + (20f - 16f) * progress.value.coerceIn(0f, 1f)
                    shape = RoundedCornerShape(radius.dp)
                    // dev2.44: no clip while disintegrating — ash
                    // must drift past the poster rect (Nuvio).
                    clip = !disintegrating
                }
                .clickable(enabled = !disintegrating && !closing) { close(onDetails) },
        ) {
            DisintegratingPoster(
                disintegrating = disintegrating,
                onDone = { onSaveToggle() },
            ) {
                PosterImage(title.poster, Modifier.fillMaxSize(), with(density) { 220.dp.toPx().toInt() })
            }
        }

        // Title + options cascade under the poster.
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = with(density) { (target.bottom + 14.dp.toPx()).toDp() })
                .width(with(density) { posterW.toDp() })
                .graphicsLayer {
                    val p = menu.value.coerceIn(0f, 1f)
                    alpha = p
                    val scale = 0.62f + 0.38f * p
                    scaleX = scale
                    scaleY = scale
                    translationY = (1f - p) * 24.dp.toPx()
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                title.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                fontFamily = HeadingFont, textAlign = TextAlign.Center,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            val meta = listOfNotNull(title.year, title.type).joinToString(" · ")
            if (meta.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(meta, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Card.copy(alpha = 0.92f))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .padding(vertical = 4.dp),
            ) {
                OverlayRow(
                    if (isSaved) "Remove from Library" else "Save to Library",
                    destructive = isSaved, highlighted = hovered == 0,
                    onBounds = { optionBounds[0] = it },
                ) { saveAction() }
                OverlayRow("Details", highlighted = hovered == 1, onBounds = { optionBounds[1] = it }) { detailsAction() }
                OverlayRow("Share", highlighted = hovered == 2, onBounds = { optionBounds[2] = it }) { shareAction() }
            }
        }
    }
}

@Composable
private fun OverlayRow(
    label: String,
    destructive: Boolean = false,
    highlighted: Boolean = false,
    onBounds: (Rect) -> Unit = {},
    onClick: () -> Unit,
) {
    // dev2.44: hold-drag hover = accent fill + bouncy pop scale.
    val pop by animateFloatAsState(
        if (highlighted) 1.07f else 1f,
        spring(dampingRatio = 0.45f, stiffness = 520f), label = "rowPop",
    )
    val bg by animateColorAsState(
        when {
            highlighted && destructive -> Color(0xFFFF5A6E)
            highlighted -> Pink
            else -> Color.Transparent
        },
        tween(140), label = "rowBg",
    )
    Text(
        label,
        color = when {
            highlighted -> Color.White
            destructive -> Color(0xFFFF5A6E)
            else -> TextMain
        },
        fontSize = 14.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth()
            .onGloballyPositioned { onBounds(it.boundsInRoot()) }
            .graphicsLayer { scaleX = pop; scaleY = pop }
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    )
}

// Ash disintegration: capture poster bitmap, tile it (capped),
// each tile drifts/swirls/fades with its own delay. 1500ms.
@Composable
private fun DisintegratingPoster(
    disintegrating: Boolean,
    onDone: () -> Unit,
    content: @Composable () -> Unit,
) {
    val layer = rememberGraphicsLayer()
    val progress = remember { Animatable(0f) }
    var field by remember { mutableStateOf<AshField?>(null) }

    LaunchedEffect(disintegrating) {
        if (!disintegrating) return@LaunchedEffect
        val bitmap = runCatching { layer.toImageBitmap() }.getOrNull()
        if (bitmap == null) { onDone(); return@LaunchedEffect }
        field = withContext(Dispatchers.Default) { buildAshField(bitmap) }
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1500, easing = FastOutSlowInEasing))
        onDone()
    }

    Box(
        Modifier.fillMaxSize().drawWithContent {
            // Record into the capture layer only until disintegration.
            if (field == null) {
                layer.record { this@drawWithContent.drawContent() }
                drawLayer(layer)
            } else {
                drawContent()
            }
        },
    ) {
        val active = field
        if (active == null) {
            content()
        } else {
            // dev2.44: canvas enlarged by 60% each side and
            // placed overflowing the poster box — particles
            // drift past the rect, no boxy clip edge.
            Canvas(
                Modifier.fillMaxSize().layout { measurable, constraints ->
                    val padX = (constraints.maxWidth * 0.6f).roundToInt()
                    val padY = (constraints.maxHeight * 0.6f).roundToInt()
                    val placeable = measurable.measure(
                        androidx.compose.ui.unit.Constraints.fixed(
                            constraints.maxWidth + padX * 2,
                            constraints.maxHeight + padY * 2,
                        ),
                    )
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeable.place(-padX, -padY)
                    }
                },
            ) {
                val padX = size.width / 2.2f * 0.6f
                val padY = size.height / 2.2f * 0.6f
                drawAsh(
                    active, progress.value,
                    Size(size.width - padX * 2, size.height - padY * 2),
                    Offset(padX, padY),
                )
            }
        }
    }
}

private class AshField(
    val bitmap: ImageBitmap,
    val cols: Int,
    val rows: Int,
    val delay: FloatArray,
    val dirX: FloatArray,
    val dirY: FloatArray,
    val speed: FloatArray,
    val swirlPhase: FloatArray,
    val swirlAmp: FloatArray,
)

private fun buildAshField(bitmap: ImageBitmap): AshField {
    val maxTiles = 900
    val aspect = bitmap.height.toFloat() / bitmap.width.coerceAtLeast(1)
    var cols = 28
    var rows = (cols * aspect).toInt().coerceAtLeast(8)
    if (cols * rows > maxTiles) {
        cols = sqrt(maxTiles / aspect).toInt().coerceAtLeast(12)
        rows = (cols * aspect).toInt().coerceAtLeast(8)
    }
    val count = cols * rows
    val random = Random(42)
    val delay = FloatArray(count); val dirX = FloatArray(count); val dirY = FloatArray(count)
    val speed = FloatArray(count); val phase = FloatArray(count); val amp = FloatArray(count)
    for (i in 0 until count) {
        val nx = (i % cols + 0.5f) / cols
        val ny = (i / cols + 0.5f) / rows
        // Sweep from top-right to bottom-left, like Nuvio.
        delay[i] = ((1f - nx) * 0.45f + ny * 0.35f + random.nextFloat() * 0.2f).coerceIn(0f, 0.85f)
        dirX[i] = 0.6f + random.nextFloat() * 0.9f
        dirY[i] = -(0.3f + random.nextFloat() * 0.8f)
        speed[i] = 0.5f + random.nextFloat()
        phase[i] = random.nextFloat() * 6.28f
        amp[i] = 4f + random.nextFloat() * 14f
    }
    return AshField(bitmap, cols, rows, delay, dirX, dirY, speed, phase, amp)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAsh(
    field: AshField,
    progress: Float,
    canvasSize: Size,
    origin: Offset = Offset.Zero,
) {
    val tileW = canvasSize.width / field.cols
    val tileH = canvasSize.height / field.rows
    val srcTileW = field.bitmap.width / field.cols
    val srcTileH = field.bitmap.height / field.rows
    for (i in 0 until field.cols * field.rows) {
        val local = ((progress - field.delay[i]) / (1f - field.delay[i])).coerceIn(0f, 1f)
        if (local >= 1f) continue
        val col = i % field.cols
        val row = i / field.cols
        val drift = local * local * field.speed[i]
        val swirl = sin(field.swirlPhase[i] + local * 9f) * field.swirlAmp[i] * local
        val x = origin.x + col * tileW + field.dirX[i] * drift * canvasSize.width * 0.55f + swirl
        val y = origin.y + row * tileH + field.dirY[i] * drift * canvasSize.height * 0.45f +
            cos(field.swirlPhase[i] + local * 7f) * field.swirlAmp[i] * 0.6f * local
        val alpha = (1f - local).coerceIn(0f, 1f)
        val shrink = 1f - local * 0.7f
        drawImage(
            image = field.bitmap,
            srcOffset = IntOffset(col * srcTileW, row * srcTileH),
            srcSize = androidx.compose.ui.unit.IntSize(srcTileW, srcTileH),
            dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
            dstSize = androidx.compose.ui.unit.IntSize(
                (tileW * shrink).roundToInt().coerceAtLeast(1),
                (tileH * shrink).roundToInt().coerceAtLeast(1),
            ),
            alpha = alpha,
        )
    }
}
