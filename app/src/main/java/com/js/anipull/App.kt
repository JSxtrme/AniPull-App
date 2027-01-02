package com.js.anipull

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.ArcMode
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.spring
import androidx.compose.animation.togetherWith
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.unit.toSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onPlaced
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
// 2.0-dev2.15: imports for the pixel-exact Before You Start replica.
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt

// Colours taken from the web mockup's CSS variables.
private val OutfitFont = FontFamily(
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_bold, FontWeight.Bold),
    Font(R.font.outfit_extrabold, FontWeight.ExtraBold),
)

// SF Pro Display Semibold, supplied by JS as
// sf_pro_display_semibold.otf. 1.9-dev4.8: no longer onboarding-only
// — it is now the HEADING font across the app (hero titles, section
// headings, detail title), mixed with Outfit for body text, so the
// font JS supplied is not wasted on a screen shown once. The same
// file is mapped to every weight, so a heading renders SF whatever
// weight the Text asked for. Note: this OTF uses CFF outlines — if
// it ever fails to render on a phone, Compose falls back to the
// system font, and the fix then is a TrueType conversion.
// dev2.45: MuseoModerno Bold is the WORDMARK font only (JS pick
// over Audiowide) — LogoRow, splash lockup, onboarding/Settings/
// About logo text. Headings/body keep Outfit/SF.
// dev2.46: Museo + SF ship as base64 TEXT assets, decoded once
// to cacheDir in MainActivity before setContent. Reason: the
// GitHub push route cannot carry binaries — dev2.45's res/font
// Museo TTF landed in the repo as base64 text, Android fell
// back to the default font, and JS rightly said the header
// still looked like the old font. Both fonts are subset
// (Latin/punct/symbols, coverage verified) so the b64 is tiny.
// State vars so first composition already has the real fonts.
var MuseoFont by mutableStateOf<FontFamily>(FontFamily.Default)
private var SFProDisplaySemibold by mutableStateOf<FontFamily>(FontFamily.Default)
private var SFHeadingFamily by mutableStateOf<FontFamily>(FontFamily.Default)

fun initBundledFonts(context: android.content.Context) {
    fun decode(asset: String, outName: String): java.io.File? = runCatching {
        val out = java.io.File(context.cacheDir, outName)
        val b64 = context.assets.open(asset).bufferedReader().readText()
        out.writeBytes(android.util.Base64.decode(b64, android.util.Base64.DEFAULT))
        out
    }.getOrNull()
    decode("museo_moderno_bold.ttf.b64", "museo_moderno_bold.ttf")?.let { f ->
        MuseoFont = FontFamily(
            Font(f, FontWeight.Bold),
            Font(f, FontWeight.ExtraBold),
        )
    }
    decode("sf_pro_display_semibold.otf.b64", "sf_pro_display_semibold.otf")?.let { f ->
        SFProDisplaySemibold = FontFamily(Font(f, FontWeight.SemiBold))
        SFHeadingFamily = FontFamily(
            Font(f, FontWeight.Normal),
            Font(f, FontWeight.SemiBold),
            Font(f, FontWeight.Bold),
            Font(f, FontWeight.ExtraBold),
        )
    }
}
// 1.9-dev4.8.1: accent, AMOLED and heading font are now LIVE state,
// not fixed vals, so Settings can change them and the whole app
// recomposes. Pink/Bg/Card/HeadingFont are getters over that state —
// every existing usage keeps working, and AnipullTheme (which reads
// Pink) subscribes the whole tree to accent changes. Saved in
// SharedPreferences "anipull_settings" (accent_hex, amoled,
// sf_headings, reduce_motion); MainActivity loads them before
// setContent so there is no pink flash on launch.
object AccentState { var color by mutableStateOf(Color(0xFFFF4D8D)) }
object ThemeState {
    var amoled by mutableStateOf(false)
    var sfHeadings by mutableStateOf(false)
    var reduceMotion by mutableStateOf(false)
    var lightMode by mutableStateOf(false)
}
// 1.9-dev4.8.2: OnAccent is the foreground for SOLID accent
// backgrounds (dock pill, pink buttons, 1080p pill). White accent
// used to kill the app because white text sat on a white pill —
// now a light accent (luminance > 0.6) gets black text instead.
// Pink TEXT on a dark background stays readable with white, so
// only solid backgrounds use OnAccent.
val OnAccent: Color get() = if (AccentState.color.luminance() > 0.6f) Color.Black else Color.White
val Pink: Color get() = AccentState.color
val HeadingFont: FontFamily get() = if (ThemeState.sfHeadings) SFHeadingFamily else OutfitFont

val Bg: Color get() = when {
    ThemeState.lightMode -> Color(0xFFF2F2F7)
    ThemeState.amoled -> Color.Black
    else -> Color(0xFF07070C)
}
val Bg2: Color get() = when {
    ThemeState.lightMode -> Color.White
    ThemeState.amoled -> Color.Black
    else -> Color(0xFF0B0B13)
}
val Card: Color get() = when {
    ThemeState.lightMode -> Color.White
    ThemeState.amoled -> Color(0xFF111114)
    else -> Color(0xFF16161F)
}
// Light-mode surfaces for places that were hardcoded dark:
// search pill, poster placeholder, and the line colour for
// Settings cards (Settings.kt uses Line instead of a white border).
val SearchBg: Color get() = if (ThemeState.lightMode) Color.White else Color(0xFF10101A)
val PosterBg: Color get() = if (ThemeState.lightMode) Color(0xFFE8E8EE) else Color(0xFF14141F)
val Line: Color get() = if (ThemeState.lightMode) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.09f)

fun loadThemePrefs(context: android.content.Context) {
    val pr = context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE)
    val hex = pr.getString("accent_hex", "FF4D8D") ?: "FF4D8D"
    try { AccentState.color = Color(("FF" + hex).toLong(16)) } catch (_: Exception) { }
    ThemeState.amoled = pr.getBoolean("amoled", false)
    // dev2.43: SF headings off by default; force off once for
    // existing users (migration flag), re-enable allowed after.
    if (!pr.getBoolean("sf_headings_migrated_v104", false)) {
        pr.edit().putBoolean("sf_headings", false).putBoolean("sf_headings_migrated_v104", true).apply()
    }
    ThemeState.sfHeadings = pr.getBoolean("sf_headings", false)
    ThemeState.reduceMotion = pr.getBoolean("reduce_motion", false)
    ThemeState.lightMode = pr.getBoolean("light_mode", false)
}
val TextMain: Color get() = if (ThemeState.lightMode) Color(0xFF11111A) else Color(0xFFF5F5FA)
val Muted: Color get() = if (ThemeState.lightMode) Color(0xFF5A5A6E) else Color(0xFFA2A2B5)
val Faint: Color get() = if (ThemeState.lightMode) Color(0xFF8A8A9E) else Color(0xFF6D6D82)
private val Lavender = Color(0xFFA78BFA)
val Teal = Color(0xFF2DD4BF)

@Composable
fun AnipullTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg,
            surface = Bg2,
            primary = Pink,
            onBackground = TextMain,
            onSurface = TextMain,
        ),
        content = content,
    )
}

@Composable
fun LogoRow(
    modifier: Modifier = Modifier,
    iconSize: androidx.compose.ui.unit.Dp = 24.dp,
    nameSize: androidx.compose.ui.unit.TextUnit = 18.sp,
    gap: androidx.compose.ui.unit.Dp = 8.dp,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        // dev2.40: no square chip — transparent comet glyph only,
        // sized up so the subject itself reads (glyph is ~half the
        // vector viewport, hence the larger box).
        androidx.compose.foundation.Image(
            painter = painterResource(R.drawable.ic_logo_glyph),
            contentDescription = "Anipull icon",
            modifier = Modifier.size(iconSize),
        )
        Spacer(Modifier.width(gap))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = Color.White)) { append("Ani") }
                withStyle(SpanStyle(color = Pink)) { append("pull") }
            },
            fontSize = nameSize,
            fontWeight = FontWeight.Bold,
            fontFamily = MuseoFont,
        )
    }
}

@Composable
fun TopBar() {
    // 1.9-dev4.5, JS's call: the header is NOT sticky any more — the
    // dock owns navigation now, so a sticky bar is just dead space
    // at the top while scrolling. It scrolls away with the hero,
    // with no solid pill on scroll and no extra gap above it (only
    // the status-bar inset). Logo + name stay in the left corner,
    // bigger again — dev4's 36/28/22 was still not big enough, so
    // now chip 48dp, icon 38dp, name 28sp. The footer LogoRow
    // keeps the old smaller size via defaults.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // dev2.45: during the splash fly-to-header the real header
        // lockup stays invisible (slot kept) and reports its rect;
        // the overlay lockup lands exactly on it, then this shows.
        LogoRow(
            iconSize = 30.dp, nameSize = 28.sp,
            modifier = Modifier
                .onGloballyPositioned { c ->
                    SplashGate.headerRect = Rect(c.positionInRoot(), c.size.toSize())
                }
                .graphicsLayer { alpha = if (SplashGate.headerHidden) 0f else 1f },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SourceChips() {
    // Generic row — no source names anywhere user-visible (2.0-dev1.6).
    // The old chips named three sources with hardcoded health that was
    // never measured live; now one chip states the shape of the thing.
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text("Sources", color = Faint, fontSize = 12.sp, modifier = Modifier.padding(end = 7.dp, top = 6.dp))
        SourceChip("${ServerRegistry.servers.size} servers", "auto-picked", Color(0xFF34D399))
    }
}

@Composable
fun SourceChip(name: String, status: String, dot: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(7.dp).clip(RoundedCornerShape(999.dp)).background(dot))
        Spacer(Modifier.width(7.dp))
        Text(name, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(4.dp))
        Text("· $status", color = Faint, fontSize = 12.sp)
    }
}

@Composable
fun Chip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(999.dp))
            .background(Card)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
    ) {
        Text(label, color = Muted, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun QuickChips(onChip: (String) -> Unit) {
    // 1.9-dev2 order, JS's call: Movies / Series / OVA / Specials.
    // "1080p ready" is dropped (quality already lives in Settings and
    // in the hero stats). One horizontal line, LazyRow, centred.
    androidx.compose.foundation.lazy.LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(listOf("Movies", "Series", "OVA", "Specials")) { label ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(999.dp))
                    .background(Card)
                    .clickable { onChip(label) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.width(7.dp))
        }
    }
}

@Composable
fun StatCell(value: String, label: String) {
    // Tight, like the site's .stat: 12px/8px padding, 18px value,
    // 1px gap to the label — no extra line-height air inside the card.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
            .background(Card)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Text(value, color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 20.sp)
        Text(label, color = Faint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, lineHeight = 13.sp)
    }
}

@Composable
fun StatsGrid(live: Boolean, loading: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Box(Modifier.weight(1f)) {
                // 1.9-dev2: the LIVE/ANILAB FEED cell becomes a title
                // count. AniLab exposes no total count, but its IDs run
                // to 1000006620 (verified 2026-11-02, 6700+ are 404), so
                // "6000+" is evidence-backed and does not overstate.
                if (loading) StatCell("···", "LOADING")
                else StatCell("7k+", "ANIME TITLES")
            }
            Box(Modifier.weight(1f)) { StatCell(ServerRegistry.servers.size.toString(), "SOURCES") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Box(Modifier.weight(1f)) { StatCell("4", "QUALITIES") }
            Box(Modifier.weight(1f)) { StatCell("0", "ADS") }
        }
    }
}

@Composable
fun PosterImage(poster: String?, modifier: Modifier, targetWidthPx: Int = 0) {
    // 1.9-dev4.8.3 (Nuvio lesson): Coil decodes to the size the
    // composable actually shows, not the full poster. We do the same
    // without adding Coil (Gradle cannot fetch new deps on this VM):
    // targetWidthPx is the card width in pixels, loadPoster
    // downsamples to it, so a 118dp card never decodes/uploads a
    // full-size poster texture during a fast scroll.
    // 4.9 fix 7: old init was ALWAYS null, even when the poster was
    // already in memory cache (the back case: detail just showed
    // it). On back, AnimatedContent's flying overlay used the
    // freshly-composed home poster as its flight child, so frame 1
    // was a blank dark poster, then LaunchedEffect loaded it, then
    // flight started — poster -> black -> poster glitch, exactly
    // JS's screenshot. Now: initialise synchronously from memory
    // cache, so a cached poster is present on frame 1, no blank.
    // Disk hits still load via LaunchedEffect (decode on IO, not
    // UI thread), memory hits are the back case that matters.
    var bitmap by remember(poster, targetWidthPx) { mutableStateOf<android.graphics.Bitmap?>(if (poster != null) PosterCache.get(poster, targetWidthPx) else null) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    if (poster != null) {
        LaunchedEffect(poster, targetWidthPx) {
            // 1.9-dev4.8.7 Nuvio-inspired: memory/disk hits load at
            // once (fast, no cost to scroll). A NETWORK fetch waits
            // 120ms first — delay() is cancellable, so a card that
            // flashes past in a fling is disposed before the fetch
            // ever starts, instead of queueing a decode for a card
            // that is already gone. After the fling settles, 120ms
            // is imperceptible; during a fling it is the whole win.
            val cached = PosterCache.get(poster, targetWidthPx)
            if (cached != null) {
                bitmap = cached
            } else {
                // 4.8.10 Nuvio-style lazy load: network posters
                // wait 300ms (was 120ms) before starting, so a
                // card that flashes past in a fling never starts
                // a network fetch + decode at all. Disk/memory
                // hits still load instantly. This is the main
                // scroll-during-loading fix: during initial load,
                // dozens of network fetches + GPU uploads were
                // competing with scroll frames, then everything
                // went smooth once cached — exactly what JS
                // reported. Slower poster appearance during a
                // fling, smoother scroll, same posters after settle.
                if (!isPosterOnDisk(poster, ctx)) kotlinx.coroutines.delay(300)
                bitmap = loadPoster(poster, ctx, targetWidthPx)
            }
        }
    }
    Box(modifier = modifier.background(PosterBg)) {
        val bmp = bitmap
        if (bmp != null) {
            androidx.compose.foundation.Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                filterQuality = androidx.compose.ui.graphics.FilterQuality.Low,
            )
        }
    }
}

// 1.9-dev4.8.6-hotfix, root-cause guard (logcat 2026-11-03 21:05):
// boundsInWindow() throws IllegalStateException ("LayoutCoordinate
// operations are only valid when isAttached is true") when called on
// a node whose parent chain is deactivated — exactly what happens to
// a LazyList item being placed as a disappearing item. Checking
// isAttached on the child alone is NOT enough (the log's first node
// was isAttached=true, deactivated=true, and the throw came from a
// parent coordinator). So every placement-time bounds read goes
// through this: try, and skip on failure. A skipped bounds read
// just means "no reverse source this frame", never a crash.
private fun safeBounds(coords: androidx.compose.ui.layout.LayoutCoordinates?): androidx.compose.ui.geometry.Rect? {
    if (coords == null) return null
    return try { coords.boundsInWindow() } catch (e: IllegalStateException) { null }
}

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
@OptIn(ExperimentalSharedTransitionApi::class)
val LocalAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }
val LocalSharedPosterKey = compositionLocalOf<String?> { null }
// 4.9 fix 3: transition speed (Slow/Normal/Fast) is a pref, read in
// AppInner and provided here, so page slide, shared-element arc,
// post-landing fades and pageTransitioning all use ONE duration.
val LocalTransitionDurationMs = compositionLocalOf { 300 }
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.sharedState(key: String) = rememberSharedContentState(key = key)

// 4.8.15 SharedTransition bounds: poster morphs in 300ms, easeInOutCubic,
// on a circular arc bulging UP (ArcAbove), matching shonenx/AnymeX Hero.
// Same duration/curve as the page slide, so poster + page never drift.
// BoundsTransform is a framework hook — no captured rects, no manual lerp,
// size/position come from real layout in both pages, so balloon is impossible.
@OptIn(ExperimentalSharedTransitionApi::class)
val PosterBoundsTransform: BoundsTransform = BoundsTransform { initialBounds, targetBounds ->
    // 4.8.16 loop: forward (to detail, target top smaller than initial top)
    // mirrors to ArcBelow, reverse (back home, target top larger) keeps
    // ArcAbove. Same 300ms, same easeInOutCubic, ONLY the side flips,
    // so forward + reverse together form a loop, both clockwise in
    // traversal as JS asked, curve path otherwise unchanged.
    val arcMode = if (targetBounds.top < initialBounds.top) ArcMode.ArcBelow else ArcMode.ArcAbove
    keyframes {
        durationMillis = 300
        initialBounds at 0 using arcMode using androidx.compose.animation.core.CubicBezierEasing(0.65f, 0f, 0.35f, 1f)
        targetBounds at 300
    }
}
// 4.9 fix 3: same arc/curve as PosterBoundsTransform, duration from
// the speed pref. PosterCard/carousel build this with remember
// (duration), so Slow/Normal/Fast changes the flight AND the page
// slide together — never a drift between poster and page.
@OptIn(ExperimentalSharedTransitionApi::class)
fun boundsTransformFor(durationMs: Int): BoundsTransform = BoundsTransform { initialBounds, targetBounds ->
    val arcMode = if (targetBounds.top < initialBounds.top) ArcMode.ArcBelow else ArcMode.ArcAbove
    keyframes {
        durationMillis = durationMs
        initialBounds at 0 using arcMode using androidx.compose.animation.core.CubicBezierEasing(0.65f, 0f, 0.35f, 1f)
        targetBounds at durationMs
    }
}

@Composable
@OptIn(ExperimentalSharedTransitionApi::class)
fun PosterCard(title: ApiTitle, onClick: () -> Unit, onDownloadClick: ((ApiTitle) -> Unit)? = null, cardWidth: Dp = 118.dp, onBounds: ((Rect) -> Unit)? = null, onPosterBounds: ((Rect) -> Unit)? = null, reportBoundsOnPlace: Boolean = false, reverseHiddenId: Long? = null, reverseFade: Float = 1f, slot: String? = null, onLongClick: ((Rect?) -> Unit)? = null) {
    val cardHeight = cardWidth * 3 / 2
    // 1.9-dev4.8.2 scroll optimisation + full-card hero: bounds are
    // NO LONGER reported by onGloballyPositioned, which fires on
    // every scroll frame for every visible card (a real fast-scroll
    // jerk source). Instead the card keeps its LayoutCoordinates in
    // a plain holder (not state, so no recomposition) and reports
    // boundsInWindow() AT TAP TIME, right before onClick runs —
    // fresher than a stored rect, and zero cost while scrolling.
    // The detail card is the exception: it reports on place
    // (reportBoundsOnPlace) so the hero has a destination rect
    // before the user can scroll the detail page. onPosterBounds
    // is the poster-image-only rect, for the carousel hero path.
    val coordsHolder = remember { arrayOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && !ThemeState.reduceMotion) 0.96f else 1f,
        animationSpec = spring(stiffness = 400f, dampingRatio = 0.7f),
        label = "posterPress",
    )
    val cardTargetPx = with(LocalDensity.current) { cardWidth.toPx().toInt() }
    // 1.9-dev4.8.6-hotfix: slot-clear by ID (see below) —
    // the old position-match is gone, not just disabled.
    // 1.9-dev4.8.6-hotfix: slot-clear by ID, not by position.
    // The 4.8.6 position-match read boundsInWindow() from onPlaced
    // and set state during layout, for every visible card, on every
    // back — that is the prime crash suspect (stale/unattached
    // coordinates, state change during layout). Now the destination
    // card is simply the one whose id matches, no bounds, no
    // LaunchedEffect, no onPlaced state. Trade-off, stated plainly:
    // every copy of that title hides for the 0.45s flight, not just
    // the one slot — safety first, position-match can return later
    // once the crash log confirms the root cause.
    val isReverseHidden = reverseHiddenId != null && title.id == reverseHiddenId
    // 1.9-dev4.8.7: destination card is NOT an empty slot any
    // more. An empty slot has no clickable, so a tap during reverse
    // (or in the frame it flips back to full) was lost — JS's
    // "tap again, it won't transition again" dead zone, worst on
    // Editor's picks. Now the destination card stays a full,
    // clickable card throughout reverse, fading in with
    // reverseProgress (0 -> 1) underneath the flying overlay.
    // At progress 1 it is already fully visible, so when the
    // overlay clears there is no pop, and a tap at any moment
    // registers (openTitle cancels reverse and reopens, see below).
    val cardAlpha = if (isReverseHidden) reverseFade else 1f
    // 4.8.15 SharedTransition, poster-only: if this card's slot
    // matches the tapped slot (from LocalSharedPosterKey), and
    // we are inside SharedTransitionLayout + AnimatedContent
    // (locals non-null), this poster Box becomes the shared
    // element. Framework hides it in place during transition
    // (leaving the empty slot in home / gap in detail), flies
    // it in the overlay with PosterBoundsTransform (arc, 300ms),
    // and lands it in the detail poster slot. Title below the
    // poster is NOT shared — it slides out with home, detail
    // title slides in with detail, exactly AnymeX poster-only.
    // Always remember the SharedContentState when a scope
    // exists, so remember order stays stable when isShared flips.
    val sharedScope = LocalSharedTransitionScope.current
    val animScope = LocalAnimatedVisibilityScope.current
    val sharedPosterKeyState = LocalSharedPosterKey.current
    // 4.9 fix 3: flight duration from speed pref, via local.
    val transitionDurationMs = LocalTransitionDurationMs.current
    val posterBoundsTransform = remember(transitionDurationMs) { boundsTransformFor(transitionDurationMs) }
    // 4.8.16 first-tap fix: ALL posters with a slot are ALWAYS shared,
    // not only the tapped one. Before, a poster only became shared at
    // tap time (when sharedPosterKey changed), so on the FIRST tap
    // the framework had no starting bounds for it and teleported it
    // to detail — second tap worked because sharedPosterKey was
    // already that slot from the previous tap. Now every poster is
    // pre-registered with its unique slot key before any tap, so
    // the first tap flies like every later tap. Only the tapped
    // slot matches detail, others just slide out with home.
    val isSharedPoster = slot != null && sharedScope != null && animScope != null
    val isTappedPoster = slot != null && slot == sharedPosterKeyState
    // 4.8.17 correction (JS, his wording): normal cards shall travel
    // with rating, type and title, title below fixed, NO fade, on
    // way in AND way out. The 4.8.16 fade below EVERY tapped card
    // was my over-application, not his ask. So: title/meta fade
    // from below ONLY for a carousel-origin detail poster
    // (slot starts with "carousel-", i.e. DetailScreen poster
    // opened from Editor's Picks), where JS said keep the fade
    // in title/type below the poster. Every other PosterCard
    // (all grid rows, search, explore, library, and normal-origin
    // detail poster) has titleVisible true from first composition,
    // alpha 1, translation 0, fixed below the card, travelling
    // with its page slide, no fade in either direction.
    val isCarouselPoster = slot != null && slot.startsWith("carousel-")
    val shouldFadeTitle = isTappedPoster && isCarouselPoster
    var titleVisible by remember { mutableStateOf(!shouldFadeTitle) }
    LaunchedEffect(shouldFadeTitle) {
        if (shouldFadeTitle) {
            kotlinx.coroutines.delay(transitionDurationMs.toLong())
            titleVisible = true
        }
    }
    val titleAlpha by animateFloatAsState(targetValue = if (titleVisible) 1f else 0f, animationSpec = tween(300, easing = FastOutSlowInEasing), label = "tappedTitleFade")
    val titleTransY = (1f - titleAlpha) * with(LocalDensity.current) { 16.dp.toPx() }
    // 4.8.17 correction, Editor's Picks poster overlays: a carousel
    // home poster is a bare PosterImage (no top pill, no download
    // button), so when it lands in detail, the detail PosterCard's
    // top rating pill + download button (and 1080p pill, which
    // pops the same way) appeared SUDDENLY at landing. For
    // carousel-origin detail posters ONLY, those overlays now
    // fade in NORMALLY (alpha only, no direction, no slide):
    // hidden at fresh composition, 300ms delay (poster landing),
    // then 300ms alpha 0->1. Normal-origin posters already carry
    // those overlays on home, so they travel with the shared
    // poster, no fade, unchanged.
    val shouldFadeOverlays = isCarouselPoster
    var overlaysVisible by remember { mutableStateOf(!shouldFadeOverlays) }
    LaunchedEffect(shouldFadeOverlays) {
        if (shouldFadeOverlays) {
            kotlinx.coroutines.delay(transitionDurationMs.toLong())
            overlaysVisible = true
        }
    }
    val overlaysAlpha by animateFloatAsState(targetValue = if (overlaysVisible) 1f else 0f, animationSpec = tween(300, easing = FastOutSlowInEasing), label = "posterOverlaysFade")
    @OptIn(ExperimentalSharedTransitionApi::class)
    val sharedContentState = if (sharedScope != null) {
        sharedScope.sharedState(slot ?: "unused-${title.id}")
    } else null
    Column(
        modifier = Modifier
            .width(cardWidth)
            .then(if (pressScale != 1f) Modifier.graphicsLayer(scaleX = pressScale, scaleY = pressScale) else Modifier)
            .onPlaced { coords ->
                coordsHolder[0] = coords
                // Reverse-only placement check: when home is freshly
                // composed on back, LaunchedEffect above runs before
                // placement (holder still null), so this is the
                // 4.8.8: also when this IS the reverse destination.
                // Home cards do not report on place normally (that
                // was the scroll jerk), but the ONE destination
                // card reporting once lets the overlay target
                // follow the real card if LazyColumn settles to a
                // different Y than the stale tap-time rect — that
                // stale-rect mismatch was the other snap source:
                // overlay landed at the old rect, real card was
                // elsewhere, swap snapped. safeBounds() catches
                // the deactivated-node crash, and only one card
                // does this, once, not every card per frame.
                if (reportBoundsOnPlace || isReverseHidden) safeBounds(coords)?.let { onBounds?.invoke(it) }
            }
            .combinedClickable(interactionSource = interaction, indication = null, onClick = {
                coordsHolder[0]?.let { c -> safeBounds(c)?.let { onBounds?.invoke(it) } }
                onClick()
            }, onLongClick = { onLongClick?.invoke(coordsHolder[0]?.let { c -> safeBounds(c)?.let { r -> Rect(r.left, r.top, r.right, r.top + r.width * 1.5f) } }) }),
    ) {
        Box(
            modifier = if (isSharedPoster && sharedScope != null && animScope != null && sharedContentState != null) {
                with(sharedScope) {
                    Modifier
                        .sharedElement(sharedContentState, animScope, boundsTransform = posterBoundsTransform)
                        .alpha(cardAlpha)
                        .size(width = cardWidth, height = cardHeight)
                        .clip(RoundedCornerShape(if (slot != null && slot.startsWith("carousel-")) 20.dp else 16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(if (slot != null && slot.startsWith("carousel-")) 20.dp else 16.dp))
                        .onPlaced { coords -> safeBounds(coords)?.let { onPosterBounds?.invoke(it) } }
                }
            } else Modifier
                .alpha(cardAlpha)
                .size(width = cardWidth, height = cardHeight)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
                .onPlaced { coords -> safeBounds(coords)?.let { onPosterBounds?.invoke(it) } },
        ) {
            PosterImage(title.poster, Modifier.fillMaxSize(), cardTargetPx)
            val topLabel = when {
                title.episodes != null -> "EP ${title.episodes}"
                title.score != null -> "★ ${title.score}"
                title.type != null -> title.type
                else -> null
            }
            if (topLabel != null) {
                Box(
                    modifier = Modifier
                        .alpha(overlaysAlpha)
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(topLabel, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier
                    .alpha(overlaysAlpha)
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Pink)
                    .padding(horizontal = 6.dp, vertical = 3.dp),
            ) {
                Text("1080p", color = OnAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .alpha(overlaysAlpha)
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable { onDownloadClick?.invoke(title) },
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(R.drawable.ic_download),
                    contentDescription = "Download",
                    modifier = Modifier.size(18.dp),
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(title.title, color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, minLines = 2, lineHeight = 16.sp, modifier = Modifier.alpha(titleAlpha * cardAlpha).graphicsLayer { translationY = titleTransY })
        Spacer(Modifier.height(2.dp))
        val meta = listOfNotNull(title.type, title.year).joinToString(" · ")
        if (meta.isNotBlank()) Text(meta, color = Muted, fontSize = 11.sp, modifier = Modifier.alpha(titleAlpha * cardAlpha).graphicsLayer { translationY = titleTransY })
    }
}

data class RowTag(val text: String, val solid: Boolean = false)

@Composable
fun SkeletonRow() {
    // 1.9-dev4.8.4: skeleton = the real card, in grey. The old one
    // was poster-only (118x177, corner 12, no title/meta), so when
    // real cards landed, every row grew ~56dp and everything below
    // jumped — JS: "actual positioning is completely different
    // from what the skeletons predicted". Now it matches PosterRow
    // exactly: heading (17dp icon + 17sp text, ~20dp tall), Spacer
    // 12, poster 118x177 corner 16, Spacer 8, title 2 lines
    // (12dp bars, Spacer 4), Spacer 2, meta bar 10dp. Same widths,
    // heights, spacings and corners, so a real row swaps in with
    // zero layout shift.
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(17.dp).clip(RoundedCornerShape(6.dp)).background(Card))
            Spacer(Modifier.width(8.dp))
            Box(Modifier.width(150.dp).height(20.dp).clip(RoundedCornerShape(6.dp)).background(Card))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) {
                Column(modifier = Modifier.width(118.dp)) {
                    Box(Modifier.size(width = 118.dp, height = 177.dp).clip(RoundedCornerShape(16.dp)).background(Card))
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(Card))
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.fillMaxWidth(0.65f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(Card))
                    Spacer(Modifier.height(2.dp))
                    Box(Modifier.fillMaxWidth(0.5f).height(10.dp).clip(RoundedCornerShape(6.dp)).background(Card))
                }
            }
        }
    }
}

@Composable
fun CarouselSkeleton() {
    // Home loading, first viewport: the carousel is the first big
    // item after the header, so a loading home without it jumps
    // 275dp + dots when it appears. Skeleton it too, same size.
    Column {
        Box(Modifier.fillMaxWidth().height(275.dp).clip(RoundedCornerShape(20.dp)).background(Card))
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Box(Modifier.size(width = 22.dp, height = 7.dp).clip(RoundedCornerShape(999.dp)).background(Card))
            Spacer(Modifier.width(8.dp))
            repeat(4) {
                Box(Modifier.size(7.dp).clip(RoundedCornerShape(999.dp)).background(Card))
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}

@Composable
fun ExploreSkeletonRow(cardW: Dp, cols: Int = 3) {
    // Shimmer: a slow alpha pulse on the whole row, so it reads as
    // "loading" rather than a dead grey box. Only ever shown for
    // one row at a time, so it costs almost nothing.
    val shimmer = rememberInfiniteTransition(label = "exploreShimmer")
    val alpha by shimmer.animateFloat(initialValue = 0.45f, targetValue = 0.9f, animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "shimmerAlpha")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.alpha(alpha)) {
        repeat(cols) {
            Column(modifier = Modifier.width(cardW)) {
                Box(modifier = Modifier.size(width = cardW, height = cardW * 3 / 2).clip(RoundedCornerShape(16.dp)).background(Card))
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(Card))
                Spacer(Modifier.height(4.dp))
                Box(modifier = Modifier.fillMaxWidth(0.65f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(Card))
                Spacer(Modifier.height(2.dp))
                Box(modifier = Modifier.fillMaxWidth(0.5f).height(10.dp).clip(RoundedCornerShape(6.dp)).background(Card))
            }
        }
    }
}

@Composable
fun SearchSkeletonGrid() {
    // 1.9-dev4.7: search results are a 2-column grid, so the search
    // skeleton must be 2 per row too — the old SkeletonRow (3 across)
    // made the real results jump sideways when they landed.
    // Card height matches PosterCard: width * 3 / 2, plus title lines.
    androidx.compose.foundation.layout.BoxWithConstraints {
        val cardW = (maxWidth - 12.dp) / 2
        val cardH = cardW * 3 / 2
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(3) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(2) {
                        Column(modifier = Modifier.width(cardW)) {
                            Box(Modifier.size(width = cardW, height = cardH).clip(RoundedCornerShape(16.dp)).background(Card))
                            Spacer(Modifier.height(8.dp))
                            Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(Card))
                            Spacer(Modifier.height(4.dp))
                            Box(Modifier.fillMaxWidth(0.65f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(Card))
                            Spacer(Modifier.height(2.dp))
                            Box(Modifier.fillMaxWidth(0.5f).height(10.dp).clip(RoundedCornerShape(6.dp)).background(Card))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PosterRow(heading: String, tags: List<RowTag>, titles: List<ApiTitle>, onOpen: (ApiTitle, String) -> Unit, onDownloadClick: ((ApiTitle) -> Unit)? = null, iconRes: Int? = null, onBounds: ((ApiTitle, Rect) -> Unit)? = null, reverseHiddenId: Long? = null, reverseFade: Float = 1f, scrollStore: MutableMap<String, Pair<Int, Int>>? = null, onLongPress: ((ApiTitle, Rect?) -> Unit)? = null) {
    // 4.9 fix 2: LazyRow state lived inside PosterRow, so when home
    // was disposed during a detail (AnimatedContent replaces home
    // with detail), the row state died with it and on back the row
    // reset to item 0 — a 7th-slot card's slot was gone, so the
    // poster vanished to the right instead of flying back. Fix:
    // AppInner owns a plain scrollStore map (survives disposal,
    // since AppInner is above AnimatedContent). Each row restores
    // its saved first-visible index+offset on fresh composition,
    // and saves its position via snapshotFlow while scrolling, so
    // the row is EXACTLY where the user left it on back.
    val savedRowPos = scrollStore?.get(heading)
    val rowState = rememberLazyListState(initialFirstVisibleItemIndex = savedRowPos?.first ?: 0, initialFirstVisibleItemScrollOffset = savedRowPos?.second ?: 0)
    if (scrollStore != null) {
        LaunchedEffect(rowState) {
            snapshotFlow { rowState.firstVisibleItemIndex to rowState.firstVisibleItemScrollOffset }.collect { scrollStore[heading] = it }
        }
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (iconRes != null) {
                androidx.compose.foundation.Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Pink),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(heading, color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont)
            tags.forEach { tag ->
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(999.dp))
                        .background(if (tag.solid) Color.White else Card)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) { Text(tag.text, color = if (tag.solid) Color.Black else Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(state = rowState, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(titles, key = { it.id }) { PosterCard(it, { onOpen(it, "${heading}-${it.id}") }, onDownloadClick, onBounds = { rect -> onBounds?.invoke(it, rect) }, reverseHiddenId = reverseHiddenId, reverseFade = reverseFade, slot = "${heading}-${it.id}", onLongClick = { rect -> onLongPress?.invoke(it, rect) }) }
        }
    }
}

@Composable
fun CarouselDot(selected: Boolean, onClick: () -> Unit) {
    // Selected dot stretches wide with a spring, instead of just
    // swapping size — a small motion cue that the carousel moved.
    val dotW by animateDpAsState(
        targetValue = if (selected) 22.dp else 7.dp,
        animationSpec = spring(stiffness = 400f, dampingRatio = 0.7f), label = "dotWidth",
    )
    Box(
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .size(width = dotW, height = 7.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) Pink else Color.White.copy(alpha = 0.3f))
            .clickable(onClick = onClick),
    )
}

@Composable
@OptIn(ExperimentalSharedTransitionApi::class)
fun EditorsPickCarousel(picks: List<ApiTitle>, onOpen: (ApiTitle, String) -> Unit, onDownloadClick: ((ApiTitle) -> Unit)? = null, autoScroll: Boolean = true, onBounds: ((ApiTitle, Rect) -> Unit)? = null, reverseHiddenId: Long? = null, reverseFade: Float = 1f, initialPage: Int = -1, onPageChange: ((Int) -> Unit)? = null, onLongPress: ((ApiTitle, Rect?) -> Unit)? = null) {
    // 1.9-dev4.8: Editor's pick is now Editor's PICKS, a 5-item
    // carousel, and the description lines are GONE altogether (JS's
    // call) — title + type pill + buttons only, over the poster.
    // Auto-scroll: one poster every 5s, manually swipeable too, and
    // it stops the moment it is fully off-screen (bounds check, not
    // a guess), so it never burns battery scrolling a carousel
    // nobody can see. Manual drag also pauses it — the auto timer
    // restarts from the page the user landed on.
    if (picks.isEmpty()) return
    // 1.9-dev4.8.2 infinite carousel: the pager is NOT 5 pages
    // that snap back left after the 5th — it is 5000 pages (5 picks
    // x 1000), starting in the middle, and every page maps to
    // picks[page % 5]. Auto-scroll always goes +1 (right), so it
    // never travels backwards, and the picks just keep repeating.
    // Dots show currentPage % 5, and a dot tap jumps to that pick's
    // NEXT occurrence to the right, never left.
    // 1.9-dev4.8.7-hotfix: pager page is hoisted to App, not
    // remembered inside the carousel. The carousel composable is
    // disposed while a detail is open (home list is gone), so a
    // local pagerState reset to page 500 (pick 0) on every back —
    // the reverse then flew to a slot holding a different pick,
    // and the opened pick's name/buttons jerked back into place
    // when the user swiped to it again. Hoisted, the carousel
    // resumes on the exact pick that was opened.
    val pagerState = rememberPagerState(initialPage = if (initialPage >= 0) initialPage else picks.size * 100, pageCount = { picks.size * 1000 })
    LaunchedEffect(pagerState.currentPage) { onPageChange?.invoke(pagerState.currentPage) }
    val scope = rememberCoroutineScope()
    var carouselVisible by remember { mutableStateOf(true) }
    val density = LocalDensity.current
    val config = LocalConfiguration.current
    val screenHeightPx = with(density) { config.screenHeightDp.dp.toPx() }
    // 1.9-dev4.8.1 carousel fix: the old effect was keyed on
    // currentPage, and currentPage changes MID-animation (as soon as
    // the pager crosses halfway), which cancelled the effect and
    // therefore cancelled animateScrollToPage — so auto-scroll kept
    // stopping in the middle of two cards. Now it is a loop: delay,
    // animate fully, repeat. A manual drag just delays the next tick
    // (isScrollInProgress check), it never cancels an animation.
    // Reduce-motion also forces auto-scroll off.
    // 1.9-dev4.8.5: auto-scroll FREEZES while any detail is
    // open (screen != null, passed in via autoScroll at the call
    // site). Before, the carousel kept advancing in the background
    // under a detail, so on back the slot the reverse was flying
    // to already held a different pick (e.g. 3rd instead of 1st).
    // LaunchedEffect is keyed on autoOn, so opening a detail
    // cancels the 5s timer and closing it restarts it fresh — the
    // pager never jumps, it resumes from the same pick.
    val autoOn = autoScroll && !ThemeState.reduceMotion
    // 4.8.11: autoScrolling distinguishes an auto tick from a
    // manual drag — both set isScrollInProgress, only manual
    // gets the stacked-cards transform below. Auto must look
    // exactly like it does now, no stacking.
    var autoScrolling by remember { mutableStateOf(false) }
    LaunchedEffect(carouselVisible, autoOn) {
        if (!carouselVisible || !autoOn) return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(5000)
            if (pagerState.isScrollInProgress) continue
            if (pagerState.currentPage >= picks.size * 1000 - 10) {
                // Invisible re-centre: same pick, middle of the pager.
                pagerState.scrollToPage(picks.size * 100 + pagerState.currentPage % picks.size)
            }
            autoScrolling = true
            try { pagerState.animateScrollToPage(pagerState.currentPage + 1, animationSpec = tween(600, easing = FastOutSlowInEasing)) } finally { autoScrolling = false }
        }
    }
    Column {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
                .onGloballyPositioned { coords ->
                    val r = safeBounds(coords) ?: return@onGloballyPositioned
                    carouselVisible = r.bottom > 0f && r.top < screenHeightPx
                },
        ) { page ->
            val pick = picks[page % picks.size]
            // 1.9-dev4.8.1: uniform, bigger cards. The old card height
            // was whatever its title wrapped to, so during a pager
            // transition one card looked much bigger than its neighbour
            // — JS liked that bigger one, so ALL cards are now that
            // size and a touch larger: a fixed 275dp, poster filling
            // the whole card, buttons pinned to the bottom. No more
            // tall/short cards side by side.
            // Tap-time bounds + press scale, same optimisation as
            // PosterCard: no per-frame global callbacks while scrolling.
            val cardCoords = remember { arrayOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
            val cInteraction = remember { MutableInteractionSource() }
            val cPressed by cInteraction.collectIsPressedAsState()
            val cScale by animateFloatAsState(
                targetValue = if (cPressed && !ThemeState.reduceMotion) 0.98f else 1f,
                animationSpec = spring(stiffness = 400f, dampingRatio = 0.7f), label = "carouselPress",
            )
            // 1.9-dev4.8.6-hotfix: slot-clear by ID (see below) —
            // the old position-match is gone, not just disabled.
            // 1.9-dev4.8.6-hotfix: same ID rule as PosterCard —
            // no bounds, no LaunchedEffect, no onPlaced state.
            // 1.9-dev4.8.7: same fade-in rule as PosterCard —
            // no empty slot, no pop, tap registers throughout.
            val cardAlpha = if (reverseHiddenId != null && pick.id == reverseHiddenId) reverseFade else 1f
            // 4.8.11 manual stacked cards: only while the user
            // is dragging by hand (isScrollInProgress, NOT an
            // auto tick). The card underneath the one being
            // swiped away sits slightly to the side, slightly
            // down, slightly smaller and faded — a deck, not a
            // flat strip. As it becomes current, it eases to
            // full size, full alpha, centred. Auto-scroll skips
            // all of this, so it still slides normally.
            val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val absOff = kotlin.math.abs(pageOffset).coerceIn(0f, 1f)
            val isManual = pagerState.isScrollInProgress && !autoScrolling && !ThemeState.reduceMotion
            val stackScale = if (isManual) 0.92f + 0.08f * (1f - absOff) else 1f
            val stackAlpha = if (isManual) 0.65f + 0.35f * (1f - absOff) else 1f
            val stackTransX = if (isManual) pageOffset * with(density) { 24.dp.toPx() } else 0f
            val stackTransY = if (isManual) absOff * with(density) { 16.dp.toPx() } else 0f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(275.dp)
                    .zIndex(if (isManual && absOff < 0.5f) 1f else 0f)
                    .graphicsLayer(scaleX = cScale * stackScale, scaleY = cScale * stackScale, alpha = stackAlpha * cardAlpha, translationX = stackTransX, translationY = stackTransY)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(20.dp))
                    .background(Color(0xFF14141F))
                    .onPlaced { coords ->
                        cardCoords[0] = coords
                    }
                    .combinedClickable(interactionSource = cInteraction, indication = null, onClick = {
                        cardCoords[0]?.let { c -> safeBounds(c)?.let { onBounds?.invoke(pick, it) } }
                        onOpen(pick, "carousel-${pick.id}")
                    }, onLongClick = { onLongPress?.invoke(pick, cardCoords[0]?.let { c -> safeBounds(c) }) }),
            ) {
                // 4.8.15 carousel shared poster, poster-only:
                // title/buttons/gradient stay in the card and slide
                // out with home, poster flies alone to detail.
                // Inactive until LocalShared* locals are provided
                // (Step 3), so old flight still works meanwhile.
                val carouselSharedScope = LocalSharedTransitionScope.current
                val carouselAnimScope = LocalAnimatedVisibilityScope.current
                val carouselSharedKey = LocalSharedPosterKey.current
                val carouselTransitionDurationMs = LocalTransitionDurationMs.current
                val carouselBoundsTransform = remember(carouselTransitionDurationMs) { boundsTransformFor(carouselTransitionDurationMs) }
                // 4.8.16 first-tap fix, same as PosterCard: carousel poster is ALWAYS shared, not only when tapped, so first tap has starting bounds and flies, not teleports.
                val isCarouselShared = carouselSharedScope != null && carouselAnimScope != null
                @OptIn(ExperimentalSharedTransitionApi::class)
                val carouselSharedState = if (carouselSharedScope != null) {
                    carouselSharedScope.sharedState("carousel-${pick.id}")
                } else null
                // 4.8.16 corners: shared PosterImage is clipped to 20dp (carousel card radius), INSIDE the shared element, so it never becomes a rectangle during flight, and detail poster for a carousel slot is also 20dp (see PosterCard), so no snap at landing — corners stay rounded throughout, morph is size/position only.
                val carouselPosterModifier = if (isCarouselShared && carouselSharedScope != null && carouselAnimScope != null && carouselSharedState != null) {
                    with(carouselSharedScope) { Modifier.sharedElement(carouselSharedState, carouselAnimScope, boundsTransform = carouselBoundsTransform).matchParentSize().clip(RoundedCornerShape(20.dp)) }
                } else Modifier.matchParentSize()
                PosterImage(pick.poster, carouselPosterModifier, with(LocalDensity.current) { config.screenWidthDp.dp.toPx().toInt() })
                // 1.9-dev4.8.4: reference-style card. No top pill
                // (no spotlight text in our data), no dark horizontal
                // gradient hiding the poster, no full-width buttons.
                // Only a bottom gradient for legibility, title at the
                // BOTTOM just above the buttons (so the poster's face
                // and middle stay unobstructed), and two compact
                // buttons in one row: Download (white, like the
                // reference Watch button, with our download icon, no
                // direct 1080p label) + Details (solid dark, info
                // icon, no glass blur).
                Box(
                    Modifier.matchParentSize().background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.78f))
                        )
                    )
                )
                // 4.8.16 carousel details fade, KEPT in 4.8.17 per JS (Editor's Picks: keep fade in title/type below the poster): only for the tapped pick, on fresh composition (after reverse), details (title/meta/buttons) fade in from below after 300ms landing, not instantly. Before tap, details visible immediately. During forward (outgoing), details already visible, no change.
                val isTappedCarousel = "carousel-${pick.id}" == carouselSharedKey
                var detailsVisible by remember { mutableStateOf(!isTappedCarousel) }
                LaunchedEffect(isTappedCarousel) {
                    if (isTappedCarousel) {
                        kotlinx.coroutines.delay(carouselTransitionDurationMs.toLong())
                        detailsVisible = true
                    }
                }
                val detailsAlpha by animateFloatAsState(targetValue = if (detailsVisible) 1f else 0f, animationSpec = tween(300, easing = FastOutSlowInEasing), label = "carouselDetailsFade")
                val detailsTransY = (1f - detailsAlpha) * with(density) { 16.dp.toPx() }
                Column(modifier = Modifier.fillMaxSize().padding(18.dp).alpha(detailsAlpha).graphicsLayer { translationY = detailsTransY }) {
                    Spacer(Modifier.weight(1f))
                    // 4.8.11: centre shadow on the title so it
                    // stays legible over any poster, plus, under
                    // it, rating + type and up to two genre tags
                    // — Nuvio-style info (see its VisionQuest
                    // card), but LEFT-aligned like ours, not
                    // centred like Nuvio's. Hidden gracefully
                    // when a field is missing (pre-enrich picks).
                    Text(pick.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 26.sp, fontFamily = HeadingFont, maxLines = 2, overflow = TextOverflow.Ellipsis, style = TextStyle(shadow = Shadow(color = Color.Black.copy(alpha = 0.85f), offset = Offset(0f, 2f), blurRadius = 10f)))
                    val metaParts = buildList {
                        if (pick.score != null) add("★ ${pick.score}")
                        if (pick.type != null) add(pick.type!!)
                    }
                    // 4.8.12 readability: format/genre/rating were
                    // gray or pink text straight over a bright
                    // poster — hard to read. Now every meta item
                    // sits in a dock-like translucent pill: dark
                    // translucent (Black 0.60) + white border +
                    // white text, legible over any poster, left-
                    // aligned like ours, not centred like Nuvio.
                    if (metaParts.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (pick.score != null) Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color.Black.copy(alpha = 0.60f)).border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(999.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) { Text("★ ${pick.score}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            if (pick.type != null) Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color.Black.copy(alpha = 0.60f)).border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(999.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) { Text(pick.type!!, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                        }
                    }
                    val genreTags = pick.genres?.split(",", "/")?.map { it.trim() }?.filter { it.isNotBlank() }?.take(2) ?: emptyList()
                    if (genreTags.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            genreTags.forEach { g ->
                                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color.Black.copy(alpha = 0.60f)).border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(999.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                                    Text(g, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { onDownloadClick?.invoke(pick) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 11.dp),
                        ) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(R.drawable.ic_download),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.Black),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Download", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Button(
                            onClick = {
                                // 4.8.11: Details used to open with
                                // NO bounds set (card tap sets them,
                                // this button didn't), so the flight
                                // fell back to a stale rect. Set them
                                // exactly like the card tap does.
                                cardCoords[0]?.let { c -> safeBounds(c)?.let { onBounds?.invoke(pick, it) } }
                                onOpen(pick, "carousel-${pick.id}")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A1A24)),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 11.dp),
                        ) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(R.drawable.ic_info),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Details", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
            // 1.9-dev4.8.4, verified in NuvioMobile HomeHeroSection:
            // dots are 8dp tall, width = 8dp + 24dp * visibility,
            // alpha = 0.35 + 0.57 * visibility, colour = onBackground
            // (monochrome, not accent), Row spacedBy 8dp, clickable
            // to the nearest occurrence of that pick. Visibility =
            // 1 - distance from the pager position (currentPage +
            // offset fraction), wrapped for our infinite pager.
            val pagerPos = pagerState.currentPage + pagerState.currentPageOffsetFraction
            picks.indices.forEach { i ->
                val dist = kotlin.math.abs(pagerPos % picks.size - i).let { if (it > picks.size / 2f) picks.size - it else it }
                val weight = (1f - dist.coerceIn(0f, 1f))
                val dotW = 8.dp + (24.dp * weight)
                Box(
                    modifier = Modifier
                        .size(width = dotW, height = 8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(TextMain)
                        .alpha(0.35f + 0.57f * weight)
                        .clickable {
                            scope.launch {
                                var target = pagerState.currentPage - pagerState.currentPage % picks.size + i
                                if (target <= pagerState.currentPage) target += picks.size
                                pagerState.animateScrollToPage(target, animationSpec = tween(600, easing = FastOutSlowInEasing))
                            }
                        },
                )
            }
        }
    }
}


// ---- Finger trail, header only -------------------------------------------
// Behaviour only, borrowed from Nothing OS 3.0's hold-interact: hold your
// finger down, then drag in the SAME gesture — no lift, no button.
// Implementation: detectDragGesturesAfterLongPress on the header Box.
// A tap, or a drag that starts without a long-press, is cancelled by that
// detector, so normal taps, search typing and LazyColumn scrolling still
// work. The trail Canvas lives only inside this header Box, points are
// clamped to its height, and poster rows are separate LazyColumn items
// below it, so the trail cannot leak below the header. Background dots
// live in the top ~third of the header (the hero area), never piled up
// on the search pill.
private data class BgDot(val xFrac: Float, val yFrac: Float, val radius: Float, val color: Color, val phase: Float, val speed: Float, val drift: Float)
private data class TrailDot(val pos: Offset, val radius: Float)

@Composable
private fun androidx.compose.foundation.layout.BoxScope.ParticleLayer(particlesOn: Boolean, paused: Boolean = false, bgDots: List<BgDot>, bgOffsets: List<Offset>, searchTopPx: Float?) {
    // 4.9 fix 4: old call site passed particlesOn = pref && !scrolling,
    // so dots VANISHED on scroll, and ParticleLayer returning early
    // lost its animTime remember, so on scroll-stop dots SNAPPED
    // back to t=0. Now: dots are always drawn when pref is on,
    // ticker PAUSES (not hides) when paused — animTime freezes
    // exactly where it is, no jerk, no snap, resumes from the
    // same spot. Culling: header is a LazyColumn item, so when it
    // scrolls off-screen LazyColumn disposes this composable and
    // the ticker cancels automatically — no animation runs for
    // particles the user cannot see.
    if (!particlesOn) return
    var animTime by remember { mutableStateOf(0L) }
    LaunchedEffect(paused) {
        if (paused) return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(50)
            animTime += 50
        }
    }
    Canvas(modifier = Modifier.matchParentSize()) {
        val w = size.width
        val h = size.height
        val searchTop = searchTopPx ?: h
        val t = animTime / 1000f
        bgDots.forEachIndexed { i, dot ->
            val driftX = kotlin.math.sin(t * dot.speed + dot.phase) * dot.drift
            val driftY = kotlin.math.cos(t * dot.speed * 0.8f + dot.phase) * dot.drift * 0.6f
            val twinkle = 0.5f + 0.5f * kotlin.math.sin(t * dot.speed * 1.5f + dot.phase * 2f)
            var pos = Offset(dot.xFrac * w, dot.yFrac * h) + Offset(driftX, driftY) + bgOffsets.getOrElse(i) { Offset.Zero }
            if (pos.y > searchTop - 8f) pos = Offset(pos.x, searchTop - 8f)
            // Light mode: white dots on a light background would be
            // invisible, so they become a soft grey-lavender instead.
            val dotColor = if (ThemeState.lightMode && dot.color == Color.White) Color(0xFFB8B8CC) else dot.color
            drawCircle(color = dotColor, radius = dot.radius * 3f, center = pos, alpha = 0.10f * twinkle)
            drawCircle(color = dotColor, radius = dot.radius, center = pos, alpha = 0.25f + 0.45f * twinkle)
        }
    }
}

@Composable
fun HeaderSection(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onChip: (String) -> Unit,
    live: Boolean,
    loadingHome: Boolean,
    onFocusChange: (Boolean) -> Unit,
    isSearching: Boolean,
    onPillPositioned: (androidx.compose.ui.layout.LayoutCoordinates) -> Unit = {},
    particlesOn: Boolean = true,
    particlesPaused: Boolean = false,
    onCloseSearch: () -> Unit = {},
) {
    // No "Trail mode" text anywhere: the trail is an easter egg now.
    // Hold anywhere in the header, drag, lift to fade — nothing announces it.
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var pillFocused by remember { mutableStateOf(false) }
    var armed by remember { mutableStateOf(false) }
    var trail by remember { mutableStateOf<List<TrailDot>>(emptyList()) }
    var fading by remember { mutableStateOf(false) }
    var headerSize by remember { mutableStateOf(IntSize.Zero) }
    var searchTopPx by remember { mutableStateOf<Float?>(null) }
    var bgOffsets by remember { mutableStateOf(List(48) { Offset.Zero }) }
    // 1.9-dev4.8.2: the 20fps particle ticker used to live HERE, in
    // HeaderSection, so every 50ms the WHOLE header (search pill,
    // chips, stats) recomposed — a fast-scroll jerk source. It now
    // lives in ParticleLayer below, whose only state is its own
    // ticker, so it recomposes just its Canvas.
    var lastFinger by remember { mutableStateOf<Offset?>(null) }
    var lastFingerMs by remember { mutableStateOf(0L) }
    val fadeAnim = remember { Animatable(1f) }
    val haptics = LocalHapticFeedback.current
    val keyboard = LocalSoftwareKeyboardController.current

    val bgDots = remember {
        val rnd = kotlin.random.Random(42)
        List(48) { i ->
            BgDot(
                xFrac = rnd.nextFloat(),
                yFrac = rnd.nextFloat() * 0.45f,
                radius = 2f + rnd.nextFloat() * 5f,
                color = if (i % 5 == 0) Pink else Color.White,
                phase = rnd.nextFloat() * 6.28f,
                speed = 0.6f + rnd.nextFloat() * 1.4f,
                drift = 6f + rnd.nextFloat() * 8f,
            )
        }
    }

    LaunchedEffect(armed, fading) {
        while (armed || fading || bgOffsets.any { it.getDistance() > 0.5f }) {
            kotlinx.coroutines.delay(32)
            bgOffsets = bgOffsets.map { off ->
                val decayed = off * 0.80f
                if (decayed.getDistance() < 0.5f) Offset.Zero else decayed
            }
        }
    }

    LaunchedEffect(fading) {
        if (fading) {
            fadeAnim.animateTo(0f, tween(350))
            trail = emptyList()
            lastFinger = null
            fading = false
            armed = false
            fadeAnim.snapTo(1f)
        }
    }

    fun pushDots(finger: Offset, width: Float) {
        bgOffsets = bgDots.mapIndexed { i, dot ->
            val home = Offset(dot.xFrac * width, dot.yFrac * headerSize.height.toFloat())
            val delta = (home + bgOffsets[i]) - finger
            val dist = delta.getDistance()
            if (dist in 0.01f..110f && dist > 0f) {
                val push = (110f - dist) / 110f * 18f
                val next = bgOffsets[i] + delta / dist * push
                if (next.getDistance() > 40f) next / next.getDistance() * 40f else next
            } else {
                bgOffsets[i]
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { headerSize = it }
            .pointerInput(Unit) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { pos ->
                        armed = true
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        val start = Offset(
                            pos.x.coerceIn(0f, headerSize.width.toFloat()),
                            pos.y.coerceIn(0f, headerSize.height.toFloat()),
                        )
                        trail = listOf(TrailDot(start, 6f))
                        lastFinger = start
                        lastFingerMs = 0L
                        pushDots(start, headerSize.width.toFloat())
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val clamped = Offset(
                            change.position.x.coerceIn(0f, headerSize.width.toFloat()),
                            change.position.y.coerceIn(0f, headerSize.height.toFloat()),
                        )
                        pushDots(clamped, headerSize.width.toFloat())
                        val last = lastFinger
                        val prev = trail.lastOrNull()
                        if (last != null && prev != null) {
                            val dist = (clamped - last).getDistance()
                            if (dist >= 14f) {
                                val dt = (change.uptimeMillis - lastFingerMs).coerceAtLeast(1L)
                                val speed = dist / dt.toFloat()
                                val vel = (speed / 1.5f).coerceIn(0f, 1f)
                                val radius = 4f + vel * 6f + (trail.size % 3) * 1.5f
                                trail = (trail + TrailDot(clamped, radius)).takeLast(40)
                            }
                        }
                        lastFinger = clamped
                        lastFingerMs = change.uptimeMillis
                    },
                    onDragEnd = { fading = true },
                    onDragCancel = { fading = true },
                )
            },
    ) {
        ParticleLayer(particlesOn, particlesPaused, bgDots, bgOffsets, searchTopPx)
        Canvas(modifier = Modifier.matchParentSize()) {
            // One continuous glowing line: a wide low-alpha pink stroke
            // for the glow, then a thin bright core stroke. Round caps
            // and joins so the ~14px-spaced points read as a line, not dots.
            if (trail.size >= 2) {
                val path = androidx.compose.ui.graphics.Path()
                path.moveTo(trail.first().pos.x, trail.first().pos.y)
                trail.drop(1).forEach { dot -> path.lineTo(dot.pos.x, dot.pos.y) }
                drawPath(
                    path = path, color = Pink, alpha = 0.35f * fadeAnim.value,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 28f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round),
                )
                drawPath(
                    path = path, color = Color.White, alpha = 1f * fadeAnim.value,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 7f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round),
                )
            } else {
                trail.firstOrNull()?.let {
                    drawCircle(color = Color.White, radius = 4f, center = it.pos, alpha = fadeAnim.value)
                }
            }
        }
        Column {
            // 1.9-dev4.7 search animation, Nuvio-style: ONE animation,
            // not stages. The whole hero block (logo, DOWNLOAD-ONLY
            // pill, Find it / Keep it offline, subheading) lives in a
            // single AnimatedVisibility with fade + expand/shrink, so
            // it collapses smoothly and the search pill rises to the
            // top in the same 320ms FastOutSlowIn motion — no staged
            // snap like the old dock bug. When it is collapsed, a
            // 28dp tappable strip sits above the pill: tap it and the
            // search UI closes, same as the device back button.
            if (isSearching) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(28.dp)
                        .clickable {
                            onCloseSearch()
                            keyboard?.hide()
                            focusManager.clearFocus()
                        }
                )
            }
            AnimatedVisibility(
                visible = !isSearching,
                enter = fadeIn(tween(320, easing = FastOutSlowInEasing)) + expandVertically(tween(320, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(320, easing = FastOutSlowInEasing)) + shrinkVertically(tween(320, easing = FastOutSlowInEasing)),
            ) {
            Column {
            // 1.9-dev4.5: header lives here, at the very top of the
            // hero, so the gap JS circled (36dp list spacing + the
            // old 10dp + 24dp hero top spacers = ~70dp of dead space
            // between logo and the DOWNLOAD-ONLY pill) is gone.
            // Header -> pill is now just TopBar's 4dp padding + 12dp.
            TopBar()
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(999.dp))
                        .background(Card)
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(7.dp).clip(RoundedCornerShape(999.dp)).background(Color(0xFF34D399)))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "DOWNLOAD-ONLY · NO STREAMING · NO TRACKING",
                            color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Find it. Pull it.",
                color = TextMain, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, fontFamily = HeadingFont,
                letterSpacing = (-1).sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(), lineHeight = 37.sp,
            )
            Text(
                "Keep it offline.",
                color = Pink, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, fontFamily = HeadingFont,
                letterSpacing = (-1).sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(), lineHeight = 37.sp,
            )
            Spacer(Modifier.height(13.dp))
            Text(
                "Search any anime, pick resolution, and pull clean direct-download links episode by episode or the whole season in one go.",
                color = Muted, fontSize = 15.sp, lineHeight = 23.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(22.dp))
            }
            }
            // Search pill, website size: 48dp tall, full width (no trail
            // button beside it any more). BasicTextField, not Material
            // TextField, so the pill is not inflated to 56dp+ by the
            // field's own padding, and the placeholder stays one line.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .onGloballyPositioned { searchTopPx = it.positionInParent().y; onPillPositioned(it) }
                    .border(
                        width = 1.dp,
                        color = if (pillFocused) Pink.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.09f),
                        shape = RoundedCornerShape(999.dp),
                    )
                    .background(SearchBg)
                    .padding(start = 15.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Faint),
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = TextStyle(color = TextMain, fontSize = 15.sp),
                            cursorBrush = SolidColor(Pink),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                keyboard?.hide()
                                onSearchSubmit()
                            }),
                            modifier = Modifier.fillMaxWidth()
                                .focusRequester(focusRequester)
                                .onFocusChanged { pillFocused = it.isFocused; onFocusChange(it.isFocused) },
                            decorationBox = { inner ->
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (query.isEmpty()) {
                                        Text(
                                            "Search anime...",
                                            color = Faint, fontSize = 15.sp,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    inner()
                                }
                            },
                        )
                    }
                    if (query.isNotEmpty()) {
                        Spacer(Modifier.width(4.dp))
                        // Unmissable now: 32dp grey circle, 20dp icon in
                        // Muted (not faint), not a faint 16dp glyph.
                        // One tap clears the text, hides the keyboard and
                        // clears focus, so the home rows come straight back.
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Card)
                                .clickable {
                                    // 1.9-dev5.1: the X used to close search
                                    // by clearing focus (isSearchFocused
                                    // drove the grid). Search mode is now
                                    // explicit state, so focus loss alone
                                    // no longer closes it — call the close
                                    // path explicitly, or X would leave the
                                    // user stuck on the cached grid with an
                                    // empty query instead of home rows.
                                    onCloseSearch()
                                    onQueryChange("")
                                    keyboard?.hide()
                                    focusManager.clearFocus()
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = "Clear search and return home",
                                modifier = Modifier.size(20.dp),
                                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Muted),
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    // Fixed 38dp height, content centred: the button can
                    // no longer sit off-centre inside the 48dp pill.
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Pink)
                            .clickable {
                                keyboard?.hide()
                                focusManager.clearFocus()
                                onSearchSubmit()
                            }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text("Search", color = OnAccent, fontSize = 13.5.sp, fontWeight = FontWeight.Bold) }
                }
            }
            AnimatedVisibility(
                visible = !isSearching,
                enter = fadeIn(tween(320, easing = FastOutSlowInEasing)) + expandVertically(tween(320, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(320, easing = FastOutSlowInEasing)) + shrinkVertically(tween(320, easing = FastOutSlowInEasing)),
            ) {
                Column {
                    Spacer(Modifier.height(13.dp))
                    QuickChips(onChip = onChip)
                    Spacer(Modifier.height(28.dp))
                    StatsGrid(live, loadingHome)
                    Spacer(Modifier.height(12.dp))
                    SourceChips()
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun AnipullApp() {
    // HTML version's font is Outfit — bundle the same OFL family and make
    // every Text in the app use it by default, so the app reads like the site.
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.material3.LocalTextStyle provides androidx.compose.ui.text.TextStyle(fontFamily = OutfitFont)
    ) {
        AnipullAppInner()
    }
}

@Composable
@OptIn(ExperimentalSharedTransitionApi::class)
fun AnipullAppInner() {
    val context = LocalContext.current
    var screen by remember { mutableStateOf<ApiTitle?>(null) }
    // 2.0-dev2.4: episode to auto-scroll to when a detail opens from
    // Recently Downloaded (null = no auto-scroll, every other origin).
    var detailTargetEpisode by remember { mutableStateOf<Int?>(null) }
    // 4.8.15: tapped poster's slot (e.g. "carousel-123", "Trending-456").
    // Set on tap, BEFORE screen changes, so AnimatedContent transition
    // renders both outgoing home poster and incoming detail poster with
    // the SAME shared key. Never cleared on back — reverse flight needs
    // the same key, and after transition only one content is present,
    // so a stale key is harmless (it just becomes a normal poster).
    var sharedPosterKey by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var sheetFor by remember { mutableStateOf<ApiTitle?>(null) }
    // 1.9-dev5.0 QOL 1: hold popup target. Long-press on any card
    // sets this; HoldSheet (below) renders the 3-action sheet.
    var holdFor by remember { mutableStateOf<Pair<ApiTitle, Rect?>?>(null) }
    // dev2.42: overlay scrim/blur progress hoisted so the real app
    // content behind the long-press overlay blurs (Nuvio), read in
    // graphicsLayer phase only — no recomposition per frame.
    val holdScrim = remember { Animatable(0f) }
    // dev2.44: root pointer tracker for hold-drag-release —
    // observes (Initial pass, never consumes) so the overlay can
    // hit-test the still-down finger against its options.
    val holdPointer = remember { HoldPointerState() }
    val haptics = LocalHapticFeedback.current
    val hapticsOn = context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE).getBoolean("haptics", true)
    // 1.9-dev5.0 QOL 3: Show Editor's Picks toggle (Layout).
    val showEditorsPicks = context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE).getBoolean("show_editor_picks", true)
    fun onCardLongPress(t: ApiTitle, rect: Rect? = null) {
        if (hapticsOn) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        holdFor = t to rect
    }
    var liveSections by remember { mutableStateOf<List<HomeSection>?>(null) }
    // 2.0-dev2.4: jobs feed the Recently Downloaded home row
    // (grouped in RecentlyDownloaded.kt; dismissals live there too).
    val homeJobs by DownloadEngine.jobs.collectAsState()
    val recentList = remember(homeJobs) { recentlyDownloadedAnimes(homeJobs) }
    val recentDismissals = rememberRecentDismissals()
    val visibleRecents = recentList.filter { recentDismissals.isVisible(it) }
    // 1.9-dev5.0 updater: auto-check result, shown on home entry
    // once home has loaded (never blocking loading). Silent when
    // up to date; "Later" snoozes that versionCode.
    var pendingUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
    var updateChecked by remember { mutableStateOf(false) }
    LaunchedEffect(liveSections) {
        if (liveSections == null || updateChecked) return@LaunchedEffect
        updateChecked = true
        val result = checkForUpdate(context)
        if (result is UpdateCheckResult.Available) {
            val snoozed = context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE).getInt("update_snoozed_code", -1)
            if (snoozed != result.info.versionCode) pendingUpdate = result.info
        }
    }
    var featured by remember { mutableStateOf<ApiTitle?>(null) }
    var homeFailed by remember { mutableStateOf(false) }
    var extraSections by remember { mutableStateOf<List<HomeSection>>(emptyList()) }
    var extraStarted by remember { mutableStateOf(false) }
    var isChipQuery by remember { mutableStateOf(false) }
    var liveSearchDone by remember { mutableStateOf(false) }
    // 1.9-dev4.8.6 scroll: these were MutableStates set from
    // onPlaced/onGloballyPositioned, i.e. on every scroll frame.
    // Nuvio's list has no placement state at all. Now they are
    // plain holders (not state) — the tap handler reads the
    // CURRENT holder value at tap time, so placement during
    // scroll costs zero recomposition and zero snapshot work.
    val pillCoordsHolder = remember { arrayOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
    val lazyColumnCoordsHolder = remember { arrayOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
    val homeKeyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    var liveResults by remember { mutableStateOf<List<ApiTitle>?>(null) }
    var searching by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showDownloads by remember { mutableStateOf(false) }
    // 1.9-dev2 states: Library tab, saved favourites, onboarding,
    // loading screen, and the morphing dock's shrink state.
    var showLibrary by remember { mutableStateOf(false) }
    var savedTitles by remember { mutableStateOf(loadLibraryTitles(context)) }
    var onboardingDone by remember {
        mutableStateOf(
            context.getSharedPreferences("anipull_onboarding", android.content.Context.MODE_PRIVATE)
                .getBoolean("done", false)
        )
    }
    // 2.0-dev2.14: existing users get the new Before You Start
    // screen ONCE after the v75 update — a version-gated
    // one-time flag in the same onboarding prefs. New users get
    // the full flow (the flag is set when they finish it, so
    // they never see the screen twice either).
    var beforeYouStartShownV75 by remember {
        mutableStateOf(
            context.getSharedPreferences("anipull_onboarding", android.content.Context.MODE_PRIVATE)
                .getBoolean("before_you_start_shown_v75", false)
        )
    }
    // 1.9-dev4.6: loading screen EVERY launch, JS's call — it looks
    // nice, so it should not be skipped just because a cache exists.
    // Previously this was true only when there was no cache, so on
    // every relaunch the cached home appeared instantly and the
    // animation never showed.
    // dev2.45: cold start (splash not yet played this process)
    // composes home immediately UNDER the splash overlay so the
    // header rect exists for the fly-to-header landing and home
    // can fade in beneath; warm/recreate keeps the old loading
    // screen. splashDone gates update/verify prompts off splash.
    var showLoading by remember { mutableStateOf(SplashGate.played) }
    var splashDone by remember { mutableStateOf(SplashGate.played) }
    val splashHomeAlpha = remember { Animatable(if (SplashGate.played) 1f else 0f) }
    var fetchAttempt by remember { mutableStateOf(0) }
    // 1.9-dev4 dock state, Nuvio's NuvioNavBarScrollState verbatim in
    // spirit: a continuous labelVisibility fraction, 1f = expanded
    // (labels visible), 0f = collapsed (icons only), driven by ONE
    // accumulated nested-scroll delta — never by list indices.
    val dockFractionState = remember { mutableStateOf(1f) }
    var dockAccumulatedDelta by remember { mutableStateOf(0f) }
    var isSearchFocused by remember { mutableStateOf(false) }
    // 1.9-dev5.1 BUG 1 root cause (JS phone test on 5.0): the cached
    // "From your catalog" grid was driven by isSearchFocused — the
    // TRANSIENT focus of the search TextField. Focus is lost/cleared
    // by (a) the LazyColumn tap-outside detector firing on a poster
    // tap, (b) the pill being disposed when home is disposed during
    // a detail, (c) IME back / keyboard hide. 5.0 snapshotted
    // isSearchFocused at tap time, so if focus was already gone at
    // that instant the snapshot was false, back returned to plain
    // Home rows, the "cached-" shared slot never existed, and the
    // reverse flight had nothing to land on — "pushes user to home
    // directly". Searched items never had this bug: a non-blank
    // query drives their results regardless of focus. And the
    // "threshold swipe" JS reported is the second half: the list
    // kept Home's scroll offset when the composition switched to
    // search mode, so the cached grid started displaced and its
    // top posters were only laid out in the viewport after the
    // user scrolled back up a minimum amount (see Bug 2 below).
    // Fix: search MODE is now explicit state, owned here, set true
    // when the pill gains focus and cleared ONLY by an explicit
    // close (closeSearch). Focus loss alone never closes it — the
    // grid, the hero collapse, and the back-restore all read
    // searchMode, never focus. isSearchFocused stays as the raw
    // focus state (particles pause, keyboard-hide-on-scroll).
    var searchMode by remember { mutableStateOf(false) }
    var searchOpenBeforeDetail by remember { mutableStateOf(false) }
    var lastLiveQuery by remember { mutableStateOf("") }
    // 1.9-dev4.8: Explore + hero transition + dock/appearance prefs.
    var exploreTitles by remember { mutableStateOf<List<ApiTitle>>(emptyList()) }
    var explorePage by remember { mutableStateOf(0) }
    var exploreLoading by remember { mutableStateOf(false) }
    var exploreFinished by remember { mutableStateOf(false) }
    var exploreStarted by remember { mutableStateOf(false) }
    val exploreSeq = listOf(1 to 1, 14 to 1, 5 to 1, 4 to 1, 3 to 1, 2 to 1, 1 to 2, 14 to 2, 5 to 2, 4 to 2, 3 to 2, 2 to 2)
    // Poster window bounds by title id, updated by PosterCard layout
    // (a plain map, not state, so scrolling never recomposes the app).
    val posterBounds = remember { mutableMapOf<Long, Rect>() }
    // 4.8.9-4.8.14 manual pageAnim/overlay model SUPERSEDED by 4.8.15 below.
    // 4.8.15 SharedTransition, from scratch: NO manual flight at all.
    // No pageAnim, no rect capture, no overlay, no hiding, no pre-measure.
    // Page slide + poster flight are ONE framework transition:
    // SharedTransitionLayout + AnimatedContent below, with
    // slideIn from right + slideOut to left, 300ms easeInOutCubic,
    // and poster sharedElement with PosterBoundsTransform (arc, 300ms).
    // AnimatedContent renders BOTH pages during the slide, so
    // home + detail always cover the screen — no gap, no black.
    // Poster size/position come from real layout in both pages,
    // so it cannot balloon. Spam-taps just flip AnimatedContent
    // targetState — framework interrupts and continues from current
    // value, never jumps, never clears state mid-flight.
    // pageHiddenId / pageHiddenFade are kept as constants ONLY
    // because existing PosterCard/Row/Carousel call sites still
    // pass them — they are always null / 1 now, SharedTransition
    // handles hiding in place during transition, not manual alpha.
    // dev2.42: while the long-press overlay is open, the source
    // card(s) of that title hide (alpha 0, slot kept) so the flying
    // poster is the ONE element, Nuvio-style — no duplicate left in
    // the slot. holdFor clears only after dismiss flight completes,
    // so the source reappears the frame the overlay leaves.
    val pageHiddenId: Long? = holdFor?.first?.id
    val pageHiddenFade = 0f
    // Carousel auto-scroll freeze during page transition: during
    // reverse, screen becomes null immediately, so the old
    // "screen == null" guard would let the carousel advance
    // mid-flight and lose the tapped slot. This flag stays true
    // for 350ms after every screen change (tap or back), freezing
    // the carousel for the whole 300ms transition + buffer.
    // 4.9 fix 3: speed pref, read every composition (tab switches
    // recompose AppInner, so a Settings change applies immediately
    // on return home). Curve is FIXED easeInOutCubic, only duration
    // changes: Slow 450ms, Normal 300ms, Fast 200ms.
    val transitionSpeedPref = context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE).getString("transition_speed", "normal") ?: "normal"
    val transitionDurationMs = when (transitionSpeedPref) { "slow" -> 450; "fast" -> 200; else -> 300 }
    var pageTransitioning by remember { mutableStateOf(false) }
    LaunchedEffect(screen) {
        pageTransitioning = true
        kotlinx.coroutines.delay(transitionDurationMs + 50L)
        pageTransitioning = false
    }
    // 4.8.17 stale-key fix (JS bug: tap Death Note, back, Settings,
    // Home, Death Note title/type/year fades from below AGAIN):
    // sharedPosterKey was set on tap and NEVER cleared, so a later
    // tab return recomposed home fresh with the stale tapped key
    // and re-ran return fades. Clear it 650ms after a return
    // (300ms transition + 300ms fade + buffer), so a fade runs
    // once on the actual return only. LaunchedEffect(screen)
    // cancels this on reopen, so rapid back-and-reopen keeps the
    // new key. goTab also clears immediately (tab switch is not
    // a detail return). Always-shared posters do NOT depend on
    // this key (4.8.16), so clearing cannot break first-tap flight.
    LaunchedEffect(screen) {
        if (screen != null) return@LaunchedEffect
        kotlinx.coroutines.delay(transitionDurationMs + 350L)
        sharedPosterKey = null
    }
    var carouselPage by remember { mutableStateOf(500) }
    fun openTitle(t: ApiTitle, slot: String? = null, isCarousel: Boolean = false, targetEpisode: Int? = null) {
        // 4.8.15: simple. Set shared key BEFORE screen, so both
        // outgoing home poster and incoming detail poster render
        // with the SAME key during AnimatedContent transition.
        // If this title is already open, do nothing.
        if (screen?.id == t.id) return
        // 1.9-dev5.1: snapshot the explicit search MODE at tap time
        // (see searchMode above) — focus may already be gone by the
        // time this tap lands, mode cannot be. Restored on back.
        searchOpenBeforeDetail = searchMode || query.isNotBlank()
        if (slot != null) sharedPosterKey = slot
        else if (isCarousel) sharedPosterKey = "carousel-${t.id}"
        detailTargetEpisode = targetEpisode
        screen = t
    }
    fun goBackFromDetail() {
        // 4.8.15: just clear screen. AnimatedContent reverses:
        // detail slides out right, home slides in left, poster
        // flies back to its home slot (same shared key, kept).
        screen = null
        // 2.0-dev2.4: the auto-scroll target belongs to the detail
        // just closed — a later open without one must not re-scroll.
        detailTargetEpisode = null
        // 1.9-dev5.1: if the detail came from search / the cached
        // catalog (blank query), put search MODE back on so the
        // catalog grid — and its shared poster slot — is there for
        // the reverse flight to land on. No list scroll change here:
        // the tapped poster is already in the viewport at the scroll
        // position search left it at, and scrolling to top would
        // move a lower-row poster out of the viewport. A non-blank
        // query already keeps search results on its own.
        if (searchOpenBeforeDetail && query.isBlank()) { searchMode = true; isSearchFocused = true }
        searchOpenBeforeDetail = false
    }
    val dockModeState = remember {
        mutableStateOf(
            context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE)
                .getString("dock_mode", "adaptive") ?: "adaptive"
        )
    }
    val hazeState = remember { HazeState() }
    // Same @Composable-modifier rule as the dock below: hazeSource
    // cannot live inside a Modifier.then() argument, so build it
    // here in the composable body and .then() the result.
    // 1.9-dev4.8.4 REVERT: dev4.8.3 turned haze OFF while
    // scrolling to save blur cost, but JS spotted it as a bug —
    // translucency visibly disappeared mid-scroll and popped back
    // when scrolling stopped. Dock stays translucent always now;
    // smoothness comes from hardware bitmaps / scroll-wait updates,
    // not from dropping the blur.
    val listState = rememberLazyListState()
    // 4.9 fix 2: row scroll positions, owned by AppInner so they
    // survive home disposal during detail. Key = row heading.
    val rowScrollStore = remember { mutableMapOf<String, Pair<Int, Int>>() }
    val translucentPref = context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE).getBoolean("translucent_dock", true)
    val dockTranslucent = translucentPref
    // 4.9 fix 1: dock went SOLID during transition because both
    // hazeSource and dock translucent were gated on screen == null,
    // and screen flips to non-null at tap time, BEFORE the 300ms
    // slide finishes. During transition the home branch is still
    // rendered (sliding out), so its dock must stay translucent
    // until the transition ends. pageTransitioning stays true for
    // duration+50ms after every screen change, so gate on
    // screen == null OR pageTransitioning instead.
    val hazeSourceModifier: Modifier = if (dockTranslucent && (screen == null || pageTransitioning))
        Modifier.hazeSource(hazeState) else Modifier
    // 1.9-dev4.8.1: Show Explore toggle, re-read on every composition
    // (tab switches recompose this), so turning it off in Settings
    // hides Explore and un-gates the footer immediately.
    val showExplore = context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE).getBoolean("show_explore", true)
    val scope = rememberCoroutineScope()
    // 2.0-dev2.5 Defect 6: ONE SnackbarHostState for the whole app
    // (there was no SnackbarHost/SnackbarHostState anywhere — the
    // download feedback was Toast, which Android makes
    // non-clickable by design). The host itself sits in the wrapper
    // Box around SharedTransitionLayout below, so it renders above
    // Home AND Detail; showDownloadSnackbar (after goTab) is the
    // only way to show one.
    val snackbarHostState = remember { SnackbarHostState() }
    val appFocusManager = LocalFocusManager.current
    // 1.9-dev4.8.2: scrolling while search is open hides the
    // KEYBOARD ONLY — no clearFocus, no closeSearch, so the results
    // / "From your catalog" list stays exactly where it was and the
    // user can actually scroll it. This is the dev4.8 fix kept
    // (scroll never closes search) plus the keyboard part JS asked
    // for, without reintroducing the collapse.
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress && isSearchFocused) homeKeyboard?.hide()
    }
    // 1.9-dev4.8 search fix (JS): scrolling must NOT close search.
    // The old LaunchedEffect cleared focus on any scroll, so scrolling
    // the cached catalog below the pill collapsed the whole search
    // UI. Now only a true tap on empty space closes it: the
    // LazyColumn tap detector below only fires on a tap (a drag /
    // scroll cancels it), and a poster tap is consumed by the
    // poster's own clickable, so tapping a poster opens its detail
    // instead of closing search. Back still works in two steps
    // exactly as before: the IME eats the first back (keyboard
    // closes), the second back runs closeSearch() to Home.

    // System back: sheet first, then settings/downloads/library,
    // then DETAIL -> home, then SEARCH -> home (1.9-dev4.7: search
    // is a mode, not an exit — but detail outranks it, or back from
    // a detail opened via search would clear the invisible search
    // instead of leaving the detail). Never straight out of the app.
    fun closeSearch() {
        query = ""
        liveResults = null
        searching = false
        isChipQuery = false
        searchMode = false
        searchOpenBeforeDetail = false
        homeKeyboard?.hide()
        appFocusManager.clearFocus()
        scope.launch { listState.scrollToItem(0) }
    }
    // 4.9 fix 6: old order checked showLibrary BEFORE screen, so
    // in Library tab first back closed the TAB (detail still on
    // top, so user saw nothing happen), second back closed the
    // detail to Home. Detail must outrank tabs: sheet, then
    // detail, then tabs, then search. On-screen BackPill already
    // called goBackFromDetail directly, which is why it worked.
    BackHandler(enabled = screen != null || sheetFor != null || showSettings || showDownloads || showLibrary || searchMode || isSearchFocused || query.isNotBlank()) {
        if (sheetFor != null) sheetFor = null
        else if (screen != null) goBackFromDetail()
        else if (showSettings) showSettings = false
        else if (showDownloads) showDownloads = false
        else if (showLibrary) showLibrary = false
        else if (searchMode || isSearchFocused || query.isNotBlank()) closeSearch()
    }

    // 1.9-dev4 dock scroll, copied from Nuvio's
    // NuvioNavBarScrollState.nestedScrollConnection: one accumulator,
    // 60px threshold, direction-change reset (a reversed frame
    // restarts accumulation in the new direction instead of
    // cancelling the old one). Scrolls never get consumed, so the
    // list itself is untouched — the dock only listens.
    val dockScrollConnection = remember {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(
                available: androidx.compose.ui.geometry.Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource,
            ): androidx.compose.ui.geometry.Offset {
                val deltaY = available.y
                if (deltaY == 0f) return androidx.compose.ui.geometry.Offset.Zero
                if (dockModeState.value != "adaptive") return androidx.compose.ui.geometry.Offset.Zero
                dockAccumulatedDelta += deltaY
                if (dockAccumulatedDelta < -60f && dockFractionState.value != 0f) {
                    dockFractionState.value = 0f
                    dockAccumulatedDelta = 0f
                } else if (dockAccumulatedDelta > 60f && dockFractionState.value != 1f) {
                    dockFractionState.value = 1f
                    dockAccumulatedDelta = 0f
                }
                if (deltaY < 0f && dockAccumulatedDelta > 0f) dockAccumulatedDelta = deltaY
                if (deltaY > 0f && dockAccumulatedDelta < 0f) dockAccumulatedDelta = deltaY
                return androidx.compose.ui.geometry.Offset.Zero
            }
        }
    }

    fun toggleSave(title: ApiTitle) {
        savedTitles = if (savedTitles.any { it.id == title.id }) {
            savedTitles.filter { it.id != title.id }
        } else {
            savedTitles + title
        }
        saveLibraryTitles(context, savedTitles)
    }

    fun goTab(tab: Tab) {
        // 1.9-dev4.8.6-hotfix: clear any reverse here, in the tap
        // handler, not in a LaunchedEffect(currentTab) that can fire
        // mid-composition and leave reverse state half-cleared.
        screen = null
        // 4.8.17 stale-key fix: tab switch is not a detail return,
        // so never leave a tapped key behind to re-trigger a
        // return fade when Home recomposes later.
        sharedPosterKey = null
        showSettings = tab == Tab.Settings
        showDownloads = tab == Tab.Downloads
        showLibrary = tab == Tab.Library
        // Home = all three off, which is the Home branch below.
        searchOpenBeforeDetail = false
    }
    // 2.0-dev2.5 Defect 6: download-start feedback with a View
    // action. showSnackbar is suspend, so this launches it; a tap
    // on View goes to the Downloads tab. Only one snackbar shows
    // at a time (Material3 property of the shared host state), so
    // a batch/season reports as a single snackbar too.
    fun showDownloadSnackbar(message: String) {
        scope.launch {
            if (snackbarHostState.showSnackbar(message, actionLabel = "View") == SnackbarResult.ActionPerformed) goTab(Tab.Downloads)
        }
    }
    val currentTab: Tab = when {
        showLibrary -> Tab.Library
        showDownloads -> Tab.Downloads
        showSettings -> Tab.Settings
        else -> Tab.Home
    }
    LaunchedEffect(currentTab) {
        dockModeState.value = context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE)
            .getString("dock_mode", "adaptive") ?: "adaptive"
        // 1.9-dev4.8.6-hotfix: reverse clearing moved to goTab()
        // (synchronous, in the tap handler) — see above.
    }
    fun loadExploreNext() {
        if (exploreLoading || exploreFinished) return
        if (explorePage >= exploreSeq.size) { exploreFinished = true; return }
        exploreLoading = true
        scope.launch {
            val (cat, pg) = exploreSeq[explorePage]
            val sec = fetchCategoryPaged(cat, pg)
            if (sec == null) {
                exploreFinished = true
            } else {
                // 4.8.10 scroll lag: same rule as home/extra
                // sections — never apply a batch mid-scroll.
                // Explore used to land mid-fling, recomposing
                // the list + starting new poster decodes while
                // the user was still scrolling, which is part of
                // why scroll felt laggy until everything loaded.
                while (listState.isScrollInProgress) kotlinx.coroutines.delay(100)
                exploreTitles = (exploreTitles + sec.titles.take(9)).distinctBy { it.id }
                explorePage += 1
                if (explorePage >= exploreSeq.size) exploreFinished = true
            }
            exploreLoading = false
        }
    }
    // 1.9-dev4.8.3: Explore is NO LONGER started the moment home
    // lands. It used to fire 12 category fetches + poster loads in
    // parallel with the home fetch, right when the user starts
    // their first fast scroll. Now it starts only when the Explore
    // item itself composes (i.e. the user actually scrolls near
    // it) — see the Explore item below.
    // Dynamic home: (1) cached live home is loaded into the rows
    // immediately if there is one, (2) a progressive refresh updates
    // each row the moment it lands, (3) demo titles appear ONLY if
    // the fetch actually fails and there is no cache — never as a
    // loading placeholder. 1.9-dev2: keyed on fetchAttempt so the
    // Retry button on a failed load actually re-runs this.
    // 1.9-dev4.7 loading rule (JS, 2026-11-03): HARD cap, now 1.75s
    // (dev4.8, JS's call — was 1.5s).
    // The old dev4.6 rule was max(fetch time, 1500ms) — a slow
    // AniLab fetch (51 calls, slowest section wins) stretched it to
    // 4.5-5s. Now the loading screen ends at 1500ms NO MATTER WHAT,
    // and the fetch keeps running in the background: cached rows show
    // instantly, unloaded rows show skeletons, fresh sections swap in
    // progressively as they land. First launch with no cache shows
    // skeletons, never demo titles. The timer only starts once
    // onboarding is done, so first-boot users still see the full
    // animation instead of it being eaten by onboarding time.
    LaunchedEffect(onboardingDone) {
        if (!onboardingDone) return@LaunchedEffect
        // 2.0-dev2.29 loading range: min 2.0s (animation plays),
        // max 2.25s (hard cap). Between 2.0 and 2.25, wait up to
        // 250ms more for at least one home poster to be on disk
        // (preload below runs during loading), then show home
        // anyway at 2.25s total, even if posters are still loading.
        kotlinx.coroutines.delay(2000)
        val deadline = System.currentTimeMillis() + 250
        while (System.currentTimeMillis() < deadline) {
            val anyPosterOnDisk = liveSections?.flatMap { it.titles }?.any { it.poster != null && isPosterOnDisk(it.poster!!, context) } == true
            if (anyPosterOnDisk) break
            kotlinx.coroutines.delay(50)
        }
        showLoading = false
    }
    // 4.8.16 poster preload during loading: home fetch runs regardless of showLoading, so sections land DURING the loading screen. The moment they land, start downloading the first posters (featured + first section + second section) to disk cache, so when home appears, PosterImage finds them on disk and loads instantly, instead of starting network fetches after home appears (which was the scroll-lag-while-loading cause). Preload is background, cancellable on next sections landing.
    LaunchedEffect(liveSections, featured) {
        val urls = (listOfNotNull(featured?.poster) + (liveSections?.firstOrNull()?.titles?.take(10)?.mapNotNull { it.poster } ?: emptyList()) + (liveSections?.getOrNull(1)?.titles?.take(5)?.mapNotNull { it.poster } ?: emptyList())).distinct()
        urls.forEach { url ->
            launch {
                try { loadPoster(url, context, 0) } catch (_: Exception) { }
            }
        }
    }
    LaunchedEffect(fetchAttempt) {
        homeFailed = false
        val wanted = listOf("Spotlight", "Trending", "Most Popular", "Top Airing", "Most Watched", "Most Favorite", "Top 10 Today", "Top 10 Week", "Top 10 Month")
        val cached = loadHomeCache(context)
        val localSections = cached?.sections?.toMutableList() ?: mutableListOf()
        var localFeatured = cached?.featured
        if (cached != null) {
            liveSections = localSections.sortedBy { wanted.indexOf(it.name) }
            featured = localFeatured
        }
        // Child of this effect (not scope.launch): it keeps running
        // after this block returns, but a Retry cancels the old fetch
        // instead of letting two fetches race on liveSections.
        // 1.9-dev4.8.4: sections landing mid-scroll were a real
        // initial-scroll jank source (20 updates in the first
        // seconds, each recomposing the list while it moves).
        // A landing section now waits (on its IO job, not the
        // main thread) until the scroll stops, then applies —
        // so updates never recompose the list mid-fling.
        launch {
            fetchHomeProgressive(
                onSection = { _, sec ->
                    while (listState.isScrollInProgress) kotlinx.coroutines.delay(100)
                    val existing = localSections.indexOfFirst { it.name == sec.name }
                    if (existing >= 0) localSections[existing] = sec else localSections += sec
                    liveSections = localSections.sortedBy { wanted.indexOf(it.name) }
                },
                onFeatured = { localFeatured = it; featured = it },
            )
            val ordered = localSections.sortedBy { wanted.indexOf(it.name) }
            if (ordered.isEmpty() && localFeatured == null) {
                homeFailed = true
            } else {
                withContext(Dispatchers.IO) { saveHomeCache(context, HomeData(ordered, localFeatured)) }
            }
        }
    }

    fun submitSearch(q: String) {
        appFocusManager.clearFocus()
        isChipQuery = false
        if (q.isBlank()) {
            liveResults = null
            searching = false
            return
        }
        searching = true
        scope.launch {
            val results = searchAniLab(q)
            liveResults = if (results.isNotEmpty()) results else null
            liveSearchDone = true
            searching = false
        }
    }

    // Extra genre catalogs: fetch once, in parallel, when live home lands.
    LaunchedEffect(liveSections) {
        if (liveSections != null && !extraStarted) {
            extraStarted = true
            scope.launch {
                kotlinx.coroutines.delay(1500)
                val genres = listOf(1 to "Action anime", 14 to "Romance anime", 5 to "Comedy anime", 4 to "Fantasy anime", 2 to "Drama anime", 3 to "Adventure anime", 6 to "Sci-Fi anime", 7 to "Mystery anime", 9 to "Slice of Life anime", 10 to "Supernatural anime", 11 to "Sports anime")
                val results = genres.map { (id, name) ->
                    async { fetchCategory(id, name) }
                }.mapNotNull { runCatching { it.await() }.getOrNull() }
                while (listState.isScrollInProgress) kotlinx.coroutines.delay(100)
                if (results.isNotEmpty()) extraSections = results
            }
        }
    }

    // Live search as you type — rate-limited, not per keystroke:
    // 500ms debounce (LaunchedEffect restarts + cancels the in-flight
    // wait on every keystroke, so a fast typer fires ONE call, not
    // one per letter), distinct-query guard (same query never
    // re-fires), and the network call itself is cancelled when the
    // query changes again. No searching=true on keystroke any more:
    // that flashed the skeleton on every letter. The skeleton only
    // shows when there are no results yet at all.
    LaunchedEffect(query, isChipQuery) {
        if (query.isBlank() || isChipQuery) return@LaunchedEffect
        if (query == lastLiveQuery) return@LaunchedEffect
        kotlinx.coroutines.delay(500)
        searching = true
        liveSearchDone = false
        val results = searchAniLab(query)
        lastLiveQuery = query
        liveResults = if (results.isNotEmpty()) results else null
        liveSearchDone = true
        searching = false
    }

    // 1.9-dev2 rendering: onboarding first (fetch already runs above),
    // then the loading screen, then the tab screens with the floating
    // dock overlaid, then Detail on top with no dock.
    // Chip queries now filter LIVE titles by type — no demo fallback
    // anywhere in search or chips any more.
    val liveChipResults = if (query.isBlank()) emptyList() else run {
        val allLive = (liveSections?.flatMap { it.titles } ?: emptyList()) + extraSections.flatMap { it.titles }
        val wantedTypes = when (query) {
            "Movies", "Movie" -> listOf("Movie")
            "Series" -> listOf("TV")
            "OVA" -> listOf("OVA", "ONA")
            "Specials" -> listOf("Special", "Specials")
            else -> null
        }
        if (wantedTypes == null) emptyList()
        else allLive.filter { it.type in wantedTypes }.distinctBy { it.id }
    }

    if (!onboardingDone) {
        OnboardingScreen(onFinish = {
            context.getSharedPreferences("anipull_onboarding", android.content.Context.MODE_PRIVATE)
                .edit().putBoolean("done", true).putBoolean("before_you_start_shown_v75", true).apply()
            onboardingDone = true
            beforeYouStartShownV75 = true
        })
    } else if (!beforeYouStartShownV75) {
        // 2.0-dev2.14: existing user, first launch after the v75
        // update — ONLY Before You Start (startPage 2), never
        // Welcome and never the notification re-prompt. Skippable,
        // defaults kept, never shown again after this once.
        OnboardingScreen(
            onFinish = {
                context.getSharedPreferences("anipull_onboarding", android.content.Context.MODE_PRIVATE)
                    .edit().putBoolean("before_you_start_shown_v75", true).apply()
                beforeYouStartShownV75 = true
            },
            startPage = 2,
        )
    } else if (showLoading) {
        LoadingScreen()
    } else Box(modifier = Modifier.fillMaxSize().graphicsLayer { alpha = splashHomeAlpha.value }.pointerInput(holdPointer) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull()
                if (change != null) {
                    holdPointer.position = change.position
                    holdPointer.down = change.pressed
                }
            }
        }
    }) { SharedTransitionLayout(
        modifier = Modifier.graphicsLayer {
            // dev2.42: blur the actual content behind the overlay
            // (36dp at full scrim), layer-phase read only.
            val r = holdScrim.value.coerceIn(0f, 1f) * 36.dp.toPx()
            renderEffect = if (r > 0.5f) BlurEffect(r, r, TileMode.Clamp) else null
        },
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                // 4.8.16 directional: forward (target = detail, non-null) slides in from right / out to left, as before. Reverse (target = home, null) MIRRORS: slides in from left / out to right, NOT same direction as forward — that was the infinite-scroll bug (detail went left, home came from right, on back too).
                if (targetState == null) {
                    slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(transitionDurationMs, easing = androidx.compose.animation.core.CubicBezierEasing(0.65f, 0f, 0.35f, 1f))) togetherWith slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(transitionDurationMs, easing = androidx.compose.animation.core.CubicBezierEasing(0.65f, 0f, 0.35f, 1f)))
                } else {
                    slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(transitionDurationMs, easing = androidx.compose.animation.core.CubicBezierEasing(0.65f, 0f, 0.35f, 1f))) togetherWith slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(transitionDurationMs, easing = androidx.compose.animation.core.CubicBezierEasing(0.65f, 0f, 0.35f, 1f)))
                }
            },
            label = "pageSlide",
        ) { targetScreen ->
            CompositionLocalProvider(
                LocalSharedTransitionScope provides this@SharedTransitionLayout,
                LocalAnimatedVisibilityScope provides this@AnimatedContent,
                LocalSharedPosterKey provides sharedPosterKey,
                LocalTransitionDurationMs provides transitionDurationMs,
            ) {
                if (targetScreen == null) {
                    Box(modifier = Modifier.fillMaxSize().background(Bg)) {
    // Haze source: the whole tab content behind the dock, so the
    // translucent dock (when enabled) blurs real posters, not a
    // solid colour. The dock itself sits outside this inner Box.
    Box(modifier = Modifier.fillMaxSize().then(hazeSourceModifier)) {
    if (showSettings) {
        SettingsScreen(onBack = { goTab(Tab.Home) })
    } else if (showDownloads) {
        DownloadsScreen(onBack = { goTab(Tab.Home) }, onBrowse = { goTab(Tab.Home) }, onDownloadStarted = { showDownloadSnackbar(it) })
    } else if (showLibrary) {
        LibraryScreen(
            saved = savedTitles,
            onOpen = { t, slot -> openTitle(t, slot) },
            onBrowseHome = { goTab(Tab.Home) },
            onRemove = { toggleSave(it) },
            onLongPress = { t, rect -> onCardLongPress(t, rect) },
            hiddenId = pageHiddenId,
            onEmptyLibrary = {
                savedTitles = emptyList()
                saveLibraryTitles(context, savedTitles)
                Toast.makeText(context, "Library emptied", Toast.LENGTH_SHORT).show()
            },
        )
    } else {
        // 1.9-dev4.8.9: Home is ALWAYS mounted, even while a
        // detail page slides over it — that is how shonenx
        // reveals home underneath a sliding-out detail page,
        // instead of home popping in at the end.
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(Bg)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .nestedScroll(dockScrollConnection)
                .onGloballyPositioned { lazyColumnCoordsHolder[0] = it }
                .pointerInput(isSearchFocused) {
                    // 1.9-dev4.8.6 scroll fix: this handler used to be
                    // keyed on pillCoords + lazyColumnCoords, both of
                    // which change every frame while the header scrolls
                    // — so the tap detector RESTARTED on every scroll
                    // frame during a fling. Now it reads coords from
                    // plain holders (stable identity, current value),
                    // so it only restarts when search focus changes,
                    // and placement during scroll sets no state at all.
                    detectTapGestures(onTap = { offset ->
                        if (isSearchFocused) {
                            val lc = lazyColumnCoordsHolder[0]
                            val pc = pillCoordsHolder[0]
                            val b = try { lc?.let { l -> pc?.let { p -> l.localBoundingBoxOf(p) } } } catch (e: IllegalStateException) { null } catch (e: IllegalArgumentException) { null }
                            if (b == null || !b.contains(offset)) {
                                homeKeyboard?.hide()
                                appFocusManager.clearFocus()
                            }
                        }
                    })
                },
            verticalArrangement = Arrangement.spacedBy(36.dp),
        ) {
            // 1.9-dev4.5: no separate header item at all — TopBar
            // lives inside HeaderSection (below), so the LazyColumn's
            // 36dp spacedBy never lands between header and hero.
            item(key = "home_header", contentType = "header") {
                HeaderSection(
                    query = query,
                    onQueryChange = { query = it; isChipQuery = false; if (it.isBlank()) { liveResults = null; searching = false } },
                    onSearchSubmit = { submitSearch(query) },
                    onChip = { chip ->
                        query = chip
                        isChipQuery = true
                        liveResults = null
                        searching = false
                        appFocusManager.clearFocus()
                        scope.launch { listState.scrollToItem(0) }
                    },
                    live = liveSections != null,
                    loadingHome = liveSections == null && !homeFailed,
                    // 1.9-dev5.1 BUG 2: tapping the search bar must
                    // ALWAYS put the user at the top of the page.
                    // The list kept Home's scroll offset when the
                    // composition switched to search mode, so the
                    // hero collapse + cached grid happened ABOVE the
                    // viewport and the user stayed scrolled down by
                    // the amount they were on Home. Focus gain is
                    // the pill tap: jump the list to item 0 first,
                    // so search starts at the top, from the top of
                    // the page or from scrolled-down Home alike.
                    // scrollToItem is an instant jump (no animation
                    // racing the 320ms hero collapse), and a no-op
                    // when already at the top.
                    onFocusChange = { focused ->
                        isSearchFocused = focused
                        if (focused) {
                            searchMode = true
                            scope.launch { listState.scrollToItem(0) }
                        }
                    },
                    isSearching = searchMode || query.isNotBlank(),
                    onPillPositioned = { pillCoordsHolder[0] = it },
                    onCloseSearch = { closeSearch() },
                    // 4.9 fix 4: particles stay VISIBLE, ticker freezes on scroll/typing (particlesPaused), not hidden.
                    particlesOn = LocalContext.current.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE).getBoolean("particles", true),
                    particlesPaused = listState.isScrollInProgress || isSearchFocused,
                )
            }
            // 2.0-dev2.4: Recently Downloaded, right after the header
            // and before every catalog row — home only, never in
            // search mode, and only while something is visible
            // (dismissals are filtered above, so an all-dismissed
            // list leaves no empty item / gap behind).
            if (query.isBlank() && !searchMode && liveSections != null && visibleRecents.isNotEmpty()) {
                item(key = "home_recently", contentType = "row") {
                    RecentlyDownloadedSection(
                        recents = visibleRecents,
                        onOpen = { t, ep -> openTitle(t, slot = "recently-${t.id}", targetEpisode = ep) },
                        onDismiss = { recentDismissals.dismiss(it) },
                    )
                }
            }
            if (query.isNotBlank()) {
                item(key = "home_search_results", contentType = "search") {
                    Text(
                        if (searching) "Searching AniLab…" else "Search results",
                        color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont,
                    )
                    Spacer(Modifier.height(10.dp))
                    // 1.9-dev2: live only. Chip queries filter live
                    // titles by type; a manual query with no live
                    // results is "Nothing found" — no demo fallback.
                    val results = when {
                        liveResults != null -> liveResults!!
                        isChipQuery -> liveChipResults
                        searching -> emptyList()
                        else -> emptyList()
                    }
                    if (results.isEmpty() && !searching) {
                        Text("Nothing found — try another title.", color = Muted, fontSize = 13.sp)
                    } else if (searching && results.isEmpty()) {
                        SearchSkeletonGrid()
                    } else {
                        // HTML results grid: two columns on a phone.
                        // Cards fill the full content width — the old fixed
                        // 164dp cards left an awkward empty strip on the
                        // right on wider phones (e.g. 411dp wide).
                        androidx.compose.foundation.layout.BoxWithConstraints {
                            val cardW = (maxWidth - 12.dp) / 2
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                results.chunked(2).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        pair.forEach { t ->
                                            PosterCard(t, onClick = { openTitle(t, "search-${t.id}") }, onDownloadClick = { sheetFor = it }, cardWidth = cardW, onBounds = { rect -> posterBounds[t.id] = rect }, reverseHiddenId = pageHiddenId, reverseFade = pageHiddenFade, slot = "search-${t.id}", onLongClick = { rect -> onCardLongPress(t, rect) })
                                        }
                                        if (pair.size == 1) Spacer(Modifier.width(cardW))
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (searchMode) {
                // 1.9-dev4.7: focused with an empty query is not an
                // empty screen any more — show cached posters below
                // the pill instantly (they are already on the phone
                // from the home cache + poster disk cache, so this
                // costs zero network and zero wait). No footer here.
                item(key = "home_cached", contentType = "search") {
                    val cachedTitles = (liveSections?.flatMap { it.titles } ?: emptyList()).distinctBy { it.id }
                    if (cachedTitles.isEmpty()) {
                        Text("Type to search AniLab…", color = Faint, fontSize = 13.sp)
                        Spacer(Modifier.height(14.dp))
                        SearchSkeletonGrid()
                    } else {
                        Text("From your catalog", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont)
                        Spacer(Modifier.height(10.dp))
                        androidx.compose.foundation.layout.BoxWithConstraints {
                            val cardW = (maxWidth - 12.dp) / 2
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                cachedTitles.take(12).chunked(2).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        pair.forEach { t ->
                                            PosterCard(t, onClick = { openTitle(t, "cached-${t.id}") }, onDownloadClick = { sheetFor = it }, cardWidth = cardW, onBounds = { rect -> posterBounds[t.id] = rect }, reverseHiddenId = pageHiddenId, reverseFade = pageHiddenFade, slot = "cached-${t.id}", onLongClick = { rect -> onCardLongPress(t, rect) })
                                        }
                                        if (pair.size == 1) Spacer(Modifier.width(cardW))
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (liveSections != null) {
                val spotlight = liveSections!!.firstOrNull { it.name == "Spotlight" }
                if (spotlight != null) {
                    item(key = "home_weekend", contentType = "row") { Box(Modifier.animateItem()) { PosterRow("Weekend marathon picks", emptyList(), spotlight.titles.take(5), { t, slot -> openTitle(t, slot) }, { sheetFor = it }, R.drawable.ic_calendar, onBounds = { t, rect -> posterBounds[t.id] = rect }, reverseHiddenId = pageHiddenId, reverseFade = pageHiddenFade, scrollStore = rowScrollStore, onLongPress = { t, rect -> onCardLongPress(t, rect) }) } }
                }
                // 1.9-dev5.0 QOL 3: Show Editor's Picks toggle — off
                // hides the whole carousel item, not just its motion.
                if (showEditorsPicks) featured?.let { pick ->
                    item(key = "home_carousel", contentType = "carousel") { Box(Modifier.animateItem()) { Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(R.drawable.ic_star),
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Pink),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Editor's picks", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont)
                        }
                        Spacer(Modifier.height(12.dp))
                        val picks = (listOfNotNull(featured) + (liveSections!!.firstOrNull { it.name == "Spotlight" }?.titles ?: emptyList()))
                            .distinctBy { it.id }.take(5)
                        EditorsPickCarousel(picks, { t, slot -> openTitle(t, slot, isCarousel = true) }, { sheetFor = it }, autoScroll = context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE).getBoolean("carousel_auto", true) && !listState.isScrollInProgress && screen == null && !pageTransitioning, onBounds = { t, rect -> posterBounds[t.id] = rect }, reverseHiddenId = pageHiddenId, reverseFade = pageHiddenFade, initialPage = carouselPage, onPageChange = { carouselPage = it }, onLongPress = { t, rect -> onCardLongPress(t, rect) })
                    } } }
                }
                liveSections!!.filter { it.name != "Spotlight" }.forEach { section ->
                    val icon = when (section.name) {
                        "Spotlight" -> R.drawable.ic_star
                        "Trending" -> R.drawable.ic_flame
                        "Most Popular" -> R.drawable.ic_chart
                        "Top Airing" -> R.drawable.ic_film
                        "Most Watched" -> R.drawable.ic_eye
                        "Most Favorite" -> R.drawable.ic_star
                        "Top 10 Today" -> R.drawable.ic_trophy
                        "Top 10 Week" -> R.drawable.ic_trophy
                        "Top 10 Month" -> R.drawable.ic_trophy
                        else -> null
                    }
                    item(key = "home_section_${section.name}", contentType = "row") { Box(Modifier.animateItem()) { PosterRow(section.name, emptyList(), section.titles, { t, slot -> openTitle(t, slot) }, { sheetFor = it }, icon, onBounds = { t, rect -> posterBounds[t.id] = rect }, reverseHiddenId = pageHiddenId, reverseFade = pageHiddenFade, scrollStore = rowScrollStore, onLongPress = { t, rect -> onCardLongPress(t, rect) }) } }
                }
            } else if (homeFailed) {
                // 1.9-dev2: failed load = skeletons + retry, never demo
                // titles pretending to be a catalog.
                item(key = "home_failed", contentType = "error") {
                    Text("Couldn't load catalogs.", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Check your connection and try again — no demo titles are shown in place of the live feed.", color = Muted, fontSize = 13.5.sp, lineHeight = 19.sp)
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Pink)
                            .clickable { fetchAttempt += 1 }.padding(horizontal = 20.dp, vertical = 11.dp),
                    ) { Text("Retry", color = OnAccent, fontSize = 13.5.sp, fontWeight = FontWeight.Bold) }
                }
                item(key = "home_skeleton_0", contentType = "skeleton") { SkeletonRow() }
                item(key = "home_skeleton_1", contentType = "skeleton") { SkeletonRow() }
            } else {
                // First load, no cache, fetch still running: skeletons, not demo.
                // 1.9-dev4.8.4: include the carousel skeleton first —
                // without it, the real carousel appearing pushed every
                // row below it down 292dp.
                item(key = "home_carousel_skeleton", contentType = "skeleton") { CarouselSkeleton() }
                item(key = "home_skeleton_0", contentType = "skeleton") { SkeletonRow() }
                item(key = "home_skeleton_1", contentType = "skeleton") { SkeletonRow() }
                item(key = "home_skeleton_2", contentType = "skeleton") { SkeletonRow() }
            }
            // 1.9-dev5.0 QOL 2a: search results and the pre-search
            // "From your catalog" grid have NO footer (footer is
            // home-only), so their last row ended right at the
            // bottom of the list — under the floating dock, titles
            // hidden, and no way to scroll further. Let the grid
            // scroll a bit past the end: 140dp of air above the
            // dock, so the last row fully clears it.
            if (query.isNotBlank() || searchMode) {
                item(key = "search_bottom_spacer", contentType = "spacer") { Spacer(Modifier.height(140.dp)) }
            }
            // Extra catalogs, below the AniLab home rows: genre rows from
            // /api/category (Action 1, Romance 14, Comedy 5, Fantasy 4).
            // They load progressively in the background, like home rows.
            if (!searchMode && query.isBlank() && liveSections != null) {
                extraSections.forEach { section ->
                    item(key = "home_extra_${section.name}", contentType = "row") { Box(Modifier.animateItem()) { PosterRow(section.name, emptyList(), section.titles, { t, slot -> openTitle(t, slot) }, { sheetFor = it }, null, onBounds = { t, rect -> posterBounds[t.id] = rect }, reverseHiddenId = pageHiddenId, reverseFade = pageHiddenFade, scrollStore = rowScrollStore, onLongPress = { t, rect -> onCardLongPress(t, rect) }) } }
                }
            }
            // 1.9-dev4.8: Explore — after all catalogs, a grid (not a
            // horizontal row): 3 fixed posters per row, row after row.
            // It loads page by page as the user scrolls (12 pages of
            // AniLab categories, 10 titles each, distinct), and only
            // when it finally stops does the footer below appear.
            // This is what the Downloads "Browse anime" button points
            // at: home no longer has only a handful of picks.
            if (!searchMode && query.isBlank() && liveSections != null && showExplore) {
                // 2.0-dev2.7: same Box-no-Column overlap as the
                // Editor's Picks header — header Row + Spacer + grid
                // were direct Box children and stacked on top of
                // each other. Wrapped in a Column like PosterRow.
                item(key = "home_explore", contentType = "explore") { Box(Modifier.animateItem()) { Column {
                    // First composition of Explore = user scrolled
                    // near it, so now (and only now) start loading.
                    LaunchedEffect(Unit) { if (!exploreStarted) { exploreStarted = true; loadExploreNext() } }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(R.drawable.ic_grid),
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Pink),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Explore", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont)
                    }
                    Spacer(Modifier.height(12.dp))
                    // 1.9-dev4.8.5: Explore columns are a setting
                    // (2/3/4, default 3). The initial skeleton used
                    // to be SearchSkeletonGrid (2 per row) while the
                    // real grid is 3 per row — that was the jump JS
                    // screenshotted on a fast scroll. Now the initial
                    // skeleton uses the SAME column count as the grid.
                    val exploreCols = context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE).getInt("explore_columns", 3).coerceIn(2, 4)
                    if (exploreTitles.isEmpty() && exploreLoading) {
                        androidx.compose.foundation.layout.BoxWithConstraints {
                            val skelW = (maxWidth - 8.dp * (exploreCols - 1)) / exploreCols
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                repeat(3) { ExploreSkeletonRow(skelW, exploreCols) }
                            }
                        }
                    } else {
                        androidx.compose.foundation.layout.BoxWithConstraints {
                            val cardW = (maxWidth - 8.dp * (exploreCols - 1)) / exploreCols
                            Column(
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                // 1.9-dev4.8.2: only COMPLETE rows are
                                // shown while loading, so a row never
                                // appears with 1 card while the other
                                // 2 are still fetching. The remainder
                                // stays buffered until the next batch
                                // completes it, or until Explore
                                // finishes, when the last partial row
                                // is finally shown.
                                // 1.9-dev4.8.4: ALWAYS full rows, even when
                                // finished. The old code showed the last
                                // partial row once Explore finished, so
                                // it ended with a lone first card. Now
                                // that trailing 1-2 cards are dropped
                                // for good — the bottom line is always
                                // a full 3-card row.
                                val shownExplore = exploreTitles.dropLast(exploreTitles.size % exploreCols)
                                shownExplore.chunked(exploreCols).forEach { trio ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        trio.forEach { t ->
                                            PosterCard(t, onClick = { openTitle(t, "explore-${t.id}") }, onDownloadClick = { sheetFor = it }, cardWidth = cardW, onBounds = { rect -> posterBounds[t.id] = rect }, reverseHiddenId = pageHiddenId, reverseFade = pageHiddenFade, slot = "explore-${t.id}", onLongClick = { rect -> onCardLongPress(t, rect) })
                                        }
                                        repeat(exploreCols - trio.size) { Spacer(Modifier.width(cardW)) }
                                    }
                                }
                                // 1.9-dev4.8.2: while the next batch
                                // (exactly 3 cards, one row) is loading,
                                // show 3 skeleton cards + title text
                                // in its place, so the user sees the
                                // row coming instead of a bare
                                // "Loading more…" line.
                                if (exploreLoading && !exploreFinished) {
                                    ExploreSkeletonRow(cardW, exploreCols)
                                }
                            }
                        }
                    }
                } } }
                if (!exploreFinished) {
                    item(key = "home_explore_more", contentType = "explore_more") { Box(Modifier.animateItem()) {
                        // Composed only when the user reaches the bottom:
                        // that composition is the scroll trigger for the
                        // next page. The footer stays hidden until the
                        // last page, so it truly appears at the end.
                        LaunchedEffect(explorePage) {
                            kotlinx.coroutines.delay(300)
                            loadExploreNext()
                        }
                        if (exploreLoading) {
                            Text("Loading more…", color = Faint, fontSize = 13.sp)
                        } else {
                            Spacer(Modifier.height(8.dp))
                        }
                    } }
                } else {
                    item(key = "home_explore_done", contentType = "explore_done") { Box(Modifier.animateItem()) {
                        Text("That's the whole Explore catalog for now — back to the top for the picks above, or pull something below.", color = Faint, fontSize = 13.sp)
                    } }
                }
            }
            // 1.9-dev4.7: footer (the Anipull about section) is
            // HOME ONLY. It used to sit at the end of every list, so
            // it stayed visible when the search box was tapped
            // (short focused list) and while results were fetching
            // (short skeleton list) — both screenshots JS circled.
            if (!searchMode && query.isBlank() && !searching && (liveSections == null || exploreFinished || !showExplore)) item(key = "home_footer", contentType = "footer") { Box(Modifier.animateItem()) {
                Column {
                    LogoRow()
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Download-only anime. Anipull indexes direct-download sources and resolves links — it doesn't host files, stream video, or track what you pull.",
                        color = Muted, fontSize = 13.sp, lineHeight = 19.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("9 download servers — the fastest working one is picked per episode.", color = Faint, fontSize = 12.sp)
                    // Extra bottom space so the floating dock never
                    // covers the footer.
                    Spacer(Modifier.height(100.dp))
                }
            } }
        }
    }
    } // close Haze source Box
    // Floating dock, always rendered now — the detail
    // page (sibling, on top, opaque) covers it while open,
    // so it is revealed during slide-out, not popped in after.
    if (true) {
        Box(
            modifier = Modifier.align(Alignment.BottomCenter)
                .navigationBarsPadding().padding(bottom = 12.dp, start = 8.dp, end = 8.dp),
        ) {
            // The morph state is GLOBAL, like Nuvio's: switching tabs
            // never resets it. Mini stays mini on the new tab, and
            // the selected pill travels there (see FloatingDock).
            // Dev3's bug was forcing fraction = 1f off Home.
            val dockFraction = when (dockModeState.value) {
                "expanded" -> 1f
                "compact" -> 0f
                else -> dockFractionState.value
            }
            FloatingDock(
                current = currentTab,
                fraction = dockFraction,
                onTab = { goTab(it) },
                translucent = dockTranslucent && (screen == null || pageTransitioning),
                hazeState = hazeState,
                haptics = hapticsOn,
            )
        }
    }
                    } // close Tab Box
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(Bg)) {
                        DetailScreen(
                            title = targetScreen,
                            onBack = { goBackFromDetail() },
                            onPull = { sheetFor = it },
                            isSaved = savedTitles.any { it.id == targetScreen.id },
                            onSaveToggle = { toggleSave(targetScreen) },
                            targetEpisode = detailTargetEpisode,
                            onDownloadStarted = { showDownloadSnackbar(it) },
                        )
                    }
                }
            }
        }
    }
        // 2.0-dev2.5 Defect 6: the ONE SnackbarHost — a child of
        // this wrapper Box (not of the home-tabs Box below), so it
        // renders above Home AND Detail. Bottom-center, above the
        // floating dock on tab screens (88dp) and just above the nav
        // bar on detail (24dp, no dock there).
        // 2.0-dev2.7 scope addition: snackbars are swipe-to-dismiss
        // (left or right). The default M3 SnackbarHost rendering has
        // no swipe handling, so the snackbar lambda wraps the default
        // Snackbar in a SwipeToDismissBox: a settled swipe calls
        // data.dismiss(), which removes it from the queue for good
        // (no reappear) and never touches the download itself — the
        // "View" action tap still works, drags are the only thing
        // the box consumes. Placement unchanged (88dp above the dock
        // on tab screens, 24dp on detail) — the host sits in the
        // root Box above Home/Detail, so nothing above it steals
        // the horizontal drag.
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (screen == null) 88.dp else 24.dp, start = 16.dp, end = 16.dp),
            snackbar = { data ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        if (value != SwipeToDismissBoxValue.Settled) {
                            data.dismiss()
                            true
                        } else false
                    },
                )
                SwipeToDismissBox(
                    state = dismissState,
                    backgroundContent = {},
                    content = { Snackbar(snackbarData = data) },
                )
            },
        )
    }
    // 4.8.15: pre-measure DELETED. SharedTransition uses real layout
    // in both pages, no dest rect capture, no hidden DetailScreen,
    // no pendingTitle — that whole mechanism was the snap source.

    sheetFor?.let { title ->
        DownloadSheet(title = title, onDismiss = { sheetFor = null }, onDownloadStarted = { showDownloadSnackbar(it) })
    }
    // 1.9-dev5.0 QOL 1: hold popup. Exactly 3 actions, nothing else.
    holdFor?.let { (title, anchor) ->
        val wasSaved = savedTitles.any { it.id == title.id }
        LongPressOverlay(
            title = title,
            anchor = anchor,
            scrim = holdScrim,
            pointer = holdPointer,
            hapticsOn = hapticsOn,
            isSaved = wasSaved,
            onDismiss = { holdFor = null },
            onSaveToggle = {
                toggleSave(title)
                Toast.makeText(context, if (wasSaved) "Removed from Library" else "Saved to Library", Toast.LENGTH_SHORT).show()
                holdFor = null
            },
            onShare = { shareTitle(context, title); holdFor = null },
            onDetails = { holdFor = null; openTitle(title, "hold-${title.id}") },
        )
    }
    // 1.9-dev5.0 updater: auto-check sheet, home entry only —
    // never over a detail page or a Settings/Downloads/Library
    // screen. Plain dismiss hides it for this launch; Later
    // snoozes that versionCode (auto-check won't re-show it).
    if (splashDone && pendingUpdate != null && screen == null && !showSettings && !showDownloads && !showLibrary) {
        UpdateSheet(
            info = pendingUpdate!!,
            currentVersionName = installedVersionName(context),
            onLater = {
                context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE)
                    .edit().putInt("update_snoozed_code", pendingUpdate!!.versionCode).apply()
                pendingUpdate = null
            },
            onDismiss = { pendingUpdate = null },
        )
    }
    // 2.0-dev2.34: Server 3 verification prompt (JS's flow) —
    // a couple of seconds after setup/home lands, only when
    // no clearance is stored and the user hasn't declined
    // twice. See Server3VerifyPrompt.
    if (splashDone && onboardingDone && !showLoading) {
        Server3VerifyPrompt()
    }
    // dev2.45: cold-start splash overlay (Lottie + fly-to-header),
    // once per process, only once home is the underlying screen.
    if (!splashDone && onboardingDone && beforeYouStartShownV75) {
        SplashOverlay(homeAlpha = splashHomeAlpha) { splashDone = true }
    }
}

// ---- 1.9-dev2: floating dock, Library, loading, onboarding ------------

enum class Tab { Home, Library, Downloads, Settings }

@Composable
@OptIn(ExperimentalHazeApi::class, ExperimentalHazeMaterialsApi::class)
fun FloatingDock(current: Tab, fraction: Float, onTab: (Tab) -> Unit, translucent: Boolean = false, hazeState: HazeState? = null, haptics: Boolean = true) {
    // 1.9-dev4: Nuvio's FloatingNavigationBar, adaptive style, glow
    // OFF — read in full from NuvioMobile (NavigationBar.kt +
    // FloatingNavigationBar.android.kt) and mirrored, not approximated:
    //
    // - Morph is ONE continuous tween, never stages. The pill does
    //   NOT animate its own width: the outer horizontal padding does
    //   (58dp collapsed → 28dp expanded, i.e. 58 - 30*fraction) and
    //   the track height does (48dp + 16dp*fraction, 48 → 64).
    //   Dev3's staging bug was the label: it was dropped entirely
    //   below fraction 0.02, so mid-morph the column height jumped
    //   by a full label height — a snap, then the rest of the morph.
    //   Nuvio instead scales the label's own height and spacer with
    //   the fraction (Box height = 16dp*fraction, spacer = 2dp*
    //   fraction, alpha = fraction, dropped only at exactly 0), so
    //   the label shrinks away continuously with the pill.
    // - Selected highlight is ONE pill that TRAVELS: Nuvio draws it
    //   with JellyMotion (a frame-driven jelly pill that slides and
    //   stretches between tabs). Ours is the same behaviour with a
    //   spring: a single Pink pill whose X offset animates to the
    //   selected tab, never an instant per-item background swap.
    // - No glow: the jelly glow layer is simply not drawn, and the
    //   bar is solid #1A1A24 (Nuvio's no-haze bar is #1C1C1E at 0.82).
    val labelFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "dockFraction",
    )
    val horizontalPadding = 58.dp - (30.dp * labelFraction)
    val trackHeight = 48.dp + (16.dp * labelFraction)
    val items = listOf(
        Triple(Tab.Home, R.drawable.ic_home, "Home"),
        Triple(Tab.Library, R.drawable.ic_bookmark, "Library"),
        Triple(Tab.Downloads, R.drawable.ic_download, "Downloads"),
        Triple(Tab.Settings, R.drawable.ic_settings, "Settings"),
    )
    val selectedIndex = items.indexOfFirst { it.first == current }.coerceAtLeast(0)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // hazeEffect is itself a @Composable modifier, so it cannot be
    // called inside a Modifier.then() argument — build the branch
    // here, in the composable body, and .then() the result.
    val dockBgModifier = if (translucent && hazeState != null) {
        val dockStyle = HazeMaterials.ultraThin(if (ThemeState.lightMode) Color.White else Color(0xFF1A1A24))
        Modifier.hazeEffect(hazeState) {
            // Nuvio's large-blur trick: a fixed 0.5x input scale
            // halves the blur work for a dock-sized area, with no
            // visible difference at this size.
            // 1.9-dev4.8.5 scroll: 0.5f -> 0.33f halves blur work
            // again (area scales with the square), translucency
            // unchanged, blur just a touch softer at dock size.
            inputScale = dev.chrisbanes.haze.HazeInputScale.Fixed(0.33f)
            style = dockStyle
        }
    }
    else Modifier.background(if (ThemeState.lightMode) Color.White else Color(0xFF1A1A24))
    androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(RoundedCornerShape(999.dp))
                .then(dockBgModifier)
                .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(999.dp)),
            contentAlignment = Alignment.Center,
        ) {
            // Travelling selected pill: one pill, spring X, so it
            // slides (and settles, jelly-style) to the new tab
            // instead of appearing there instantly. Its width tracks
            // the pill width, so it also morphs with the bar.
            val innerPad = 6.dp
            val itemWidth = (maxWidth - innerPad * 2) / items.size
            val pillOffset by animateDpAsState(
                targetValue = innerPad + itemWidth * selectedIndex,
                animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f),
                label = "dockPillOffset",
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = innerPad, vertical = 6.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = pillOffset - innerPad)
                        .width(itemWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(Pink),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = innerPad, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { (tab, icon, label) ->
                    val selected = tab == current
                    // 1.9-dev4.8.4: very subtle press enlarge on the
                    // icon itself (Nuvio-style): 1.0 -> 1.12 spring
                    // while pressed, graphicsLayer only, so the dock
                    // layout never shifts. Icon only, not the label.
                    val dockInteraction = remember { MutableInteractionSource() }
                    val dockPressed by dockInteraction.collectIsPressedAsState()
                    val dockIconScale by animateFloatAsState(
                        targetValue = if (dockPressed && !ThemeState.reduceMotion) 1.12f else 1f,
                        animationSpec = spring(stiffness = 400f, dampingRatio = 0.7f), label = "dockPress",
                    )
                    // 1.9-dev5.0 QOL 3: dock tap haptic (Haptics toggle,
                    // default on) — a light KeyboardTap buzz, not the
                    // heavy LongPress buzz used for hold.
                    val dockHaptics = LocalHapticFeedback.current
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(interactionSource = dockInteraction, indication = null) { if (haptics) dockHaptics.performHapticFeedback(HapticFeedbackType.KeyboardTap); onTab(tab) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(icon),
                                contentDescription = label,
                                modifier = Modifier.size(22.dp).graphicsLayer(scaleX = dockIconScale, scaleY = dockIconScale),
                                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                                    if (selected) OnAccent else Muted
                                ),
                            )
                            // Nuvio NavItemLabel: height and spacer
                            // scale with the fraction, alpha too —
                            // continuous shrink, never a pop. Only
                            // fully gone at exactly 0.
                            if (labelFraction > 0f) {
                                Spacer(Modifier.height(2.dp * labelFraction))
                                Box(
                                    modifier = Modifier
                                        .height(16.dp * labelFraction)
                                        .alpha(labelFraction)
                                        .clipToBounds(),
                                ) {
                                    Text(
                                        label,
                                        color = if (selected) OnAccent else Muted,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryScreen(
    saved: List<ApiTitle>,
    onOpen: (ApiTitle, String) -> Unit,
    onBrowseHome: () -> Unit,
    onRemove: (ApiTitle) -> Unit,
    onLongPress: ((ApiTitle, Rect?) -> Unit)? = null,
    hiddenId: Long? = null,
    onEmptyLibrary: () -> Unit = {},
) {
    // Library = manage what the user already touched. Saved = favourited
    // for later downloading. Downloaded = actually on the device — that
    // section only becomes real in 2.0, when downloads land officially,
    // so until then it is an honest empty state, not a fake list.
    var section by remember { mutableStateOf("Saved") }
    var confirmEmpty by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Library", color = TextMain, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, fontFamily = HeadingFont, modifier = Modifier.weight(1f))
            if (saved.isNotEmpty()) {
                Text(
                    "Empty library", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(RoundedCornerShape(999.dp))
                        .border(1.dp, Pink.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                        .clickable { confirmEmpty = true }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
        }
        if (confirmEmpty) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { confirmEmpty = false },
                title = { Text("Empty library?", color = TextMain, fontWeight = FontWeight.Bold, fontFamily = HeadingFont) },
                text = { Text("Remove all ${saved.size} titles? This can't be undone.", color = Muted) },
                confirmButton = {
                    TextButton(onClick = { confirmEmpty = false; onEmptyLibrary() }) {
                        Text("Empty", color = Pink, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmEmpty = false }) { Text("Cancel", color = Muted) }
                },
                containerColor = Card,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text("Your saved anime, and what is actually on your device.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Saved", "Downloaded").forEach { name ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .border(1.dp, if (section == name) Pink else Color.White.copy(alpha = 0.09f), RoundedCornerShape(999.dp))
                        .background(if (section == name) Pink.copy(alpha = 0.2f) else Card)
                        .clickable { section = name }
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                ) {
                    Text(
                        if (name == "Saved") "Saved (${saved.size})" else name,
                        color = if (section == name) Color.White else Muted,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        if (section == "Saved") {
            if (saved.isEmpty()) {
                // dev2.44: centred empty state, fades/slides in —
                // no top-anchored snap after disintegration.
                var emptyShown by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { emptyShown = true }
                val emptyAlpha by androidx.compose.animation.core.animateFloatAsState(
                    if (emptyShown) 1f else 0f,
                    androidx.compose.animation.core.tween(450, easing = FastOutSlowInEasing), label = "emptyFade",
                )
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 32.dp).graphicsLayer {
                            alpha = emptyAlpha
                            translationY = (1f - emptyAlpha) * 24.dp.toPx()
                        },
                    ) {
                        Text("Nothing saved yet.", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Save anime from its detail page to find it here later.",
                            color = Muted, fontSize = 13.5.sp, lineHeight = 19.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                        Spacer(Modifier.height(20.dp))
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Pink)
                                .clickable(onClick = onBrowseHome).padding(horizontal = 20.dp, vertical = 11.dp),
                        ) { Text("Browse anime", color = OnAccent, fontSize = 13.5.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            } else {
                androidx.compose.foundation.layout.BoxWithConstraints {
                    val cardW = (maxWidth - 12.dp) / 2
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(saved.chunked(2), key = { pair -> pair.joinToString("-") { it.id.toString() } }) { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.animateItem()) {
                                pair.forEach { t ->
                                    Column(modifier = Modifier.width(cardW)) {
                                        PosterCard(t, onClick = { onOpen(t, "library-${t.id}") }, cardWidth = cardW, reverseHiddenId = hiddenId, reverseFade = 0f, slot = "library-${t.id}", onLongClick = { rect -> onLongPress?.invoke(t, rect) })
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.width(cardW))
                            }
                        }
                        item { Spacer(Modifier.height(100.dp)) }
                    }
                }
            }
        } else {
            // 2.0-dev1.0: real completed jobs, grouped by title.
            // libJobs is only read so this list refreshes live as
            // jobs finish; the rows come from completedJobs().
            val libCtx = LocalContext.current
            val libJobs by DownloadEngine.jobs.collectAsState()
            val downloaded = remember(libJobs) { DownloadEngine.completedJobs(libCtx) }
            val grouped = downloaded.groupBy { it.animeTitle }
            if (grouped.isEmpty()) {
                Text("Nothing downloaded yet.", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Pull an episode from its detail page and it will show up here, grouped by title.",
                    color = Muted, fontSize = 13.5.sp, lineHeight = 19.sp,
                )
                Spacer(Modifier.height(100.dp))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(grouped.entries.toList(), key = { it.key }) { (animeTitle, jobsForTitle) ->
                        val first = jobsForTitle.first()
                        // Prefer the real saved title (full metadata +
                        // id) so Download more lands on the true
                        // detail page; otherwise rebuild a minimal
                        // title from the job, as demoToApi does.
                        val target = saved.firstOrNull { it.title == animeTitle }
                            ?: ApiTitle(id = -animeTitle.hashCode().toLong(), title = animeTitle, poster = first.poster, type = null, year = null, score = null, overview = null, genres = null, status = null, episodes = null)
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp)).padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(modifier = Modifier.size(width = 48.dp, height = 72.dp).clip(RoundedCornerShape(8.dp))) {
                                PosterImage(first.poster, Modifier.fillMaxSize(), with(LocalDensity.current) { 48.dp.toPx().toInt() })
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(animeTitle, color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(4.dp))
                                Text("${jobsForTitle.size} eps downloaded", color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("Download more", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onOpen(target, "library-${target.id}") })
                            }
                        }
                    }
                    item { Spacer(Modifier.height(100.dp)) }
                }
            }
        }
    }
}

@Composable
private fun BlurSpot(
    color: Color,
    size: Dp,
    maxWidthPx: Float,
    maxHeightPx: Float,
    pulseDurationMs: Int,
) {
    // 2.0-dev2.30: one soft glowing orb that drifts to random
    // spots on screen and gently breathes (scale + alpha) while
    // it moves. The position is two Float Animatables (x and y)
    // that loop forever to a new random target, so the motion
    // never repeats. The softness is a RADIAL GRADIENT (colour
    // fading to transparent), NOT Modifier.blur — the blur did
    // not work on the phone and the spots came out as hard
    // circles in dev2.29. A gradient is soft on every device.
    val density = LocalDensity.current
    val sizePx = with(density) { size.toPx() }
    val startX = remember { (Math.random() * maxWidthPx).toFloat() - sizePx / 2f }
    val startY = remember { (Math.random() * maxHeightPx).toFloat() - sizePx / 2f }
    val xAnim = remember { Animatable(startX) }
    val yAnim = remember { Animatable(startY) }
    val pulse = rememberInfiniteTransition(label = "spotPulse")
    val scale by pulse.animateFloat(
        initialValue = 0.88f, targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(pulseDurationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "spotScale",
    )
    val spotAlpha by pulse.animateFloat(
        initialValue = 0.75f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(pulseDurationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "spotAlpha",
    )
    LaunchedEffect(Unit) {
        while (true) {
            val targetX = (Math.random() * maxWidthPx).toFloat() - sizePx / 2f
            val targetY = (Math.random() * maxHeightPx).toFloat() - sizePx / 2f
            val duration = (7000..13000).random()
            val spec = tween<Float>(duration, easing = FastOutSlowInEasing)
            launch { xAnim.animateTo(targetX, spec) }
            yAnim.animateTo(targetY, spec)
        }
    }
    Box(
        modifier = Modifier
            .offset { IntOffset(xAnim.value.roundToInt(), yAnim.value.roundToInt()) }
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale; alpha = spotAlpha }
            .background(
                Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to color,
                        0.55f to color.copy(alpha = color.alpha * 0.35f),
                        1.0f to Color.Transparent,
                    ),
                ),
            ),
    )
}

@Composable
fun LoadingScreen() {
    // 2.0-dev2.30 loading screen (JS 2026-12-02): the dev2.29
    // spots came out as HARD circles on the phone — Modifier.blur
    // did not work there, so the preview (web blur) did not match
    // the app. Fixed by making the softness a radial gradient
    // (colour fading to transparent), which is soft on every
    // device. Same logo (112 dp, rise + fade), same 2.25 s.
    var nameVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(450)
        nameVisible = true
    }
    val logoOffset by animateDpAsState(
        targetValue = if (nameVisible) 0.dp else 28.dp,
        animationSpec = tween(800),
        label = "logoRise",
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (nameVisible) 1f else 0f,
        animationSpec = tween(800),
        label = "logoAlpha",
    )
    val glowPulse = rememberInfiniteTransition(label = "loadingGlow")
    val glowAlpha by glowPulse.animateFloat(
        initialValue = 0.7f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07070C)),
    ) {
        val density = LocalDensity.current
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }
        // Six soft blur spots drifting around (positioned from
        // the top-left via offset).
        BlurSpot(color = Pink.copy(alpha = 0.5f), size = 180.dp, maxWidthPx = maxWidthPx, maxHeightPx = maxHeightPx, pulseDurationMs = 6000)
        BlurSpot(color = Color(0xFF7C5CFF).copy(alpha = 0.4f), size = 220.dp, maxWidthPx = maxWidthPx, maxHeightPx = maxHeightPx, pulseDurationMs = 8000)
        BlurSpot(color = Color.White.copy(alpha = 0.16f), size = 120.dp, maxWidthPx = maxWidthPx, maxHeightPx = maxHeightPx, pulseDurationMs = 5000)
        BlurSpot(color = Pink.copy(alpha = 0.35f), size = 150.dp, maxWidthPx = maxWidthPx, maxHeightPx = maxHeightPx, pulseDurationMs = 7000)
        BlurSpot(color = Color(0xFF4D7CF0).copy(alpha = 0.3f), size = 200.dp, maxWidthPx = maxWidthPx, maxHeightPx = maxHeightPx, pulseDurationMs = 9000)
        BlurSpot(color = Color(0xFFFF6EC7).copy(alpha = 0.35f), size = 160.dp, maxWidthPx = maxWidthPx, maxHeightPx = maxHeightPx, pulseDurationMs = 6500)
        // Centered layer: soft pink glow behind the logo, then
        // the logo + name + loading text on top.
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(420.dp)
                    .graphicsLayer { alpha = glowAlpha }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Pink.copy(alpha = 0.16f),
                                Pink.copy(alpha = 0.05f),
                                Color.Transparent,
                            ),
                        ),
                        shape = CircleShape,
                    ),
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(108.dp)
                        .padding(top = logoOffset)
                        .background(Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(R.drawable.ic_logo_glyph),
                        contentDescription = "Anipull",
                        modifier = Modifier.size(108.dp),
                        alpha = logoAlpha,
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (nameVisible) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White)) { append("Ani") }
                            withStyle(SpanStyle(color = Pink)) { append("pull") }
                        },
                        fontSize = 42.sp, fontWeight = FontWeight.Bold, fontFamily = MuseoFont,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Loading catalogs…", color = Muted, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
// 2.0-dev2.14: startPage 0 = new users (full Welcome ->
// Notifications -> Before You Start); 2 = existing users after
// the v75 update (ONLY Before You Start, once — never Welcome,
// never the notification re-prompt).
fun OnboardingScreen(onFinish: () -> Unit, startPage: Int = 0) {
    // First boot only. Welcome -> notification grant -> Before
    // You Start, sliding like attached pages: forward slides
    // left, back slides right. SF Pro Display Semibold here only
    // (JS-supplied font), a real arrow vector drawable on Start,
    // and a real bell vector drawable — never a text arrow or an
    // emoji, per JS's explicit rule.
    var page by remember { mutableStateOf(startPage) }
    val context = LocalContext.current
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { _ -> page = 2 }
    fun requestNotif() {
        val granted = androidx.core.content.ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.POST_NOTIFICATIONS,
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (granted) page = 2
        else permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
    }
    Box(modifier = Modifier.fillMaxSize().background(Bg)) {
        // Onboarding uses SF Pro Display Semibold for every text on
        // these two screens only — the provider below overrides the
        // app-wide Outfit style for this subtree alone.
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalTextStyle provides androidx.compose.ui.text.TextStyle(fontFamily = SFProDisplaySemibold)
        ) {
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                // 2.0-dev2.14: settled onboarding motion — screen
                // slides 1.4 s, cubic-bezier(.25,1,.5,1) ease-out
                // with crossfade; forward slides left, back right.
                val ease = androidx.compose.animation.core.CubicBezierEasing(0.25f, 1f, 0.5f, 1f)
                if (targetState > initialState) {
                    slideInHorizontally(animationSpec = tween(1400, easing = ease), initialOffsetX = { it }) + fadeIn(animationSpec = tween(1400, easing = ease)) togetherWith
                        slideOutHorizontally(animationSpec = tween(1400, easing = ease), targetOffsetX = { -it }) + fadeOut(animationSpec = tween(1400, easing = ease))
                } else {
                    slideInHorizontally(animationSpec = tween(1400, easing = ease), initialOffsetX = { -it }) + fadeIn(animationSpec = tween(1400, easing = ease)) togetherWith
                        slideOutHorizontally(animationSpec = tween(1400, easing = ease), targetOffsetX = { it }) + fadeOut(animationSpec = tween(1400, easing = ease))
                }
            },
            label = "onboardingPages",
        ) { current ->
            if (current == 0) {
                // Welcome: MHA wallpaper, fading out to solid #07070C
                // at the bottom, exactly like the demo preview.
                Box(modifier = Modifier.fillMaxSize()) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(R.drawable.onboarding_welcome),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    )
                    // 1.9-dev3 fade, Anime+ style: art is full at the
                    // top, then fades out early and is SOLID #07070C
                    // from 62% down — the whole text + button block
                    // sits on solid black with room to breathe, never
                    // on top of busy art (the dev2 readability bug).
                    Box(
                        Modifier.matchParentSize().background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color(0xFF07070C).copy(alpha = 0.45f),
                                    0.30f to Color.Transparent,
                                    0.50f to Color(0xFF07070C).copy(alpha = 0.60f),
                                    0.62f to Color(0xFF07070C),
                                    1.0f to Color(0xFF07070C),
                                ),
                                startY = 0f, endY = Float.POSITIVE_INFINITY,
                            )
                        )
                    )
                    // 1.9-dev4 Welcome, scaled up to FILL the solid
                    // bottom area JS circled in his dev3 screenshot
                    // (was ~267dp of text in a ~360dp area — tiny, not
                    // inviting). Everything is ~1.35x: Welcome 24sp,
                    // logo 60dp / wordmark 46sp, tagline 26sp, button
                    // 60dp, with wider gaps, so the block now spans
                    // the whole highlighted area instead of sitting
                    // small at the bottom of it.
                    Column(
                        modifier = Modifier.fillMaxSize().statusBarsPadding()
                            .navigationBarsPadding().padding(horizontal = 22.dp, vertical = 28.dp),
                    ) {
                        Spacer(Modifier.weight(1f))
                        Text("Welcome to", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(R.drawable.ic_logo_glyph),
                                contentDescription = null, modifier = Modifier.size(44.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = Color.White)) { append("Ani") }
                                    withStyle(SpanStyle(color = Pink)) { append("pull") }
                                },
                                fontSize = 46.sp, fontWeight = FontWeight.Bold, fontFamily = MuseoFont,
                            )
                        }
                        Spacer(Modifier.height(20.dp))
                        Text(
                            "Download your favourite anime, episode by episode.",
                            color = Color.White, fontSize = 26.sp, lineHeight = 34.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "Download-only · No streaming · No tracking",
                            color = Muted, fontSize = 16.sp, modifier = Modifier.padding(top = 12.dp),
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(34.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().height(60.dp)
                                .clip(RoundedCornerShape(999.dp)).background(Pink)
                                .clickable { page = 1 },
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Start", color = OnAccent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(10.dp))
                                androidx.compose.foundation.Image(
                                    painter = painterResource(R.drawable.ic_arrow_right),
                                    contentDescription = null, modifier = Modifier.size(24.dp),
                                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(OnAccent),
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("First boot only — never shown again", color = Faint, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }
            } else if (current == 1) {
                // Notification grant: AoT portrait wallpaper, same fade,
                // plus the bell. Skip goes to Before You Start, no blocking.
                Box(modifier = Modifier.fillMaxSize()) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(R.drawable.onboarding_notif),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    )
                    // Same Anime+ fade as Welcome: solid from 62% down.
                    Box(
                        Modifier.matchParentSize().background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color(0xFF07070C).copy(alpha = 0.45f),
                                    0.30f to Color.Transparent,
                                    0.50f to Color(0xFF07070C).copy(alpha = 0.60f),
                                    0.62f to Color(0xFF07070C),
                                    1.0f to Color(0xFF07070C),
                                ),
                                startY = 0f, endY = Float.POSITIVE_INFINITY,
                            )
                        )
                    )
                    Column(
                        modifier = Modifier.fillMaxSize().statusBarsPadding()
                            .navigationBarsPadding().padding(horizontal = 22.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.weight(1f))
                        Box(
                            modifier = Modifier.size(100.dp).clip(RoundedCornerShape(30.dp))
                                .background(Color(0xFF1A1A24))
                                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(30.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(R.drawable.ic_bell),
                                contentDescription = null, modifier = Modifier.size(52.dp),
                                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Pink),
                            )
                        }
                        Spacer(Modifier.height(22.dp))
                        Text("Stay in the loop?", color = TextMain, fontSize = 34.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Allow notifications so we can tell you when a download finishes.",
                            color = Color(0xFFC9C9D6), fontSize = 20.sp, lineHeight = 28.sp, textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Notifications only for download progress.", color = Color(0xFFFFD7E7), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(32.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().height(60.dp)
                                .clip(RoundedCornerShape(999.dp)).background(Pink)
                                .clickable { requestNotif() },
                            contentAlignment = Alignment.Center,
                        ) { Text("Allow notifications", color = OnAccent, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().height(60.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(999.dp))
                                // 2.0-dev2.14: Skip goes to Before
                                // You Start now, not straight home.
                                .clickable { page = 2 },
                            contentAlignment = Alignment.Center,
                        ) { Text("Skip for now", color = Muted, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.height(16.dp))
                        Text("You can turn this on later from Settings", color = Faint, fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                }
            } else {
                // 2.0-dev2.14: Before You Start — the third screen.
                // New users arrive from Notifications; existing
                // users (startPage 2) land here directly, once.
                // Previous on the first question goes back to
                // Notifications only for new users.
                BeforeYouStartPage(
                    onFinish = onFinish,
                    onBackToNotif = if (startPage == 0) { { page = 1 } } else null,
                )
            }
        }
        }
    }
}

// 2.0-dev2.14: the Frieren onboarding art ships as a base64
// TEXT asset (the GitHub push route rejects binaries), decoded
// once per process, cached here. dev2.46: recompressed q82 at
// full 1920px before b64 (829KB -> 301KB JPEG). A failed decode
// returns null and the screen falls back to solid bg + scrim.
private var frierenBitmapCache: androidx.compose.ui.graphics.ImageBitmap? = null

@Composable
private fun rememberFrierenBitmap(context: android.content.Context): androidx.compose.ui.graphics.ImageBitmap? {
    return remember {
        frierenBitmapCache ?: runCatching {
            val b64 = context.assets.open("frieren_onboarding.jpg.b64").bufferedReader().readText()
            val bytes = android.util.Base64.decode(b64, android.util.Base64.DEFAULT)
            val bmp = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            bmp?.asImageBitmap()?.also { frierenBitmapCache = it }
        }.getOrNull()
    }
}

// 2.0-dev2.15: "Before You Start" — PIXEL-EXACT replica of the
// polished mockup ('onboarding-animation-polish'). JS's phone
// verdict on dev2.14 (2026-11-12 20:31 + 20:37 IST): "Terrible
// animation... not at all like the mockup... make it ditto same,
// every pixel adjustment need to be exact." The four dev2.14
// defects were: (1) the intro only nudged the already-docked
// heading up 200dp — the mockup opens the heading BIG and
// CENTRED, then glides it up as ONE block via scale + translate
// (FLIP, transform-only); (2) the pan ran BiasAlignment -1..+1,
// the full overflow, so it started on empty field left of
// Frieren and ended on empty field right of Stark; (3) taps
// only selected instead of selecting AND advancing; (4) the
// "You're all set" badge was a plain pill instead of the
// mockup's spring-pop / self-drawing check / rotating ring /
// sparkles badge with a picks summary. Every value below is
// MEASURED from the mockup source (px == dp at the mockup's
// 390px-wide phone frame) — do not "improve" these values,
// they ARE the spec. Known deviation: Compose has no backdrop
// blur, so option/summary cards use the exact bg color + alpha
// with no blur. The demo-only replay ghost button is omitted;
// progress therefore spans the full width (mockup's right:76px
// only clears that button).
//
// Mockup measurements (onboarding-animation-polish):
//   ease cubic-bezier(.25,1,.5,1); spring cubic-bezier(.34,1.3,.44,1);
//   screen 1.4s; question slide 1.35s; heading FLIP 1.7s; pan 2.6s;
//   INTRO_HOLD 1600ms; PICK_HOLD 480ms; pan stops (translateX % of
//   image width) [-14.7, -23.5, -32.2, -39.7, -47.2] for steps 0-4,
//   i.e. character fractions [0.312, 0.406, 0.50, 0.5835, 0.667]
//   (Frieren, mid, Fern, mid, Stark) of the 1920px-wide image.
private val bysEase = androidx.compose.animation.core.CubicBezierEasing(0.25f, 1f, 0.5f, 1f)
private val bysSpring = androidx.compose.animation.core.CubicBezierEasing(0.34f, 1.3f, 0.44f, 1f)
private val bysDrawEase = androidx.compose.animation.core.CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
private val bysEaseOut = androidx.compose.animation.core.CubicBezierEasing(0f, 0f, 0.58f, 1f)
private val bysLinear = androidx.compose.animation.core.LinearEasing
private val BysPanFractions = floatArrayOf(0.312f, 0.406f, 0.50f, 0.5835f, 0.667f)
private const val BysDescText = "Four quick picks so downloads just work your way. Change any of this later in Settings."

private fun bysLerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

// BiasAlignment bias that centres the given fraction of the
// 1920x1080 (16:9) Frieren image in a container of the given
// size, under ContentScale.Crop. The image is scaled to cover
// the container height; the overflow is horizontal only.
private fun bysPanBias(fraction: Float, containerW: Float, containerH: Float): Float {
    val scaledW = containerH * 16f / 9f
    val overflow = scaledW - containerW
    if (overflow <= 0f) return 0f
    val offset = fraction * scaledW - containerW / 2f
    return (2f * (offset / overflow) - 1f).coerceIn(-1f, 1f)
}

private data class BysOption(val value: String, val title: String, val desc: String)

@Composable
private fun BeforeYouStartPage(
    onFinish: () -> Unit,
    onBackToNotif: (() -> Unit)?,
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("anipull_prefs", android.content.Context.MODE_PRIVATE) }
    var quality by remember { mutableStateOf(prefs.getString("pref_quality", "ask") ?: "ask") }
    var language by remember { mutableStateOf(prefs.getString("pref_language", "ask") ?: "ask") }
    var subs by remember { mutableStateOf(prefs.getString("pref_subs", "both") ?: "both") }
    var sizePref by remember { mutableStateOf(prefs.getString("pref_size", "fastest") ?: "fastest") }
    fun saveQuality(v: String) { prefs.edit().putString("pref_quality", v).apply(); quality = v }
    fun saveLanguage(v: String) { prefs.edit().putString("pref_language", v).apply(); language = v }
    fun saveSubs(v: String) { prefs.edit().putString("pref_subs", v).apply(); subs = v }
    // Tri-state size: best -> prefer_largest on, smallest -> prefer_smaller_files on,
    // fastest -> both off (first arrival wins, honestly).
    fun saveSize(v: String) {
        when (v) {
            "best" -> prefs.edit().putBoolean("prefer_largest", true).putBoolean("prefer_smaller_files", false).apply()
            "smallest" -> prefs.edit().putBoolean("prefer_largest", false).putBoolean("prefer_smaller_files", true).apply()
            else -> prefs.edit().putBoolean("prefer_largest", false).putBoolean("prefer_smaller_files", false).apply()
        }
        sizePref = v
    }

    var step by remember { mutableStateOf(0) }
    // dev2.16: the question slide is DRIVEN, not a plain
    // AnimatedContent transition — a plain transition cannot be
    // sped up mid-flight, and the options must stay tappable
    // while the card is still sliding in. slideProgress (0 =
    // just entered, 1 = settled) drives both cards' offset +
    // fade; a tap mid-flight re-animates it to 1 with a short
    // 250ms tween (same easing) from wherever it is — a smooth
    // fast finish, never a snap. Animatable restarts from the
    // current value, so the in-flight animation is cancelled
    // cleanly. sliding = a slide is running (nav locked);
    // pickLock = a pick is being processed (everything locked
    // until the next question settles).
    val slideProgress = remember { Animatable(1f) }
    var slideDir by remember { mutableStateOf(1) }
    var prevStep by remember { mutableStateOf<Int?>(null) }
    var trackW by remember { mutableStateOf(0) }
    var sliding by remember { mutableStateOf(false) }
    var pickLock by remember { mutableStateOf(false) }
    var skipped by remember { mutableStateOf(false) }
    val answered = remember { mutableStateListOf(false, false, false, false) }
    // dev2.16: display selection starts EMPTY per question — no
    // pink highlight until the user taps an option. The tap
    // state is remembered per question so going back shows the
    // earlier pick; the pref itself is only written on tap
    // (Next without answering keeps the existing default).
    val picked = remember { mutableStateListOf<String?>(null, null, null, null) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    val statusBarPx = WindowInsets.statusBars.getTop(density)
    val navBarPx = WindowInsets.navigationBars.getBottom(density)

    // ---- background pan: per-step bias from the character
    // fraction + actual container size, 2.6s, same ease.
    // Never the full -1..+1 range (that was the dev2.14 bug).
    val panBias by animateFloatAsState(
        targetValue = if (containerSize.width > 0 && containerSize.height > 0)
            bysPanBias(BysPanFractions[step.coerceIn(0, 4)], containerSize.width.toFloat(), containerSize.height.toFloat())
        else -0.5f,
        animationSpec = tween(2600, easing = bysEase),
        label = "bysPan",
    )

    // ---- hero FLIP state ----
    // First rects: measured live in the CENTRED layout (window px).
    // Last rects: computed analytically from the docked layout's
    // styles (same TextStyles the docked Texts render with).
    var docked by remember { mutableStateOf(false) }
    var flipping by remember { mutableStateOf(false) }
    var introLive by remember { mutableStateOf(false) }
    val firstRects = remember { mutableStateMapOf<String, Rect>() }
    val flipTargets = remember { mutableStateOf<Pair<Map<String, Rect>, Map<String, Rect>>?>(null) }
    val flipAnim = remember { Animatable(0f) }
    var heroH by remember { mutableStateOf(0) }
    var pillW by remember { mutableStateOf(0) }
    var pillH by remember { mutableStateOf(0) }
    val textMeasurer = rememberTextMeasurer()
    val dockedH1Style = TextStyle(fontFamily = SFProDisplaySemibold, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.54).sp, lineHeight = 30.24.sp)
    val dockedDescStyle = TextStyle(fontFamily = SFProDisplaySemibold, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.25.sp)
    val heroLeftPx = with(density) { 26.dp.toPx() }
    val dockedTopPx = statusBarPx + with(density) { 44.dp.toPx() }

    // Intro: 1600ms hold on the big centred heading, then the
    // 1.7s FLIP glide up to the docked heading. The trackwrap,
    // Next/Previous and Skip fade in as the heading rises.
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1600)
        val first = firstRects.toMap()
        if (first.size < 4) {
            // Measurements missing (should not happen) — fall back
            // to the docked layout with no glide rather than a snap.
            docked = true; introLive = true; return@LaunchedEffect
        }
        val w1 = textMeasurer.measure("Before you", dockedH1Style).size
        val sp = textMeasurer.measure(" ", dockedH1Style).size
        val w2 = textMeasurer.measure("start", dockedH1Style).size
        val desc = textMeasurer.measure(
            BysDescText, dockedDescStyle,
            constraints = Constraints(maxWidth = with(density) { 320.dp.toPx() }.toInt()),
        )
        val h1H = maxOf(w1.height, w2.height).toFloat()
        val descTop = dockedTopPx + h1H + with(density) { 6.dp.toPx() }
        val last = mapOf(
            "w1" to Rect(heroLeftPx, dockedTopPx, heroLeftPx + w1.width, dockedTopPx + h1H),
            "w2" to Rect(heroLeftPx + w1.width + sp.width, dockedTopPx, heroLeftPx + w1.width + sp.width + w2.width, dockedTopPx + h1H),
            "desc" to Rect(heroLeftPx, descTop, heroLeftPx + desc.size.width, descTop + desc.size.height),
            "pill" to Rect(heroLeftPx, dockedTopPx, heroLeftPx + pillW, dockedTopPx + pillH),
        )
        flipTargets.value = first to last
        flipping = true
        docked = true
        introLive = true
        flipAnim.snapTo(0f)
        flipAnim.animateTo(1f, tween(1700, easing = bysEase))
        flipping = false
        flipTargets.value = null
    }

    // Runs the slide for the just-swapped step: snap to the entry
    // offset, then 1.35s to settled, same easing. Called from a
    // coroutine on the main thread; the swap + snap land in the
    // same frame (Main.immediate runs the launch synchronously
    // until the first real suspension), so the new card never
    // flashes settled. If a mid-flight tap fast-forwards, this
    // animation is cancelled and the finally leaves prevStep in
    // place — the fast-forward drives it out instead.
    suspend fun runSlide(durationMs: Int) {
        sliding = true
        slideProgress.snapTo(0f)
        try {
            slideProgress.animateTo(1f, tween(durationMs, easing = bysEase))
        } finally {
            if (slideProgress.value >= 1f) prevStep = null
            sliding = false
        }
    }
    fun goToStep(next: Int) {
        if (sliding || pickLock || !introLive) return
        val dir = if (next > step) 1 else -1
        scope.launch {
            slideDir = dir
            prevStep = step
            step = next
            runSlide(1350)
        }
    }
    fun onPick(value: String) {
        if (pickLock || !introLive) return
        pickLock = true
        scope.launch {
            // Fast-forward any in-flight slide: same easing, 250ms,
            // from the current value — a smooth fast finish, never
            // a snap. No-op when the card is already settled.
            slideProgress.animateTo(1f, tween(250, easing = bysEase))
            when (step) {
                0 -> saveQuality(value)
                1 -> saveLanguage(value)
                2 -> saveSubs(value)
                3 -> saveSize(value)
            }
            picked[step] = value
            answered[step] = true
            kotlinx.coroutines.delay(480) // mockup's pick hold
            // The pick is done — unlock BEFORE the next question
            // slides in, so its options are tappable mid-flight.
            // (A second tap on THIS question is already impossible:
            // the card is leaving.)
            pickLock = false
            slideDir = 1
            prevStep = step
            step++
            runSlide(1350)
        }
    }
    fun onNext() {
        if (sliding || pickLock || !introLive) return
        if (step < 3) goToStep(step + 1)
    }
    fun onPrev() {
        if (sliding || pickLock || !introLive) return
        if (step > 0) goToStep(step - 1) else onBackToNotif?.invoke()
    }
    fun onSkip() {
        if (sliding || pickLock || !introLive) return
        // Mockup: Skip goes to the done panel with the defaults
        // summary (it does NOT finish straight away).
        skipped = true
        goToStep(4)
    }

    // FLIP transform for one hero element, applied while the
    // 1.7s glide runs. Scale + translate about the top-left
    // corner; the pill only fades + drifts (no scale).
    fun Modifier.bysFlip(key: String, noScale: Boolean = false): Modifier = this.graphicsLayer {
        val ft = flipTargets.value
        if (!flipping || ft == null) return@graphicsLayer
        val first = ft.first[key] ?: return@graphicsLayer
        val last = ft.second[key] ?: return@graphicsLayer
        val p = flipAnim.value
        if (!noScale) {
            scaleX = bysLerp(first.width / last.width, 1f, p)
            scaleY = bysLerp(first.height / last.height, 1f, p)
            transformOrigin = TransformOrigin(0f, 0f)
        }
        translationX = (first.left - last.left) * (1f - p)
        translationY = (first.top - last.top) * (1f - p)
        if (noScale) alpha = 1f - p
    }
    // Description opacity dip mid-glide: 1 -> .15 at 45% -> 1.
    fun Modifier.bysDescAlpha(): Modifier = this.graphicsLayer {
        val ft = flipTargets.value
        if (!flipping || ft == null) return@graphicsLayer
        val p = flipAnim.value
        alpha = if (p < 0.45f) 1f - 0.85f * (p / 0.45f) else 0.15f + 0.85f * ((p - 0.45f) / 0.55f)
    }

    // Hero vertical position: centred (top 50%, shifted up 56%
    // of its own height) until the flip, then docked at
    // safe-area + 44px.
    val heroTopPx = if (!docked) {
        if (containerSize.height > 0 && heroH > 0) containerSize.height / 2f - 0.56f * heroH else 0f
    } else dockedTopPx

    // Trackwrap + Next/Previous fade/slide in with the flip:
    // opacity 1.2s ease .35s delay, translateY 10px->0 1.2s
    // same ease .35s delay.
    val trackAlpha by animateFloatAsState(
        targetValue = if (introLive) 1f else 0f,
        animationSpec = tween(1200, delayMillis = 350, easing = bysDrawEase),
        label = "bysTrackAlpha",
    )
    val trackOffsetY by animateFloatAsState(
        targetValue = if (introLive) 0f else 10f,
        animationSpec = tween(1200, delayMillis = 350, easing = bysEase),
        label = "bysTrackOffset",
    )
    // Skip: opacity .9s ease .5s delay, translateY 6px->0 .9s
    // same ease .5s delay.
    val skipAlpha by animateFloatAsState(
        targetValue = if (introLive) 1f else 0f,
        animationSpec = tween(900, delayMillis = 500, easing = bysDrawEase),
        label = "bysSkipAlpha",
    )
    val skipOffsetY by animateFloatAsState(
        targetValue = if (introLive) 0f else 6f,
        animationSpec = tween(900, delayMillis = 500, easing = bysEase),
        label = "bysSkipOffset",
    )
    // Progress bar fades in on entry (.9s).
    var progressIn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { progressIn = true }
    val progressAlpha by animateFloatAsState(
        targetValue = if (progressIn) 1f else 0f,
        animationSpec = tween(900),
        label = "bysProgressAlpha",
    )

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF060609)).onSizeChanged { containerSize = it },
    ) {
        // ---- background: Frieren 1920x1080, cropped 9:16,
        // panning left->right across the character stops.
        val frierenBitmap = rememberFrierenBitmap(context)
        if (frierenBitmap != null) {
            androidx.compose.foundation.Image(
                bitmap = frierenBitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                alignment = androidx.compose.ui.BiasAlignment(horizontalBias = panBias, verticalBias = 0f),
            )
        }
        // ---- scrims (mockup, 3 layers).
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    0f to Color(0xFF07070B).copy(alpha = 0.62f),
                    0.26f to Color(0xFF07070B).copy(alpha = 0.30f),
                    0.46f to Color(0xFF07070B).copy(alpha = 0.18f),
                    0.72f to Color(0xFF07070B).copy(alpha = 0.55f),
                    1f to Color(0xFF07070B).copy(alpha = 0.93f),
                ),
            ),
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.horizontalGradient(
                    0f to Color(0xFF07070B).copy(alpha = 0.28f),
                    0.55f to Color.Transparent,
                ),
            ),
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    0.66f to Color.Transparent,
                    0.66f + 0.34f * 0.78f to Color(0xFF060609).copy(alpha = 0.88f),
                    1f to Color(0xFF060609),
                ),
            ),
        )
        // ---- progress: 4 segments, top safe-area + 16px,
        // left/right 22px, gap 6px, height 4px.
        Box(
            Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(start = 22.dp, end = 22.dp)
                .offset { IntOffset(0, statusBarPx + with(density) { 16.dp.roundToPx() }) }
                .alpha(progressAlpha),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(4) { i ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color.White.copy(alpha = 0.28f)),
                    ) {
                        val filled = i < step
                        val fillScale by animateFloatAsState(
                            targetValue = if (filled) 1f else 0f,
                            animationSpec = tween(1200, easing = bysEase),
                            label = "bysSegFill",
                        )
                        Box(
                            Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = fillScale
                                    transformOrigin = TransformOrigin(0f, 0.5f)
                                }
                                .background(Pink),
                        )
                    }
                }
            }
        }
        // ---- hero: absolute, left/right 26px. Centred until the
        // flip, docked after. No clickable anywhere, so taps pass
        // through to the trackwrap below (mockup: pointer-events
        // none on .hero).
        Box(
            Modifier
                .offset { IntOffset(0, heroTopPx.roundToInt()) }
                .fillMaxWidth()
                .padding(horizontal = 26.dp)
                .onGloballyPositioned { heroH = it.size.height },
        ) {
            // Pill overlay: centred on top while centred; at the
            // docked top-left while flipping (fade + drift only);
            // gone once docked.
            if (!docked || flipping) {
                Box(
                    Modifier
                        .then(if (!docked) Modifier.align(Alignment.TopCenter) else Modifier.align(Alignment.TopStart))
                        .onGloballyPositioned {
                            if (!flipping) {
                                firstRects["pill"] = it.boundsInWindow()
                                pillW = it.size.width
                                pillH = it.size.height
                            }
                        }
                        .bysFlip("pill", noScale = true),
                ) {
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color(0xFFFF4D8D).copy(alpha = 0.22f))
                            .border(1.dp, Color(0xFFFF4D8D).copy(alpha = 0.5f), RoundedCornerShape(99.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(6.dp)
                                .shadow(4.dp, CircleShape, ambientColor = Pink, spotColor = Pink)
                                .background(Pink, CircleShape),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Step 3 of 3",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.61.sp,
                            color = Color(0xFFFFD3E2),
                        )
                    }
                }
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(top = if (!docked) with(density) { pillH.toDp() } + 16.dp else 0.dp),
                horizontalAlignment = if (!docked) Alignment.CenterHorizontally else Alignment.Start,
            ) {
                // h1: two stacked centred words until the flip,
                // one docked line after (two word Texts + a space
                // Text, so each word keeps its own FLIP rect).
                if (!docked) {
                    Text(
                        "Before you",
                        fontSize = 40.sp, fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.8).sp, lineHeight = 44.8.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .onGloballyPositioned { if (!flipping) firstRects["w1"] = it.boundsInWindow() }
                            .bysFlip("w1"),
                    )
                    Text(
                        "start",
                        fontSize = 40.sp, fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.8).sp, lineHeight = 44.8.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .onGloballyPositioned { if (!flipping) firstRects["w2"] = it.boundsInWindow() }
                            .bysFlip("w2"),
                    )
                } else {
                    Row {
                        Text(
                            "Before you",
                            fontSize = 27.sp, fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.54).sp, lineHeight = 30.24.sp,
                            modifier = Modifier.bysFlip("w1"),
                        )
                        Text(
                            " ",
                            fontSize = 27.sp, fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.54).sp, lineHeight = 30.24.sp,
                        )
                        Text(
                            "start",
                            fontSize = 27.sp, fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.54).sp, lineHeight = 30.24.sp,
                            modifier = Modifier.bysFlip("w2"),
                        )
                    }
                }
                Spacer(Modifier.height(if (!docked) 24.dp else 6.dp))
                Text(
                    BysDescText,
                    fontSize = if (!docked) 15.5.sp else 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = if (!docked) 23.25.sp else 20.25.sp,
                    color = Color.White.copy(alpha = 0.78f),
                    textAlign = if (!docked) TextAlign.Center else TextAlign.Start,
                    modifier = Modifier
                        .widthIn(max = if (!docked) 300.dp else 320.dp)
                        .onGloballyPositioned { if (!flipping) firstRects["desc"] = it.boundsInWindow() }
                        .bysFlip("desc")
                        .bysDescAlpha(),
                )
            }
        }
        // ---- trackwrap: absolute inset 0. Mockup padding-top is
        // 158px — but the mockup's hero sits at 44px from the
        // frame top (safe-area 0 in the browser) while the app's
        // hero is pushed down by the real status bar, so the
        // trackwrap must carry the same inset or the gap between
        // the description and "Question N of 4" shrinks by exactly
        // the status bar (~48dp on JS's phone: the dev2.15 gap was
        // ~0). Top = status bar + 158dp restores the mockup's
        // 47dp gap on any device. Bottom 86px (+56px
        // Next/Previous row = 142px). Fades/slides in with the
        // flip (1.2s, .35s delay).
        Box(
            Modifier
                .fillMaxSize()
                .padding(top = with(density) { statusBarPx.toDp() } + 158.dp, bottom = 142.dp)
                .graphicsLayer { alpha = trackAlpha; translationY = trackOffsetY },
        ) {
            // Driven slide (dev2.16): the incoming card slides in
            // from the entry edge + fades, the outgoing card slides
            // out the far side + fades — both from slideProgress,
            // so a mid-flight tap fast-forwards both together.
            // Outgoing taps are swallowed (enabled=false + a no-op
            // clickable over it); only the incoming card's options
            // are live, from the moment they appear.
            Box(
                Modifier
                    .fillMaxSize()
                    .onSizeChanged { trackW = it.width },
            ) {
                prevStep?.let { ps ->
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                translationX = -slideProgress.value * trackW * slideDir
                                alpha = 1f - slideProgress.value
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { },
                    ) {
                        BysStepContent(
                            s = ps, quality = quality, language = language, subs = subs,
                            sizePref = sizePref, picked = picked, answered = answered,
                            skipped = skipped, enabled = false,
                            onPick = { onPick(it) }, onFinish = onFinish,
                        )
                    }
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = (1f - slideProgress.value) * trackW * slideDir
                            alpha = slideProgress.value
                        },
                ) {
                    BysStepContent(
                        s = step, quality = quality, language = language, subs = subs,
                        sizePref = sizePref, picked = picked, answered = answered,
                        skipped = skipped, enabled = introLive && !pickLock,
                        onPick = { onPick(it) }, onFinish = onFinish,
                    )
                }
            }
        }
        // ---- bottom: Next/Previous above Skip. (App-only
        // buttons — the mockup has none; no new mockup, just
        // build them in.) Skip hides on the done step, like the
        // mockup. Bottom = safe-area + 18px.
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = 20.dp, end = 20.dp,
                    bottom = with(density) { navBarPx.toDp() } + 18.dp,
                )
                .graphicsLayer { alpha = trackAlpha; translationY = trackOffsetY },
        ) {
            if (step < 4) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (step > 0 || onBackToNotif != null) {
                        Box(
                            Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(999.dp))
                                .clickable { onPrev() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("Previous", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC9C9D6))
                        }
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Pink)
                            .clickable { onNext() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(if (step == 3) "Done" else "Next", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            if (step < 4) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .graphicsLayer { alpha = skipAlpha; translationY = skipOffsetY }
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSkip() }
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        buildAnnotatedString {
                            pushStyle(SpanStyle(textDecoration = TextDecoration.Underline))
                            append("Skip for now")
                            pop()
                            append(" — you can change all of this later.")
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

// One Before You Start step — a question or the done panel.
// Extracted from the old AnimatedContent body (dev2.16) so the
// driven slide can render the incoming AND outgoing cards.
// `enabled` gates the option rows: the outgoing card passes
// false (its taps are swallowed by the overlay clickable).
@Composable
private fun BysStepContent(
    s: Int,
    quality: String,
    language: String,
    subs: String,
    sizePref: String,
    picked: List<String?>,
    answered: List<Boolean>,
    skipped: Boolean,
    enabled: Boolean,
    onPick: (String) -> Unit,
    onFinish: () -> Unit,
) {
    if (s < 4) {
        when (s) {
            0 -> BysQuestion(
                qnum = "Question 1 of 4",
                question = "What quality do you usually download?",
                longQuestion = false,
                options = listOf(
                    BysOption("ask", "Ask each time", "I'll pick every time"),
                    BysOption("1080p", "1080p", "Sharpest picture, biggest files"),
                    BysOption("720p", "720p", "The sweet spot between looks and size"),
                    BysOption("480p", "480p", "Easy on space, still looks fine"),
                    BysOption("360p", "360p", "Tiny files, downloads in a snap"),
                ),
                selected = picked[0], recommended = null,
                enabled = enabled, onSelect = { onPick(it) },
            )
            1 -> BysQuestion(
                qnum = "Question 2 of 4",
                question = "Sub or Dub?",
                longQuestion = false,
                options = listOf(
                    BysOption("sub", "Sub", "Original Japanese audio, English subtitles"),
                    BysOption("dub", "Dub", "English voices instead of Japanese"),
                    BysOption("ask", "Ask each time", "Depends on the show — I'll pick per title"),
                ),
                selected = picked[1], recommended = null,
                enabled = enabled, onSelect = { onPick(it) },
            )
            2 -> BysQuestion(
                qnum = "Question 3 of 4",
                question = "How do you want your subs?",
                longQuestion = false,
                options = listOf(
                    BysOption("hard", "Hard subs", "Burned into the video. Always there, plays anywhere."),
                    BysOption("soft", "Soft subs", "Separate from the video. Turn them on or off whenever."),
                    BysOption("both", "Both works", "Hard or soft — either is fine by me"),
                ),
                selected = picked[2], recommended = "both",
                enabled = enabled, onSelect = { onPick(it) },
            )
            else -> BysQuestion(
                qnum = "Question 4 of 4",
                question = "We pull from 11 sources, so the same file comes in different sizes. Bigger usually looks sharper, smaller saves space. What should we grab first?",
                longQuestion = true,
                options = listOf(
                    BysOption("best", "Best quality", "Biggest file, sharpest picture"),
                    BysOption("smallest", "Smallest file", "Saves space and data"),
                    BysOption("fastest", "Fastest first", "Whatever gets here quickest"),
                ),
                selected = picked[3], recommended = null,
                enabled = enabled, onSelect = { onPick(it) },
            )
        }
    } else {
        BysDonePanel(
            qualityLabel = when (quality) { "ask" -> "Ask each time"; else -> quality },
            languageLabel = when (language) { "ask" -> "Ask each time"; "sub" -> "Sub"; else -> "Dub" },
            subsLabel = when (subs) { "hard" -> "Hard subs"; "soft" -> "Soft subs"; else -> "Both works" },
            sizeLabel = when (sizePref) { "best" -> "Best quality"; "smallest" -> "Smallest file"; else -> "Fastest first" },
            answered = answered.toList(),
            skipped = skipped,
            onFinish = onFinish,
        )
    }
}

// "You're all set" end state — the mockup's animated badge:
// spring pop, self-drawing check, rotating dashed ring, two
// expanding pulses, 5 sparks, then heading, sub, picks summary
// and Let's go rising in. One 8s clock (seconds) drives every
// keyframe; the ring spins on its own infinite 18s driver. The
// panel lingers — no auto-finish (dev2.14 cut it short at
// 1600ms; the mockup never auto-finishes).
@Composable
private fun BysDonePanel(
    qualityLabel: String,
    languageLabel: String,
    subsLabel: String,
    sizeLabel: String,
    answered: List<Boolean>,
    skipped: Boolean,
    onFinish: () -> Unit,
) {
    val density = LocalDensity.current
    val badgeClock = remember { Animatable(0f) }
    val ringTransition = rememberInfiniteTransition(label = "bysRing")
    val ringAngle by ringTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(18000, easing = bysLinear), RepeatMode.Restart),
        label = "bysRingAngle",
    )
    // .done.show triggers 350ms after reaching step 4.
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(350)
        badgeClock.animateTo(1f, tween(8000, easing = bysLinear))
    }
    val t = badgeClock.value * 8f

    // Badge pop (badgePop 1.1s spring, .45s delay):
    // scale(0) rotate(-24) -> scale(1.1) rotate(4) at 60% -> scale(1) rotate(0).
    val badgeQ = ((t - 0.45f) / 1.1f).coerceIn(0f, 1f)
    val badgeScale: Float
    val badgeRot: Float
    if (badgeQ < 0.6f) {
        val e = bysSpring.transform(badgeQ / 0.6f)
        badgeScale = 1.1f * e
        badgeRot = -24f + 28f * e
    } else {
        val e = bysSpring.transform((badgeQ - 0.6f) / 0.4f)
        badgeScale = 1.1f - 0.1f * e
        badgeRot = 4f - 4f * e
    }
    // Check draw (.65s ease, 1.15s delay).
    val checkQ = ((t - 1.15f) / 0.65f).coerceIn(0f, 1f)
    val checkE = bysDrawEase.transform(checkQ)

    // Rise-ins (.9s ease): h2 1.3s, sub 1.5s, summary 1.7s, actions 1.9s.
    fun riseE(delay: Float): Float {
        val q = ((t - delay) / 0.9f).coerceIn(0f, 1f)
        return bysEase.transform(q)
    }
    val h2Rise = riseE(1.3f)
    val subRise = riseE(1.5f)
    val sumRise = riseE(1.7f)
    val actRise = riseE(1.9f)

    // Mockup summary: labels Quality / Audio / Subs / Grab first;
    // value = the picked option's title, "—" if unanswered,
    // "Default" (pink) for every row when skipped.
    val rows: List<Pair<String, String?>> = listOf(
        "Quality" to if (skipped) null else if (answered.getOrElse(0) { false }) qualityLabel else "—",
        "Audio" to if (skipped) null else if (answered.getOrElse(1) { false }) languageLabel else "—",
        "Subs" to if (skipped) null else if (answered.getOrElse(2) { false }) subsLabel else "—",
        "Grab first" to if (skipped) null else if (answered.getOrElse(3) { false }) sizeLabel else "—",
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 26.dp, start = 24.dp, end = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(8.dp))
        // ---- badge zone: 170x170px.
        Box(Modifier.size(170.dp), contentAlignment = Alignment.Center) {
            // Badge circle, inset 22px -> 126px. Radial gradient
            // circle at 32% 28%: #ff7dab -> pink 55% -> #E93A7B.
            // Outer shadow 0 18px 44px pink .5; inner top highlight
            // and bottom shade approximated with gradients.
            Box(
                Modifier
                    .size(126.dp)
                    .graphicsLayer { scaleX = badgeScale; scaleY = badgeScale; rotationZ = badgeRot }
                    .shadow(18.dp, CircleShape, ambientColor = Pink.copy(alpha = 0.5f), spotColor = Pink.copy(alpha = 0.5f))
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            0f to Color(0xFFFF7DAB),
                            0.55f to Pink,
                            1f to Color(0xFFE93A7B),
                            center = with(density) { Offset(126.dp.toPx() * 0.32f, 126.dp.toPx() * 0.28f) },
                            radius = with(density) { 126.dp.toPx() },
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                // Inset top highlight + bottom shade.
                Box(
                    Modifier.matchParentSize().background(
                        Brush.verticalGradient(0f to Color.White.copy(alpha = 0.45f), 0.3f to Color.Transparent),
                    ),
                )
                Box(
                    Modifier.matchParentSize().background(
                        Brush.verticalGradient(0.7f to Color.Transparent, 1f to Color(0xFFA0003C).copy(alpha = 0.35f)),
                    ),
                )
                // Check, 56px, path M4.5 12.5 9.8 17.8 19.5 6.8,
                // stroke white 3.4, round caps/joins, dasharray 30.
                Canvas(Modifier.size(56.dp)) {
                    val s = size.minDimension / 24f
                    val path = Path().apply {
                        moveTo(4.5f * s, 12.5f * s)
                        lineTo(9.8f * s, 17.8f * s)
                        lineTo(19.5f * s, 6.8f * s)
                    }
                    val measure = PathMeasure()
                    measure.setPath(path, false)
                    val seg = Path()
                    measure.getSegment(0f, measure.length * checkE, seg, true)
                    drawPath(
                        seg, Color.White,
                        style = Stroke(width = 3.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
            }
            // Rotating dashed ring, inset 6px -> 158px, 2px dashed
            // white .5, spins 18s linear infinite.
            Canvas(
                Modifier.size(158.dp).graphicsLayer { rotationZ = ringAngle },
            ) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.5f),
                    radius = (size.minDimension - 2.dp.toPx()) / 2f,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()), 0f),
                    ),
                )
            }
            // Pulses: inset 22px -> 126px, 2px solid pink .65,
            // 2s ease-out, 2 iterations, delays 1s and 3s.
            listOf(1f, 3f).forEach { delay ->
                val q = if (t < delay || t > delay + 4f) -1f else ((t - delay) / 2f) % 1f
                if (q >= 0f) {
                    val e = bysEaseOut.transform(q)
                    Box(
                        Modifier
                            .size(126.dp)
                            .graphicsLayer {
                                scaleX = 1f + 0.65f * e
                                scaleY = 1f + 0.65f * e
                                alpha = 0.8f * (1f - q)
                            }
                            .border(2.dp, Pink.copy(alpha = 0.65f), CircleShape),
                    )
                }
            }
            // Sparks: 5 dots, 7px #FFD3E2, 1.1s ease-out.
            listOf(
                Triple(-38f, -30f, 1.05f),
                Triple(40f, -24f, 1.12f),
                Triple(-34f, 22f, 1.18f),
                Triple(36f, 26f, 1.10f),
                Triple(4f, -36f, 1.22f),
            ).forEach { (dx, dy, delay) ->
                val q = ((t - delay) / 1.1f).coerceIn(0f, 1f)
                val e = bysEaseOut.transform(q)
                val sparkAlpha = if (t < delay) 0f else if (q < 0.25f) q / 0.25f else 1f - (q - 0.25f) / 0.75f
                Box(
                    Modifier
                        .size(7.dp)
                        .graphicsLayer {
                            translationX = dx.dp.toPx() * e
                            translationY = dy.dp.toPx() * e
                            scaleX = 0.4f + 0.6f * q
                            scaleY = 0.4f + 0.6f * q
                            alpha = sparkAlpha
                        }
                        .background(Color(0xFFFFD3E2), CircleShape),
                )
            }
        }
        // ---- "You're all set" 31px/800, margin-top 20px.
        Text(
            "You're all set",
            fontSize = 31.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.62).sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 20.dp)
                .graphicsLayer { alpha = h2Rise; translationY = 12.dp.toPx() * (1f - h2Rise) },
        )
        // ---- sub 14.5px/600, line-height 1.5, max-width 290px.
        Text(
            if (skipped) "No worries — you're on the defaults for now. Change any of this whenever in Settings."
            else "These are now your download defaults — every episode, every time. Tweak them whenever in Settings.",
            fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.75.sp,
            color = Color.White.copy(alpha = 0.78f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 8.dp)
                .widthIn(max = 290.dp)
                .graphicsLayer { alpha = subRise; translationY = 12.dp.toPx() * (1f - subRise) },
        )
        // ---- summary card: margin-top 22px, radius 18px,
        // padding 6px 16px, rows 10px vertical, divider 1px
        // white .09, label 13px/600 faint, value 14.5px/800.
        Box(
            Modifier
                .fillMaxWidth()
                .padding(top = 22.dp)
                .graphicsLayer { alpha = sumRise; translationY = 12.dp.toPx() * (1f - sumRise) }
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF0D0D13).copy(alpha = 0.72f))
                .border(1.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            Column {
                rows.forEachIndexed { idx, (label, value) ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.55f))
                        if (value == null) {
                            Text("Default", fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = Pink)
                        } else {
                            Text(value, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, textAlign = TextAlign.End)
                        }
                    }
                    if (idx < rows.lastIndex) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.09f)))
                    }
                }
            }
        }
        // ---- actions: margin-top 20px. Primary "Let's go":
        // min-height 54px, radius 16px, 16.5px/800, shadow
        // 0 12px 30px pink .4. Finishes immediately (the app
        // has no demo replay step).
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
                .graphicsLayer { alpha = actRise; translationY = 12.dp.toPx() * (1f - actRise) },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(12.dp, RoundedCornerShape(16.dp), ambientColor = Pink.copy(alpha = 0.4f), spotColor = Pink.copy(alpha = 0.4f))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Pink)
                    .clickable { onFinish() },
                contentAlignment = Alignment.Center,
            ) {
                Text("Let's go", fontSize = 16.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.17.sp, color = Color.White)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun BysQuestion(
    qnum: String,
    question: String,
    longQuestion: Boolean,
    options: List<BysOption>,
    selected: String?,
    recommended: String?,
    enabled: Boolean,
    onSelect: (String) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 10.dp, start = 24.dp, end = 24.dp),
    ) {
        Text(
            qnum,
            fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.56.sp, color = Pink,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            question,
            fontSize = if (longQuestion) 20.5.sp else 25.sp,
            fontWeight = if (longQuestion) FontWeight.Bold else FontWeight.ExtraBold,
            lineHeight = if (longQuestion) 29.11.sp else 32.sp,
            letterSpacing = if (longQuestion) (-0.21).sp else (-0.25).sp,
        )
        Spacer(Modifier.height(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { opt ->
                BysOptionRow(
                    opt = opt,
                    isSelected = opt.value == selected,
                    isRecommended = opt.value == recommended,
                    enabled = enabled,
                    onSelect = onSelect,
                )
            }
        }
    }
}

@Composable
private fun BysOptionRow(
    opt: BysOption,
    isSelected: Boolean,
    isRecommended: Boolean,
    enabled: Boolean,
    onSelect: (String) -> Unit,
) {
    // animateColorAsState is gone from animation-core 1.10.5, so
    // the .3s picked transition is a 0..1 progress + Color.lerp.
    val pickProgress by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(300),
        label = "bysOptPick",
    )
    val bg = lerp(Color(0xFF0D0D13).copy(alpha = 0.72f), Pink.copy(alpha = 0.26f), pickProgress)
    val border = lerp(Color.White.copy(alpha = 0.16f), Pink, pickProgress)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(250),
        label = "bysOptPress",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(350, easing = bysSpring),
        label = "bysOptDot",
    )
    Box(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
            .then(
                if (isSelected) Modifier.shadow(
                    8.dp, RoundedCornerShape(16.dp),
                    ambientColor = Pink.copy(alpha = 0.28f), spotColor = Pink.copy(alpha = 0.28f),
                ) else Modifier,
            )
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.5.dp, border, RoundedCornerShape(16.dp))
            .clickable(interactionSource = interactionSource, indication = null) { if (enabled) onSelect(opt.value) }
            .padding(horizontal = 16.dp, vertical = 13.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(21.dp)
                    .clip(CircleShape)
                    .border(2.dp, if (isSelected) Pink else Color.White.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(11.dp)
                        .graphicsLayer { scaleX = dotScale; scaleY = dotScale }
                        .background(Pink, CircleShape),
                )
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        opt.title,
                        fontSize = 16.5.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 20.6.sp,
                    )
                    if (isRecommended) {
                        Spacer(Modifier.width(9.dp))
                        BysRecTag()
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    opt.desc,
                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    lineHeight = 18.2.sp, color = Color.White.copy(alpha = 0.78f),
                )
            }
        }
    }
}

@Composable
private fun BysRecTag() {
    Box(
        Modifier
            .shadow(4.dp, RoundedCornerShape(99.dp), ambientColor = Pink.copy(alpha = 0.55f), spotColor = Pink.copy(alpha = 0.55f))
            .clip(RoundedCornerShape(99.dp))
            .background(Pink)
            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(99.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "RECOMMENDED",
            fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.05.sp, color = Color.White,
        )
    }
}

// 2.0-dev2.4: Downloads tab filter pills. Active is DOWNLOADING
// + PAUSED only; QUEUED and FAILED are their own pills. Under
// All, the sections stay exactly as before (Active = QUEUED +
// DOWNLOADING + PAUSED + FAILED, Cancelled, Completed).
private enum class DownloadFilter(val label: String, val emptyText: String) {
    ALL("All", ""),
    ACTIVE("Active", "No active downloads"),
    QUEUE("Queue", "No queued downloads"),
    ERRORED("Errored", "No failed downloads"),
    CANCELLED("Cancelled", "No cancelled downloads"),
    COMPLETED("Completed", "No completed downloads"),
}

@Composable
private fun DownloadFilterPill(
    filter: DownloadFilter,
    count: Int,
    selected: Boolean,
    onPick: () -> Unit,
) {
    // Same pill look as EpisodeViewToggle: pink border + pink
    // tint when selected, Card + faint border otherwise.
    Box(
        modifier = Modifier.clip(RoundedCornerShape(999.dp))
            .border(1.dp, if (selected) Pink else Color.White.copy(alpha = 0.09f), RoundedCornerShape(999.dp))
            .background(if (selected) Pink.copy(alpha = 0.2f) else Card)
            .clickable { onPick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) { Text("${filter.label} · $count", color = if (selected) Color.White else Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun DownloadsScreen(onBack: () -> Unit, onBrowse: () -> Unit, onDownloadStarted: ((String) -> Unit)? = null) {
    // 2.0-dev1.0: real jobs from DownloadEngine. Active jobs show
    // live progress + pause/resume/cancel; completed jobs show size
    // + Open/Delete. 2.0-dev2.4: filter pills (All / Active /
    // Queue / Errored / Cancelled / Completed) + Clear all for
    // failed/cancelled jobs; the notification preview button that
    // used to sit below the list is gone.
    val context = LocalContext.current
    val jobs by DownloadEngine.jobs.collectAsState()
    var filter by remember { mutableStateOf(DownloadFilter.ALL) }
    val activeSection = jobs.filter { it.state == JobState.QUEUED || it.state == JobState.DOWNLOADING || it.state == JobState.PAUSED || it.state == JobState.FAILED }
    val activeJobs = jobs.filter { it.state == JobState.DOWNLOADING || it.state == JobState.PAUSED }
    val queuedJobs = jobs.filter { it.state == JobState.QUEUED }
    val erroredJobs = jobs.filter { it.state == JobState.FAILED }
    // 2.0-dev2.2: cancelled jobs were invisible here (neither active
    // nor completed) — and the episode row was stuck on them too.
    // They now get their own section with a Retry action, same as
    // FAILED. Retry fresh-resolves; it never reuses the stale link.
    val cancelled = jobs.filter { it.state == JobState.CANCELLED }
    val completed = DownloadEngine.completedJobs(context)
    // 2.0-dev2.24 (C): completed jobs grouped by title, for the
    // per-title "Delete all" (with the count). Sorted by title.
    val completedGroups = completed.groupBy { it.animeTitle }.entries.sortedBy { it.key }
    var deleteAllTitle by remember { mutableStateOf<Pair<String, List<DownloadJob>>?>(null) }
    val counts = mapOf(
        DownloadFilter.ALL to jobs.size,
        DownloadFilter.ACTIVE to activeJobs.size,
        DownloadFilter.QUEUE to queuedJobs.size,
        DownloadFilter.ERRORED to erroredJobs.size,
        DownloadFilter.CANCELLED to cancelled.size,
        DownloadFilter.COMPLETED to completed.size,
    )
    // Jobs shown for the selected pill. All keeps every section
    // as today; any other pill shows only that group, with no
    // redundant section header.
    val filteredJobs: List<DownloadJob> = when (filter) {
        DownloadFilter.ALL -> jobs
        DownloadFilter.ACTIVE -> activeJobs
        DownloadFilter.QUEUE -> queuedJobs
        DownloadFilter.ERRORED -> erroredJobs
        DownloadFilter.CANCELLED -> cancelled
        DownloadFilter.COMPLETED -> completed
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            BackPill(onBack = onBack)
        }
        Spacer(Modifier.height(16.dp))
        Text("Downloads", color = TextMain, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, fontFamily = HeadingFont)
        Spacer(Modifier.height(4.dp))
        Text("Episodes you pull, with live progress.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DownloadFilter.values().forEach { pill ->
                DownloadFilterPill(
                    filter = pill,
                    count = counts[pill] ?: 0,
                    selected = filter == pill,
                    onPick = { filter = pill },
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        if (jobs.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Card)
                        .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(R.drawable.ic_download),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Pink),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text("Downloads is empty", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Nothing downloaded yet — pull an episode and it will show up here, with progress, pause and resume.",
                    color = Muted, fontSize = 13.5.sp, lineHeight = 19.sp, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Pink)
                        .clickable(onClick = onBrowse)
                        .padding(horizontal = 20.dp, vertical = 11.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Browse anime", color = OnAccent, fontSize = 13.5.sp, fontWeight = FontWeight.Bold) }
            }
        } else if (filter == DownloadFilter.ALL) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (activeSection.isNotEmpty()) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Active", color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont)
                                val doneCount = completed.size
                                Text(
                                    "${activeSection.count { it.state == JobState.DOWNLOADING }} downloading · ${activeSection.count { it.state == JobState.QUEUED }} queued" +
                                        if (doneCount > 0) " · $doneCount done" else "",
                                    color = Muted, fontSize = 12.sp,
                                )
                            }
                            // dev2.41: cancel-all distinct from per-job cancel.
                            Text(
                                "Cancel all", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    activeSection.filter { it.state == JobState.QUEUED || it.state == JobState.DOWNLOADING || it.state == JobState.PAUSED }
                                        .forEach { DownloadEngine.cancel(it.id) }
                                    showToast(context, "Cancelling all downloads")
                                },
                            )
                        }
                    }
                    items(activeSection, key = { it.id }) { job -> DownloadJobRow(job, onDownloadStarted) }
                }
                if (cancelled.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Cancelled", color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont)
                            // 2.0-dev2.4: clears ONLY cancelled jobs —
                            // never Active/Queue/Completed. Failed jobs
                            // sit inside the Active section here, so
                            // they are cleared from the Errored pill.
                            Text(
                                "Clear all", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    val n = DownloadEngine.clearJobs(context, setOf(JobState.CANCELLED))
                                    showToast(context, "Cleared $n cancelled downloads")
                                },
                            )
                        }
                    }
                    items(cancelled, key = { it.id }) { job -> DownloadJobRow(job, onDownloadStarted) }
                }
                if (completed.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text("Completed", color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont)
                    }
                    completedTitleGroups(completedGroups) { title, jobs -> deleteAllTitle = title to jobs }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (filteredJobs.isEmpty()) {
                    item { Text(filter.emptyText, color = Muted, fontSize = 13.sp) }
                } else {
                    // 2.0-dev2.4: Clear all, only for the two
                    // terminal-record groups, and only the group
                    // being viewed. No confirmation dialog — these
                    // are only failed/cancelled records.
                    if (filter == DownloadFilter.ERRORED || filter == DownloadFilter.CANCELLED) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    if (filter == DownloadFilter.ERRORED) "${filteredJobs.size} failed downloads" else "${filteredJobs.size} cancelled downloads",
                                    color = Muted, fontSize = 13.sp,
                                )
                                Text(
                                    "Clear all", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        if (filter == DownloadFilter.ERRORED) {
                                            val n = DownloadEngine.clearJobs(context, setOf(JobState.FAILED))
                                            showToast(context, "Cleared $n failed downloads")
                                        } else {
                                            val n = DownloadEngine.clearJobs(context, setOf(JobState.CANCELLED))
                                            showToast(context, "Cleared $n cancelled downloads")
                                        }
                                    },
                                )
                            }
                        }
                    }
                    if (filter == DownloadFilter.COMPLETED) {
                        // 2.0-dev2.24 (C): the Completed filter shows
                        // the same per-title groups as the ALL view.
                        completedTitleGroups(completedGroups) { title, jobs -> deleteAllTitle = title to jobs }
                    } else {
                        items(filteredJobs, key = { it.id }) { job ->
                            if (job.state == JobState.COMPLETED) CompletedJobRow(job) else DownloadJobRow(job, onDownloadStarted)
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
    // 2.0-dev2.24 (C): per-title "Delete all" confirm — same
    // AlertDialog pattern as the per-episode delete (dev2.23), with
    // the count in the text.
    if (deleteAllTitle != null) {
        val (title, jobs) = deleteAllTitle!!
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { deleteAllTitle = null },
            title = { Text("Delete all episodes?", color = TextMain, fontWeight = FontWeight.Bold, fontFamily = HeadingFont) },
            text = { Text("“$title” — ${jobs.size} episode${if (jobs.size == 1) "" else "s"} will be permanently removed from your device. This can't be undone.", color = Muted, fontSize = 14.sp) },
            confirmButton = {
                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFFFF3B30)).clickable {
                    val n = DownloadEngine.deleteCompletedTitle(context, title)
                    showToast(context, "Deleted $n episode${if (n == 1) "" else "s"}")
                    deleteAllTitle = null
                }.padding(horizontal = 20.dp, vertical = 10.dp)) { Text("Delete", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { Text("Cancel", color = Muted, modifier = Modifier.clickable(onClick = { deleteAllTitle = null }).padding(horizontal = 12.dp, vertical = 10.dp)) },
        )
    }
}

// 2.0-dev2.24 (C): completed jobs grouped by title, each group with
// a header ("N episodes · X MB" + Delete all). Used by the Downloads
// tab's Completed section (ALL view) and the Completed filter.
private fun LazyListScope.completedTitleGroups(
    groups: List<Map.Entry<String, List<DownloadJob>>>,
    onDeleteAll: (String, List<DownloadJob>) -> Unit,
) {
    groups.forEach { (title, jobs) ->
        item(key = "group-$title") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${jobs.size} episode${if (jobs.size == 1) "" else "s"} · ${formatBytes(jobs.sumOf { if (it.totalBytes > 0L) it.totalBytes else it.downloadedBytes })}",
                        color = Muted, fontSize = 12.sp,
                    )
                }
                Text("Delete all", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onDeleteAll(title, jobs) })
            }
        }
        items(jobs, key = { it.id }) { job -> CompletedJobRow(job) }
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes <= 0L -> "—"
    bytes >= 1024L * 1024 * 1024 -> "%.2f GB".format(bytes / (1024.0 * 1024 * 1024))
    bytes >= 1024L * 1024 -> "%.1f MB".format(bytes / (1024.0 * 1024))
    bytes >= 1024L -> "%.0f KB".format(bytes / 1024.0)
    else -> "$bytes B"
}

// 2.0-dev2.24 (A): segment count out of the phase label
// ("Downloading segments… Segment 34/267") — the engine's own
// format (HlsDownloader.kt:967), so a non-match just omits the
// count, never crashes. DDL has no segments, so it gets no count.
private val SEGMENT_COUNT_REGEX = Regex("""Segment (\d+)/(\d+)""")
private fun segmentCountFromPhase(phaseLabel: String?): String? {
    if (phaseLabel == null) return null
    val m = SEGMENT_COUNT_REGEX.find(phaseLabel) ?: return null
    return "${m.groupValues[1]}/${m.groupValues[2]} seg"
}

// 2.0-dev2.24 (A): ETA from the bytes left and the current speed.
// Null when there's nothing left, no speed, or no total — the UI
// omits the ETA instead of showing a fake one.
private fun formatEta(remainingBytes: Long, speedMBps: Double): String? {
    if (remainingBytes <= 0L || speedMBps <= 0.0) return null
    val seconds = (remainingBytes / (speedMBps * 1024 * 1024)).toLong()
    return when {
        seconds < 60 -> "ETA ${seconds}s"
        seconds < 3600 -> "ETA ${seconds / 60}m ${seconds % 60}s"
        else -> "ETA ~${seconds / 3600}h"
    }
}

@Composable
private fun JobChip(label: String) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Pink.copy(alpha = 0.2f)).padding(horizontal = 8.dp, vertical = 3.dp),
    ) { Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
}

// 2.0-dev2.2: retry a terminal (FAILED / CANCELLED) job from the
// Downloads tab. This is a FRESH resolve through the same path a
// Pull takes — resolveAndEnqueue re-resolves across the server
// chain and enqueue() replaces the stale job record (same id) with
// a fresh job carrying the fresh link. The cancelled job's own link
// is never reused: HLS links expire in minutes. The resolve context
// (title id, media-index AniList id, list server) was stored on the
// job at enqueue time; a job persisted before that (titleId == 0)
// can't be re-resolved from here and the toast says to pull from
// the episode row instead. An explicit retry consents to any
// network (wifiOverride = true), same as a Pull. If the chain
// needs a human check for server 3, there is no dialog in this
// tab — the toast says to pull from the episode instead.
private fun retryDownloadJob(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    job: DownloadJob,
    onDownloadStarted: ((String) -> Unit)? = null, // 2.0-dev2.5 Defect 6: snackbar host callback
) {
    if (job.titleId <= 0) {
        showToast(context, "Can't retry this one here — open the episode and pull it again.")
        return
    }
    val title = ApiTitle(
        id = job.titleId, title = job.animeTitle, poster = job.poster,
        type = null, year = null, score = null, overview = null,
        genres = null, status = null, episodes = null,
    )
    val episode = EpisodeInfo(
        number = job.episodeNumber, title = job.episodeTitle, duration = null,
        audio = if (job.audio.equals("Dub", ignoreCase = true)) "eng" else "jpn",
        fansub = null, episodeSession = "",
        animeSession = job.anilistId?.toString() ?: job.titleId.toString(),
    )
    scope.launch {
        // 2.0-dev2.5 Defect 5 feedback + Defect 6: instant snackbar
        // BEFORE the fresh resolve — a retry re-resolves across the
        // chain and can take seconds. No second snackbar on Enqueued.
        onDownloadStarted?.invoke("Download queued — Episode ${job.episodeNumber}") ?: showToast(context, "Downloading Episode ${job.episodeNumber}")
        // 2.0-dev2.6 (E): a retry is a deliberate fresh resolve,
        // but it must still not run concurrently with a pre-resolve
        // warm for the same episode+choices (detail/sheet may
        // still be composed underneath the Downloads tab). Await
        // the shared in-flight resolve first; its fresh win lands
        // in ResolveCache, so the resolveAndEnqueue below reuses
        // it instead of doubling the work.
        awaitInFlightResolve(job.titleId, job.episodeNumber, episode.audio, job.quality, job.serverNumber.takeIf { it in 1..11 }, preferSmallerFiles(context), preferDirectDownloads(context), preferSoftDownloads(context), preferLargestFiles(context))
        val outcome = resolveAndEnqueue(
            context, title, episode, job.quality,
            serverOverride = job.serverNumber.takeIf { it in 1..11 },
            anilistId = job.anilistId,
            fromMediaIndex = job.fromMediaIndex,
            listServer = job.listServer,
            wifiOverride = true,
        )
        when (outcome) {
            is ResolveOutcome.Enqueued -> if (outcome.downgraded) showToast(context, downgradeMessage(outcome.actualQuality))
            is ResolveOutcome.Error -> showToast(context, outcome.message)
            ResolveOutcome.NeedsClearance -> showToast(context, "A human check is needed — open the episode and pull it again.")
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun DownloadJobRow(job: DownloadJob, onDownloadStarted: ((String) -> Unit)? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // 2.0-dev2.24 (A): the failure sheet — tap a FAILED row.
    var showFailureSheet by remember { mutableStateOf(false) }
    // 2.0-dev2.24 (A): a re-queued job's progress was reset to 0
    // (dev2.5 — a queued job has no bytes flowing), but its
    // downloaded bytes are preserved on disk (persisted in
    // jobToJson). Show the preserved fraction in the bar, so the
    // row doesn't read as "back to 0%" after a restart.
    val barFraction = if (job.state == JobState.QUEUED && job.downloadedBytes > 0L && job.totalBytes > 0L)
        (job.downloadedBytes.toFloat() / job.totalBytes.toFloat()).coerceIn(0f, 1f)
    else (job.progress / 100f).coerceIn(0f, 1f)
    val progress by animateFloatAsState(
        targetValue = barFraction,
        animationSpec = tween(300),
        label = "dlProgress",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Card)
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
            // 2.0-dev2.24 (A): a FAILED row is tappable — it opens
            // the failure sheet. The inner action Texts (Retry /
            // Cancel) still take their own taps.
            .clickable(enabled = job.state == JobState.FAILED) { showFailureSheet = true }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(width = 48.dp, height = 72.dp).clip(RoundedCornerShape(8.dp))) {
            PosterImage(job.poster, Modifier.fillMaxSize(), with(LocalDensity.current) { 48.dp.toPx().toInt() })
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("${job.animeTitle} — Episode ${job.episodeNumber}", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // 2.0-dev2.5: the quality chip shows the ACTUAL
                // quality the file is downloading at when the engine
                // knows it (downgraded links), not the requested one.
                JobChip(job.actualQuality ?: "${job.quality}p")
                JobChip(job.audio)
            }
            Spacer(Modifier.height(8.dp))
            Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)).background(Line)) {
                Box(modifier = Modifier.fillMaxWidth(progress).height(6.dp).clip(RoundedCornerShape(999.dp)).background(Pink))
            }
            Spacer(Modifier.height(6.dp))
            // 2.0-dev1.7: the resolving server, at a glance, for
            // active jobs — alongside progress/error. FAILED keeps
            // its error text too.
            Text(
                (if (job.serverNumber in 1..11) "Server ${job.serverNumber} · " else "") + when (job.state) {
                    // 2.0-dev2.5: indeterminate progress — the engine
                    // reports PROGRESS_INDETERMINATE (-1) whenever
                    // the total is unknown (chunked DDL with no
                    // Content-Length, or still in the connecting /
                    // HLS playlist phase): bytes + speed keep flowing
                    // but NO % is ever shown. Never clamp to 0 here —
                    // that reintroduces the frozen-0% defect.
                    // Nothing downloaded yet is still "Connecting…".
                    JobState.DOWNLOADING -> when {
                        // 2.0-dev2.9: phase-aware status — the engine
                        // threads HlsPhase through job.phaseLabel, so
                        // the pre-segment phases ("Fetching
                        // playlist…", "Downloading init…") and the
                        // remux/publish tail ("Remuxing…",
                        // "Publishing…") render instead of one flat
                        // "Connecting…". Phase is transient (never
                        // persisted); null falls back to the old text.
                        job.downloadedBytes <= 0L -> job.phaseLabel ?: "Connecting…"
                        job.progress >= 100 && job.phaseLabel != null -> job.phaseLabel
                        job.progress < 0 -> "${formatBytes(job.downloadedBytes)} · ${"%.1f".format(job.speedMBps)} MB/s"
                        job.totalBytes > 0L -> {
                            // 2.0-dev2.24 (A): segment count + ETA in
                            // the status line, so a long download
                            // reads as moving, not stuck.
                            val seg = segmentCountFromPhase(job.phaseLabel)?.let { " ($it)" } ?: ""
                            val eta = formatEta(job.totalBytes - job.downloadedBytes, job.speedMBps)?.let { " · $it" } ?: ""
                            "${job.progress}%$seg · ${formatBytes(job.downloadedBytes)} / ${if (job.totalEstimated) "~" else ""}${formatBytes(job.totalBytes)} · ${"%.1f".format(job.speedMBps)} MB/s$eta"
                        }
                        else -> {
                            val seg = segmentCountFromPhase(job.phaseLabel)?.let { " ($it)" } ?: ""
                            "${job.progress}%$seg · ${"%.1f".format(job.speedMBps)} MB/s"
                        }
                    }
                    JobState.PAUSED -> when {
                        job.progress < 0 && job.downloadedBytes > 0L -> "Paused · ${formatBytes(job.downloadedBytes)}"
                        job.progress < 0 -> "Paused"
                        job.totalBytes > 0L -> "Paused · ${job.progress}% · ${formatBytes(job.downloadedBytes)} / ${if (job.totalEstimated) "~" else ""}${formatBytes(job.totalBytes)}"
                        else -> "Paused · ${job.progress}%"
                    }
                    // 2.0-dev2.24 (A): a re-queued job (crash restart)
                    // keeps its downloaded bytes on disk — say so,
                    // instead of a bare "Queued…". The engine already
                    // re-queues and resumes it (init + pump); this is
                    // the "progress preserved" message.
                    JobState.QUEUED -> if (job.downloadedBytes > 0L) "Queued — resuming from ${formatBytes(job.downloadedBytes)} kept" else "Queued…"
                    JobState.FAILED -> job.error ?: "Failed"
                    JobState.CANCELLED -> "Cancelled"
                    else -> "${job.progress}%"
                },
                color = if (job.state == JobState.FAILED) Color(0xFFFF3B30) else Muted,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (job.state == JobState.PAUSED) Text("Resume", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { DownloadEngine.resume(job.id) })
                else if (job.state == JobState.DOWNLOADING || job.state == JobState.QUEUED) Text("Pause", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { DownloadEngine.pause(job.id) })
                else if (job.state == JobState.FAILED || job.state == JobState.CANCELLED) Text("Retry", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { retryDownloadJob(context, scope, job, onDownloadStarted) })
                // A cancelled job is already cancelled — no Cancel
                // action for it. FAILED keeps Cancel (it becomes a
                // CANCELLED job, which is itself retryable now).
                if (job.state != JobState.CANCELLED) Text("Cancel", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { DownloadEngine.cancel(job.id) })
            }
        }
    }
    // 2.0-dev2.24 (A): the failure sheet — tap a FAILED row. Three
    // cards (progress preserved / reason / recommended fix) plus
    // Resume (same fresh-resolve retry as the row's Retry) and
    // Delete (same as the row's Cancel).
    if (showFailureSheet) {
        ModalBottomSheet(onDismissRequest = { showFailureSheet = false }) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp).verticalScroll(rememberScrollState()),
            ) {
                Text("Download failed", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont)
                Spacer(Modifier.height(4.dp))
                Text("${job.animeTitle} — Episode ${job.episodeNumber}", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp)).padding(12.dp),
                ) {
                    Column {
                        Text("Progress preserved (${job.progress}%)", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (job.downloadedBytes > 0L) "${formatBytes(job.downloadedBytes)} downloaded — kept safely on disk. Resuming picks up where it stopped, not from 0%."
                            else "Nothing downloaded yet — resuming starts fresh.",
                            color = Muted, fontSize = 13.sp, lineHeight = 18.sp,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp)).padding(12.dp),
                ) {
                    Column {
                        Text("Reason", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(job.error ?: "Unknown error", color = Muted, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp)).padding(12.dp),
                ) {
                    Column {
                        Text("Recommended fix", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(DownloadEngine.downloadFailureAdvice(job.error), color = Muted, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp)).background(Pink).clickable {
                            showFailureSheet = false
                            retryDownloadJob(context, scope, job, onDownloadStarted)
                        }.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text("Resume", color = OnAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                    Box(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp)).background(Card).border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(999.dp)).clickable {
                            showFailureSheet = false
                            DownloadEngine.cancel(job.id)
                        }.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text("Delete", color = Muted, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun CompletedJobRow(job: DownloadJob) {
    val context = LocalContext.current
    // 2.0-dev2.23 — deleting a finished episode used to fire on one
    // tap with no confirmation (JS: "dangerous"). Now it asks first.
    var showDeleteConfirm by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Card)
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(width = 48.dp, height = 72.dp).clip(RoundedCornerShape(8.dp))) {
            PosterImage(job.poster, Modifier.fillMaxSize(), with(LocalDensity.current) { 48.dp.toPx().toInt() })
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("${job.animeTitle} — Episode ${job.episodeNumber}", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // 2.0-dev2.5: same actual-quality chip as the active
                // row — a completed file is the quality it arrived at.
                JobChip(job.actualQuality ?: "${job.quality}p")
                JobChip(job.audio)
            }
            Spacer(Modifier.height(6.dp))
            Text(formatBytes(if (job.totalBytes > 0L) job.totalBytes else job.downloadedBytes), color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Open", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { DownloadEngine.openFile(context, job) })
                Text("Delete", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { showDeleteConfirm = true })
            }
        }
    }
    if (showDeleteConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete this episode?", color = TextMain, fontWeight = FontWeight.Bold, fontFamily = HeadingFont) },
            text = { Text("“${job.animeTitle} — Episode ${job.episodeNumber}” will be deleted from your device. This can't be undone.", color = Muted, fontSize = 14.sp) },
            confirmButton = {
                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFFFF3B30)).clickable {
                    DownloadEngine.deleteCompleted(context, job.id)
                    showDeleteConfirm = false
                }.padding(horizontal = 20.dp, vertical = 10.dp)) { Text("Delete", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { Text("Cancel", color = Muted, modifier = Modifier.clickable(onClick = { showDeleteConfirm = false }).padding(horizontal = 12.dp, vertical = 10.dp)) },
        )
    }
}

@Composable
fun SettingsToggle(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(sub, color = Muted, fontSize = 12.5.sp, lineHeight = 17.sp)
        }
        Spacer(Modifier.width(16.dp))
        androidx.compose.material3.Switch(
            checked = checked, onCheckedChange = onChange,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Pink,
                checkedBorderColor = Pink,
                uncheckedThumbColor = Color.White.copy(alpha = 0.9f),
            ),
        )
    }
}

@Composable
fun BackPill(onBack: () -> Unit) {
    // 1.9-dev4.8.4: the old 14sp "← Back" text was small, easy to
    // miss, and sat close to the status bar. Now a proper pill:
    // 40dp tall, Card background, Pink border, 15sp bold text.
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Card)
            .border(1.dp, Pink.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
            .clickable(onClick = onBack)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("←  Back", color = Pink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

// 2.0-dev1.0: real episode loading, shared by DetailScreen and
// DownloadSheet. 2.0-dev1.3: the source now gets a real clearance —
// CloudflareClearance solves Pahe's check in a hidden WebView on
// the user's own phone when the episode source is first needed,
// and the cookie + minting UA are replayed together. With no
// clearance the source still reports SourcePending honestly.
// No fake episodes, counts, durations or progress anywhere.
// 2.0-dev1.6: multi-source download path, shared by DetailScreen
// rows and the DownloadSheet season button. The episode list comes
// from the metadata index first (see EpisodeList); downloads are
// decoupled from it and resolve per episode with failover across
// servers 1..10. No source names anywhere user-visible: the user
// only ever sees "Server N" + its generic description.
// No fake episodes, counts, durations or progress anywhere.
private fun preferredServerNumber(context: android.content.Context): Int =
    context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE)
        .getInt("preferred_server", 0)

// Candidate order: the preferred server first (when one is picked),
// then the rest in the user's Sources priority order (default
// 1..10 — easiest/reliable first, clearance-gated server 3 lower).
// 0 = Auto. The persisted order comes from ServerRegistry, so
// Settings and the failover chain can never drift apart.
private fun candidateServerNumbers(context: android.content.Context, preferred: Int): List<Int> {
    val ordered = ServerRegistry.orderedNumbers(context)
    // 2.0-dev2.34: a manual pick FORCES that server — JS
    // verified the old behaviour (pick = front of the race,
    // winner could be anyone) made the picker a lie. Auto
    // (0) races everyone in priority order as before.
    return if (preferred in 1..11) listOf(preferred) else ordered
}

// 2.0-dev2.34: the actual race pool for one resolve — forced
// pick passes through untouched (the user asked for that
// server; it answers honestly), Auto gets the quality/gating
// filters: Server 6 is 720p-max so it sits out 1080p races,
// Servers 10/11 are 1080p-only, and Server 11 (slow resolve)
// only joins hard-subs or smallest-file races.
// Server 3 rejection hold-out: a security-check rejection means
// the stored clearance is dead. Record it once (single-flight:
// concurrent/duplicate rejections of the same clearance inside
// the debounce window neither re-clear nor extend the pause),
// clear the stored clearance ONLY if it is still the rejected
// one (a newer clearance minted since must not be nuked), and
// hold Server 3 out of Auto races for 10 minutes so every
// resolve doesn't re-pay the rejection. A forced Server 3 pick
// still attempts (raceCandidateNumbers passes it through).
private object Server3Rejection {
    private const val PAUSE_MS = 10L * 60 * 1000
    private const val DEBOUNCE_MS = 60_000L
    @Volatile private var rejectedAtMs = 0L
    private var lastHandledMintedAtMs: Long? = null
    private var lastHandledAtMs = 0L

    fun isPaused(nowMs: Long = System.currentTimeMillis()): Boolean =
        rejectedAtMs > 0 && nowMs - rejectedAtMs < PAUSE_MS

    // Returns true when the stored clearance was cleared.
    @Synchronized
    fun record(context: android.content.Context, rejectedMintedAtMs: Long?): Boolean {
        val now = System.currentTimeMillis()
        if (rejectedMintedAtMs == lastHandledMintedAtMs &&
            now - lastHandledAtMs < DEBOUNCE_MS
        ) return false
        rejectedAtMs = now
        lastHandledAtMs = now
        lastHandledMintedAtMs = rejectedMintedAtMs
        // Cookie-less attempt: pause is recorded, but there is
        // no clearance of ours to invalidate — never clear a
        // stored one another resolve may have just minted.
        if (rejectedMintedAtMs == null) return false
        val stored = CloudflareClearance.loadStored(context) ?: return false
        if (stored.mintedAtMs != rejectedMintedAtMs) return false
        CloudflareClearance.clearStored(context)
        return true
    }
}

private fun raceCandidateNumbers(context: android.content.Context, preferred: Int, quality: String): List<Int> {
    if (preferred in 1..11) return listOf(preferred)
    val height = qualityHeight(quality)
    return candidateServerNumbers(context, 0).filter { n ->
        when (n) {
            3 -> !Server3Rejection.isPaused()
            6 -> height <= 720
            10 -> height == 1080
            11 -> height == 1080 && (preferDirectDownloads(context) || preferSmallerFiles(context))
            else -> true
        }
    }
}

// 2.0-dev2.8: "Prefer smaller files" (Settings → Downloads,
// QUALITY & LANGUAGE). Default OFF = the fastest-first race,
// unchanged. Read once per resolve in resolveOnly and threaded
// down as a parameter — EpisodeSource never reads prefs itself.
// The mode also rides in the ResolveCache key and the in-flight
// coalesce key, so a cached / in-flight win decided under one
// mode is never served under the other.
private fun preferSmallerFiles(context: android.content.Context): Boolean =
    context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE)
        .getBoolean("prefer_smaller_files", false)

// 2.0-dev2.10: "Prefer direct downloads" (Settings → Downloads,
// QUALITY & LANGUAGE). Default OFF = the race is unchanged.
// Read once per resolve in resolveOnly and threaded down as a
// parameter, exactly like preferSmallerFiles — EpisodeSource
// never reads prefs itself. The mode also rides in the
// ResolveCache key and the in-flight coalesce key, so a cached /
// in-flight win decided under one mode is never served under
// the other.
private fun preferDirectDownloads(context: android.content.Context): Boolean =
    context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE)
        .getBoolean("prefer_direct_downloads", false)

// 2.0-dev2.14: "Soft subs" (Settings → Sources, SUBTITLES) —
// the mirror of preferDirectDownloads: HLS-first phased race,
// DDL fallback. Default OFF. Mutually exclusive with
// prefer_direct_downloads in the UI (a race defensively treats
// preferDirect as winning if both are somehow on). Threaded
// exactly like the other two modes.
private fun preferSoftDownloads(context: android.content.Context): Boolean =
    context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE)
        .getBoolean("prefer_soft_subs", false)

// 2.0-dev2.14: "Best quality" (Settings → Sources, SIZE) —
// the mirror of preferSmallerFiles: the race waits, compares
// sizes, and the biggest known-size exact wins. Default OFF.
// Mutually exclusive with prefer_smaller_files in the UI.
// Threaded exactly like the other modes.
private fun preferLargestFiles(context: android.content.Context): Boolean =
    context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE)
        .getBoolean("prefer_largest_files", false)

private fun serverChoiceLabel(number: Int): String =
    if (number == 0) "Auto" else "Server $number — ${ServerRegistry.description(number)}"

// Clearance for server 3, when it is among the candidates. Stored-
// and-valid returns instantly; a failed solve just means server 3
// runs cookie-less and the failover chain moves on. needsUserAction
// is only a flag — the caller surfaces the dialog ONLY if the
// operation actually failed AND a check is still pending. If
// another server already served the list/episode, flashing a check
// the user doesn't need would be noise (in dev1.5 server 3 was the
// only source, so the dialog was always needed; with 10 servers it
// usually isn't). Done reloads, and the pending pull/season retries.
private data class PaheClearance(val cookie: String?, val userAgent: String?, val needsUserAction: Boolean, val mintedAtMs: Long? = null)

private suspend fun paheClearanceIfNeeded(context: android.content.Context, includePahe: Boolean): PaheClearance {
    if (!includePahe) return PaheClearance(null, null, false)
    return when (val r = CloudflareClearance.ensureClearance(context as? Activity)) {
        is ClearanceResult.Cleared -> PaheClearance(r.clearance.cookieValue, r.clearance.userAgent, false, r.clearance.mintedAtMs)
        ClearanceResult.NeedsUserAction -> PaheClearance(null, null, true)
        ClearanceResult.Failed -> PaheClearance(null, null, false)
    }
}

// Fallback episode list: the metadata index had no list for this
// title, so try the server chain. One candidate at a time through
// the contracted failover helper (single-element list) so the UI
// knows WHICH server served the list — the helper itself only
// returns the episodes, and the list UI + the download path both
// need the serving server number ("Server N" label; resolve on
// the serving server first). First Loaded wins; a pending server
// is skipped, a failed one is remembered and tried next. The
// human-check dialog is only raised when nothing loaded AND a
// check is still pending for server 3.
private suspend fun loadFallbackEpisodes(
    context: android.content.Context,
    title: ApiTitle,
    preferredServer: Int,
    onNeedsClearance: () -> Unit,
    knownAnilistId: Long? = null, // media-index match id — exact server lookups, no title guessing
): Pair<EpisodeResult, Int?> {
    CronetHttp.setContext(context)
    // 2.0-dev2.34: the LIST path never forces one server (a
    // forced pick that can't list would leave no episodes at
    // all) — preferred first, then the rest, as before.
    val orderedAll = ServerRegistry.orderedNumbers(context)
    val numbers = if (preferredServer in 1..11) listOf(preferredServer) + orderedAll.filter { it != preferredServer } else orderedAll
    // 2.0-dev1.8: clearance is LAZY. The old code solved the
    // Cloudflare check up front whenever server 3 was among the
    // candidates, burning up to 30s before any server was even
    // tried — for a clearance most servers never need. Now it is
    // solved only immediately before server 3 is actually
    // attempted; servers tried earlier run without it.
    var clearance: PaheClearance? = null
    var firstError: String? = null
    var sawPending = false
    for (n in numbers) {
        if (n == 3 && clearance == null) {
            clearance = paheClearanceIfNeeded(context, true)
        }
        val c = clearance ?: PaheClearance(null, null, false)
        val src = ServerRegistry.build(n, c.cookie, c.userAgent) ?: continue
        val res = try {
            MultiSourceResolver.loadEpisodesWithFailover(listOf(src), title, knownAnilistId)
        } catch (e: Exception) {
            EpisodeResult.Failed(friendlyEpisodeListError(e))
        }
        when (res) {
            is EpisodeResult.Loaded -> return res to n
            EpisodeResult.SourcePending -> sawPending = true
            is EpisodeResult.Failed -> if (firstError == null) firstError = res.message
        }
    }
    if (clearance?.needsUserAction == true) onNeedsClearance()
    val result = when {
        sawPending && firstError == null -> EpisodeResult.SourcePending
        else -> EpisodeResult.Failed(firstError ?: "Couldn't load the episode list — tap Retry.")
    }
    return result to null
}

private sealed class ResolveOutcome {
    // 2.0-dev2.5: Enqueued carries the downgrade signal — the
    // winning link's offered height was below the requested
    // quality's floor, so the best-available link was accepted
    // (actualQuality = offered height in px, null = unknown).
    // Callers surface it with downgradeMessage() below. A data
    // class, not object, so `when` branches match it with `is`.
    data class Enqueued(val downgraded: Boolean = false, val actualQuality: Int? = null) : ResolveOutcome()
    data class Error(val message: String) : ResolveOutcome()
    object NeedsClearance : ResolveOutcome()
}

// 2.0-dev2.5: the best-available link was below the requested
// quality's floor — say so plainly, naming the height the server
// actually offered when it is known.
private fun downgradeMessage(actualQuality: Int?): String =
    if (actualQuality != null) "Only ${actualQuality}p was available on this server"
    else "Only a lower quality was available on this server"

// 2.0-dev2.5 Defect 5 tax 2 — the serving server's direct resolve
// is capped like a race attempt (see resolveViaCandidates).
private const val RESOLVE_SERVING_FIRST_TIMEOUT_MS = 15_000L

// 2.0-dev2.5: the resolve half of resolveAndEnqueue, split out so
// the download sheet can PRE-RESOLVE when it opens (see
// EpisodeListState.preResolveRow): the pre-resolve warms
// ResolveCache and the confirm just reuses it. Returns the resolved
// link plus whether a human Cloudflare check is still pending for
// server 3 (the caller decides what that means for a Failed link).
private data class ResolveAttempt(
    val resolved: ResolvedDownload,
    val needsClearance: Boolean,
)

// 2.0-dev2.5: one resolve attempt over a given candidate list —
// the three paths resolveOnly used to inline (media-index race,
// serving-server-first + race, plain race). Split out so
// resolveOnly can run it twice: once over the servers that need no
// clearance, and (only if they all fail) once over server 3 alone
// with a freshly solved clearance. No behaviour change inside.
private suspend fun resolveViaCandidates(
    title: ApiTitle,
    episode: EpisodeInfo,
    quality: String,
    anilistId: Long?,
    fromMediaIndex: Boolean,
    listServer: Int?,
    candidates: List<EpisodeSource>,
    onAttempt: ((Int) -> Unit)?,
    // 2.0-dev2.8: smallest-file mode — threaded to the race.
    preferSmaller: Boolean = false,
    // 2.0-dev2.10: direct-download mode — threaded to the race.
    preferDirect: Boolean = false,
    // 2.0-dev2.14: soft-subs mode — threaded to the race.
    preferSoft: Boolean = false,
    // 2.0-dev2.14: largest-file mode — threaded to the race.
    preferLargest: Boolean = false,
    onRacerDone: ((Int, ResolvedLink) -> Unit)? = null,
): ResolvedDownload {
    return try {
        if (fromMediaIndex) {
            // Media-index rows carry no sessions — NEVER resolveDownload
            // with empty sessions. Resolve by (series + episode number)
            // with failover across the chain.
            MultiSourceResolver.resolveWithFailover(candidates, title, anilistId, episode.number, episode.audio, quality, onAttempt = onAttempt, preferSmaller = preferSmaller, preferDirect = preferDirect, preferSoft = preferSoft, preferLargest = preferLargest, onRacerDone = onRacerDone)
        } else if (listServer != null && (preferSmaller || preferDirect || preferSoft || preferLargest)) {
            // 2.0-dev2.8: smallest-file mode skips the serving-first
            // shortcut below — it would crown before sizes are
            // compared. The serving server still races, first in
            // line (resolveOnly orders it first in candidates).
            // 2.0-dev2.10/2.14: direct-download, soft-subs and
            // largest-file modes skip it for the same reason — it
            // would crown one kind before the preferred kind has
            // had its chance.
            MultiSourceResolver.resolveWithFailover(candidates, title, anilistId, episode.number, episode.audio, quality, onAttempt = onAttempt, preferSmaller = preferSmaller, preferDirect = preferDirect, preferSoft = preferSoft, preferLargest = preferLargest, onRacerDone = onRacerDone)
        } else if (listServer != null) {
            // The server that served this list resolves its own
            // episode the old way first; anything else fails over
            // to resolveEpisode across the whole chain (including
            // the serving server, by episode number).
            val serving = candidates.firstOrNull { it.serverNumber == listServer }
            if (serving != null) onAttempt?.invoke(listServer)
            // Defect 5 tax 2: this direct resolve used to run
            // SEQUENTIALLY with NO timeout before any race — e.g.
            // AniZone does search + episode page, JustAnime does
            // id-resolve + servers + download endpoints, each with
            // 400 ms pacing and requestWithRetry x3 per call — so
            // fallback rows paid a whole extra resolve before the
            // 15 s-capped race even started. Now capped at 15 s
            // like a race attempt: a timeout falls through to the
            // race instead of stalling it.
            val first = serving?.let {
                kotlinx.coroutines.withTimeoutOrNull(RESOLVE_SERVING_FIRST_TIMEOUT_MS) {
                    try { it.resolveDownload(episode, quality) } catch (e: Exception) { ResolvedLink.Failed(friendlyDownloadError(e)) }
                }
            }
            // 2.0-dev2.7: the serving-first link used to bypass the
            // race's proving/tiering entirely — an unproven AniZone
            // HLS (max 720p on this title) could be served for a
            // 1080p request with no downgrade flag. Prove it the
            // same way the race does; a link PROVEN below the
            // requested height falls through to the race, which
            // serves it flagged as a downgrade only if nothing
            // proves the requested height. Proven-exact or still
            // unknown serves as before (the post-download check
            // is the backstop for the unknown case).
            if (first != null && first !is ResolvedLink.Failed) {
                val proven = MultiSourceResolver.proveLink(first)
                val offered = proven.offeredHeight()
                val requested = qualityHeight(quality)
                if (offered != null && offered < requested) {
                    DownloadLogs.log("RESOLVE", "serving Server $listServer proved ${offered}p < requested ${requested}p — falling through to race")
                    MultiSourceResolver.resolveWithFailover(candidates, title, anilistId, episode.number, episode.audio, quality, onAttempt = onAttempt, preferSmaller = preferSmaller, preferDirect = preferDirect, preferSoft = preferSoft, preferLargest = preferLargest, onRacerDone = onRacerDone)
                } else ResolvedDownload(proven, listServer)
            } else MultiSourceResolver.resolveWithFailover(candidates, title, anilistId, episode.number, episode.audio, quality, onAttempt = onAttempt, preferSmaller = preferSmaller, preferDirect = preferDirect, preferSoft = preferSoft, preferLargest = preferLargest, onRacerDone = onRacerDone)
        } else {
            MultiSourceResolver.resolveWithFailover(candidates, title, anilistId, episode.number, episode.audio, quality, onAttempt = onAttempt, preferSmaller = preferSmaller, preferDirect = preferDirect, preferSoft = preferSoft, preferLargest = preferLargest, onRacerDone = onRacerDone)
        }
    } catch (e: Exception) {
        ResolvedDownload(ResolvedLink.Failed(friendlyDownloadError(e)), null)
    }
}

// 2.0-dev2.34: a forced manual pick that fails says so
// plainly and points at Auto — never a silent fallback.
private fun forcedErrorIfNeeded(resolved: ResolvedDownload, preferred: Int): ResolvedDownload {
    if (preferred !in 1..11) return resolved
    val link = resolved.link
    if (link !is ResolvedLink.Failed) return resolved
    return ResolvedDownload(
        ResolvedLink.Failed("Server $preferred couldn't fetch this episode — try Auto."),
        null,
    )
}

private suspend fun resolveOnly(
    context: android.content.Context,
    title: ApiTitle,
    episode: EpisodeInfo,
    quality: String,
    serverOverride: Int? = null, // null = Settings default; 0 = Auto
    anilistId: Long? = null,
    fromMediaIndex: Boolean = false,
    listServer: Int? = null, // server that served the fallback list, tried first
    onAttempt: ((Int) -> Unit)? = null, // fires with each server number as it is tried
    onRacerDone: ((Int, ResolvedLink) -> Unit)? = null, // 2.0-dev2.34: sweep feed
    forceFresh: Boolean = false, // explicit Auto recheck: bypass the cache lookup (win still stored)
): ResolveAttempt {
    // 2.0-dev1.5: Cronet needs the app context registered before
    // the first server-3 call (MainActivity does this at launch;
    // this is the belt-and-braces copy for the download path).
    CronetHttp.setContext(context)
    val preferred = serverOverride ?: preferredServerNumber(context)
    // 2.0-dev2.8: read once here and threaded down — the race, the
    // cache key and the in-flight coalesce key all key off this
    // one value, so a resolve is coherent under one mode.
    val preferSmaller = preferSmallerFiles(context)
    // 2.0-dev2.10: same for the direct-download mode.
    val preferDirect = preferDirectDownloads(context)
    // 2.0-dev2.14: same for the soft-subs and largest-file modes.
    val preferSoft = preferSoftDownloads(context)
    val preferLargest = preferLargestFiles(context)
    // 2.0-dev2.3: resolve cache — a fresh-enough link (per-source
    // TTL: Pahe 90 s, never an expired Pahe link) skips the whole
    // chain AND the clearance ensure, so a repeat tap is instant.
    // A miss behaves exactly like no cache at all.
    if (!forceFresh) {
        ResolveCache.lookup(context, title.id, episode.number, episode.audio, quality, preferred, listServer, preferSmaller, preferDirect, preferSoft, preferLargest)?.let {
            return ResolveAttempt(it, false)
        }
    }
    // 2.0-dev2.34: forced pick = that server alone (listServer
    // no longer prepends over a manual choice); Auto gets the
    // quality/gating-filtered pool, list server first.
    val numbers = raceCandidateNumbers(context, preferred, quality).let { ordered ->
        if (preferred == 0 && listServer != null && listServer in ordered) listOf(listServer) + ordered.filter { it != listServer } else ordered
    }
    // 2.0-dev2.34: long-trust invalidation — if Server 3
    // answers with its security check, the stored clearance
    // was rejected: drop it so the next attempt re-solves
    // instead of trusting a dead cookie for 30 days.
    // Minted-at of the clearance Server 3 is racing with; set
    // before each phase so a rejection invalidates exactly that
    // clearance (single-flight in Server3Rejection) and pauses
    // Server 3 out of Auto races for 10 minutes.
    var activeClearanceMintedAtMs: Long? = null
    val racerDone: (Int, ResolvedLink) -> Unit = { n, link ->
        if (n == 3 && link is ResolvedLink.Failed && link.message.contains("security check")) {
            val cleared = Server3Rejection.record(context, activeClearanceMintedAtMs)
            DownloadLogs.log("CLEARANCE", "Server 3 rejected clearance (mintedAt=$activeClearanceMintedAtMs) — cleared=$cleared, held out of Auto races 10 min")
        }
        onRacerDone?.invoke(n, link)
    }
    // 2.0-dev2.5 Defect 5 tax 1 — LAZY clearance, the same shape
    // the episode-LIST path took in dev1.8 (loadFallbackEpisodes):
    // solve only immediately before server 3 is attempted. The old
    // code solved the Cloudflare check up front whenever server 3
    // was among the candidates — up to 30 s in a hidden WebView,
    // paid by every first resolve even though servers 1, 2, 4–9
    // never need it. Now only the STORED clearance is peeked up
    // front (loadStored is a cheap prefs read, never a solve):
    // when it is valid, server 3 races with everyone else exactly
    // as before. When it is missing/expired, server 3 is held out
    // of the first race — the other servers race first, and the
    // solve runs ONLY if they all fail and server 3 is the last
    // hope. Trade-off, same as the list path accepted: when server
    // 3 is the ONLY working server AND no clearance is stored, the
    // failed first race precedes the solve instead of the solve
    // preceding it.
    val storedClearance: PaheClearance? = if (3 in numbers) {
        CloudflareClearance.loadStored(context)?.let { PaheClearance(it.cookieValue, it.userAgent, false, it.mintedAtMs) }
    } else null
    activeClearanceMintedAtMs = storedClearance?.mintedAtMs
    val upFrontClearance = storedClearance ?: PaheClearance(null, null, false)
    val firstNumbers = if (storedClearance != null) numbers else numbers.filter { it != 3 }
    val firstCandidates = firstNumbers.mapNotNull { ServerRegistry.build(it, upFrontClearance.cookie, upFrontClearance.userAgent, preferSoft) }
    // 2.0-dev1.7: resolveWithFailover returns ResolvedDownload —
    // the link PLUS the winning server (null when all failed).
    // onAttempt is passed through so the UI can show live progress
    // ("Resolving… · Server N"); the serving server's direct
    // resolveDownload is also an attempt, so it fires too.
    val firstResolved: ResolvedDownload? = if (firstCandidates.isNotEmpty()) {
        resolveViaCandidates(title, episode, quality, anilistId, fromMediaIndex, listServer, firstCandidates, onAttempt, preferSmaller = preferSmaller, preferDirect = preferDirect, preferSoft = preferSoft, preferLargest = preferLargest, onRacerDone = racerDone)
    } else null
    if (firstResolved != null && firstResolved.link !is ResolvedLink.Failed) {
        // Cache the win (successes only, per-source TTL) so a repeat
        // tap — or the confirm after a pre-resolved sheet — is instant.
        if (firstResolved.serverNumber != null) {
            ResolveCache.store(context, title.id, episode.number, episode.audio, quality, firstResolved, preferSmaller, preferDirect, preferSoft, preferLargest)
        }
        return ResolveAttempt(firstResolved, false)
    }
    // Phase B: server 3 was held out for lack of a stored
    // clearance and nothing else served the episode. NOW solve —
    // and only now — then try server 3 alone (serving-first when
    // it served the list, else the by-number race over one
    // candidate). A still-pending human check rides out as
    // needsClearance, exactly as the old eager path reported it.
    if (storedClearance == null && 3 in numbers) {
        val clearance = paheClearanceIfNeeded(context, true)
        activeClearanceMintedAtMs = clearance.mintedAtMs
        val pahe = ServerRegistry.build(3, clearance.cookie, clearance.userAgent)
        if (pahe != null) {
            val paheResolved = resolveViaCandidates(title, episode, quality, anilistId, fromMediaIndex, listServer, listOf(pahe), onAttempt, preferSmaller = preferSmaller, preferDirect = preferDirect, preferSoft = preferSoft, preferLargest = preferLargest, onRacerDone = racerDone)
            if (paheResolved.link !is ResolvedLink.Failed && paheResolved.serverNumber != null) {
                ResolveCache.store(context, title.id, episode.number, episode.audio, quality, paheResolved, preferSmaller, preferDirect, preferSoft, preferLargest)
            }
            return ResolveAttempt(forcedErrorIfNeeded(paheResolved, preferred), clearance.needsUserAction)
        }
        return ResolveAttempt(ResolvedDownload(ResolvedLink.Failed("No server available — tap Retry."), null), clearance.needsUserAction)
    }
    // No server 3 to fall back to: the first race's failure is
    // the answer (or "no server" when nothing was even attempted).
    return ResolveAttempt(
        forcedErrorIfNeeded(firstResolved ?: ResolvedDownload(ResolvedLink.Failed("No server available — tap Retry."), null), preferred),
        false,
    )
}

private suspend fun resolveAndEnqueue(
    context: android.content.Context,
    title: ApiTitle,
    episode: EpisodeInfo,
    quality: String,
    serverOverride: Int? = null, // null = Settings default; 0 = Auto
    anilistId: Long? = null,
    fromMediaIndex: Boolean = false,
    listServer: Int? = null, // server that served the fallback list, tried first
    wifiOverride: Boolean = false, // true = an explicit per-episode confirm consented to any network
    onAttempt: ((Int) -> Unit)? = null, // fires with each server number as it is tried
    // dev2.41: snapshot link displayed in the sheet at tap time
    // (live best-so-far / forced retained) — enqueued as-is, no
    // re-resolve, no switching after the tap.
    preResolved: ResolvedDownload? = null,
): ResolveOutcome {
    val attempt = if (preResolved != null && preResolved.link !is ResolvedLink.Failed)
        ResolveAttempt(preResolved, false)
    else resolveOnly(context, title, episode, quality, serverOverride, anilistId, fromMediaIndex, listServer, onAttempt)
    val resolved = attempt.resolved
    return when (val link = resolved.link) {
        is ResolvedLink.Failed -> {
            // The whole chain failed and a human check is still
            // pending for server 3 — solving it may unlock that
            // server, so surface the dialog instead of a dead end.
            if (attempt.needsClearance) ResolveOutcome.NeedsClearance
            else ResolveOutcome.Error(link.message)
        }
        else -> {
            // The winning server rides on the job so Downloads can
            // show it ("Server N") at a glance. The resolve context
            // rides along too, so a terminal job can be retried
            // from Downloads with a fresh resolve (2.0-dev2.2).
            DownloadEngine.enqueue(context, title, episode, quality, link, serverNumber = resolved.serverNumber ?: 0, wifiOverride = wifiOverride, anilistId = anilistId, fromMediaIndex = fromMediaIndex, listServer = listServer)
            // 2.0-dev2.5: the downgrade signal rides out on the
            // outcome so callers can toast it (see downgradeMessage).
            ResolveOutcome.Enqueued(downgraded = resolved.downgraded, actualQuality = resolved.link.offeredHeight())
        }
    }
}

// 2.0-dev1.8: the episode list is a RACE, not a chain. The old
// code ran three sequential 45s budgets (index, then servers,
// then AniList) — worst case 135s for a title the index missed,
// which is exactly the ~2 minutes JS reported on Black Clover S2.
// Now all three sources fire at once inside ONE overall budget,
// each with its own short timeout; the first usable rows show
// immediately and a richer result upgrades them in place. Past
// the race budget with nothing usable, phase 2 (the full server
// chain) gets its own bound — never skeletons forever.
private const val EPISODE_RACE_TIMEOUT_MS = 20_000L
private const val EPISODE_SOURCE_TIMEOUT_MS = 8_000L
private const val EPISODE_FALLBACK_TIMEOUT_MS = 20_000L

// 2.0-dev1.4: one Retry pill for the episode section, shared by
// the pending and failed states (it used to be inline in Failed
// only, and pending was a dead end with no way to re-attempt).
@Composable
private fun RetryPill(onRetry: () -> Unit) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(999.dp)).border(1.dp, Pink, RoundedCornerShape(999.dp))
            .clickable(onClick = onRetry).padding(horizontal = 16.dp, vertical = 9.dp),
    ) { Text("Retry", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
}

// 2.0-dev1.7: tap feedback — a short toast when a download is
// confirmed/enqueued (and when a resolve fails, carrying the
// message). Toasts must post on the main thread; callers run in
// Main-scope coroutines, but the Handler post makes that a
// guarantee rather than an assumption.
private fun showToast(context: android.content.Context, message: String) {
    android.os.Handler(android.os.Looper.getMainLooper()).post {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}

// 2.0-dev2.8: live sheet-size state machine for the per-episode
// confirm sheet. Unknown = the size could not be determined (or
// no fetch has finished) — 2.0-dev2.18: the sheet now shows an
// honest "Size: couldn't check" line instead of showing nothing
// at all, so the line never just vanishes. Checking = a fetch is
// in flight — the sheet shows "Size: checking…". Known = a label
// for THIS combo. The Download button is never disabled or blocked
// by this state.
// 2.0-dev2.34: one server chip's state in the animated
// size-check sweep. Checking = racer still out; Done = it
// landed a link (size label when known); Failed = it
// answered with nothing. The winner is derived from the
// cached link's server, not from this map.
private sealed class SweepResult {
    object Checking : SweepResult()
    data class Done(val sizeLabel: String?) : SweepResult()
    object Failed : SweepResult()
}

// dev2.41 batch check line state.
private sealed class BatchCheck {
    object Checking : BatchCheck()
    data class Known(val label: String, val bytes: Long?, val server: Int?) : BatchCheck()
    object Unknown : BatchCheck()
    data class Skipped(val reason: String) : BatchCheck()
}

private sealed class SheetSizeState {
    object Unknown : SheetSizeState()
    object Checking : SheetSizeState()
    data class Known(val label: String) : SheetSizeState()
}

// 2.0-dev2.8: size label for ONE already-resolved link — never
// borrowed from another source or server. Order: the link's own
// stored size first (exact DDL probe total / API label, or an HLS
// estimate a resolver already attached); else a DDL link is
// probed at its OWN url (exact total from Content-Range), and an
// HLS link is estimated from its OWN master playlist (summed
// byte-ranges when present, else AVERAGE-BANDWIDTH x duration,
// "~"). Null = this link's size genuinely cannot be determined —
// the caller shows the honest "couldn't check" line, never a
// number from elsewhere.
private suspend fun sheetSizeLabelForLink(link: ResolvedLink, quality: String, audio: String): String? {
    link.sizeLabel()?.let { return it }
    return when (link) {
        is ResolvedLink.DirectMp4 -> {
            val headers = if (link.referer.isNotBlank()) mapOf("Referer" to link.referer) else emptyMap()
            val probe = DdlQualityProbe.probeDdlQuality(link.url, headers, timeoutMs = 4_000) ?: return null
            probe.totalBytes?.takeIf { it > 0 }?.let { formatSizeBytes(it, estimate = false) }
        }
        is ResolvedLink.Hls -> {
            val headers = buildMap {
                link.referer?.takeIf { it.isNotBlank() }?.let { put("Referer", it) }
                link.origin?.takeIf { it.isNotBlank() }?.let { put("Origin", it) }
            }
            val estimate = DdlQualityProbe.estimateHlsSizeBytes(link.masterPlaylistUrl, headers, quality, audio)
                ?: return null
            if (estimate.bytes > 0) formatSizeBytes(estimate.bytes, estimate.isEstimate) else null
        }
        is ResolvedLink.Failed -> null
    }
}

// 2.0-dev1.7: per-episode confirm sheet — tapping an episode
// row / grid cell NO LONGER downloads immediately. It opens this
// sheet instead: episode title + "Episode N", Quality chips
// (360/480/720/1080), Sub/Dub, and a Server row (Auto / Server
// 1..10), all pre-selected from the caller's current choices (the
// Settings prefs in detail, the DownloadSheet's own chips inside
// the sheet). Only the confirm button pulls. Chip patterns reuse
// DownloadSheet's OutlinedButton rows; no source names anywhere —
// servers are "Server N" only, as everywhere else.
// 2.0-dev2.35: compact under-tile size — "198" for MB (the GIF
// shows bare MB numbers), "1.2G" for GB. The estimate "~" is
// dropped on tiles only; Size/status lines keep it.
// Numeric MB for comparing size labels ("~198 MB", "1.2 GB");
// null when the label carries no parseable size.
private fun sizeLabelMb(label: String?): Double? {
    if (label == null) return null
    val m = Regex("([0-9]+(?:\\.[0-9]+)?)\\s*(KB|MB|GB|B)").find(label) ?: return null
    val value = m.groupValues[1].toDoubleOrNull() ?: return null
    return when (m.groupValues[2]) {
        "GB" -> value * 1024
        "MB" -> value
        "KB" -> value / 1024
        else -> value / (1024.0 * 1024.0)
    }
}

private fun tileSizeText(label: String?): String? {
    if (label == null) return null
    return label.removePrefix("~").removeSuffix(" MB").replace(" GB", "G").replace(" KB", "K")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EpisodeDownloadSheet(
    row: EpisodeRow,
    title: ApiTitle,
    initialQuality: String, // "1080" etc, no "p" suffix
    initialAudio: String, // "Sub" / "Dub"
    initialServer: Int, // 0 = Auto
    onDismiss: () -> Unit,
    onConfirm: (quality: String, audio: String, server: Int) -> Unit,
    // 2.0-dev2.8: warms a resolve for the sheet's CURRENT chips
    // (threaded in from EpisodeListDialogs, which owns the state).
    // Null = no warmer available; the sheet then shows a size only
    // when a link is already cached for the combo.
    onWarmSize: ((quality: String, audio: String, server: Int, force: Boolean) -> Unit)? = null,
    // 2.0-dev2.34: live sweep states + opt-in compare-all.
    sweep: Map<Int, SweepResult> = emptyMap(),
    // 2.0-dev2.35: cached-at-open / settled notifications so the
    // sweep shows "Ready" instead of a fake checking animation,
    // and compare-all receives sweep-known sizes to show instantly.
    onSweepCached: ((winner: Int?, sizeLabel: String?, download: ResolvedDownload?) -> Unit)? = null,
    onSweepSettled: (() -> Unit)? = null,
    // Compare-all found a better size: mark that tile Done
    // (winner fill itself derives from winnerServer/sheetSize).
    onSweepWinner: ((winner: Int, sizeLabel: String) -> Unit)? = null,
    onCompareAll: ((quality: String, audio: String, known: Map<Int, String>, onResult: (Int, String?) -> Unit) -> Unit)? = null,
    // dev2.41: retained sweep links + live best-so-far.
    retainedLinks: Map<Int, ResolvedDownload> = emptyMap(),
    sweepBest: ResolvedDownload? = null,
) {
    var quality by remember(row.number) { mutableStateOf(initialQuality) }
    var audio by remember(row.number) { mutableStateOf(initialAudio) }
    var server by remember(row.number) { mutableStateOf(initialServer) }
    val context = LocalContext.current
    // 2.0-dev2.8: instant Known when the cached link for the
    // OPENING combo already carries a size — a re-tap / reopen
    // shows it on the first frame with no fetch at all.
    var sheetSize by remember(row.number) {
        mutableStateOf<SheetSizeState>(
            ResolveCache.lookup(context, title.id, row.number, initialAudio, initialQuality, initialServer, null, preferSmallerFiles(context), preferDirectDownloads(context), preferSoftDownloads(context), preferLargestFiles(context))?.link?.sizeLabel()
                ?.let { SheetSizeState.Known(it) } ?: SheetSizeState.Unknown,
        )
    }
    // 2.0-dev2.8: live size for the current chips, in order:
    // (i) the cached link for this EXACT combo (same title /
    // episode / audio / quality / first server — the link the
    // confirm would actually download, never another server's
    // link as a proxy) -> its own sizeLabel, instant;
    // (ii) that link without a size -> probe / estimate THAT
    // link's own URL / master playlist (see
    // sheetSizeLabelForLink); (iii) no cached link -> warm a
    // resolve for THIS combo in the background, await the
    // coalesced in-flight resolve, then re-run (i)/(ii) on what
    // landed. A fetch that yields nothing leaves Unknown (the
    // honest "couldn't check" line). The effect re-runs on every chip tap; a
    // previously computed combo answers from ResolveCache +
    // the probe/size caches with no re-fetch. 2.0-dev2.9: sheet-open
    // warms every chip combo (see warmAllSheetCombos), so step
    // (iii) usually just awaits an in-flight warm — and only
    // starts one when none exists (await-first, below).
    // 2.0-dev2.34: winner chip + compare-all results.
    var winnerServer by remember(row.number) { mutableStateOf<Int?>(null) }
    var sizeFromCache by remember(row.number) { mutableStateOf(false) }
    var compare by remember(row.number) { mutableStateOf<Map<Int, String?>?>(null) }
    var compareGen by remember(row.number) { mutableStateOf(0) }
    // Explicit Auto-tap recheck: the tap bumps the nonce (works
    // Auto-while-Auto and forced->Auto); the effect treats only
    // a nonce it has not handled yet as explicit, so first
    // composition and later chip changes keep using the cache.
    var recheckNonce by remember(row.number) { mutableStateOf(0) }
    var handledRecheckNonce by remember(row.number) { mutableStateOf(0) }
    // Compare-all result beats the current sheet size (smaller,
    // or bigger in largest-file mode; any known size beats an
    // unknown one) -> it becomes the shown winner. Auto only:
    // a forced pick's size must stay that server's own.
    fun considerCompared(n: Int, label: String?) {
        if (server != 0 || label == null || label == "✕") return
        val newMb = sizeLabelMb(label) ?: return
        val curMb = sizeLabelMb((sheetSize as? SheetSizeState.Known)?.label)
        val beats = curMb == null || (if (preferLargestFiles(context)) newMb > curMb else newMb < curMb)
        if (!beats) return
        winnerServer = n
        sheetSize = SheetSizeState.Known(label)
        sizeFromCache = false
        onSweepWinner?.invoke(n, label)
    }
    LaunchedEffect(quality, audio) { compare = null; compareGen++ }
    LaunchedEffect(quality, audio, server, recheckNonce) {
        val explicitRecheck = recheckNonce != handledRecheckNonce
        handledRecheckNonce = recheckNonce
        // 2.0-dev2.14: "ask" defaults leave quality/audio blank
        // until the user picks — no size to show, and no warm to
        // run, until both are chosen.
        if (quality.isBlank() || (audio != "Sub" && audio != "Dub")) {
            sheetSize = SheetSizeState.Unknown
            return@LaunchedEffect
        }
        // Forced pick with a retained landed link: instant, no
        // re-check, size is that server's own.
        if (server != 0 && !explicitRecheck) {
            retainedLinks[server]?.let { retained ->
                winnerServer = server
                sizeFromCache = false
                val label = retained.link.sizeLabel() ?: (sweep[server] as? SweepResult.Done)?.sizeLabel
                sheetSize = label?.let { SheetSizeState.Known(it) } ?: SheetSizeState.Unknown
                return@LaunchedEffect
            }
        }
        // Explicit recheck skips the cache branch entirely and
        // replays the sweep; confirm/download still uses cache.
        val cached = if (explicitRecheck) null else ResolveCache.lookup(context, title.id, row.number, audio, quality, server, null, preferSmallerFiles(context), preferDirectDownloads(context), preferSoftDownloads(context), preferLargestFiles(context))
        winnerServer = cached?.serverNumber
        val cachedLink = cached?.link
        if (cachedLink != null) {
            // 2.0-dev2.35: already-known result — "Ready", winner
            // tile filled, no pretend checking animation.
            sizeFromCache = true
            onSweepCached?.invoke(cached?.serverNumber, cachedLink.sizeLabel(), cached)
            cachedLink.sizeLabel()?.let { sheetSize = SheetSizeState.Known(it); return@LaunchedEffect }
            sheetSize = SheetSizeState.Checking
            sheetSizeLabelForLink(cachedLink, quality, audio)?.let { sheetSize = SheetSizeState.Known(it); return@LaunchedEffect }
            sheetSize = SheetSizeState.Unknown
            return@LaunchedEffect
        }
        sheetSize = SheetSizeState.Checking
        sizeFromCache = false
        // 2.0-dev2.35: always hand the combo to the warmer — it
        // resets the sweep for THIS combo, coalesces with an
        // in-flight feeding race, and gives the selected episode
        // priority over background warms. (The old await-first
        // skip left the sweep showing the previous combo.)
        val comboQ = quality; val comboA = audio; val comboS = server; val comboNonce = recheckNonce
        onWarmSize?.invoke(quality, audio, server, explicitRecheck)
        awaitInFlightResolve(title.id, row.number, audio, quality, server, preferSmallerFiles(context), preferDirectDownloads(context), preferSoftDownloads(context), preferLargestFiles(context))
        if (quality != comboQ || audio != comboA || server != comboS || recheckNonce != comboNonce) return@LaunchedEffect
        onSweepSettled?.invoke()
        val landed = ResolveCache.lookup(context, title.id, row.number, audio, quality, server, null, preferSmallerFiles(context), preferDirectDownloads(context), preferSoftDownloads(context), preferLargestFiles(context))
        winnerServer = landed?.serverNumber
        val landedLink = landed?.link
        if (landedLink != null) {
            landedLink.sizeLabel()?.let { sheetSize = SheetSizeState.Known(it); return@LaunchedEffect }
            sheetSizeLabelForLink(landedLink, quality, audio)?.let { sheetSize = SheetSizeState.Known(it); return@LaunchedEffect }
        }
        // Retained/tile fallback: never "couldn't check" while a
        // tile already shows a number for this pick.
        val fallbackServer = if (server != 0) server else sweepBest?.serverNumber
        val fallbackLabel = fallbackServer?.let {
            retainedLinks[it]?.link?.sizeLabel() ?: (sweep[it] as? SweepResult.Done)?.sizeLabel
        }
        if (fallbackLabel != null) {
            winnerServer = fallbackServer
            sheetSize = SheetSizeState.Known(fallbackLabel)
        } else sheetSize = SheetSizeState.Unknown
    }
    // Live best-so-far while checking (Auto): displayed winner
    // updates only when a better match lands (sweepBest is
    // mode-aware); settle drops "so far" via sheetSize Known.
    val liveBest = if (server == 0 && sheetSize is SheetSizeState.Checking) sweepBest else null
    val liveLabel = liveBest?.link?.sizeLabel()
        ?: liveBest?.serverNumber?.let { (sweep[it] as? SweepResult.Done)?.sizeLabel }
    val displayWinner = liveBest?.serverNumber ?: winnerServer
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Card).padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                PosterImage(
                    title.poster,
                    Modifier.size(52.dp, 74.dp).clip(RoundedCornerShape(8.dp)),
                    with(LocalDensity.current) { 52.dp.toPx().toInt() },
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        row.title ?: "Episode ${row.number}",
                        color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (title.type != null) "Episode ${row.number} · ${title.type}" else "Episode ${row.number}",
                        color = Muted, fontSize = 13.sp,
                    )
                }
                TextButton(
                    onClick = onDismiss,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                    modifier = Modifier.size(32.dp),
                ) { Text("✕", color = Muted, fontSize = 16.sp) }
            }
            Spacer(Modifier.height(12.dp))
            Text("Quality", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("360", "480", "720", "1080").forEach { q ->
                    OutlinedButton(
                        onClick = {
                            quality = q
                            // Forced server ineligible at the new
                            // quality (e.g. 720p-max at 1080p)
                            // falls back to Auto.
                            if (server in 1..11 && server !in raceCandidateNumbers(context, 0, q)) server = 0
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (quality == q) Pink else Color.Transparent,
                            contentColor = Color.White,
                        ),
                    ) { Text("${q}p", fontSize = 13.sp) }
                }
            }
            // 2.0-dev2.8: live size (see the LaunchedEffect above
            // the Dialog). Known -> the label; Checking -> the
            // "checking…" line; Unknown -> the honest
            // "couldn't check" line (never an invented or borrowed
            // size). 2.0-dev2.18: all three states render white
            // 14sp Bold, matching the Quality / Audio / Server
            // headings — the size line is now as noticeable as
            // they are, and it never vanishes. The Download
            // button below is never gated on this state.
            // NOTE: the season DownloadSheet has no single-episode
            // size, so it deliberately shows none there.
            // 2.0-dev2.34: size line + opt-in Compare all
            // (every server's real size, tappable to pick).
            // Compare is opt-in because it resolves EVERY
            // server — the sweep below is the default view.
            Spacer(Modifier.height(10.dp))
            // 2.0-dev2.35: GIF-style size line — "Size  198 MB
            // via Server 4" / "Size  checking servers…".
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Size", color = Muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(14.dp))
                when (val sizeState = sheetSize) {
                    is SheetSizeState.Known -> {
                        Text(sizeState.label, color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        if (server == 0 && winnerServer != null) {
                            Text("  via Server $winnerServer", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    is SheetSizeState.Checking -> if (liveBest != null) {
                        if (liveLabel != null) {
                            Text(liveLabel, color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                            Text("  via Server ${liveBest.serverNumber} so far", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Text("size unknown", color = TextMain, fontSize = 14.sp)
                            Text("  via Server ${liveBest.serverNumber} so far", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    } else Text("checking servers…", color = TextMain, fontSize = 14.sp)
                    is SheetSizeState.Unknown ->
                        // Winner exists, size just unknown — say
                        // that; "couldn't check" is only for no
                        // winner and no size at all.
                        Text(if (winnerServer != null) "size unknown" else "couldn't check", color = Muted, fontSize = 14.sp)
                }
                Spacer(Modifier.weight(1f))
                if (onCompareAll != null && quality.isNotBlank() && (audio == "Sub" || audio == "Dub")) {
                    Text(
                        if (compare == null) "Compare all" else "Comparing…",
                        color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(999.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
                            .clickable(enabled = compare == null) {
                                // 2.0-dev2.35: sweep-known sizes show
                                // instantly; only unknown/failed
                                // servers are resolved (forced).
                                val known = sweep.entries.mapNotNull { (n, r) ->
                                    (r as? SweepResult.Done)?.sizeLabel?.let { n to it }
                                }.toMap()
                                val gen = compareGen
                                compare = raceCandidateNumbers(context, 0, quality).associateWith { known[it] }
                                // Sweep-known sizes may already
                                // beat the shown winner.
                                known.forEach { (n, label) -> considerCompared(n, label) }
                                onCompareAll(quality, audio, known) { n, label ->
                                    if (gen == compareGen) {
                                        compare = (compare ?: emptyMap()) + (n to (label ?: "✕"))
                                        considerCompared(n, label)
                                    }
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }
            compare?.let { results ->
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.03f)).padding(vertical = 4.dp),
                ) {
                    results.entries.sortedBy { it.key }.forEach { (n, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                                .clickable(enabled = label != null && label != "✕") { server = n }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            Text("Server $n", color = if (server == n) Pink else TextMain, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(
                                label ?: "checking…",
                                color = when (label) { null -> Muted; "✕" -> Faint; else -> TextMain },
                                fontSize = 13.sp, fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Audio", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.03f))
                    .padding(4.dp),
            ) {
                listOf("Sub", "Dub").forEach { a ->
                    Box(
                        modifier = Modifier.weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (audio == a) Pink else Color.Transparent)
                            .clickable { audio = a }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            a,
                            color = if (audio == a) OnAccent else Muted,
                            fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            // 2.0-dev2.35: GIF-style server tiles — all 11 visible
            // in one row, MB under each as its result lands,
            // checking tile = pink outline + pulsing dot, winner
            // filled pink with its MB in pink. Tapping a tile
            // forces that server; tapping Auto resets.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Server", color = Muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(
                    if (server == 0) "Auto" else "Server $server only",
                    color = Pink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                        // Auto tap is also the recheck: reset to
                        // Auto AND replay the sweep fresh, even
                        // when already on Auto.
                        .clickable { server = 0; recheckNonce++ }
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            val sweepPulse = rememberInfiniteTransition(label = "sweep")
            val pulseAlpha by sweepPulse.animateFloat(
                initialValue = 0.25f, targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
                label = "sweepAlpha",
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                raceCandidateNumbers(context, 0, quality).forEach { n ->
                    val result = sweep[n]
                    val isWinner = displayWinner == n && server == 0 && (sheetSize is SheetSizeState.Known || liveBest != null)
                    val filled = isWinner || server == n
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        filled -> Pink
                                        result is SweepResult.Failed -> Color.White.copy(alpha = 0.02f)
                                        else -> Color.White.copy(alpha = 0.05f)
                                    },
                                )
                                .border(
                                    1.5.dp,
                                    when {
                                        filled -> Pink
                                        result is SweepResult.Checking -> Pink.copy(alpha = pulseAlpha)
                                        result is SweepResult.Done -> Color.White.copy(alpha = 0.35f)
                                        else -> Color.Transparent
                                    },
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable { server = n },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "$n",
                                    color = when {
                                        filled -> OnAccent
                                        result is SweepResult.Failed -> Faint
                                        result is SweepResult.Checking -> TextMain
                                        result is SweepResult.Done -> TextMain
                                        else -> Muted
                                    },
                                    fontSize = 14.sp, fontWeight = FontWeight.Bold,
                                )
                                if (result is SweepResult.Checking && !filled) {
                                    Box(
                                        Modifier.size(7.dp).clip(RoundedCornerShape(999.dp))
                                            .background(Pink.copy(alpha = pulseAlpha)),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            when (result) {
                                is SweepResult.Done -> tileSizeText(result.sizeLabel) ?: "?"
                                is SweepResult.Failed -> "✕"
                                is SweepResult.Checking -> "…"
                                null -> ""
                            },
                            color = when {
                                isWinner -> Pink
                                result is SweepResult.Checking -> Pink
                                result is SweepResult.Failed -> Faint
                                else -> Muted
                            },
                            fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.height(15.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                when {
                    server != 0 -> "Using Server $server only"
                    liveBest != null -> "Best match so far · Server ${liveBest.serverNumber}" + (liveLabel?.let { " · $it" } ?: " · size unknown")
                    sheetSize is SheetSizeState.Checking -> "Checking all servers…"
                    winnerServer != null && sizeFromCache ->
                        "Ready · Server $winnerServer" + ((sheetSize as? SheetSizeState.Known)?.label?.let { " · $it" } ?: " · size unknown")
                    winnerServer != null ->
                        "Best match · Server $winnerServer" + ((sheetSize as? SheetSizeState.Known)?.label?.let { " · $it" } ?: " · size unknown")
                    else -> "Auto picks the best match for your settings."
                },
                color = Muted, fontSize = 12.sp,
            )
            Spacer(Modifier.height(12.dp))
            Button(
                // 2.0-dev2.14: "ask" defaults leave quality/audio
                // blank until the user picks — the confirm is
                // blocked with a toast, never pulled on a blank.
                onClick = {
                    when {
                        quality.isBlank() -> showToast(context, "Pick a quality first")
                        audio != "Sub" && audio != "Dub" -> showToast(context, "Pick Sub or Dub first")
                        else -> onConfirm(quality, audio, server)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Pink),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Download Episode ${row.number}", color = OnAccent, fontWeight = FontWeight.Bold) }
        }
    }
}


// dev2.41: batch download sheet — quality/audio prefilled from
// defaults, parallel per-episode size checks with live lines and
// running total, Download enabled immediately (checked episodes
// use their winner from cache, unchecked resolve in the job).
@Composable
private fun BatchDownloadSheet(
    rows: List<EpisodeRow>,
    title: ApiTitle,
    initialQuality: String,
    initialAudio: String,
    checks: Map<Int, BatchCheck>,
    onStartChecks: (String, String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
) {
    var quality by remember { mutableStateOf(initialQuality) }
    var audio by remember { mutableStateOf(initialAudio) }
    val context = LocalContext.current
    LaunchedEffect(quality, audio) { onStartChecks(quality, audio) }
    val known = checks.values.filterIsInstance<BatchCheck.Known>()
    val checkedCount = checks.values.count { it is BatchCheck.Known || it is BatchCheck.Unknown }
    val skippedCount = checks.values.count { it is BatchCheck.Skipped }
    val totalBytes = known.mapNotNull { it.bytes }.sum()
    val downloadable = rows.size - skippedCount
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Card).padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Download ${rows.size} episodes", color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont)
                    Text(title.title, color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                TextButton(onClick = onDismiss, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp), modifier = Modifier.size(32.dp)) {
                    Text("✕", color = Muted, fontSize = 16.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Quality", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("360", "480", "720", "1080").forEach { q ->
                    OutlinedButton(
                        onClick = { quality = q },
                        modifier = Modifier.weight(1f),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (quality == q) Pink else Color.Transparent,
                            contentColor = Color.White,
                        ),
                    ) { Text("${q}p", fontSize = 13.sp) }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Audio", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.03f)).padding(4.dp),
            ) {
                listOf("Sub", "Dub").forEach { a ->
                    Box(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp))
                            .background(if (audio == a) Pink else Color.Transparent)
                            .clickable { audio = a }.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text(a, color = if (audio == a) OnAccent else Muted, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                items(rows, key = { it.number }) { row ->
                    val check = checks[row.number]
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            when (check) {
                                is BatchCheck.Known -> "Episode ${row.number} checked"
                                is BatchCheck.Skipped -> "Episode ${row.number}"
                                else -> "Episode ${row.number}"
                            },
                            color = TextMain, fontSize = 13.sp, modifier = Modifier.weight(1f),
                        )
                        Text(
                            when (check) {
                                is BatchCheck.Known -> check.label
                                is BatchCheck.Skipped -> check.reason
                                BatchCheck.Unknown -> "couldn't check"
                                else -> "checking…"
                            },
                            color = when (check) {
                                is BatchCheck.Known -> TextMain
                                is BatchCheck.Skipped -> Teal
                                else -> Muted
                            },
                            fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                when {
                    quality.isBlank() || (audio != "Sub" && audio != "Dub") -> "Pick quality and audio to check sizes."
                    checkedCount + skippedCount >= rows.size ->
                        (if (totalBytes > 0) "~${formatSizeBytes(totalBytes, true).removePrefix("~")} total" else "Total size unknown") +
                            " · ${rows.size} episodes" +
                            if (skippedCount > 0) " · $skippedCount already on device" else ""
                    totalBytes > 0 -> "~${formatSizeBytes(totalBytes, true).removePrefix("~")} so far · $checkedCount/${rows.size - skippedCount} checked"
                    else -> "Checking sizes… $checkedCount/${rows.size - skippedCount}"
                },
                color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    when {
                        quality.isBlank() -> showToast(context, "Pick a quality first")
                        audio != "Sub" && audio != "Dub" -> showToast(context, "Pick Sub or Dub first")
                        downloadable <= 0 -> showToast(context, "Already on device")
                        else -> onConfirm(quality, audio)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Pink),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    if (downloadable > 0) "Download $downloadable episode${if (downloadable == 1) "" else "s"}" else "Download",
                    color = OnAccent, fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

// One row for both list kinds. Media-index rows carry no sessions
// and no per-episode audio — the pull audio comes from the sheet
// toggle / Settings language, and the EpisodeInfo handed to the
// engine is synthetic (number/title/audio only; the engine uses
// number/title/audio, never the empty sessions).
private data class EpisodeRow(
    val number: Int,
    val title: String?,
    val duration: String?,
    val audio: String, // "jpn" / "eng"
    val still: String?,
    val fromMediaIndex: Boolean,
    val anilistId: Long?,
    val info: EpisodeInfo, // synthetic for media rows, real for fallback rows
)

// A pull that hit the human check, retried once after Done.
private data class PendingPull(
    val episode: EpisodeInfo,
    val quality: String,
    val serverOverride: Int?,
    val anilistId: Long?,
    val fromMediaIndex: Boolean,
    val listServer: Int?,
    val wifiOverride: Boolean = false,
)

// 2.0-dev1.9 (compile fix): EpisodeList used to be a @Composable
// LazyListScope extension, which cannot be called from a LazyColumn
// content lambda — that lambda is not a @Composable context, so
// both call sites failed to compile. The lazy structure is KEPT
// (rows are still items() of the caller's scrolling list — the One
// Piece lag fix), but the @Composable-ness is split out:
//   - EpisodeListState holds every remember'd value, the jobs
//     list, the race-loading inputs and all the pull / select /
//     retry / clearance handlers.
//   - rememberEpisodeListState is the @Composable holder: callers
//     call it BEFORE their LazyColumn; it creates the state, runs
//     the load race + onLoaded effects and derives rows / ranges.
//   - EpisodeList(state) below is a PLAIN LazyListScope emitter —
//     it only calls item { } / items(...) on the scope.
//   - EpisodeListDialogs renders the clearance dialog + confirm
//     sheet; callers render it after their LazyColumn.
// No behaviour change: same 20s race / 8s per-source timeouts,
// same lazy clearance, kept AniList id, dedup, ranges, toggle,
// multi-select + batch, resolving labels, row errors, Retry.
// 2.0-dev2.6 (C): application-lifetime scope for PRE-RESOLVE
// ONLY. The old code launched pre-resolve on the
// EpisodeListState's rememberCoroutineScope, which dies when its
// composable leaves composition (detail popped / sheet dismissed
// mid-warm) — the in-flight resolve then died with
// "rememberCoroutineScope left the composition" (JS log
// 2026-11-11 17:38, Server 2 EXCEPTION after 8770ms). A
// pre-resolve is background cache warming with no UI attached,
// so it runs here: a SupervisorJob + Dispatchers.IO scope that
// lives until process death and is never cancelled on
// recomposition/navigation. Pulls (pull / downloadSelected /
// clearance retry) still use the state's composable scope —
// they are user-initiated UI work, not warming.
private val preResolveScope = kotlinx.coroutines.CoroutineScope(
    kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO,
)

// 2.0-dev2.6 (E): ONE in-flight resolve per episode+quality+
// audio+server choice, SHARED by every EpisodeListState. The old
// map lived on the state, but DetailScreen and its DownloadSheet
// each own a state for the same title (the sheet overlays the
// still-composed detail — see AnipullAppInner's sheetFor block),
// so two maps warmed the same rows concurrently with no
// coalescing between them. A ConcurrentHashMap + putIfAbsent
// also closes the check-then-act race between two states
// warming the same row at the same instant.
private val resolveInFlight = java.util.concurrent.ConcurrentHashMap<String, kotlinx.coroutines.Deferred<ResolveAttempt?>>()

// 2.0-dev2.9 — cap on concurrent background WARMS (list + sheet
// share one pool). Warming a whole sheet is 8 resolves and a
// list load is 6 rows; uncapped that is a stampede of
// multi-server races. 4 at a time: a warm that cannot get a
// permit waits in resolveInFlight (a chip tap just awaits it),
// never starts a second race. Pulls / confirm resolve directly
// and never take a permit, so a confirm is never queued behind
// a warm.
private val warmResolvePermits = kotlinx.coroutines.sync.Semaphore(4)

// 2.0-dev2.9 — sheet warms tracked per episode ("title|number"),
// so dismissing the sheet can cancel the ones still queued or
// racing instead of letting them burn permits after the user
// left. List warms (preResolveRow) are NOT tracked here — they
// stay useful after the sheet closes. Entries are removed on
// completion; cancelSheetWarms cancels what is left.
private val sheetWarms = java.util.concurrent.ConcurrentHashMap<String, MutableSet<kotlinx.coroutines.Deferred<ResolveAttempt?>>>()

// 2.0-dev2.35: coalesce keys whose in-flight warm FEEDS the sheet
// sweep. A silent list warm for the selected combo can't feed it,
// so the sheet cancels and restarts that one as a feeding race.
private val sweepFeedingKeys = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

// 2.0-dev2.6 (E): await a shared in-flight resolve for these
// choices instead of starting a second one. Returns once the
// in-flight resolve has landed in ResolveCache (or failed —
// the caller then resolves normally). No-op when nothing is in
// flight for this key.
private suspend fun awaitInFlightResolve(titleId: Long, number: Int, audio: String, quality: String, serverOverride: Int?, preferSmaller: Boolean = false, preferDirect: Boolean = false, preferSoft: Boolean = false, preferLargest: Boolean = false) {
    resolveInFlight[resolveCoalesceKey(titleId, number, audio, quality, serverOverride, preferSmaller, preferDirect, preferSoft, preferLargest)]?.let { deferred ->
        runCatching { deferred.await() }
    }
}

// 2.0-dev2.9: is a resolve for these choices already warming?
// The sheet checks this BEFORE starting a warm (await-first):
// the old code started a new full race and only then awaited
// the coalesced one, so a chip tap doubled the race it was
// about to wait for.
private fun isResolveInFlight(titleId: Long, number: Int, audio: String, quality: String, serverOverride: Int?, preferSmaller: Boolean = false, preferDirect: Boolean = false, preferSoft: Boolean = false, preferLargest: Boolean = false): Boolean =
    resolveInFlight.containsKey(resolveCoalesceKey(titleId, number, audio, quality, serverOverride, preferSmaller, preferDirect, preferSoft, preferLargest))

// 2.0-dev2.5 Defect 5 tax 3 — the coalesce key for a resolve:
// the ResolveCache key (title | episode | audio | quality) PLUS
// the first server lookup() requires (the explicit preferred
// server, else any). Two resolves share a key exactly when the
// confirm would reuse the pre-resolve's cached win — so a
// changed chip in the sheet misses the key and resolves fresh,
// as before.
// 2.0-dev2.6 (E): listServer is NOT in the key. It is list
// provenance that settles only as the episode-list race lands:
// a warm fired while fallbackServer was still null and the
// confirm fired with fallbackServer = 2 keyed differently, so
// the confirm ran a second full resolve in parallel with the
// warm (JS log 2026-11-11 15:37: two "start: ep 1 jpn 1080"
// 39ms apart, both winning Server 2). The key is now exactly
// episode+quality+audio+server choice. The resolve itself still
// uses listServer for serving-first ordering; only the
// coalescing ignores it. After awaiting, the caller's own
// ResolveCache lookup (which IS listServer-aware) decides hit
// vs fresh resolve, so a cached win from the "wrong" list
// server is never served — the confirm just resolves fresh,
// sequentially, instead of concurrently.
private fun resolveCoalesceKey(titleId: Long, number: Int, audio: String, quality: String, serverOverride: Int?, preferSmaller: Boolean = false, preferDirect: Boolean = false, preferSoft: Boolean = false, preferLargest: Boolean = false): String {
    val first = serverOverride?.takeIf { it in 1..11 } ?: 0
    // 2.0-dev2.8: the mode is in the key — a warm started under
    // fastest-first must never satisfy a confirm under
    // smallest-file (or vice versa); the confirm would await the
    // wrong-mode resolve and then miss its own mode's cache entry.
    // 2.0-dev2.10: the direct-download mode joins the key the
    // same way ("d"/"h"), so a warm under one combination of the
    // two toggles never satisfies a confirm under another.
    // 2.0-dev2.14: the two tri-states join the key the same way —
    // size "s"/"L"/"f", subs "d"/"S"/"h" (same letters as the
    // ResolveCache key).
    return "$titleId|$number|${audioCode(audio)}|$quality|$first|${when { preferSmaller -> "s"; preferLargest -> "L"; else -> "f" }}${when { preferDirect -> "d"; preferSoft -> "S"; else -> "h" }}"
}

private class EpisodeListState(
    val context: android.content.Context,
    val prefs: android.content.SharedPreferences,
    val scope: kotlinx.coroutines.CoroutineScope,
    val transitionMs: Int,
    initialTitle: ApiTitle,
) {
    var title: ApiTitle = initialTitle
    // Live params, refreshed by the holder every recomposition so
    // DownloadSheet chip changes (quality/audio/server) flow
    // through without resetting the loaded list.
    var quality: String = ""
    var audioFilter: String? = null
    var serverOverride: Int? = null
    var onLoaded: ((List<EpisodeInfo>) -> Unit)? = null
    var onListMeta: ((anilistId: Long?, fromMediaIndex: Boolean, listServer: Int?) -> Unit)? = null
    var pullAudio: String = "jpn"
    var initialAudio: String = "Sub"
    var initialServer: Int = 0
    // 2.0-dev2.5 Defect 6: download-start feedback — a snackbar
    // with a View action, hoisted in AnipullAppInner and threaded
    // in by the holder. Null = no host above → toast fallback.
    var onDownloadStarted: ((String) -> Unit)? = null
    // 2.0-dev2.5: default range is 1–100, not All (JS, 2026-11-11).
    // Applied once when ranges first land — see the holder.
    var rangeDefaultApplied by mutableStateOf(false)
    // 2.0-dev2.5 Defect 5 tax 3: in-flight pre-resolves, keyed by
    // the exact resolve parameters a confirm will use. A confirm
    // whose key matches awaits the running pre-resolve instead of
    // starting a second concurrent full resolve.
    // 2.0-dev2.6 (E): the map itself moved out of this class to
    // the file-private shared resolveInFlight above (see
    // resolveCoalesceKey) — one map for every EpisodeListState,
    // so detail + sheet can no longer warm the same episode
    // concurrently.
    // Loaded-list state — was remember(title.id) in EpisodeList.
    var mediaResult by mutableStateOf<MediaIndexResult?>(null)
    var fallbackResult by mutableStateOf<EpisodeResult?>(null)
    var fallbackServer by mutableStateOf<Int?>(null)
    // 2.0-dev1.8: the AniList id the media index matched, kept
    // even when its episodes file is missing (NotFound carries
    // it) — it rides on fallback rows and into the download path
    // so resolvers resolve by a real id instead of guessing.
    var mediaAnilistId by mutableStateOf<Long?>(null)
    var reloadKey by mutableStateOf(0)
    var resolving by mutableStateOf(setOf<Int>())
    // 2.0-dev1.7: which server the in-flight resolve is currently
    // trying, per episode — drives "Resolving… · Server N" on the
    // row/cell. Cleared when the pull finishes.
    var resolvingServer by mutableStateOf(mapOf<Int, Int>())
    // 2.0-dev1.7: AniList episode-count fallback — last resort.
    var anilistResult by mutableStateOf<AniListCount?>(null)
    // 2.0-dev1.7: long-press multi-select (episode numbers) + the
    // per-episode confirm sheet. A tap never downloads directly.
    var selected by mutableStateOf(setOf<Int>())
    var confirmRow by mutableStateOf<EpisodeRow?>(null)
    var rowErrors by mutableStateOf(mapOf<Int, String>())
    var showClearanceDialog by mutableStateOf(false)
    // 2.0-dev2.34: sheet sweep states + first-download Wi-Fi
    // popup (pending action runs after the user's choice).
    var sweep by mutableStateOf<Map<Int, SweepResult>>(emptyMap())
    // 2.0-dev2.35: sweep generation — only the current selected
    // combo's callbacks may write the sweep; stale races (other
    // combos, dismissed sheet) are dropped by generation check.
    private var sweepGen = 0
    private var sweepComboKey: String? = null
    private var lastWarmServer: Int? = null
    // dev2.41: sweep links retained IN MEMORY ONLY while the sheet
    // is open for one (title,row,quality,audio) combo — forcing a
    // tile / tapping Download mid-check uses the displayed link
    // instantly. Discarded on dismiss / combo change / recheck;
    // never persisted, never evicts the Auto cache winner.
    var retainedLinks by mutableStateOf<Map<Int, ResolvedDownload>>(emptyMap())
    private var retainedAtMs = mapOf<Int, Long>()
    private var retainedSeq = mapOf<Int, Int>()
    private var retainedCounter = 0
    private var retainedCombo: String? = null
    var retainedQuality: String = "1080"
    fun retainLink(server: Int, download: ResolvedDownload) {
        if (download.link is ResolvedLink.Failed) return
        retainedLinks = retainedLinks + (server to download)
        retainedAtMs = retainedAtMs + (server to System.currentTimeMillis())
        if (server !in retainedSeq) retainedSeq = retainedSeq + (server to retainedCounter++)
    }
    fun freshRetained(server: Int): ResolvedDownload? {
        val at = retainedAtMs[server] ?: return null
        if (System.currentTimeMillis() - at > ResolveCache.ttlMs(server)) return null
        return retainedLinks[server]
    }
    fun clearRetained() {
        retainedLinks = emptyMap(); retainedAtMs = emptyMap()
        retainedSeq = emptyMap(); retainedCounter = 0; retainedCombo = null
    }
    // Live best-so-far among retained links, mode-aware: exact tier
    // first, then unknown, then downgrade; size/kind per mode,
    // fastest = first landed.
    fun sweepBest(): ResolvedDownload? {
        val req = qualityHeight(retainedQuality)
        val fresh = retainedLinks.entries.mapNotNull { (n, d) -> freshRetained(n)?.let { n to it } }
        if (fresh.isEmpty()) return null
        fun tier(d: ResolvedDownload): Int {
            val offered = d.link.offeredHeight()
            return when {
                offered != null && offered >= req -> 0
                offered == null -> 1
                else -> 2
            }
        }
        val bestTier = fresh.minOf { tier(it.second) }
        val pool = fresh.filter { tier(it.second) == bestTier }
        val smaller = preferSmallerFiles(context); val largest = preferLargestFiles(context)
        val direct = preferDirectDownloads(context); val soft = preferSoftDownloads(context)
        fun kindRank(d: ResolvedDownload): Int = when {
            direct -> if (d.link is ResolvedLink.DirectMp4) 0 else 1
            soft -> if ((d.link as? ResolvedLink.Hls)?.hardSubbed == true) 1 else 0
            else -> 0
        }
        val sorted = pool.sortedWith(compareBy(
            { kindRank(it.second) },
            {
                val size = it.second.link.sizeBytes()
                when {
                    smaller -> size?.toDouble() ?: Double.MAX_VALUE
                    largest -> -(size?.toDouble() ?: 0.0)
                    else -> 0.0
                }
            },
            { retainedSeq[it.first] ?: Int.MAX_VALUE },
        ))
        return sorted.first().second
    }
    // dev2.41 batch sheet state.
    var batchRows by mutableStateOf<List<EpisodeRow>?>(null)
    var batchChecks by mutableStateOf<Map<Int, BatchCheck>>(emptyMap())
    private var batchGen = 0
    private var pendingBatch: Triple<List<EpisodeRow>, String, String>? = null
    var showWifiPopup by mutableStateOf(false)
    private var pendingWifiAction: (() -> Unit)? = null
    var pendingPull by mutableStateOf<PendingPull?>(null)
    var episodeView by mutableStateOf(prefs.getString("episode_view", "list") ?: "list")
    // 2.0-dev1.9: range grouping state (see EpisodeRange.kt).
    var rangeIndex by mutableStateOf(0)
    // Derived in the holder every recomposition — as SNAPSHOT
    // state (mutableStateOf), not plain vars. 2.0-dev1.9 had these
    // as plain vars with a comment claiming the holder's
    // remember() reads subscribe the caller: FALSE. A callee's
    // state reads subscribe only the callee's own scope, so when
    // a source landed the holder re-derived rows into a plain var
    // and nothing recomposed — DetailScreen never re-ran its
    // LazyColumn DSL and the list stayed on skeletons forever
    // (dev1.9 regression, JS phone test 2026-11-11). Snapshot
    // state here + a read in the caller's own scope (see
    // DetailScreen / DownloadSheet) is what re-subscribes the
    // caller, so the LazyColumn re-emits with the new rows.
    var rows by mutableStateOf<List<EpisodeRow>?>(null)
    var ranges by mutableStateOf<List<EpisodeRange>>(emptyList())
    var safeRangeIndex by mutableStateOf(0)
    var visibleRows by mutableStateOf<List<EpisodeRow>?>(null)
    var rowsNote by mutableStateOf<String?>(null)
    var rowsIncomplete by mutableStateOf(false)
    var jobs by mutableStateOf<List<DownloadJob>>(emptyList())

    // One pull path for list rows, grid cells, the multi-select
    // batch and the retry after Done — the sheet season loop goes
    // through resolveAndEnqueue directly, with the same server
    // override. runPull owns the resolving/resolvingServer/error/
    // clearance bookkeeping; callers add their own toasts.
    suspend fun runPull(
        episode: EpisodeInfo,
        anilistId: Long?,
        fromMediaIndex: Boolean,
        listServer: Int?,
        quality: String,
        serverOverride: Int?,
        wifiOverride: Boolean,
        showDialogOnClearance: Boolean = true,
        // 2.0-dev2.5: batch callers pass false and report the
        // downgrade once for the whole batch instead (see
        // downloadSelected) — per-episode toasts would spam.
        notifyDowngrade: Boolean = true,
        preResolved: ResolvedDownload? = null,
    ): ResolveOutcome {
        resolving = resolving + episode.number
        rowErrors = rowErrors - episode.number
        // 2.0-dev2.5 Defect 5 tax 3b — COALESCE: if a pre-resolve
        // for these exact choices is still in flight, await it
        // instead of running a second full resolve in parallel.
        // Its win lands in ResolveCache, so the resolveAndEnqueue
        // below hits the cache; a failed pre-resolve just falls
        // through to a normal resolve. A changed chip in the sheet
        // misses the key and resolves fresh, as before.
        // 2.0-dev2.6 (E): the await now reads the SHARED map
        // (awaitInFlightResolve), so a warm started by the OTHER
        // state (detail vs sheet) coalesces too.
        if (preResolved == null) awaitInFlightResolve(title.id, episode.number, episode.audio, quality, serverOverride, preferSmallerFiles(context), preferDirectDownloads(context), preferSoftDownloads(context), preferLargestFiles(context))
        val outcome = resolveAndEnqueue(
            context, title, episode, quality,
            serverOverride = serverOverride,
            anilistId = anilistId,
            fromMediaIndex = fromMediaIndex,
            listServer = listServer,
            wifiOverride = wifiOverride,
            onAttempt = { n -> resolvingServer = resolvingServer + (episode.number to n) },
            preResolved = preResolved,
        )
        resolving = resolving - episode.number
        resolvingServer = resolvingServer - episode.number
        when (outcome) {
            // 2.0-dev2.5: a downgraded win toasts once, here — the
            // single-episode callers (pull, clearance retry) use
            // this default; the batch suppresses it and reports
            // once at the end instead.
            is ResolveOutcome.Enqueued -> if (outcome.downgraded && notifyDowngrade) showToast(context, downgradeMessage(outcome.actualQuality))
            is ResolveOutcome.Error -> rowErrors = rowErrors + (episode.number to outcome.message)
            ResolveOutcome.NeedsClearance -> {
                pendingPull = PendingPull(episode, quality, serverOverride, anilistId, fromMediaIndex, listServer, wifiOverride)
                if (showDialogOnClearance) showClearanceDialog = true
            }
        }
        return outcome
    }

    // Download-start feedback: snackbar with a View action when a
    // host is threaded in, toast otherwise (Defect 6).
    private fun notifyDownloadStarted(message: String) {
        onDownloadStarted?.invoke(message) ?: showToast(context, message)
    }

    // 2.0-dev1.7: a single confirmed episode — explicit per-episode
    // consent, so it may run on any network (wifiOverride = true).
    // The confirm sheet's choices override the list defaults; the
    // audio choice is baked into a copy of the EpisodeInfo because
    // the resolve path reads episode.audio.
    fun pull(row: EpisodeRow, qualityOverride: String? = null, audioOverride: String? = null, serverChoiceOverride: Int? = null, preResolved: ResolvedDownload? = null) {
        // 2.0-dev2.34: first-download Wi-Fi popup replaces the
        // old silent wifiOverride bypass.
        wifiGate { pullNow(row, qualityOverride, audioOverride, serverChoiceOverride, preResolved) }
    }

    private fun pullNow(row: EpisodeRow, qualityOverride: String? = null, audioOverride: String? = null, serverChoiceOverride: Int? = null, preResolved: ResolvedDownload? = null) {
        scope.launch {
            // 2.0-dev2.18: honest feedback. The old code announced
            // "Download queued" BEFORE resolving, so a failed
            // resolve still left the user believing the download
            // existed — JS's phone showed the toast but no job ever
            // appeared in Downloads (the log's per-job summary was
            // empty). The interim toast only says we're looking;
            // "queued" fires only after runPull actually enqueues
            // a job. A real placeholder QUEUED job in Downloads
            // still needs an engine-side API, since enqueue()
            // requires a ResolvedLink — TODO(COORDINATOR).
            showToast(context, "Finding the file…")
            val ep = if (audioOverride != null) row.info.copy(audio = audioCode(audioOverride)) else row.info
            val outcome = runPull(
                ep, row.anilistId, row.fromMediaIndex,
                if (row.fromMediaIndex) null else fallbackServer,
                qualityOverride ?: quality,
                serverChoiceOverride ?: serverOverride,
                wifiOverride = false,
                preResolved = preResolved,
            )
            when (outcome) {
                is ResolveOutcome.Enqueued -> notifyDownloadStarted("Download queued — Episode ${row.number}")
                is ResolveOutcome.Error -> showToast(context, outcome.message)
                ResolveOutcome.NeedsClearance -> Unit
            }
        }
    }

    // 2.0-dev2.3: PRE-RESOLVE (MiruDL pattern — the link is ready
    // before the tap). When the confirm sheet opens, resolve with
    // the sheet's initial selection (Settings defaults) in the
    // background; resolveOnly stores the win in ResolveCache, so
    // the confirm reuses it and the download starts instantly.
    // Silent by design: a failure here changes nothing — confirm
    // just resolves normally. No UI state is touched and no
    // clearance dialog is surfaced from here; if a human check is
    // needed, confirm surfaces it.
    // 2.0-dev2.5: the pre-resolve is now a tracked Deferred, not a
    // fire-and-forget Job — runPull awaits a matching in-flight
    // one (coalesce) instead of doubling the resolve, and a second
    // pre-resolve for the same choices is never started.
    // 2.0-dev2.9: ONE warm-starter for preResolveRow /
    // warmSizeFor / warmAllSheetCombos — same LAZY async on the
    // application-lifetime preResolveScope, same putIfAbsent
    // coalescing, same invokeOnCompletion removal. The resolve
    // runs behind warmResolvePermits (max 4 concurrent warms).
    // trackSheetKey non-null registers the deferred for
    // cancelSheetWarms (sheet warms only — list warms stay).
    // 2.0-dev2.35: priority warms (the selected episode's combo)
    // skip the permit queue entirely; returns the shared deferred
    // so callers can await the selected race before warming more.
    private fun startWarmResolve(key: String, trackSheetKey: String?, priority: Boolean = false, block: suspend () -> ResolveAttempt?): kotlinx.coroutines.Deferred<ResolveAttempt?> {
        val deferred = preResolveScope.async(start = kotlinx.coroutines.CoroutineStart.LAZY) {
            var acquired = false
            try {
                if (!priority) {
                    warmResolvePermits.acquire()
                    acquired = true
                }
                runCatching { block() }.getOrNull()
            } finally {
                // Only release a permit that was actually taken:
                // acquire() throws on cancellation before taking
                // one, and releasing then would inflate the pool.
                if (acquired) warmResolvePermits.release()
            }
        }
        var existing = resolveInFlight.putIfAbsent(key, deferred)
        if (existing != null && existing.isCancelled) {
            // A cancelled warm (recheck restart, silent->feeding)
            // must not coalesce-block its replacement.
            resolveInFlight.remove(key, existing)
            existing = resolveInFlight.putIfAbsent(key, deferred)
        }
        if (existing != null) return existing
        trackSheetKey?.let { sheetWarms.getOrPut(it) { java.util.concurrent.ConcurrentHashMap.newKeySet<kotlinx.coroutines.Deferred<ResolveAttempt?>>() } += deferred }
        deferred.invokeOnCompletion {
            resolveInFlight.remove(key, deferred)
            sweepFeedingKeys.remove(key)
            trackSheetKey?.let { sheetWarms[it]?.remove(deferred) }
        }
        deferred.start()
        return deferred
    }

    // 2.0-dev2.35: selected-episode priority — while the card is
    // open, every other background warm (other episodes, other
    // combos) is cancelled so the selected race runs at full
    // speed and reports as soon as it returns. List warms resume
    // on dismiss (onSheetDismiss).
    private fun cancelOtherWarms(exceptKey: String) {
        resolveInFlight.entries.filter { it.key != exceptKey }.forEach { it.value.cancel() }
    }

    // 2.0-dev2.35: cached result at open/combo-change — winner
    // tile only, everything else neutral, no fake checking.
    fun setSweepCached(winner: Int?, sizeLabel: String?, download: ResolvedDownload? = null) {
        sweepGen++
        sweepComboKey = null
        sweep = winner?.let { mapOf(it to SweepResult.Done(sizeLabel)) } ?: emptyMap()
        if (winner != null && download != null) retainLink(winner, download)
    }

    // 2.0-dev2.35: race settled — racers that never reported
    // (cancelled by early settle) go neutral instead of pulsing
    // forever.
    fun settleSweep() {
        sweep = sweep.filterValues { it !is SweepResult.Checking }
    }

    // Compare-all crowned a new winner: its tile shows Done
    // with the compared size, other tiles keep their states.
    fun setSweepWinner(winner: Int, sizeLabel: String) {
        sweep = sweep + (winner to SweepResult.Done(sizeLabel))
    }

    fun preResolveRow(row: EpisodeRow) {
        // 2.0-dev2.6 (C+E): runs on the application-lifetime
        // preResolveScope, NOT the state's rememberCoroutineScope
        // (see the scope above resolveCoalesceKey) — navigating
        // away mid-warm no longer kills the resolve. The deferred
        // is LAZY and registered with putIfAbsent: two states
        // warming the same row at once keep exactly one resolve
        // (the loser's block never starts), and the entry is
        // removed only when THIS deferred completes.
        // 2.0-dev2.9: via startWarmResolve (shared warm-starter,
        // 4-permit cap); not tracked for sheet-dismiss cancel.
        // 2.0-dev2.14: a blank quality (the "ask" default) warms
        // at 1080p — a warm keyed "" would never be hit by the
        // confirm, which resolves under the picked one. The key
        // and the resolve use the SAME guarded value.
        val q0 = quality.ifBlank { "1080" }
        startWarmResolve(
            resolveCoalesceKey(title.id, row.number, pullAudio, q0, initialServer, preferSmallerFiles(context), preferDirectDownloads(context), preferSoftDownloads(context), preferLargestFiles(context)),
            trackSheetKey = null,
        ) {
            resolveOnly(
                context, title, row.info.copy(audio = pullAudio),
                q0, serverOverride = initialServer,
                anilistId = row.anilistId, fromMediaIndex = row.fromMediaIndex,
                listServer = if (row.fromMediaIndex) null else fallbackServer,
            )
        }
    }

    // 2.0-dev2.8: SIZE warm for the sheet's CURRENT chips.
    // preResolveRow above warms only the sheet's OPENING choices
    // (Settings defaults); a chip tap changes quality/audio/server
    // and needs a resolve for THAT combo before its size can be
    // shown. Same shape as preResolveRow — same application-
    // lifetime preResolveScope, same shared resolveInFlight
    // putIfAbsent coalescing with resolveCoalesceKey, same
    // resolveOnly call (episode audio copied from the sheet's
    // audio chip, anilistId / fromMediaIndex from the row,
    // listServer only for non-media-index rows) — only the
    // parameters come from the caller instead of the state's
    // defaults. Silent like preResolveRow: a failure changes
    // nothing, the sheet just shows no size.
    // 2.0-dev2.35: feedSweep = this is the SELECTED combo. Only
    // it resets/feeds the sweep (generation-guarded), runs with
    // priority (no permit queue), and cancels other warms. Other
    // combos warm silently behind the permit cap.
    fun warmSizeFor(row: EpisodeRow, quality: String, audio: String, server: Int, feedSweep: Boolean = false, force: Boolean = false): kotlinx.coroutines.Deferred<ResolveAttempt?> {
        if (lastWarmServer != null && lastWarmServer != server) cancelSheetWarms(row)
        lastWarmServer = server
        val key = resolveCoalesceKey(title.id, row.number, audio, quality, server, preferSmallerFiles(context), preferDirectDownloads(context), preferSoftDownloads(context), preferLargestFiles(context))
        if (force) {
            resolveInFlight.remove(key)?.cancel()
            sweepFeedingKeys.remove(key)
        }
        var gen = -1
        if (feedSweep) {
            val combo = "${title.id}|${row.number}|$quality|$audio"
            if (force || combo != retainedCombo) { clearRetained(); retainedCombo = combo }
            retainedQuality = quality
            // Already feeding this exact combo (sheet effect +
            // warmAll both ask) — keep its generation/callbacks.
            // An explicit recheck (force) never coalesces: it
            // cancels the in-flight race and replays the sweep.
            if (!force && key == sweepComboKey && key in sweepFeedingKeys) {
                resolveInFlight[key]?.let { return it }
            }
            sweepComboKey = key
            gen = ++sweepGen
            // Forced pick keeps other tiles' landed results; only
            // Auto (re)starts the full sweep.
            sweep = if (server == 0) raceCandidateNumbers(context, server, quality).associateWith { SweepResult.Checking }
                else sweep + (server to SweepResult.Checking)
            // A silent warm for this combo can't feed the sweep —
            // cancel and restart it as the feeding priority race.
            if (key !in sweepFeedingKeys) resolveInFlight[key]?.cancel()
            cancelOtherWarms(key)
            sweepFeedingKeys += key
        }
        return startWarmResolve(key, trackSheetKey = "${title.id}|${row.number}", priority = feedSweep) {
            resolveOnly(
                context, title, row.info.copy(audio = audioCode(audio)),
                quality, serverOverride = server,
                anilistId = row.anilistId, fromMediaIndex = row.fromMediaIndex,
                listServer = if (row.fromMediaIndex) null else fallbackServer,
                onRacerDone = if (!feedSweep) null else { n: Int, link: ResolvedLink ->
                    if (gen == sweepGen) {
                        sweep = sweep + (n to if (link is ResolvedLink.Failed) SweepResult.Failed
                            else SweepResult.Done(link.sizeLabel()))
                        if (link !is ResolvedLink.Failed) {
                            val offered = link.offeredHeight()
                            retainLink(n, ResolvedDownload(link, n, offered != null && offered < qualityHeight(quality)))
                        }
                    }
                },
                forceFresh = force,
            )
        }
    }

    // 2.0-dev2.34: Compare all — resolve EVERY server forced,
    // in parallel on the warm scope, reporting each real size
    // (null = couldn't fetch). Opt-in from the sheet only.
    // 2.0-dev2.35: sweep-known sizes are shown instantly by the
    // sheet and passed as [known]; only unknown/failed servers
    // are resolved here (forced, in parallel).
    fun compareAll(row: EpisodeRow, quality: String, audio: String, known: Map<Int, String>, onResult: (Int, String?) -> Unit) {
        raceCandidateNumbers(context, 0, quality).filter { it !in known }.forEach { n ->
            preResolveScope.launch {
                val attempt = runCatching {
                    resolveOnly(
                        context, title, row.info.copy(audio = audioCode(audio)),
                        quality, serverOverride = n,
                        anilistId = row.anilistId, fromMediaIndex = row.fromMediaIndex,
                        listServer = if (row.fromMediaIndex) null else fallbackServer,
                    )
                }.getOrNull()
                val link = attempt?.resolved?.link
                val label = if (link == null || link is ResolvedLink.Failed) null
                    else link.sizeLabel() ?: sheetSizeLabelForLink(link, quality, audio)
                if (link != null && link !is ResolvedLink.Failed) {
                    retainLink(n, ResolvedDownload(link, n, attempt.resolved.downgraded))
                    if (label != null && link.sizeLabel() == null) {
                        // keep tile/size consistent with probed label
                        sweep = sweep + (n to SweepResult.Done(label))
                    }
                }
                onResult(n, label)
            }
        }
    }

    // 2.0-dev2.34: first-download Wi-Fi popup gate. Only when
    // the user has never been asked, Wi-Fi-only is on, and
    // they're NOT on Wi-Fi. Continuing flips wifi_only off
    // permanently (their choice, remembered); waiting keeps
    // the gate; either way they're never asked again.
    fun wifiGate(action: () -> Unit) {
        val asked = prefs.getBoolean("wifi_asked", false)
        val wifiOnly = prefs.getBoolean("wifi_only", true)
        if (asked || !wifiOnly || DownloadEngine.isWifiConnected(context)) {
            action()
            return
        }
        pendingWifiAction = action
        showWifiPopup = true
    }

    fun onWifiChoice(continueOnCellular: Boolean) {
        showWifiPopup = false
        prefs.edit().putBoolean("wifi_asked", true)
            .apply { if (continueOnCellular) putBoolean("wifi_only", false) }
            .apply()
        val action = pendingWifiAction
        pendingWifiAction = null
        action?.invoke()
    }

    fun onWifiCancel() {
        showWifiPopup = false
        pendingWifiAction = null
    }

    // 2.0-dev2.9: warm ALL sheet combos on open — 4 qualities x
    // Sub/Dub at the sheet's server — so a chip tap hits
    // ResolveCache (or an in-flight warm it just awaits) instead
    // of starting a fresh multi-second race. Ordered
    // most-likely-first: the opening combo, then the same audio's
    // other qualities, then the other audio — warms run 4 at a
    // time in start order, so the likeliest next taps land first.
    // Silent like preResolveRow: a failure changes nothing, the
    // sheet just shows no size for that combo.
    fun warmAllSheetCombos(row: EpisodeRow) {
        val q0 = quality.ifBlank { "1080" }
        val a0 = initialAudio.takeIf { it == "Sub" || it == "Dub" } ?: "Sub"
        // Warm order after the selected combo: same audio
        // 720/480/360/1080 (selected excluded), then the other
        // audio in the same 720/480/360/1080 order.
        val qualities = listOf("720", "480", "360", "1080")
        val otherAudio = if (a0 == "Sub") "Dub" else "Sub"
        val others = buildList {
            qualities.filter { it != q0 }.forEach { add(it to a0) }
            qualities.forEach { add(it to otherAudio) }
        }
        // 2.0-dev2.35: selected combo FIRST and alone (priority,
        // sweep-feeding); the other combos warm silently only
        // after it settles, so they never tax the size the user
        // is waiting for. Cached opening combo: show Ready and
        // warm the rest right away.
        val cached = ResolveCache.lookup(context, title.id, row.number, a0, q0, initialServer, null, preferSmallerFiles(context), preferDirectDownloads(context), preferSoftDownloads(context), preferLargestFiles(context))
        if (cached != null) {
            setSweepCached(cached.serverNumber, cached.link.sizeLabel())
            others.forEach { (q, a) -> warmSizeFor(row, q, a, initialServer) }
            return
        }
        val selected = warmSizeFor(row, q0, a0, initialServer, feedSweep = true)
        preResolveScope.launch {
            runCatching { selected.await() }
            if (confirmRow?.number == row.number) {
                others.forEach { (q, a) -> warmSizeFor(row, q, a, initialServer) }
            }
        }
    }

    // 2.0-dev2.35: dismiss — cancel sheet warms, kill stale sweep
    // callbacks, and resume the list warms the card pre-empted.
    fun onSheetDismiss(row: EpisodeRow) {
        cancelSheetWarms(row)
        clearRetained()
        sweepGen++
        onConfirmDismiss()
        rows?.let { preResolveRows(it) }
    }

    // 2.0-dev2.9: cancel this episode's still-pending sheet warms
    // (queued behind the permit cap or mid-race) when the sheet is
    // dismissed — they were only warming sizes for a sheet that is
    // gone. Completed warms are no-ops here. A confirm never goes
    // through this path (onConfirm pulls directly), and a
    // cancelled warm's cache entry simply never lands, so the next
    // open warms fresh.
    fun cancelSheetWarms(row: EpisodeRow) {
        sheetWarms.remove("${title.id}|${row.number}")?.toList()?.forEach { it.cancel() }
    }

    // 2.0-dev2.5 Defect 5 tax 3d — pre-resolve EARLIER: when the
    // list loads (called from the holder's onLoaded effect, not
    // sheet-open), warm the first few visible rows with the current
    // defaults, so the likeliest taps are already cached. Bounded
    // to 6 rows (2.0-dev2.9: was 3 — warms now share the 4-permit
    // cap, so the extra rows queue instead of stampeding); a cached
    // row returns instantly from resolveOnly, so re-warms on reload
    // are near-free. A changed sheet chip still misses the cache
    // and resolves fresh.
    fun preResolveRows(rows: List<EpisodeRow>) {
        rows.take(6).forEach { preResolveRow(it) }
    }

    // 2.0-dev1.7: multi-select batch — every selected episode with
    // the Settings-default quality/audio/server, one toast at the
    // end, then the selection clears. Single-episode download is
    // the acceptance bar for this build; the batch is wired and
    // its phone testing comes later.
    // dev2.41: batch sheet. No server forcing — per-episode Auto.
    fun jobForRowAudio(number: Int, audioLabel: String): DownloadJob? =
        jobs.firstOrNull {
            it.animeTitle == title.title && it.episodeNumber == number &&
                it.audio.equals(audioLabel, ignoreCase = true) &&
                it.state != JobState.CANCELLED && it.state != JobState.FAILED
        }

    fun openBatch() {
        val chosen = rows?.filter { selected.contains(it.number) }?.distinctBy { it.number } ?: return
        if (chosen.isEmpty()) return
        batchRows = chosen
    }

    fun dismissBatch() {
        batchGen++
        batchRows = null
        batchChecks = emptyMap()
    }

    fun startBatchChecks(q: String, a: String) {
        val chosen = batchRows ?: return
        val gen = ++batchGen
        if (q.isBlank() || (a != "Sub" && a != "Dub")) { batchChecks = emptyMap(); return }
        val seed = mutableMapOf<Int, BatchCheck>()
        val toCheck = mutableListOf<EpisodeRow>()
        for (row in chosen) {
            val job = jobForRowAudio(row.number, a)
            val cached = if (job == null) ResolveCache.lookup(context, title.id, row.number, audioCode(a), q, 0, null, preferSmallerFiles(context), preferDirectDownloads(context), preferSoftDownloads(context), preferLargestFiles(context)) else null
            when {
                job != null -> seed[row.number] = BatchCheck.Skipped(
                    when (job.state) {
                        JobState.COMPLETED -> "Downloaded"
                        JobState.QUEUED -> "Queued"
                        JobState.PAUSED -> "Paused"
                        else -> "Downloading"
                    },
                )
                cached != null && cached.link.sizeLabel() != null ->
                    seed[row.number] = BatchCheck.Known(cached.link.sizeLabel()!!, cached.link.sizeBytes(), cached.serverNumber)
                else -> { seed[row.number] = BatchCheck.Checking; toCheck += row }
            }
        }
        batchChecks = seed
        // Parallel checks, bounded by the existing 4-permit warm
        // semaphore; each is a full Auto race, coalesced + cached
        // so confirm enqueues from cache.
        for (row in toCheck) {
            val deferred = warmSizeFor(row, q, a, 0, feedSweep = false)
            preResolveScope.launch {
                val attempt = runCatching { deferred.await() }.getOrNull()
                if (gen != batchGen) return@launch
                val link = attempt?.resolved?.link
                val check = if (link == null || link is ResolvedLink.Failed) BatchCheck.Unknown
                    else {
                        val label = link.sizeLabel() ?: sheetSizeLabelForLink(link, q, a)
                        if (label == null) BatchCheck.Unknown
                        else BatchCheck.Known(label, link.sizeBytes() ?: sizeLabelMb(label)?.let { (it * 1024 * 1024).toLong() }, attempt.resolved.serverNumber)
                    }
                if (gen == batchGen) batchChecks = batchChecks + (row.number to check)
            }
        }
    }

    fun confirmBatch(q: String, a: String) {
        val chosen = batchRows ?: return
        batchGen++
        batchRows = null
        batchChecks = emptyMap()
        wifiGate { downloadSelectedNow(q, a, chosen) }
    }

    private fun downloadSelectedNow(q: String, a: String, chosenIn: List<EpisodeRow>) {
        // Skip already-downloaded/active at confirm too (backstop).
        val chosen = chosenIn.distinctBy { it.number }.filter { jobForRowAudio(it.number, a) == null }
        val skipped = chosenIn.size - chosen.size
        // App-lifetime scope: leaving the screen / dismissing the
        // sheet never abandons un-enqueued episodes.
        preResolveScope.launch {
            var ok = 0
            var firstError: String? = null
            var downgraded = 0
            var downgradedQuality: Int? = null
            val failed = mutableSetOf<Int>()
            for ((index, row) in chosen.withIndex()) {
                val outcome = runCatching {
                    runPull(
                        row.info.copy(audio = audioCode(a)), row.anilistId, row.fromMediaIndex,
                        if (row.fromMediaIndex) null else fallbackServer,
                        q, 0, wifiOverride = false, notifyDowngrade = false,
                    )
                }.getOrElse { e ->
                    DownloadLogs.log("RESOLVE", "batch ep ${row.number} exception ${e.javaClass.simpleName}: ${e.message ?: ""}")
                    ResolveOutcome.Error("Episode ${row.number} couldn't be fetched — tap to retry.")
                }
                when (outcome) {
                    is ResolveOutcome.Enqueued -> {
                        ok++
                        if (outcome.downgraded) {
                            downgraded++
                            if (downgradedQuality == null) downgradedQuality = outcome.actualQuality
                        }
                    }
                    is ResolveOutcome.Error -> {
                        failed += row.number
                        if (firstError == null) firstError = outcome.message
                    }
                    ResolveOutcome.NeedsClearance -> {
                        // Resume the tail after clearance instead of
                        // silently dropping it.
                        pendingBatch = Triple(chosen.drop(index + 1), q, a)
                        break
                    }
                }
            }
            // Keep failed episodes selected for one-tap retry.
            selected = failed
            if (ok > 0) notifyDownloadStarted(
                "Downloading $ok episode${if (ok == 1) "" else "s"}" +
                    if (skipped > 0) " · $skipped already on device" else "",
            )
            else if (firstError != null) showToast(context, firstError)
            else if (skipped > 0) showToast(context, "Already on device")
            if (downgraded > 0) showToast(context, downgradeMessage(downgradedQuality))
        }
    }

    fun toggleSelect(number: Int) {
        selected = if (selected.contains(number)) selected - number else selected + number
    }

    // 2.0-dev1.7: NO instant download. A tap opens the confirm
    // sheet; while a selection is active it toggles instead. Rows
    // with a live job (or mid-resolve) have nothing to pull.
    fun onRowTap(row: EpisodeRow) {
        if (selected.isNotEmpty()) { toggleSelect(row.number); return }
        if (jobForRow(jobs, title.title, row) != null || resolving.contains(row.number)) return
        confirmRow = row
    }

    fun onRowLongPress(row: EpisodeRow) { toggleSelect(row.number) }

    fun retry() { reloadKey += 1 }

    // 2.0-dev1.3: the previous clearance evidently did not work (or
    // the server voided it), so drop it before retrying — the
    // reload re-solves fresh instead of trusting a dead session.
    fun retryAfterClearingClearance() { CloudflareClearance.clearStored(context); reloadKey += 1 }

    fun clearSelection() { selected = emptySet() }

    fun setRange(index: Int) { rangeIndex = index }

    fun setView(view: String) { episodeView = view; prefs.edit().putString("episode_view", view).apply() }

    // 2.0-dev1.6: retry the pull that hit the check, now that a
    // session is stored — the reload above is for the section;
    // this retry is for the tap itself. If it needs the check
    // AGAIN, leave it: the user re-taps Pull. Never loop the dialog.
    fun onClearanceDone() {
        showClearanceDialog = false
        reloadKey += 1
        val retry = pendingPull
        pendingPull = null
        if (retry != null) {
            scope.launch {
                // 2.0-dev2.18: same honest feedback as pull() —
                // "queued" only after the retry actually enqueues
                // a job; the interim toast only says we're looking.
                showToast(context, "Finding the file…")
                val outcome = runPull(
                    retry.episode, retry.anilistId, retry.fromMediaIndex,
                    retry.listServer, retry.quality, retry.serverOverride,
                    retry.wifiOverride, showDialogOnClearance = false,
                )
                when (outcome) {
                    is ResolveOutcome.Enqueued -> notifyDownloadStarted("Download queued — Episode ${retry.episode.number}")
                    is ResolveOutcome.Error -> showToast(context, outcome.message)
                    ResolveOutcome.NeedsClearance -> Unit
                }
            }
        }
        pendingBatch?.let { (tail, q, a) ->
            pendingBatch = null
            if (tail.isNotEmpty()) downloadSelectedNow(q, a, tail)
        }
    }

    fun onClearanceCancel() { showClearanceDialog = false; pendingPull = null; pendingBatch = null }

    fun onConfirmDismiss() { confirmRow = null }

    fun onConfirm(q: String, a: String, s: Int) {
        val row = confirmRow ?: return
        confirmRow = null
        // Snapshot the displayed winner: forced retained always;
        // Auto only mid-check (settled = normal cache path).
        val snapshot = if (s != 0) freshRetained(s)
            else if (sweep.values.any { it is SweepResult.Checking }) sweepBest() else null
        if (snapshot != null) { sweepGen++; cancelSheetWarms(row) }
        pull(row, qualityOverride = q, audioOverride = a, serverChoiceOverride = s, preResolved = snapshot)
        clearRetained()
    }
}

@Composable
private fun rememberEpisodeListState(
    title: ApiTitle,
    quality: String,
    audioFilter: String?,
    onLoaded: ((List<EpisodeInfo>) -> Unit)? = null,
    serverOverride: Int? = null, // null = Settings default; 0 = Auto (sheet only)
    externalReloadKey: Int = 0, // sheet bumps this after its own check dialog
    onListMeta: ((anilistId: Long?, fromMediaIndex: Boolean, listServer: Int?) -> Unit)? = null,
    onDownloadStarted: ((String) -> Unit)? = null, // 2.0-dev2.5 Defect 6: snackbar host callback, threaded into the state
): EpisodeListState {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE)
    val scope = rememberCoroutineScope()
    // 2.0-dev1.4: let the poster flight land BEFORE creating a
    // WebView. The first WebView init in a process is slow on the
    // main thread, and it used to run mid-transition — that is why
    // the flyout sometimes didn't play on the first tap (dev1.3
    // regression). The episode load starts right after landing.
    val transitionMs = LocalTransitionDurationMs.current
    val state = remember(title.id) { EpisodeListState(context, prefs, scope, transitionMs, title) }
    // Live params (see the class comment) — refreshed every
    // recomposition; the loaded-list state above survives them.
    state.title = title
    state.quality = quality
    state.audioFilter = audioFilter
    state.serverOverride = serverOverride
    state.onLoaded = onLoaded
    state.onListMeta = onListMeta
    // Pull audio for media-index rows (which have no per-episode
    // audio): the sheet toggle when set, else the Settings language.
    state.pullAudio = audioCode(audioFilter ?: (prefs.getString("language", "Sub") ?: "Sub"))
    // 2.0-dev2.14: "ask" language → no audio pre-selected in the
    // confirm sheet (""), so the user picks Sub or Dub there.
    // pullAudio still falls back to "jpn" above (audioCode("ask")
    // = "jpn") — the list needs SOME audio to load; the confirm
    // applies the chosen one at pull time.
    state.initialAudio = (audioFilter ?: (prefs.getString("language", "Sub") ?: "Sub")).takeIf { it != "ask" } ?: ""
    state.initialServer = serverOverride ?: preferredServerNumber(context)
    state.onDownloadStarted = onDownloadStarted
    val jobs by DownloadEngine.jobs.collectAsState()
    state.jobs = jobs
    // Unified rows. Media-index rows are synthetic EpisodeInfos
    // (see EpisodeRow); fallback rows keep the real EpisodeInfo
    // from the server that served the list. Audio filter applies
    // to fallback rows when it matches something, otherwise the
    // full list (never hide episodes on a guess). Media rows have
    // one audio — the pull audio — so filtering can't apply.
    val mediaLoaded = state.mediaResult as? MediaIndexResult.Loaded
    val fallbackLoaded = state.fallbackResult as? EpisodeResult.Loaded
    // 2.0-dev1.7: AniList count fallback (see the load block below).
    val anilistCount = state.anilistResult as? AniListCount.Count
    // 2.0-dev1.9: MEMOIZED. This used to be a plain val re-run on
    // every EpisodeList recomposition — and jobs progress ticks
    // (collectAsState above) recompose this holder constantly,
    // so a 1,180-row list was re-mapped + re-distinctBy'd on every
    // download-progress tick, then the whole Column recomposed.
    // Now it only recomputes when a list source actually lands.
    val rows: List<EpisodeRow>? = remember(state.mediaResult, state.fallbackResult, state.anilistResult, audioFilter, state.pullAudio, state.mediaAnilistId) {
    val base: List<EpisodeRow>? = when {
        mediaLoaded != null -> mediaLoaded.episodes.map { me ->
            EpisodeRow(
                number = me.number, title = me.title, duration = me.duration,
                audio = state.pullAudio, still = me.still, fromMediaIndex = true,
                anilistId = mediaLoaded.anilistId,
                info = EpisodeInfo(me.number, me.title, me.duration, state.pullAudio, fansub = null, episodeSession = "", animeSession = ""),
            )
        }
        fallbackLoaded != null && fallbackLoaded.episodes.isNotEmpty() -> {
            val filterCode = audioFilter?.let { audioCode(it) }
            val eps = if (filterCode == null) fallbackLoaded.episodes
                else fallbackLoaded.episodes.filter { it.audio.equals(filterCode, ignoreCase = true) }.takeIf { it.isNotEmpty() } ?: fallbackLoaded.episodes
            eps.map { ep ->
                EpisodeRow(
                    number = ep.number, title = ep.title, duration = ep.duration,
                    audio = ep.audio, still = null, fromMediaIndex = false,
                    // 2.0-dev1.8: the kept media-index id rides on
                    // server rows too, so downloads resolve by a
                    // real AniList id whenever the index matched.
                    anilistId = state.mediaAnilistId, info = ep,
                )
            }
        }
        // 2.0-dev1.7: bare numbered rows from the AniList count —
        // no titles, durations or stills. fromMediaIndex = true so
        // downloads resolve by episode number through the existing
        // decoupled path (synthetic EpisodeInfo, empty sessions).
        anilistCount != null -> (1..anilistCount.aired).map { n ->
            EpisodeRow(
                number = n, title = null, duration = null,
                audio = state.pullAudio, still = null, fromMediaIndex = true,
                anilistId = anilistCount.anilistId,
                info = EpisodeInfo(n, null, null, state.pullAudio, fansub = null, episodeSession = "", animeSession = ""),
            )
        }
        else -> null
    }
    // 2.0-dev2.1: GAP PADDING — a server list can be shorter than
    // the show (Nino 2's lib.eps lists only the episodes actually
    // present). A missing number must never read as "episode
    // doesn't exist": when the AniList count has landed and says
    // more episodes aired than the winning list holds, the missing
    // numbers are appended as bare rows (same shape as the count
    // rows above), so they resolve by number through the decoupled
    // path and fail over to the next server. No count landed = no
    // padding (exactly the old behavior). Sanity cap: an aired
    // count past 3000 is not trusted for padding.
    val padded = if (base != null && anilistCount != null && anilistCount.aired in 1..3000) {
        val have = base.map { it.number }.toSet()
        val missing = (1..anilistCount.aired).filter { it !in have }
        if (missing.isEmpty()) base
        else base + missing.map { n ->
            EpisodeRow(
                number = n, title = null, duration = null,
                audio = state.pullAudio, still = null, fromMediaIndex = true,
                anilistId = anilistCount.anilistId,
                info = EpisodeInfo(n, null, null, state.pullAudio, fansub = null, episodeSession = "", animeSession = ""),
            )
        }
    } else base
    padded?.distinctBy { it.number }?.sortedBy { it.number }
    }
    state.rows = rows
    // 2.0-dev1.9: shonenX-style range grouping (see EpisodeRange.kt).
    // 2.0-dev2.5: the DEFAULT is 1–100, not All — JS, 2026-11-11,
    // reversing the dev1.9 All default. Applied once, when ranges
    // first land for this title: a later explicit pick (including
    // All) is never overridden, and reloads keep the current range.
    // Ranges only exist past 100 episodes; the index is clamped
    // because a reload can land a shorter list. The selection is
    // NOT reset on range change — batch download filters the FULL
    // rows list, so episodes picked in one range still download
    // after switching ranges. The auto-scroll-to-last-downloaded
    // effect still switches ranges when its target sits outside
    // 1–100.
    val ranges = remember(rows) { rows?.let { episodeRanges(it.map { r -> r.number }) } ?: emptyList() }
    state.ranges = ranges
    if (!state.rangeDefaultApplied && ranges.size > 1) {
        state.rangeIndex = 1
        state.rangeDefaultApplied = true
    }
    state.safeRangeIndex = state.rangeIndex.coerceIn(0, (ranges.size - 1).coerceAtLeast(0))
    val activeRange = ranges.getOrNull(state.safeRangeIndex)
    val visibleRows = remember(rows, activeRange) {
        when {
            rows == null -> null
            activeRange == null || activeRange.min == null -> rows
            else -> rows.filter { it.number in activeRange.min..activeRange.max!! }
        }
    }
    state.visibleRows = visibleRows
    // 2.0-dev1.8: rows-first display. The note names the list's
    // origin (none for metadata, "Server N" for a server list,
    // the honest caveat for bare count rows).
    state.rowsNote = when {
        mediaLoaded != null -> null
        fallbackLoaded != null -> state.fallbackServer?.let { "Server $it · List from a download server, not the metadata index." }
            ?: "List from a download server, not the metadata index."
        anilistCount != null -> "Titles and stills aren't available for this title — showing episode numbers."
        else -> null
    }
    state.rowsIncomplete = (state.fallbackResult as? EpisodeResult.Loaded)?.incomplete ?: false
    // 2.0-dev1.8: the list is a RACE — media-index, JustAnime
    // direct and the AniList count fire at once (see the load
    // block below). No clearance runs before a server is actually
    // tried, and a failed index load is an honest error with
    // Retry once the race + phase 2 both come up empty.
    LaunchedEffect(title.id, state.reloadKey, externalReloadKey) {
        state.mediaResult = null
        state.fallbackResult = null
        state.fallbackServer = null
        state.mediaAnilistId = null
        state.anilistResult = null
        state.resolvingServer = emptyMap()
        state.selected = emptySet()
        state.confirmRow = null
        state.rowErrors = emptyMap()
        state.showClearanceDialog = false
        state.pendingPull = null
        kotlinx.coroutines.delay(transitionMs.toLong() + 100L)
        // 2.0-dev1.5: register the app context for Cronet before
        // the first server-3 call (MainActivity does this too —
        // this is the belt-and-braces copy, in case the detail
        // opens before onCreate's registration somehow runs).
        CronetHttp.setContext(context)
        // 2.0-dev1.8: RACE, don't chain. Media-index, JustAnime
        // direct (server 2 — the fastest rich list, ~2s measured)
        // and the AniList count fire AT THE SAME TIME inside one
        // 20s budget, each with its own 8s timeout. Each branch
        // writes its state the moment it lands, so the first
        // usable rows show immediately and a richer result
        // upgrades them in place (rows prefer media-index, then
        // server, then count). A failed/timed-out branch writes
        // nothing — no error flash while a sibling is still
        // racing; the terminal error is decided after the race.
        // AniList is last-resort count only, in parallel — never
        // after two sequential caps.
        kotlinx.coroutines.withTimeoutOrNull(EPISODE_RACE_TIMEOUT_MS) {
            kotlinx.coroutines.coroutineScope {
                // A: media-index (rich list).
                launch {
                    val r = kotlinx.coroutines.withTimeoutOrNull(EPISODE_SOURCE_TIMEOUT_MS) {
                        try {
                            MediaIndex.loadEpisodes(context, title)
                        } catch (e: Exception) {
                            MediaIndexResult.Failed(e.message ?: "Couldn't load the episode list — tap Retry.")
                        }
                    }
                    when (r) {
                        is MediaIndexResult.Loaded -> state.mediaResult = r
                        is MediaIndexResult.NotFound -> {
                            state.mediaResult = r
                            // Keep the matched id even though the
                            // episodes file is missing — it is the
                            // true AniList id for the download path.
                            r.anilistId?.let { state.mediaAnilistId = it }
                        }
                        else -> Unit
                    }
                }
                // B: JustAnime direct (rich list, server 2). It
                // searches by title itself; no clearance involved.
                launch {
                    val src = ServerRegistry.build(2, null, null)
                    val r = if (src == null) null else kotlinx.coroutines.withTimeoutOrNull(EPISODE_SOURCE_TIMEOUT_MS) {
                        try {
                            MultiSourceResolver.loadEpisodesWithFailover(listOf(src), title)
                        } catch (e: Exception) {
                            EpisodeResult.Failed(friendlyEpisodeListError(e))
                        }
                    }
                    if (r is EpisodeResult.Loaded && r.episodes.isNotEmpty() && state.fallbackResult == null) {
                        state.fallbackResult = r
                        state.fallbackServer = 2
                    }
                }
                // C: AniList count (bare numbered skeleton).
                launch {
                    val r = kotlinx.coroutines.withTimeoutOrNull(EPISODE_SOURCE_TIMEOUT_MS) {
                        try {
                            AniList.episodeCount(context, title)
                        } catch (e: Exception) {
                            AniListCount.Failed(e.message ?: "Couldn't load the episode list — tap Retry.")
                        }
                    }
                    if (r is AniListCount.Count) state.anilistResult = r
                }
            }
        }
        // Race over. If no RICH list landed, phase 2 runs the full
        // server chain (lazy clearance inside) in its own bound —
        // while the UI already shows bare count rows when the
        // count landed, or skeletons when nothing did. A rich
        // phase-2 list upgrades the display automatically (rows
        // prefer server over count).
        val richLanded = state.mediaResult is MediaIndexResult.Loaded ||
            (state.fallbackResult as? EpisodeResult.Loaded)?.episodes.isNullOrEmpty() == false
        if (!richLanded) {
            if (state.mediaResult == null) {
                // Enter the fallback display branch (skeletons
                // until phase 2 answers); the kept id rides along
                // when the index matched but its file was missing.
                state.mediaResult = MediaIndexResult.NotFound(state.mediaAnilistId)
            }
            val effectivePreferred = state.serverOverride ?: preferredServerNumber(context)
            val phase2 = try {
                kotlinx.coroutines.withTimeoutOrNull(EPISODE_FALLBACK_TIMEOUT_MS) {
                    loadFallbackEpisodes(context, title, effectivePreferred, { state.showClearanceDialog = true }, state.mediaAnilistId)
                }
            } catch (e: Exception) {
                null
            } ?: (EpisodeResult.Failed("Episode list timed out — tap Retry.") to null)
            // Only take phase 2's list when the race didn't already
            // land one — first rich list wins.
            if ((state.fallbackResult as? EpisodeResult.Loaded)?.episodes.isNullOrEmpty() == true) {
                state.fallbackResult = phase2.first
                state.fallbackServer = phase2.second
            }
        }
    }
    LaunchedEffect(state.mediaResult, state.fallbackResult, state.anilistResult, audioFilter, state.pullAudio) {
        val eps = rows ?: return@LaunchedEffect
        state.onLoaded?.invoke(eps.map { it.info })
        // 2.0-dev2.5 Defect 5 tax 3d: the list just loaded — warm
        // the first visible rows now, while the user is still
        // browsing, not when the confirm sheet opens.
        state.preResolveRows(visibleRows?.take(6) ?: emptyList())
        // Bare rows carry the AniList id too, so the season loop
        // resolves them by number like media-index rows. The kept
        // media-index id (index matched, file missing) counts the
        // same way for server-served rows.
        val bareAnilistId = anilistCount?.anilistId
        val knownAnilistId = mediaLoaded?.anilistId ?: state.mediaAnilistId ?: bareAnilistId
        state.onListMeta?.invoke(knownAnilistId, mediaLoaded != null || knownAnilistId != null, state.fallbackServer)
    }
    return state
}

// 2.0-dev1.9: PLAIN LazyListScope emission (NOT @Composable) —
// called from inside the caller's LazyColumn { } content, which
// is not a @Composable context. All @Composable work lives in
// rememberEpisodeListState / EpisodeListDialogs; this only calls
// item { } / items(...) on the scope, whose content lambdas ARE
// @Composable contexts, plus the (also plain) EpisodeRowsSection.
// The rows are items() of the CALLER's scrolling list (detail
// LazyColumn / sheet LazyColumn), so a 1,180-episode list only
// composes its viewport rows. The old version rendered every row
// in one Column inside a single LazyColumn item: that was the One
// Piece lag (see EpisodeRange.kt for the shonenX comparison).
private fun LazyListScope.EpisodeList(state: EpisodeListState) {
    val rows = state.rows
    val title = state.title
    val mediaFailed = state.mediaResult as? MediaIndexResult.Failed
    // 2.0-dev1.8: rows-first display. The race can land a server
    // list or the AniList count while the index is still pending,
    // so rows render whenever they exist, whatever mediaResult
    // is — the old mediaResult-keyed branches would blank the
    // section in that window. Skeletons only while nothing has
    // landed; every path still ends in rows, an honest error, or
    // the check dialog.
    when {
        rows != null -> EpisodeRowsSection(
            title = title, rows = state.visibleRows ?: rows, jobs = state.jobs, note = state.rowsNote,
            ranges = state.ranges, rangeIndex = state.safeRangeIndex, onRangeChange = { state.setRange(it) },
            episodeView = state.episodeView, incomplete = state.rowsIncomplete,
            onViewChange = { state.setView(it) },
            resolving = state.resolving, resolvingServer = state.resolvingServer, rowErrors = state.rowErrors,
            selected = state.selected, onRowTap = { state.onRowTap(it) }, onRowLongPress = { state.onRowLongPress(it) },
            onDownloadSelected = { state.openBatch() }, onClearSelection = { state.clearSelection() },
        )
        state.mediaResult == null -> item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) {
                    Box(modifier = Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(12.dp)).background(Card))
                }
            }
        }
        state.mediaResult is MediaIndexResult.NotFound -> {
            // No rows yet. While phase 2 hasn't answered
            // (fallbackResult == null), skeletons — the count
            // already ran in the race, so there is no second
            // AniList wait here. Once phase 2 answers, the
            // pending / failed / empty states below apply.
            if (state.fallbackResult == null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(3) {
                            Box(modifier = Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(12.dp)).background(Card))
                        }
                    }
                }
            } else when (val f = state.fallbackResult) {
            null -> item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) {
                        Box(modifier = Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(12.dp)).background(Card))
                    }
                }
            }
            EpisodeResult.SourcePending -> item { Column {
                Text(
                    "Episode list unavailable — the connection is still pending. Episodes will load once it lands; nothing is faked here.",
                    color = Muted, fontSize = 13.sp, lineHeight = 19.sp,
                )
                Spacer(Modifier.height(8.dp))
                // 2.0-dev1.4: pending used to be a dead end (no Retry).
                // It re-attempts the whole chain — index, then servers.
                RetryPill { state.retry() }
            } }
            is EpisodeResult.Failed -> item { Column {
                Text(f.message, color = Color(0xFFFF3B30), fontSize = 13.sp, lineHeight = 19.sp)
                Spacer(Modifier.height(8.dp))
                // 2.0-dev1.3: the previous clearance evidently did
                // not work (or the server voided it), so drop it
                // before retrying — the reload re-solves fresh
                // instead of trusting a dead session again.
                RetryPill { state.retryAfterClearingClearance() }
            } }
            is EpisodeResult.Loaded -> {
                // Empty server list (a non-empty one means rows
                // exist and the first branch wins): render the
                // section with no rows, as before.
                EpisodeRowsSection(
                    title = title, rows = state.visibleRows ?: emptyList(), jobs = state.jobs, note = state.rowsNote,
                    ranges = state.ranges, rangeIndex = state.safeRangeIndex, onRangeChange = { state.setRange(it) },
                    episodeView = state.episodeView, incomplete = f.incomplete,
                    onViewChange = { state.setView(it) },
                    resolving = state.resolving, resolvingServer = state.resolvingServer, rowErrors = state.rowErrors,
                    selected = state.selected, onRowTap = { state.onRowTap(it) }, onRowLongPress = { state.onRowLongPress(it) },
                    onDownloadSelected = { state.openBatch() }, onClearSelection = { state.clearSelection() },
                )
            }
            }
        }
        mediaFailed != null -> item { Column {
            Text(mediaFailed.message, color = Color(0xFFFF3B30), fontSize = 13.sp, lineHeight = 19.sp)
            Spacer(Modifier.height(8.dp))
            RetryPill { state.retry() }
        } }
    }
}

// The two @Composable overlays the old EpisodeList rendered at
// its own tail — the clearance WebView dialog and the per-episode
// confirm sheet. They cannot live in the plain emitter above, so
// callers render this after their LazyColumn, in @Composable
// context. Pre-selections are this list's current choices: the
// Settings prefs in detail (quality param / language pref /
// preferred_server), the DownloadSheet's own chips inside the
// sheet (quality / audioFilter / serverOverride params). Confirm
// pulls with the sheet's choices; dismiss pulls nothing.
@Composable
private fun EpisodeListDialogs(state: EpisodeListState) {
    // 2.0-dev2.34: first-download Wi-Fi popup (see wifiGate).
    if (state.showWifiPopup) {
        Dialog(onDismissRequest = { state.onWifiCancel() }) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Card).padding(20.dp),
            ) {
                Text("You're not on Wi-Fi", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Downloads are set to Wi-Fi only. Continue on mobile data instead? Anipull will remember your choice — you can change it anytime in Settings → Downloads.",
                    color = Muted, fontSize = 13.sp, lineHeight = 19.sp,
                )
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp)).background(Pink)
                        .clickable { state.onWifiChoice(continueOnCellular = true) }.padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Continue on mobile data", color = OnAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp)).border(1.dp, Pink, RoundedCornerShape(999.dp))
                        .clickable { state.onWifiChoice(continueOnCellular = false) }.padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Wait for Wi-Fi", color = Pink, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp))
                        .clickable { state.onWifiCancel() }.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Cancel", color = Muted, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
    // 2.0-dev1.3: the check needed a human tap — show the page
    // itself once so the user can tap the checkbox, then Done.
    if (state.showClearanceDialog) {
        ClearanceWebViewDialog(
            // 2.0-dev1.4: the dialog itself verifies the check
            // passed and persists the session before calling Done
            // — Done now always means "reload with a working
            // session", never a blind harvest.
            onDone = { state.onClearanceDone() },
            onCancel = { state.onClearanceCancel() },
        )
    }
    // 2.0-dev1.7: the per-episode confirm sheet.
    state.confirmRow?.let { row ->
        // 2.0-dev2.3: pre-resolve when the sheet opens, so the link
        // is already cached by the time the user taps Download.
        androidx.compose.runtime.LaunchedEffect(row) {
            // 2.0-dev2.35: selected combo races first with
            // priority + sweep feed; other combos warm after.
            state.warmAllSheetCombos(row)
        }
        EpisodeDownloadSheet(
            row = row, title = state.title,
            // 2.0-dev2.14: "ask" quality/language → the sheet opens
            // with no chip selected (""), so the user picks there.
            // state.quality is already the 1080 fallback for
            // warming; only the SHEET's initial value is blanked.
            initialQuality = if (state.prefs.getString("quality", "1080p") == "ask") "" else state.quality,
            initialAudio = if (state.prefs.getString("language", "Sub") == "ask") "" else state.initialAudio,
            initialServer = state.initialServer,
            onDismiss = { state.onSheetDismiss(row) },
            onConfirm = { q, a, s -> state.onConfirm(q, a, s) },
            onWarmSize = { q, a, s, force -> state.warmSizeFor(row, q, a, s, feedSweep = true, force = force) },
            sweep = state.sweep,
            onSweepCached = { w, label, dl -> state.setSweepCached(w, label, dl) },
            onSweepSettled = { state.settleSweep() },
            onSweepWinner = { w, label -> state.setSweepWinner(w, label) },
            onCompareAll = { q, a, known, cb -> state.compareAll(row, q, a, known, cb) },
            retainedLinks = state.retainedLinks,
            sweepBest = state.sweepBest(),
        )
    }
    state.batchRows?.let { batch ->
        BatchDownloadSheet(
            rows = batch,
            title = state.title,
            initialQuality = if (state.prefs.getString("quality", "1080p") == "ask") "" else state.quality.ifBlank { "1080" },
            initialAudio = if (state.prefs.getString("language", "Sub") == "ask") "" else state.initialAudio,
            checks = state.batchChecks,
            onStartChecks = { q, a -> state.startBatchChecks(q, a) },
            onDismiss = { state.dismissBatch() },
            onConfirm = { q, a -> state.confirmBatch(q, a) },
        )
    }
}

// ---- 2.0-dev1.6: episode rows (list + grid) --------------------------
// One renderer for the metadata-index list and the server fallback
// list — same rows, same Pull behaviour, only the header note
// differs (none for the index, "Server N" for a server list).
private fun jobForRow(jobs: List<DownloadJob>, animeTitle: String, row: EpisodeRow): DownloadJob? {
    // Match the exact audio variant: Sub and Dub of one episode are
    // separate jobs (engine ids include the audio code), so number
    // alone would conflate them.
    // 2.0-dev2.2: terminal jobs do NOT stick to the row. A CANCELLED
    // job used to leave the row permanently on "Cancelled" with no
    // way back — tapping did nothing (onRowTap early-returns on any
    // job). FAILED was stuck the same way once the engine's single
    // auto-retry was spent: its only retry was that auto-retry, so
    // the row sat on "Failed" with no manual path. Both now release
    // the row to the idle "Pull ↓" state; tapping Pull fresh-resolves
    // and enqueue() replaces the stale record (its HLS link may
    // already be expired) with a fresh job. QUEUED / DOWNLOADING /
    // PAUSED / COMPLETED still attach to the row as before.
    val jobAudio = if (row.audio.equals("eng", ignoreCase = true)) "Dub" else "Sub"
    return jobs.firstOrNull {
        it.animeTitle == animeTitle && it.episodeNumber == row.number && it.audio.equals(jobAudio, ignoreCase = true) &&
            it.state != JobState.CANCELLED && it.state != JobState.FAILED
    }
}

private fun jobStateText(job: DownloadJob, completedSize: String? = null): String = when (job.state) {
    // 2.0-dev2.6: a completed episode shows its real file size
    // ("Downloaded · 240 MB") when the caller could read it;
    // null -> plain "Downloaded", never an invented size.
    JobState.COMPLETED -> if (completedSize != null) "Downloaded · $completedSize" else "Downloaded"
    // 2.0-dev2.5: same indeterminate rule as DownloadJobRow —
    // progress < 0 means the total is unknown (PROGRESS_INDETERMINATE),
    // so show bytes + speed with no % (never "-1%", never clamp to
    // 0). A 0-byte DOWNLOADING job is still in the connecting /
    // playlist phase, so it reads "Connecting…" either way.
    // 2.0-dev2.6: when the total IS known, show "X MB / Y MB"
    // (total prefixed "~" when it's an HLS estimate).
    JobState.DOWNLOADING -> when {
        job.downloadedBytes <= 0L -> "Connecting…"
        job.progress < 0 -> "${formatBytes(job.downloadedBytes)} · ${"%.1f".format(job.speedMBps)} MB/s"
        job.totalBytes > 0L -> "${job.progress}% · ${formatBytes(job.downloadedBytes)} / ${if (job.totalEstimated) "~" else ""}${formatBytes(job.totalBytes)}"
        else -> "${job.progress}%"
    }
    JobState.PAUSED -> "Paused"
    JobState.QUEUED -> "Queued"
    JobState.FAILED -> "Failed"
    JobState.CANCELLED -> "Cancelled"
}

@Composable
private fun EpisodeViewToggle(view: String, onPick: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("list" to "List", "grid" to "Grid").forEach { (value, label) ->
            val selected = view == value
            Box(
                modifier = Modifier.clip(RoundedCornerShape(999.dp))
                    .border(1.dp, if (selected) Pink else Color.White.copy(alpha = 0.09f), RoundedCornerShape(999.dp))
                    .background(if (selected) Pink.copy(alpha = 0.2f) else Card)
                    .clickable { onPick(value) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) { Text(label, color = if (selected) Color.White else Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

// 2.0-dev2.5: prominent range selector (JS, 2026-11-11 — the old
// "1–100 ▾" pill was too small and easy to miss). Same options as
// EpisodeRangeSelector (All / 1–100 / 101–200 … with counts) and
// the same pill language, but a real control: 44dp min tap height,
// 15sp bold text, an "Episodes" label + chevron affordance, more
// padding, and a stronger pink border. Lives here in App.kt (not
// EpisodeRange.kt — that file is owned by the other child this
// round); TODO(COORDINATOR): consolidate into EpisodeRangeSelector
// with a size variant when that file is next touched, so the two
// don't drift.
@Composable
private fun EpisodeRangeSelectorProminent(
    ranges: List<EpisodeRange>,
    selectedIndex: Int,
    onPick: (Int) -> Unit,
) {
    if (ranges.size <= 1) return
    var expanded by remember { mutableStateOf(false) }
    val current = ranges.getOrNull(selectedIndex) ?: ranges.first()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier.clip(RoundedCornerShape(999.dp))
                .border(1.5.dp, Pink.copy(alpha = 0.8f), RoundedCornerShape(999.dp))
                .background(Card)
                .clickable { expanded = true }
                .defaultMinSize(minHeight = 44.dp)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Episodes", color = Muted, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text(current.label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                Text("▾", color = Pink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text("${ranges[0].count} ep", color = Muted, fontSize = 13.sp)
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Card),
        ) {
            ranges.forEachIndexed { idx, range ->
                val isCurrent = idx == selectedIndex
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                range.label,
                                color = if (isCurrent) Pink else TextMain,
                                fontSize = 13.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            )
                            Spacer(Modifier.width(16.dp))
                            Text("${range.count} ep", color = Muted, fontSize = 12.sp)
                        }
                    },
                    onClick = { expanded = false; onPick(idx) },
                )
            }
        }
    }
}

// 2.0-dev1.9: rows are LAZY items of the caller's scrolling list
// (see EpisodeRange.kt for the shonenX comparison — the old
// Column + forEach composed all 1,180 rows at once, which was the
// One Piece lag). The header (note, range selector, toggle, hint,
// batch bar) is one item; list rows are items(visibleRows, key =
// episode number) and grid cells are items of chunked pairs, so
// only viewport rows exist. Each row gets only its own derived
// params plus remember(row)-stable tap/long-press lambdas, so a
// selection toggle or a jobs progress tick skips every unchanged
// row instead of recomposing the whole list.
private fun LazyListScope.EpisodeRowsSection(
    title: ApiTitle,
    rows: List<EpisodeRow>,
    jobs: List<DownloadJob>,
    note: String?,
    ranges: List<EpisodeRange> = emptyList(),
    rangeIndex: Int = 0,
    onRangeChange: (Int) -> Unit = {},
    episodeView: String,
    incomplete: Boolean = false,
    onViewChange: (String) -> Unit,
    resolving: Set<Int>,
    resolvingServer: Map<Int, Int> = emptyMap(),
    rowErrors: Map<Int, String>,
    selected: Set<Int> = emptySet(),
    onRowTap: (EpisodeRow) -> Unit,
    onRowLongPress: (EpisodeRow) -> Unit,
    onDownloadSelected: (() -> Unit)? = null,
    onClearSelection: (() -> Unit)? = null,
) {
    item {
        // 6.dp bottom padding = the old Column's spacedBy gap
        // between this header and the first row.
        Column(modifier = Modifier.padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (note != null) Text(note, color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f).padding(end = 8.dp))
                else Spacer(Modifier.weight(1f))
                EpisodeViewToggle(episodeView, onViewChange)
            }
            // 2.0-dev1.9: range selector (All / 1–100 / …) — only
            // shown past 100 episodes; the selector hides itself
            // otherwise, so short titles look exactly as before.
            // 2.0-dev2.5: the prominent variant (JS, 2026-11-11) —
            // the old small pill was too easy to miss.
            EpisodeRangeSelectorProminent(ranges, rangeIndex, onRangeChange)
            // 2.0-dev1.7: multi-select hint (long-press) + the batch
            // action, which only appears while a selection is active.
            Text("Long-press an episode to select multiple", color = Muted, fontSize = 12.sp)
            if (incomplete) Text("List may be incomplete.", color = Teal, fontSize = 12.sp)
            if (selected.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = { onDownloadSelected?.invoke() },
                        colors = ButtonDefaults.buttonColors(containerColor = Pink),
                        modifier = Modifier.weight(1f),
                    ) { Text("Proceed to download · ${selected.size} episode${if (selected.size == 1) "" else "s"}", color = OnAccent, fontWeight = FontWeight.Bold) }
                    Text(
                        "Clear", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onClearSelection?.invoke() },
                    )
                }
            }
            if (rows.isEmpty()) {
                Text("No episodes in this list.", color = Muted, fontSize = 13.sp)
            }
        }
    }
    if (rows.isNotEmpty()) {
        if (episodeView == "grid") {
            // 2.0-dev1.9: plain chunked() — remember() can't be
            // called here (this emitter is not @Composable); the
            // chunk is cheap and the pairs list is only rebuilt
            // when the section recomposes.
            val pairs = rows.chunked(2)
            items(pairs, key = { it.first().number }) { pair ->
                Row(modifier = Modifier.padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pair.forEach { row ->
                        val tap = remember(row) { { onRowTap(row) } }
                        val longPress = remember(row) { { onRowLongPress(row) } }
                        EpisodeGridCell(
                            row = row, title = title,
                            job = jobForRow(jobs, title.title, row),
                            isResolving = resolving.contains(row.number),
                            resolvingServer = resolvingServer[row.number],
                            rowError = rowErrors[row.number],
                            isSelected = selected.contains(row.number),
                            onTap = tap,
                            onLongPress = longPress,
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        } else {
            items(rows, key = { it.number }) { row ->
                val tap = remember(row) { { onRowTap(row) } }
                val longPress = remember(row) { { onRowLongPress(row) } }
                // 6.dp bottom padding = the old Column's spacedBy gap.
                Box(modifier = Modifier.padding(bottom = 6.dp)) {
                    EpisodeListRow(
                        row = row,
                        job = jobForRow(jobs, title.title, row),
                        isResolving = resolving.contains(row.number),
                        resolvingServer = resolvingServer[row.number],
                        rowError = rowErrors[row.number],
                        isSelected = selected.contains(row.number),
                        onTap = tap,
                        onLongPress = longPress,
                    )
                }
            }
        }
    }
}

@Composable
private fun EpisodeListRow(
    row: EpisodeRow,
    job: DownloadJob?,
    isResolving: Boolean,
    resolvingServer: Int?,
    rowError: String?,
    isSelected: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
) {
    // 2.0-dev2.6: a completed episode shows its real file size
    // next to "Downloaded" (read from the actual published file;
    // null -> no size shown, never invented).
    val rowContext = LocalContext.current
    Column(
        // 2.0-dev1.7: the whole row taps (confirm sheet, or toggle
        // while selecting) and long-presses to select. Selected
        // rows get the pink border + tint.
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) Pink.copy(alpha = 0.12f) else Card)
            .border(1.dp, if (isSelected) Pink else Color.Transparent, RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onTap, onLongClick = onLongPress)
            .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    row.title ?: "Episode ${row.number}",
                    color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (row.title != null) Text("Episode ${row.number}", color = Muted, fontSize = 12.sp)
                    if (row.duration != null) Text(row.duration, color = Muted, fontSize = 12.sp)
                    // 2.0-dev1.7: the Sub/Dub pill is gone — the
                    // audio choice lives only in the download
                    // sheet now. Episode N + duration stay.
                }
            }
            Spacer(Modifier.width(12.dp))
            if (job != null) {
                val completedSize = if (job.state == JobState.COMPLETED) DownloadEngine.completedSizeBytes(rowContext, job)?.let { formatBytes(it) } else null
                Text(
                    jobStateText(job, completedSize),
                    color = if (job.state == JobState.COMPLETED) Teal else Muted,
                    fontSize = 13.sp, fontWeight = FontWeight.Bold,
                )
            } else if (isResolving) {
                Text(
                    if (resolvingServer != null) "Resolving… · Server $resolvingServer" else "Resolving…",
                    color = Muted, fontSize = 13.sp,
                )
            } else {
                Text(
                    "Pull ↓", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onTap() },
                )
            }
        }
        if (rowError != null) {
            Spacer(Modifier.height(6.dp))
            Text(rowError, color = Color(0xFFFF3B30), fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun RowScope.EpisodeGridCell(
    row: EpisodeRow,
    title: ApiTitle,
    job: DownloadJob?,
    isResolving: Boolean,
    resolvingServer: Int?,
    rowError: String?,
    isSelected: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
) {
    // A cell with a live job isn't tappable for a pull — there is
    // nothing to download. Everything else taps the whole cell
    // (confirm sheet, or toggle while selecting). Long-press always
    // selects, even on a cell with a job.
    // 2.0-dev2.6: a completed episode shows its real file size
    // next to "Downloaded" (null -> no size shown, never invented).
    val cellContext = LocalContext.current
    val canPull = job == null && !isResolving
    Column(
        modifier = Modifier.weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) Pink.copy(alpha = 0.12f) else Card)
            .border(1.dp, if (isSelected) Pink else Color.Transparent, RoundedCornerShape(12.dp))
            .combinedClickable(onClick = { if (canPull) onTap() }, onLongClick = onLongPress)
            .padding(8.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(8.dp))) {
            // Still when the index has one, else the title poster —
            // a still is a plain image URL, same loader as posters.
            // Bare AniList rows have no still, so they fall back to
            // the title poster with "Episode N" below (verified).
            PosterImage(row.still ?: title.poster, Modifier.fillMaxSize(), with(LocalDensity.current) { 160.dp.toPx().toInt() })
        }
        Spacer(Modifier.height(6.dp))
        Text(
            row.title ?: "Episode ${row.number}",
            color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.Bold,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Episode ${row.number}", color = Muted, fontSize = 12.sp)
            if (row.duration != null) Text(row.duration, color = Muted, fontSize = 12.sp)
            // 2.0-dev1.7: the Sub/Dub pill is gone here too — the
            // audio choice lives only in the download sheet now.
        }
        Spacer(Modifier.height(6.dp))
        when {
            job != null -> {
                val completedSize = if (job.state == JobState.COMPLETED) DownloadEngine.completedSizeBytes(cellContext, job)?.let { formatBytes(it) } else null
                Text(jobStateText(job, completedSize), color = if (job.state == JobState.COMPLETED) Teal else Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            isResolving -> Text(if (resolvingServer != null) "Resolving… · Server $resolvingServer" else "Resolving…", color = Muted, fontSize = 13.sp)
            else -> Text("Pull ↓", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        if (rowError != null) {
            Spacer(Modifier.height(6.dp))
            Text(rowError, color = Color(0xFFFF3B30), fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

// 2.0-dev1.3: visible WebView fallback, shown ONLY when the hidden
// solve timed out on a challenge that needs a human tap (Turnstile
// checkbox). The user sees the server's own page, taps the checkbox
// if one appears, then Done — the app harvests the session cookie
// from the native store and never asks again until it expires.
// Back / outside-tap / Cancel all dismiss without claiming success.
// 2.0-dev2.34: Server 3 verification prompt, JS's exact flow:
// after first setup, wait a couple of seconds, explain Server
// 3 needs a one-time human check, Yes/No (No in red). No ->
// explain it's one-time and takes seconds; No again -> never
// bother again. Completed -> only re-ask when the stored
// clearance is actually gone (expired/rejected), saying so.
// Wording never names the source (standing UI rule).
@Composable
private fun Server3VerifyPrompt() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE)
    }
    var stage by remember { mutableStateOf(0) } // 0 hidden, 1 ask, 2 explain, 3 checking
    val everDone = remember { prefs.getBoolean("s3_verify_done", false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2_500)
        val declines = prefs.getInt("s3_verify_declines", 0)
        if (declines < 2 && CloudflareClearance.loadStored(context) == null) {
            stage = 1
        }
    }
    if (stage == 1 || stage == 2) {
        Dialog(onDismissRequest = { /* choice required — No is the exit */ }) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Card).padding(20.dp),
            ) {
                Text(
                    if (everDone) "Server 3 check expired" else "One quick check for Server 3",
                    color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    when {
                        stage == 2 -> "It's a one-time thing and takes just a couple of seconds — tap the checkbox if one appears and it closes by itself. Without it, Server 3 simply won't be used."
                        everDone -> "Your previous Server 3 verification expired. Run it again so Server 3 keeps working? It takes a couple of seconds."
                        else -> "Server 3 needs a quick human verification before it can be used. Want to do it now? It takes a couple of seconds."
                    },
                    color = Muted, fontSize = 13.sp, lineHeight = 19.sp,
                )
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp))
                            .border(1.dp, Color(0xFFFF3B30), RoundedCornerShape(999.dp))
                            .clickable {
                                if (stage == 1) stage = 2
                                else {
                                    prefs.edit().putInt("s3_verify_declines", 2).apply()
                                    stage = 0
                                }
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text("No", color = Color(0xFFFF3B30), fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                    Box(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp)).background(Pink)
                            .clickable { stage = 3 }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text("Yes", color = OnAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
    if (stage == 3) {
        ClearanceWebViewDialog(
            onDone = {
                prefs.edit().putBoolean("s3_verify_done", true).putInt("s3_verify_declines", 0).apply()
                stage = 0
                showToast(context, "Server 3 is ready")
            },
            onCancel = { stage = 0 },
        )
    }
}

@Composable
internal fun ClearanceWebViewDialog(onDone: () -> Unit, onCancel: () -> Unit) {
    // 2.0-dev1.4: Done used to harvest blind — the user could tap
    // it while Cloudflare was still verifying, and the app would
    // reload with a dead session and fail again (the Retry loop
    // JS hit on mobile data, where the check is interactive every
    // time). Now the dialog verifies the check actually passed
    // before finishing: it auto-completes the moment the page is
    // real and the cookie is set, and Done refuses to close while
    // the check is still running.
    val context = LocalContext.current
    val webViewHolder = remember { arrayOf<android.webkit.WebView?>(null) }
    var hint by remember { mutableStateOf<String?>(null) }
    var finished by remember { mutableStateOf(false) }
    fun tryFinish(): Boolean {
        if (finished) return true
        val webView = webViewHolder[0] ?: return false
        if (!CloudflareClearance.persistSolved(webView, context)) return false
        finished = true
        onDone()
        return true
    }
    LaunchedEffect(Unit) {
        while (!finished) {
            // 2.0-dev2.33: 250 ms poll — the dialog closes the
            // moment the cookie lands, no perceptible lag.
            kotlinx.coroutines.delay(250)
            if (tryFinish()) break
        }
    }
    // 2.0-dev2.34: near full-height dialog — the old fixed
    // 380dp WebView left the checkbox below the fold, so the
    // user had to scroll with no hint and thought it was
    // stuck. The WebView now fills the dialog.
    Dialog(
        onDismissRequest = onCancel,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(0.94f).fillMaxHeight(0.92f).clip(RoundedCornerShape(20.dp)).background(Card).padding(20.dp),
        ) {
            Text("One quick check", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont)
            Spacer(Modifier.height(8.dp))
            Text(
                "This server wants to make sure you're human before showing episodes. Tap the checkbox below if one appears, then tap Done.",
                color = Muted, fontSize = 13.sp, lineHeight = 19.sp,
            )
            Spacer(Modifier.height(12.dp))
            AndroidView(
                factory = { ctx ->
                    CloudflareClearance.createPaheWebView(ctx).apply { webViewHolder[0] = this; loadUrl("https://animepahe.pw/") }
                },
                onRelease = { webView ->
                    webViewHolder[0] = null
                    try { webView.stopLoading() } catch (_: Exception) { }
                    try { webView.destroy() } catch (_: Exception) { }
                },
                modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(12.dp)).background(Color.Black),
            )
            if (hint != null) {
                Spacer(Modifier.height(12.dp))
                Text(hint!!, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp)).border(1.dp, Pink, RoundedCornerShape(999.dp))
                        .clickable(onClick = onCancel).padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Cancel", color = Pink, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp)).background(Pink)
                        .clickable { if (!tryFinish()) hint = "Still checking — wait for the checkbox to finish, then tap Done." }.padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Done", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun DetailScreen(title: ApiTitle, onBack: () -> Unit, onPull: (ApiTitle) -> Unit, isSaved: Boolean = false, onSaveToggle: () -> Unit = {}, heroPosterHidden: Boolean = false, detailFade: Float = 1f, onPosterBounds: ((Rect) -> Unit)? = null, onPosterImageBounds: ((Rect) -> Unit)? = null, targetEpisode: Int? = null, onDownloadStarted: ((String) -> Unit)? = null) {
    val context = LocalContext.current
    // 2.0-dev1.0: episode rows enqueue directly at the saved quality.
    // 2.0-dev2.14: "ask" quality → the list warms at 1080p (the
    // old default); the confirm sheet itself asks (see
    // EpisodeListDialogs, which passes "" as initialQuality).
    val qualityPref = context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE)
        .getString("quality", "1080p")?.removeSuffix("p")?.takeIf { it.isNotBlank() && it != "ask" } ?: "1080"
    // 2.0-dev1.9 (compile fix): the episode-list state is created
    // here, in @Composable context, before the LazyColumn — the
    // plain EpisodeList(state) emission inside the LazyColumn
    // then only calls item { } / items(...).
    // 2.0-dev2.0 REGRESSION FIX (dev1.9 broke the episode list):
    // the holder derives rows into snapshot state (see
    // EpisodeListState), but a read inside the LazyColumn DSL
    // alone subscribes NOBODY — the DSL block is not a
    // @Composable scope. So this scope must read the derived
    // state itself, BEFORE the LazyColumn: that read subscribes
    // DetailScreen, and when a source lands DetailScreen
    // recomposes and the LazyColumn DSL re-emits with the rows.
    // The onLoaded rescue below is the second subscription path
    // (same trick the DownloadSheet already had): the holder's
    // effect writes detailLoadedEpisodes, a mutableStateOf owned
    // by THIS scope, which also forces a recomposition.
    var detailLoadedEpisodes by remember { mutableStateOf<List<EpisodeInfo>?>(null) }
    val episodeState = rememberEpisodeListState(
        title = title, quality = qualityPref, audioFilter = null,
        onLoaded = { detailLoadedEpisodes = it },
        onDownloadStarted = onDownloadStarted,
    )
    @Suppress("UNUSED_VARIABLE")
    val episodeRows = episodeState.rows // subscription read — see above; value itself is emitted by EpisodeList(state)
    // 2.0-dev2.4: auto-scroll to the last downloaded episode, once
    // per detail open, only when opened from Recently Downloaded
    // (targetEpisode != null). Item layout of THIS LazyColumn,
    // verified against the EpisodeList emitter: 0 = header
    // (back/poster/synopsis), 1 = "Episodes" header, 2 = the
    // EpisodeRowsSection header (note/toggle/range selector), then
    // the episode rows — one item per row in list view, chunked(2)
    // pairs in grid view. If the target is in a different range,
    // switch range first and let the effect re-run once visibleRows
    // holds it; if it is not in the loaded list at all, do nothing
    // (never crash, never scroll). The (title id, episode) guard
    // makes it once-per-open even if the list reloads.
    val detailListState = rememberLazyListState()
    var detailViewportHeightPx by remember { mutableStateOf(0) }
    var autoScrollDoneFor by remember { mutableStateOf<Pair<Long, Int>?>(null) }
    LaunchedEffect(episodeState.visibleRows, targetEpisode, episodeState.episodeView) {
        val target = targetEpisode ?: return@LaunchedEffect
        if (autoScrollDoneFor == title.id to target) return@LaunchedEffect
        val rows = episodeState.rows ?: return@LaunchedEffect
        if (rows.none { it.number == target }) {
            // Loaded list has no such episode — nothing to scroll to.
            autoScrollDoneFor = title.id to target
            return@LaunchedEffect
        }
        val visible = episodeState.visibleRows ?: return@LaunchedEffect
        val pos = visible.indexOfFirst { it.number == target }
        if (pos < 0) {
            // In the list, but hidden by the current range: jump to
            // the range bracketing the target (All = index 0 has no
            // min/max, so only a chunk range matches here). The
            // range switch recomposes visibleRows and this effect
            // re-runs; if ranges are not built yet, it re-runs when
            // they land.
            val rangeIdx = episodeState.ranges.indexOfFirst { r ->
                r.min != null && r.max != null && target in r.min..r.max
            }
            if (rangeIdx > 0) episodeState.setRange(rangeIdx)
            return@LaunchedEffect
        }
        val itemIndex = if (episodeState.episodeView == "grid") 3 + pos / 2 else 3 + pos
        detailListState.scrollToItem(itemIndex)
        // Centre the row: scrollToItem put it in view, so its
        // measured offset/size are in layoutInfo; the delta to the
        // viewport middle is applied on top. Viewport height 0
        // (not measured yet) = item visible, just not centred.
        val info = detailListState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == itemIndex }
        if (info != null && detailViewportHeightPx > 0) {
            val delta = (info.offset + info.size / 2) - detailViewportHeightPx / 2
            if (delta != 0) detailListState.animateScrollBy(delta.toFloat())
        }
        autoScrollDoneFor = title.id to target
    }
    var synExpanded by remember { mutableStateOf(false) }
    // 1.9-dev4.8 extra smoothness: without a hero, the detail fades
    // in over 300ms instead of appearing instantly; with a hero, the
    // parent drives the fade from the hero spring (text arrives as
    // the poster lands, exactly as JS asked).
    var detailAppeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { detailAppeared = true }
    // 4.9 fix 3: whole-screen fade matches flight duration, so it
    // never finishes before landing on Slow or lags after on Fast.
    val detailAppearedFade by animateFloatAsState(
        targetValue = if (detailAppeared) 1f else 0f,
        animationSpec = tween(LocalTransitionDurationMs.current, easing = FastOutSlowInEasing),
        label = "detailFadeIn",
    )
    val detailAlpha = if (heroPosterHidden) detailFade else detailAppearedFade
    // 4.8.17 correction (JS): title on the RIGHT of the poster in
    // detail is FIXED, no effects, for ALL origins (normal and
    // Editor's Picks alike). The 4.8.16 delayed fade-from-below on
    // this info Column is removed entirely. The pre-existing
    // whole-screen 300ms detailAlpha fade from 4.8.8/4.8.15 stays,
    // as it did in the build JS just approved — this change only
    // removes the EXTRA info fade/slide on top of it.
    LazyColumn(
        state = detailListState,
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .onGloballyPositioned { val h = it.size.height; if (h != detailViewportHeightPx) detailViewportHeightPx = h }
            .alpha(detailAlpha),
    ) {
        item {
            Spacer(Modifier.height(20.dp))
            BackPill(onBack = onBack)
            Spacer(Modifier.height(16.dp))
            Row {
                Box(modifier = Modifier.alpha(if (heroPosterHidden) 0f else 1f)) {
                    PosterCard(title, onClick = {}, onDownloadClick = { onPull(it) }, onBounds = onPosterBounds, onPosterBounds = onPosterImageBounds, reportBoundsOnPlace = true, slot = LocalSharedPosterKey.current ?: "detail-${title.id}")
                }
                Spacer(Modifier.width(16.dp))
                // 1.9-dev4.8.8: shonenx-style — detail info flies
                // in from the RIGHT as the poster lands, not up
                // and not just fading in place. detailFade is
                // heroProgress (0 -> 1), so title/type/rating
                // travel 40dp leftwards while fading in, exactly
                // like shonenx's detail page sliding in from the
                // right while its Hero poster flies. When there
                // is no hero, detailFade is 1, offset 0.
                Column(modifier = Modifier.weight(1f).graphicsLayer { translationX = (1f - detailFade) * 40f }) {
                    Text(title.title, color = TextMain, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 26.sp, fontFamily = HeadingFont)
                    Spacer(Modifier.height(4.dp))
                    val meta = listOfNotNull(title.type, title.year).joinToString(" · ")
                    if (meta.isNotBlank()) Text(meta, color = TextMain, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    if (title.score != null) Text("★ ${title.score}", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    if (title.genres != null) Text(title.genres, color = TextMain, fontSize = 13.sp)
                    if (title.status != null) Text(title.status, color = Teal, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            // 1.9-dev2: save to Library. Real vector bookmark icon, not
            // an emoji — and it survives "Clear home cache" because
            // Library lives in its own prefs file, not the home cache.
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .border(1.dp, if (isSaved) Pink else Color.White.copy(alpha = 0.09f), RoundedCornerShape(999.dp))
                    .background(if (isSaved) Pink.copy(alpha = 0.2f) else Card)
                    .clickable(onClick = onSaveToggle)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(R.drawable.ic_bookmark),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(if (isSaved) Pink else Muted),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isSaved) "Saved in Library" else "Save to Library",
                        color = if (isSaved) Color.White else Muted,
                        fontSize = 13.5.sp, fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            val syn = title.overview
                ?: "Synopsis placeholder (demo). Real synopsis comes with the metadata stage — Stage 1 shows the layout only."
            Text(
                syn, color = Muted, fontSize = 14.sp, lineHeight = 20.sp,
                maxLines = if (synExpanded) Int.MAX_VALUE else 4,
                overflow = TextOverflow.Ellipsis,
            )
            if (syn.length > 220) {
                Spacer(Modifier.height(4.dp))
                Text(
                    if (synExpanded) "Show less" else "Read more",
                    color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { synExpanded = !synExpanded },
                )
            }
        }
        item {
            Spacer(Modifier.height(16.dp))
            Text("Episodes", color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
        }
        // 2.0-dev1.9: EpisodeList(state) is a plain LazyListScope
        // emitter — its rows are items() of THIS LazyColumn, not
        // a Column inside one item. That is the One Piece lag fix.
        // The @Composable state lives in episodeState above.
        EpisodeList(episodeState)
        item {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onPull(title) },
                colors = ButtonDefaults.buttonColors(containerColor = Pink),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Download", color = OnAccent, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(24.dp))
        }
    }
    EpisodeListDialogs(episodeState)
}

// ---- 1.9-dev5.0 QOL 1: hold popup --------------------------------------
// Long-press on any poster card opens this small bottom sheet
// (shonenX-style menu, in Anipull's own bottom-sheet style — NOT
// AnymeX's peek preview, NOT a floating popup menu). Poster +
// title at the top, then EXACTLY 3 rows, nothing else:
// Save to Library / Remove from Library, Download (same download
// sheet as the detail page — still demo-only in 5.0), Share (the
// anime title via the Android share sheet). No Hide, no Copy
// title, no Open Details (tap already does that), no Watch/Play,
// no tracking status — Anipull is download-only, no tracking.
//
// Dismissal (JS, 2026-11-06 — MUST disappear on scroll AND on a
// tap elsewhere): this is deliberately NOT a ModalBottomSheet.
// A ModalBottomSheet lives in its own dialog window — its scrim
// only handles taps, and the window swallows scroll gestures, so
// a swipe on the dimmed home behind the sheet would leave it
// stuck. This is a plain overlay in the same window instead: the
// scrim's pointer input dismisses on the FIRST touch — tap, or
// the first movement of a scroll attempt — and a swipe down on
// the card itself dismisses too.
@Composable
fun HoldSheet(title: ApiTitle, isSaved: Boolean, onDismiss: () -> Unit, onSaveToggle: () -> Unit, onDownload: () -> Unit, onShare: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Scrim: any touch outside the card dismisses — a tap, or
        // a scroll attempt (first drag movement). Two detectors
        // share the scrim: tap wins a tap, drag wins a swipe.
        Box(
            modifier = Modifier.fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .pointerInput(Unit) { detectTapGestures(onTap = { onDismiss() }) }
                .pointerInput(Unit) { detectDragGestures(onDragStart = { onDismiss() }) { _, _ -> } }
        )
        Column(
            modifier = Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(Card)
                .pointerInput(Unit) {
                    // Swipe down on the sheet itself dismisses too.
                    detectVerticalDragGestures { _, dragAmount -> if (dragAmount > 8f) onDismiss() }
                }
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp, top = 8.dp)
        ) {
            Box(modifier = Modifier.align(Alignment.CenterHorizontally).size(width = 36.dp, height = 4.dp).clip(RoundedCornerShape(999.dp)).background(Line))
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(width = 72.dp, height = 108.dp).clip(RoundedCornerShape(12.dp))) {
                    PosterImage(title.poster, Modifier.fillMaxSize(), with(LocalDensity.current) { 72.dp.toPx().toInt() })
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title.title, color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    val meta = listOfNotNull(title.type, title.year).joinToString(" · ")
                    if (meta.isNotBlank()) { Spacer(Modifier.height(4.dp)); Text(meta, color = Muted, fontSize = 13.sp) }
                    if (title.score != null) { Spacer(Modifier.height(2.dp)); Text("★ ${title.score}", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                }
            }
            Spacer(Modifier.height(16.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Line))
            Spacer(Modifier.height(8.dp))
            HoldRow(R.drawable.ic_bookmark, if (isSaved) "Remove from Library" else "Save to Library", onSaveToggle)
            HoldRow(R.drawable.ic_download, "Download", onDownload)
            HoldRow(R.drawable.ic_share, "Share", onShare)
        }
    }
}

@Composable
private fun HoldRow(iconRes: Int, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(if (ThemeState.lightMode) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.07f)), contentAlignment = Alignment.Center) {
            androidx.compose.foundation.Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(if (ThemeState.lightMode) TextMain else Color.White),
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(label, color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DownloadSheet(title: ApiTitle, onDismiss: () -> Unit, onDownloadStarted: ((String) -> Unit)? = null) {
    // 2.0-dev1.0: wired for real — quality chips + Sub/Dub toggle,
    // per-episode rows from the same EpisodeSource load as the detail
    // section, Download Season enqueues every loaded episode. The old
    // copy-links button and the dead-end toast path are gone.
    // 2.0-dev1.6: + a Server row (Auto / Server 1..10), the per-download
    // override: it applies to the season download and to Pull taps in
    // this sheet, and starts at the Settings default.
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = context.getSharedPreferences("anipull_settings", android.content.Context.MODE_PRIVATE)
    var quality by remember { mutableStateOf(prefs.getString("quality", "1080p")?.removeSuffix("p")?.takeIf { it.isNotBlank() && it != "ask" } ?: "") }
    var audio by remember { mutableStateOf((prefs.getString("language", "Sub") ?: "Sub").takeIf { it != "ask" } ?: "") }
    var loadedEpisodes by remember { mutableStateOf<List<EpisodeInfo>?>(null) }
    // 2.0-dev1.6: what kind of list the rows came from — the season
    // loop resolves media-index rows by episode number and fallback
    // rows via the server that served the list, first.
    var seasonAnilistId by remember { mutableStateOf<Long?>(null) }
    var seasonFromMediaIndex by remember { mutableStateOf(false) }
    var seasonListServer by remember { mutableStateOf<Int?>(null) }
    // 2.0-dev1.6: per-download server override — starts at the
    // Settings default, applies to the season download AND to
    // per-episode Pull taps inside this sheet only. Detail Pull
    // uses the Settings default.
    var serverChoice by remember { mutableStateOf(prefs.getInt("preferred_server", 0)) }
    var seasonBusy by remember { mutableStateOf(false) }
    var seasonError by remember { mutableStateOf<String?>(null) }
    var showSheetClearanceDialog by remember { mutableStateOf(false) }
    var sheetReloadKey by remember { mutableStateOf(0) }
    var seasonRetryPending by remember { mutableStateOf(false) }
    fun startSeasonDownload() {
        // 2.0-dev2.14: "ask" defaults leave quality/audio blank
        // until the user picks — the season is blocked with a
        // toast, never enqueued on a blank.
        if (quality.isBlank()) { showToast(context, "Pick a quality first"); return }
        if (audio != "Sub" && audio != "Dub") { showToast(context, "Pick Sub or Dub first"); return }
        val eps = loadedEpisodes ?: return
        if (seasonBusy) return
        seasonBusy = true
        seasonError = null
        scope.launch {
            var enqueued = 0
            var firstError: String? = null
            var needsClearance = false
            // 2.0-dev2.5: downgrade is reported ONCE for the season,
            // not once per episode — first offered height wins.
            var downgraded = 0
            var downgradedQuality: Int? = null
            for (ep in eps) {
                // 2.0-dev2.6 (E): the season loop used to bypass
                // runPull's coalescing entirely, so it re-resolved
                // episodes 1–3 concurrently with their in-flight
                // pre-resolve warms. Await the shared in-flight
                // resolve first; its win lands in ResolveCache, so
                // the resolveAndEnqueue below is a cache hit.
                awaitInFlightResolve(title.id, ep.number, ep.audio, quality, serverChoice, preferSmallerFiles(context), preferDirectDownloads(context), preferSoftDownloads(context), preferLargestFiles(context))
                when (val outcome = resolveAndEnqueue(
                    context, title, ep, quality,
                    serverOverride = serverChoice,
                    anilistId = seasonAnilistId,
                    fromMediaIndex = seasonFromMediaIndex,
                    listServer = if (seasonFromMediaIndex) null else seasonListServer,
                    // 2.0-dev1.7: bulk season on mobile data stays
                    // gated — only an explicit per-episode confirm
                    // consents to any network.
                    wifiOverride = false,
                )) {
                    is ResolveOutcome.Enqueued -> {
                        enqueued++
                        if (outcome.downgraded) {
                            downgraded++
                            if (downgradedQuality == null) downgradedQuality = outcome.actualQuality
                        }
                    }
                    is ResolveOutcome.Error -> if (firstError == null) firstError = outcome.message
                    ResolveOutcome.NeedsClearance -> { needsClearance = true; break }
                }
            }
            seasonError = firstError
            seasonBusy = false
            // 2.0-dev1.7: tap feedback for the season too.
            // 2.0-dev2.5 Defect 6: one snackbar for the season,
            // same as the batch (was a toast). Note: while this
            // sheet is still open the snackbar sits behind it —
            // it becomes visible when the sheet closes.
            if (enqueued > 0) onDownloadStarted?.invoke("Downloading season — $enqueued episode${if (enqueued == 1) "" else "s"}") ?: showToast(context, "Downloading season — $enqueued episode${if (enqueued == 1) "" else "s"}")
            else if (firstError != null) showToast(context, firstError)
            if (downgraded > 0) showToast(context, downgradeMessage(downgradedQuality))
            if (needsClearance) {
                // 2.0-dev1.6: the chain failed and a human check is
                // still pending for server 3 — solving it may unlock
                // that server, so show the check, then retry the
                // whole season (already-enqueued episodes dedupe in
                // the engine, so the retry never double-queues).
                seasonRetryPending = true
                showSheetClearanceDialog = true
            }
        }
    }
    // 2.0-dev1.9 (compile fix): the episode-list state is created
    // here, in @Composable context — the plain EpisodeList(state)
    // emission inside the LazyColumn below only calls
    // item { } / items(...), and the dialogs render below.
    val episodeState = rememberEpisodeListState(
        title = title, quality = quality, audioFilter = audio,
        onLoaded = { loadedEpisodes = it },
        serverOverride = serverChoice,
        externalReloadKey = sheetReloadKey,
        onListMeta = { anilistId, fromMediaIndex, listServer ->
            seasonAnilistId = anilistId
            seasonFromMediaIndex = fromMediaIndex
            seasonListServer = listServer
        },
        onDownloadStarted = onDownloadStarted,
    )
    // 2.0-dev2.0: same subscription read as DetailScreen — the
    // sheet already had the onLoaded rescue above, but reading
    // the derived rows in THIS scope too means the sheet
    // recomposes the moment a source lands, instead of only
    // when the holder's onLoaded effect fires.
    @Suppress("UNUSED_VARIABLE")
    val sheetEpisodeRows = episodeState.rows // subscription read — value itself is emitted by EpisodeList(state)
    ModalBottomSheet(onDismissRequest = onDismiss) {
        // 2.0-dev1.9: LazyColumn, not Column + verticalScroll — the
        // episode rows are lazy items of THIS list (same One Piece
        // lag fix as the detail screen), so a 1,180-episode title
        // no longer composes every row inside the sheet either.
        LazyColumn(modifier = Modifier.padding(16.dp)) {
            item {
                Text(title.title, color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(title.overview ?: "Synopsis placeholder (demo).", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                Text("Quality", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("360", "480", "720", "1080").forEach { q ->
                        OutlinedButton(
                            onClick = { quality = q },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (quality == q) Pink else Color.Transparent,
                                contentColor = Color.White,
                            ),
                        ) { Text("${q}p") }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Audio", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Sub", "Dub").forEach { a ->
                        OutlinedButton(
                            onClick = { audio = a },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (audio == a) Pink else Color.Transparent,
                                contentColor = Color.White,
                            ),
                        ) { Text(a) }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Server", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    (listOf(0 to "Auto") + (1..11).map { it to "Server $it" }).forEach { (n, label) ->
                        OutlinedButton(
                            onClick = { serverChoice = n },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (serverChoice == n) Pink else Color.Transparent,
                                contentColor = Color.White,
                            ),
                        ) { Text(label) }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    if (serverChoice == 0) "Auto tries servers in order until one works." else serverChoiceLabel(serverChoice),
                    color = Muted, fontSize = 12.sp,
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { startSeasonDownload() },
                    colors = ButtonDefaults.buttonColors(containerColor = Pink),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !loadedEpisodes.isNullOrEmpty() && !seasonBusy,
                ) { Text(if (seasonBusy) "Resolving…" else if (quality.isBlank()) "Download Season" else "Download Season ($quality" + "p)", color = OnAccent, fontWeight = FontWeight.Bold) }
                if (seasonError != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(seasonError!!, color = Color(0xFFFF3B30), fontSize = 13.sp, lineHeight = 19.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text("Episodes", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
            }
            // 2.0-dev1.9: plain emitter — the @Composable state
            // lives in episodeState above.
            EpisodeList(episodeState)
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
    EpisodeListDialogs(episodeState)
    // 2.0-dev1.6: the season loop's own check dialog (the list's
    // own dialog handles per-episode Pull taps inside the sheet).
    // Done reloads the list and retries the season.
    if (showSheetClearanceDialog) {
        ClearanceWebViewDialog(
            onDone = {
                showSheetClearanceDialog = false
                sheetReloadKey += 1
                if (seasonRetryPending) { seasonRetryPending = false; startSeasonDownload() }
            },
            onCancel = { showSheetClearanceDialog = false; seasonRetryPending = false },
        )
    }
}
