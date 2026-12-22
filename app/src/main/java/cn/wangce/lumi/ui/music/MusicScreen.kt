package cn.wangce.lumi.ui.music

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cn.wangce.lumi.R
import cn.wangce.lumi.music.MusicUiState
import cn.wangce.lumi.music.RepeatMode
import cn.wangce.lumi.music.MusicUploader
import cn.wangce.lumi.music.Track
import cn.wangce.lumi.ui.components.AppTextField
import cn.wangce.lumi.ui.components.GlassIconButton
import cn.wangce.lumi.ui.components.LiquidGlassSurface
import cn.wangce.lumi.ui.components.LumiDialog
import cn.wangce.lumi.ui.components.LumiDialogButtons
import cn.wangce.lumi.ui.components.PrimaryPillButton
import cn.wangce.lumi.ui.components.SecondaryButton
import cn.wangce.lumi.ui.components.pressScale
import cn.wangce.lumi.ui.theme.AccentInk
import cn.wangce.lumi.ui.theme.AccentPaper
import cn.wangce.lumi.ui.theme.BrandBlue
import cn.wangce.lumi.ui.theme.BrandBlueDark
import cn.wangce.lumi.ui.theme.DarkGradientBottom
import cn.wangce.lumi.ui.theme.DarkGradientMid
import cn.wangce.lumi.ui.theme.DarkGradientTop
import cn.wangce.lumi.ui.theme.DurState
import cn.wangce.lumi.ui.theme.LightGradientBottom
import cn.wangce.lumi.ui.theme.LightGradientMid
import cn.wangce.lumi.ui.theme.LightGradientTop
import cn.wangce.lumi.ui.theme.LiquidGlassRimDark
import cn.wangce.lumi.ui.theme.LiquidGlassRimLight
import cn.wangce.lumi.ui.theme.LiquidGlassTintDark
import cn.wangce.lumi.ui.theme.LiquidGlassTintLight
import cn.wangce.lumi.ui.theme.LocalDarkTheme
import cn.wangce.lumi.ui.theme.PagePadding
import cn.wangce.lumi.ui.theme.RadiusCard
import cn.wangce.lumi.ui.theme.ShadowDark
import cn.wangce.lumi.ui.theme.ShadowLight
import cn.wangce.lumi.ui.theme.TrackRowHeight
import cn.wangce.lumi.ui.theme.squircle
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/*
 * ══════════════════════════════════════════════════════════════════════════════
 *  Echo UI v1.1 —— 「动态强调色 + 玻璃 / 墨纸」双面音乐播放器
 *
 *  设计原则（这一版重做的核心）：
 *  1. 一份强调色：从当前封面的主色里取色并校准明度/饱和度（rememberAccent），
 *     进度、当前曲目、播放钮、光晕全部跟随它；封面换了，界面情绪就跟着变。
 *     取不到时回退品牌靛蓝 BrandBlue —— 不再出现「灰阶随机色 + 鼠尾草绿 + 品牌蓝」三套打架。
 *  2. 层级靠字号与留白，而不是把一切塞进胶囊：页面主标题 30sp、列表主文字 15sp、
 *     辅助 13sp、元信息 11.5sp；可点击热区一律 ≥ 44dp。
 *  3. 首页结构：标题区（曲库名 + 数量）→ 操作行 → 曲目列表；
 *     底部悬浮迷你播放条（实心渐变卡），底部发丝线即进度。同一屏只保留一个播放入口。
 *  4. 正在播放页：全幅毛玻璃封面背景 + 强调色氛围层，大封面 24dp 连续圆角 + 强调色投影，
 *     进度条带可拖拽滑块，下方只保留三枚可读的开关胶囊（循环 / 定时 / 封面）。
 * ══════════════════════════════════════════════════════════════════════════════
 */

// ── 强调色管线：封面主色 → 校准后的强调色 ────────────────────────────────────

@Composable
private fun rememberAccent(context: Context, coverPath: String?, dark: Boolean): Color {
    val fallback = if (dark) BrandBlueDark else BrandBlue
    return remember(coverPath, dark) {
        val seed = coverPath?.takeIf { it.isNotEmpty() }?.let { dominantColorOf(context, it) }
        if (seed == null) fallback else tuneAccent(seed, dark)
    }
}

// 取封面主色：跳过近黑 / 近白 / 极低饱和像素，对剩余像素求均值
private fun dominantColorOf(context: Context, path: String): Color? = runCatching {
    val bitmap = decodeBitmap(context, path, 40) ?: return@runCatching null
    var r = 0.0; var g = 0.0; var b = 0.0; var count = 0
    val hsv = FloatArray(3)
    var y = 0
    while (y < bitmap.height) {
        var x = 0
        while (x < bitmap.width) {
            val px = bitmap.getPixel(x, y)
            android.graphics.Color.colorToHSV(px, hsv)
            if (hsv[1] >= 0.18f && hsv[2] >= 0.18f && hsv[2] <= 0.96f) {
                r += android.graphics.Color.red(px)
                g += android.graphics.Color.green(px)
                b += android.graphics.Color.blue(px)
                count++
            }
            x += 2
        }
        y += 2
    }
    if (count == 0) {
        null
    } else {
        Color(
            android.graphics.Color.rgb(
                (r / count).roundToInt(),
                (g / count).roundToInt(),
                (b / count).roundToInt(),
            ),
        )
    }
}.getOrNull()

// 把主色校准成「能当强调色用」：饱和度过低提纯、过艳收敛；深色模式提亮、浅色模式压暗
private fun tuneAccent(seed: Color, dark: Boolean): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(
        android.graphics.Color.rgb(
            (seed.red * 255f).roundToInt().coerceIn(0, 255),
            (seed.green * 255f).roundToInt().coerceIn(0, 255),
            (seed.blue * 255f).roundToInt().coerceIn(0, 255),
        ),
        hsv,
    )
    hsv[1] = hsv[1].coerceIn(0.50f, 0.82f)
    hsv[2] = if (dark) 0.97f else 0.58f
    return Color(android.graphics.Color.HSVToColor(hsv))
}

// 强调色上的前景色（文字/图标）：亮强调色用墨黑，暗强调色用白
private fun onAccent(accent: Color): Color =
    if (accent.luminance() > 0.55f) Color(0xFF101114) else Color.White

// ── 图片解码（沿用原有 resources 策略：/ 开头为本地文件，否则为 assets 路径） ──

private fun decodeBitmap(context: Context, path: String, targetPx: Int): Bitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    openImage(context, path).use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= targetPx) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    openImage(context, path).use { BitmapFactory.decodeStream(it, null, opts) }
}.getOrNull()

private fun decodeImage(context: Context, path: String, targetPx: Int): ImageBitmap? =
    decodeBitmap(context, path, targetPx)?.asImageBitmap()

private fun openImage(context: Context, path: String) = if (path.startsWith("/")) {
    java.io.FileInputStream(path)
} else {
    context.assets.open(path)
}

// 毫秒 → m:ss
private fun formatTime(ms: Int): String {
    if (ms <= 0) return "0:00"
    val totalSec = ms / 1000
    return "${totalSec / 60}:${(totalSec % 60).toString().padStart(2, '0')}"
}

// 封面：优先用户自定义封面（本地文件），其次 assets 位图（按 targetPx 采样解码），失败兜底渐变 + 音符
@Composable
private fun CoverImage(
    track: Track?,
    accent: Color,
    cornerRadius: Dp,
    targetPx: Int,
    modifier: Modifier = Modifier,
    overridePath: String? = null,
) {
    val context = LocalContext.current
    val bitmap: ImageBitmap? = (overridePath ?: track?.cover?.takeIf { it.isNotEmpty() })?.let { path ->
        remember(path, targetPx) { decodeImage(context, path, targetPx) }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = track?.title,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(squircle(cornerRadius)),
        )
    } else {
        Box(
            modifier = modifier
                .clip(squircle(cornerRadius))
                .background(
                    Brush.linearGradient(
                        listOf(
                            accent.copy(alpha = 0.30f),
                            accent.copy(alpha = 0.10f),
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.MusicNote,
                contentDescription = null,
                tint = accent.copy(alpha = 0.85f),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

// 正在播放的律动条：三根竖条错相起伏，暂停时定格（替代旧的 31 根通栏波形）
@Composable
private fun NowPlayingBars(
    playing: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    barWidth: Dp = 3.dp,
    height: Dp = 16.dp,
) {
    val transition = rememberInfiniteTransition(label = "npBars")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "npBarsT",
    )
    Canvas(modifier.width(barWidth * 3 + 6.dp).height(height)) {
        val w = barWidth.toPx()
        val gap = 3.dp.toPx()
        val phases = floatArrayOf(0f, 0.45f, 0.2f)
        for (i in 0 until 3) {
            val wave = if (playing) {
                0.35f + 0.65f * (0.5f + 0.5f * kotlin.math.sin((t + phases[i]) * 2f * Math.PI.toFloat()))
            } else {
                0.35f + 0.25f * (i / 2f)
            }
            val h = size.height * wave
            drawRoundRect(
                color = color,
                topLeft = Offset(i * (w + gap), (size.height - h) / 2f),
                size = Size(w, h),
                cornerRadius = CornerRadius(w / 2f, w / 2f),
            )
        }
    }
}

// 首页标题区律动条：播放时错相起伏，暂停 / 未播放时定格为静态剪影（宽度固定，不抖布局）
@Composable
private fun HeaderRhythmBars(
    playing: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    barCount: Int = 7,
    barWidth: Dp = 5.dp,
    height: Dp = 34.dp,
    gap: Dp = 4.dp,
) {
    val transition = rememberInfiniteTransition(label = "headerRhythm")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "headerRhythmT",
    )
    // 播放 / 暂停之间做 320ms 的幅度过渡：点击暂停时条子先回落再定格，而不是硬切
    val energy by animateFloatAsState(
        targetValue = if (playing) 1f else 0f,
        animationSpec = tween(320),
        label = "headerRhythmEnergy",
    )
    // 静止剪影：五根条子的固定比例（中间高、两侧低，略不对称）
    val idle = floatArrayOf(0.30f, 0.58f, 0.42f, 0.78f, 0.52f, 0.66f, 0.36f)
    Canvas(
        modifier
            .width(barWidth * barCount + gap * (barCount - 1))
            .height(height),
    ) {
        val w = barWidth.toPx()
        val g = gap.toPx()
        for (i in 0 until barCount) {
            // 每根固定相位 + 1/2/3 倍频，保证一整个循环首尾无缝
            val phase = 0.13f + i * 0.21f
            val speed = 1f + (i % 3)
            val wave = 0.24f + 0.76f * (0.5f + 0.5f * kotlin.math.sin(2f * Math.PI.toFloat() * (t * speed + phase)))
            val rest = idle[i % idle.size]
            val f = (rest + (wave - rest) * energy).coerceIn(0.12f, 1f)
            val barHeight = size.height * f
            drawRoundRect(
                color = color,
                topLeft = Offset(i * (w + g), (size.height - barHeight) / 2f),
                size = Size(w, barHeight),
                cornerRadius = CornerRadius(w / 2f, w / 2f),
            )
        }
    }
}
// 通用小胶囊（玻璃底 + 可选激活态）：首页排序 / 选择、正在播放页的循环 / 定时 / 封面
@Composable
private fun PillToggle(
    text: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    height: Dp = 40.dp,
    enabled: Boolean = true,
) {
    val dark = LocalDarkTheme.current
    val shape = RoundedCornerShape(50)
    val bg = if (active) {
        accent.copy(alpha = if (dark) 0.22f else 0.12f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = if (dark) 0.07f else 0.05f)
    }
    val fg = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .heightIn(min = height)
            .pressScale(onPress = onClick, pressedScale = if (enabled) 0.96f else 1f)
            .clip(shape)
            .background(bg)
            .then(
                if (active) Modifier.border(1.dp, accent.copy(alpha = 0.32f), shape) else Modifier,
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            androidx.compose.runtime.CompositionLocalProvider(LocalContentColor provides fg) { icon() }
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AccentPillButton(
    text: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    height: Dp = 40.dp,
) {
    val fg = onAccent(accent)
    Row(
        modifier = modifier
            .heightIn(min = height)
            .pressScale(onPress = onClick, pressedScale = if (enabled) 0.96f else 1f)
            .clip(RoundedCornerShape(50))
            .background(if (enabled) accent else accent.copy(alpha = 0.4f))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (leading != null) {
            androidx.compose.runtime.CompositionLocalProvider(LocalContentColor provides fg) { leading() }
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = fg,
            maxLines = 1,
        )
    }
}

// ══════════════════════════════════════════════════════════════════════════════
//  主屏：曲库列表 + 迷你播放条 + 全屏正在播放
// ══════════════════════════════════════════════════════════════════════════════

@Composable
fun MusicScreen(
    onBack: () -> Unit,
    viewModel: MusicViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val dark = LocalDarkTheme.current

    // 通知栏遥控需要通知权限（API 33+ 首次进入时申请一次）
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var showPlayer by remember { mutableStateOf(false) }
    var sortDescending by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selecting by remember { mutableStateOf(false) } // 选择模式：点击曲目为勾选
    val selectedKeys = remember { mutableStateMapOf<String, Boolean>() } // 已勾选曲目键
    var removeConfirm by remember { mutableStateOf(false) } // 移除确认弹窗
    var removing by remember { mutableStateOf(false) } // 移除进行中
    var coverTarget by remember { mutableStateOf<Track?>(null) } // 正在更换封面的曲目

    val current = state.tracks.getOrNull(state.currentIndex)
    val accent = rememberAccent(
        context = context,
        coverPath = current?.let { state.coverOverrides[it.url] ?: it.cover },
        dark = dark,
    )
    // 选择模式下按返回键先退出选择，而不是离开页面
    BackHandler(enabled = selecting) {
        selecting = false
        selectedKeys.clear()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // ── 曲库主列 ────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PagePadding),
            ) {
                Spacer(Modifier.height(14.dp))

                // 标题区：音乐律动条（播放时跳动 / 未播放时定格）+ 歌曲总数
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HeaderRhythmBars(
                            playing = state.isPlaying,
                            color = accent,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.echo_track_count_fmt, state.tracks.size),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    GlassIconButton(
                        onClick = { if (!state.isSyncing) viewModel.syncPlaylist() },
                        size = 44.dp,
                        enabled = !state.isSyncing,
                        contentDescription = stringResource(R.string.music_sync),
                    ) {
                        if (state.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Sync,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                // 操作行：排序 · 选择 ————————— 添加
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PillToggle(
                        text = stringResource(if (sortDescending) R.string.music_sort_desc else R.string.music_sort_asc),
                        active = sortDescending,
                        accent = accent,
                        onClick = { sortDescending = !sortDescending },
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = null,
                                tint = LocalContentColor.current,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                    PillToggle(
                        text = stringResource(if (selecting) R.string.echo_done_select else R.string.echo_select),
                        active = selecting,
                        accent = accent,
                        onClick = {
                            selecting = !selecting
                            if (!selecting) selectedKeys.clear()
                        },
                        icon = {
                            Icon(
                                imageVector = if (selecting) Icons.Filled.Close else Icons.Outlined.Checklist,
                                contentDescription = stringResource(R.string.music_remove_select),
                                tint = LocalContentColor.current,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                    Spacer(Modifier.weight(1f))
                    AccentPillButton(
                        text = stringResource(R.string.echo_add),
                        accent = accent,
                        onClick = { showAddDialog = true },
                        leading = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = LocalContentColor.current,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                    )
                }

                // 选择模式工具条：已选数量 / 全选 / 移除
                if (selecting) {
                    Spacer(Modifier.height(10.dp))
                    val allKeys = state.tracks.map { it.key }.toSet()
                    val allSelected = allKeys.isNotEmpty() && allKeys.all { selectedKeys.containsKey(it) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(squircle(16.dp))
                            .background(accent.copy(alpha = if (dark) 0.16f else 0.08f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.echo_selected_fmt, selectedKeys.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = stringResource(
                                if (allSelected) R.string.music_select_none else R.string.music_select_all,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    selectedKeys.clear()
                                    if (!allSelected) allKeys.forEach { selectedKeys[it] = true }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(enabled = selectedKeys.isNotEmpty() && !removing) {
                                    removeConfirm = true
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (removing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.music_remove_btn, selectedKeys.size),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selectedKeys.isNotEmpty()) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    },
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // 曲目列表：序号/律动条 + 封面 + 标题/歌手；当前行以强调色高亮
                val displayTracks = if (sortDescending) state.tracks.asReversed() else state.tracks
                if (displayTracks.isEmpty()) {
                    EmptyLibrary(accent = accent)
                } else {
                    displayTracks.forEachIndexed { index, track ->
                        val playIndex = if (sortDescending) state.tracks.lastIndex - index else index
                        TrackRow(
                            number = index + 1,
                            track = track,
                            isCurrent = playIndex == state.currentIndex,
                            isPlaying = state.isPlaying,
                            selecting = selecting,
                            selected = selectedKeys.containsKey(track.key),
                            coverPath = state.coverOverrides[track.url],
                            accent = accent,
                            onClick = {
                                if (selecting) {
                                    if (selectedKeys.containsKey(track.key)) {
                                        selectedKeys.remove(track.key)
                                    } else {
                                        selectedKeys[track.key] = true
                                    }
                                } else {
                                    viewModel.play(playIndex)
                                }
                            },
                            onLongClick = { coverTarget = track },
                        )
                    }
                }

                // 给底部迷你播放条留出空间
                Spacer(Modifier.height(116.dp))
            }
        }

        // ── 底部迷你播放条（液态玻璃，悬浮） ────────────────────────
        current?.let { c ->
            MiniPlayer(
                track = c,
                artist = c.artist,
                playing = state.isPlaying,
                buffering = state.isBuffering,
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                accent = accent,
                coverPath = state.coverOverrides[c.url],
                onOpen = { showPlayer = true },
                onToggle = viewModel::togglePlayPause,
                onPrev = viewModel::prev,
                onNext = viewModel::next,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            )
        }

        // ── 全屏播放页（自底部滑入） ──────────────────────────────
        AnimatedVisibility(
            visible = showPlayer,
            enter = slideInVertically(tween(DurState)) { it } + fadeIn(tween(DurState)),
            exit = slideOutVertically(tween(DurState)) { it } + fadeOut(tween(DurState)),
            modifier = Modifier.matchParentSize(),
        ) {
            NowPlayingSheet(
                state = state,
                accent = accent,
                onClose = { showPlayer = false },
                onToggle = viewModel::togglePlayPause,
                onPrev = viewModel::prev,
                onNext = viewModel::next,
                onSeek = viewModel::seekTo,
                onToggleRepeat = viewModel::toggleRepeat,
                onSetSleep = viewModel::setSleepTimer,
                onEditCover = { current?.let { coverTarget = it } },
            )
        }
    }

    // 添加音乐弹窗（双模式，逻辑对标网页端）
    if (showAddDialog) {
        MusicAddDialog(
            viewModel = viewModel,
            onDismiss = {
                showAddDialog = false
                viewModel.clearResolvedAudio()
            },
        )
    }

    // 更换封面弹窗（来源：列表长按 / 正在播放页「更换封面」）
    coverTarget?.let { target ->
        CoverFetchDialog(
            onDismiss = { coverTarget = null },
            onSubmit = { input, onResult -> viewModel.fetchCover(target.url, input, onResult) },
        )
    }

    if (removeConfirm) {
        LumiDialog(
            onDismissRequest = { if (!removing) removeConfirm = false },
            title = stringResource(R.string.music_remove_confirm_title),
            actions = {
                LumiDialogButtons {
                    SecondaryButton(
                        text = stringResource(R.string.s625fb2),
                        enabled = !removing,
                        onClick = { removeConfirm = false },
                        modifier = Modifier.weight(1f),
                    )
                    PrimaryPillButton(
                        text = stringResource(R.string.music_remove_btn, selectedKeys.size),
                        onClick = {
                            removing = true
                            viewModel.removeTracks(selectedKeys.keys.toSet()) { ok, count, errMsg ->
                                removing = false
                                if (ok) {
                                    removeConfirm = false
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.music_remove_done_fmt, count),
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                    selecting = false
                                    selectedKeys.clear()
                                } else {
                                    Toast.makeText(
                                        context,
                                        errMsg.ifEmpty { context.getString(R.string.music_remove_failed) },
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            }
                        },
                        enabled = !removing && selectedKeys.isNotEmpty(),
                        loading = removing,
                        modifier = Modifier.weight(1f),
                    )
                }
            },
        ) {
            Text(
                text = stringResource(R.string.music_remove_confirm_fmt, selectedKeys.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.music_remove_confirm_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ── 首页英雄卡：「正在播放」玻璃卡（封装强调色晕染 + 发丝进度） ──────────────

// ── 曲目行 ──────────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TrackRow(
    number: Int,
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    selecting: Boolean,
    selected: Boolean,
    coverPath: String?,
    accent: Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val dark = LocalDarkTheme.current
    val rowShape = squircle(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = TrackRowHeight)
            .clip(rowShape)
            .background(
                if (isCurrent) accent.copy(alpha = if (dark) 0.16f else 0.08f) else Color.Transparent,
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selecting) {
            Icon(
                imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier
                    .padding(start = 2.dp)
                    .size(22.dp),
            )
        } else {
            Box(
                modifier = Modifier.width(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isCurrent) {
                    NowPlayingBars(playing = isPlaying, color = accent)
                } else {
                    Text(
                        text = number.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    )
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        CoverImage(
            track = track,
            accent = accent,
            cornerRadius = 12.dp,
            targetPx = 128,
            overridePath = coverPath,
            modifier = Modifier
                .size(48.dp)
                .shadow(2.dp, squircle(12.dp), ambientColor = if (dark) ShadowDark else ShadowLight, spotColor = if (dark) ShadowDark else ShadowLight),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isCurrent) accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = track.artist.ifEmpty { stringResource(R.string.echo_unknown_artist) },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun EmptyLibrary(accent: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 56.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.MusicNote,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.echo_empty_library),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

// ── 底部迷你播放条 ──────────────────────────────────────────────────────────

@Composable
private fun MiniPlayer(
    track: Track,
    artist: String,
    playing: Boolean,
    buffering: Boolean,
    positionMs: Int,
    durationMs: Int,
    accent: Color,
    coverPath: String?,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dark = LocalDarkTheme.current
    val shape = RoundedCornerShape(28.dp)
    val shadowColor = if (dark) ShadowDark else ShadowLight
    val fg = onAccent(accent)
    val frac = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f

    // 实心磨砂浮条：液态玻璃的 AGSL 折射在部分机型 / 软件渲染下会退化成「透明窗口」，
    // 列表文字透出来形成重影；这里改成高对比渐变卡 + 发丝描边 + 中性投影，任何设备上都干净可读。
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(14.dp, shape, ambientColor = shadowColor, spotColor = shadowColor)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    if (dark) {
                        listOf(Color(0xFF1F2028), Color(0xFF15161B))
                    } else {
                        listOf(Color(0xFFFFFFFF), Color(0xFFF4F4F7))
                    },
                ),
            )
            .border(
                1.dp,
                MaterialTheme.colorScheme.onSurface.copy(alpha = if (dark) 0.10f else 0.06f),
                shape,
            )
            .clickable(onClick = onOpen),
    ) {        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CoverImage(
                    track = track,
                    accent = accent,
                    cornerRadius = 12.dp,
                    targetPx = 128,
                    overridePath = coverPath,
                    modifier = Modifier.size(42.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = artist + " · " + stringResource(if (playing) R.string.sacf254 else R.string.sa2d930),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(4.dp))
                MiniTransportButton(
                    imageVector = Icons.Filled.SkipPrevious,
                    description = stringResource(R.string.s579321),
                    onClick = onPrev,
                )
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .pressScale(onPress = onToggle)
                        .clip(CircleShape)
                        .background(accent),
                    contentAlignment = Alignment.Center,
                ) {
                    if (buffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = fg,
                        )
                    } else {
                        Icon(
                            imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = stringResource(if (playing) R.string.s8d63ef else R.string.sb85270),
                            tint = fg,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                MiniTransportButton(
                    imageVector = Icons.Filled.SkipNext,
                    description = stringResource(R.string.scfd960),
                    onClick = onNext,
                )
            }
            // 发丝进度条贴在玻璃底边
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(frac)
                        .height(2.dp)
                        .background(accent),
                )
            }
        }
    }
}

@Composable
private fun MiniTransportButton(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = description,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp),
        )
    }
}

// ── 全屏「正在播放」页 ─────────────────────────────────────────────────────

@Composable
private fun NowPlayingSheet(
    state: MusicUiState,
    accent: Color,
    onClose: () -> Unit,
    onToggle: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Int) -> Unit,
    onToggleRepeat: () -> Unit,
    onSetSleep: (Int) -> Unit,
    onEditCover: () -> Unit,
) {
    val dark = LocalDarkTheme.current
    val context = LocalContext.current
    val current = state.tracks.getOrNull(state.currentIndex)
    val canvas = MaterialTheme.colorScheme.background
    val fg = onAccent(accent)

    BackHandler(onBack = onClose)

    // 拖动进度时用本地比例，松手才真正 seek
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    val duration = state.durationMs
    val shownFraction = dragFraction ?: if (duration > 0) state.positionMs.toFloat() / duration else 0f
    val enabled = duration > 0 && current != null

    // 背景：封面小图放大（天然模糊）+ 强调色氛围层 + 画布色压暗
    val bgBitmap: ImageBitmap? = current?.let { c ->
        (state.coverOverrides[c.url] ?: c.cover.takeIf { it.isNotEmpty() })?.let { path ->
            remember(path) { decodeImage(context, path, 24) }
        }
    }

    Box(
        // 根节点必须可命中：纯 background 的 Box 不参与 hit test，点击会穿透到下层列表误切歌
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {},
    ) {
        if (bgBitmap != null) {
            Image(
                bitmap = bgBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            renderEffect = BlurEffect(120f, 120f, TileMode.Clamp)
                        }
                    },
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        if (dark) {
                            Brush.verticalGradient(listOf(DarkGradientTop, DarkGradientMid, DarkGradientBottom))
                        } else {
                            Brush.verticalGradient(listOf(LightGradientTop, LightGradientMid, LightGradientBottom))
                        },
                    ),
            )
        }
        // 氛围层：顶部强调色晕开，向下过渡到画布色，保证标题区对比度
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to accent.copy(alpha = if (dark) 0.40f else 0.26f),
                        0.42f to canvas.copy(alpha = if (dark) 0.74f else 0.82f),
                        1f to canvas.copy(alpha = if (dark) 0.97f else 0.95f),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlassIconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = stringResource(R.string.s7c2e9a),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.sacf254),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.size(44.dp))
            }

            // 封面区：占据剩余空间的上半部分，重心略偏上
            Spacer(Modifier.weight(0.6f))
            if (current != null) {
                CoverImage(
                    track = current,
                    accent = accent,
                    cornerRadius = 26.dp,
                    targetPx = 1000,
                    overridePath = state.coverOverrides[current.url],
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .fillMaxWidth(0.84f)
                        .aspectRatio(1f)
                        .shadow(
                            24.dp,
                            squircle(26.dp),
                            ambientColor = accent.copy(alpha = 0.55f),
                            spotColor = accent.copy(alpha = 0.35f),
                        )
                        // 长按封面：输入网易云链接/ID 更换封面
                        .pointerInput(current.url) {
                            detectTapGestures(onLongPress = { onEditCover() })
                        },
                )
            } else {
                Spacer(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .fillMaxWidth(0.84f)
                        .aspectRatio(1f),
                )
            }

            Spacer(Modifier.height(26.dp))

            // 歌名 / 歌手 / 序号
            Text(
                text = current?.title ?: stringResource(R.string.s42ce5d),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = current?.artist?.ifEmpty { stringResource(R.string.echo_unknown_artist) }
                        ?: stringResource(R.string.s4e52e0),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (current != null) {
                    Text(
                        text = stringResource(
                            R.string.echo_track_ratio_fmt,
                            state.currentIndex + 1,
                            state.tracks.size,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    )
                }
            }

            Spacer(Modifier.weight(0.4f))

            // 进度条 + 时间
            SeekLine(
                fraction = shownFraction,
                accent = accent,
                dim = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                onScrub = { frac ->
                    if (enabled) {
                        dragFraction = frac
                        onSeek((frac * duration).toInt())
                    }
                },
                onScrubEnd = { dragFraction = null },
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = formatTime(
                        if (dragFraction != null) (shownFraction * duration).toInt() else state.positionMs,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = formatTime(state.durationMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(14.dp))

            // 传输控制：上一首 / 播放暂停 / 下一首
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MiniTransportButton(
                    imageVector = Icons.Filled.SkipPrevious,
                    description = stringResource(R.string.s579321),
                    onClick = onPrev,
                )
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .pressScale(onPress = onToggle)
                        .shadow(
                            16.dp,
                            CircleShape,
                            ambientColor = accent.copy(alpha = 0.55f),
                            spotColor = accent.copy(alpha = 0.35f),
                        )
                        .clip(CircleShape)
                        .background(accent),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(30.dp),
                            strokeWidth = 3.dp,
                            color = fg,
                        )
                    } else {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = stringResource(
                                if (state.isPlaying) R.string.s8d63ef else R.string.sb85270,
                            ),
                            tint = fg,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }
                MiniTransportButton(
                    imageVector = Icons.Filled.SkipNext,
                    description = stringResource(R.string.scfd960),
                    onClick = onNext,
                )
            }

            Spacer(Modifier.height(18.dp))

            // 三个可读的开关胶囊：循环 / 定时 / 封面（替代一排难辨认的灰图标）
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PillToggle(
                    text = stringResource(
                        if (state.repeatMode == RepeatMode.ALL) R.string.s700e98 else R.string.s7e91d9,
                    ),
                    active = state.repeatMode == RepeatMode.ONE,
                    accent = accent,
                    onClick = onToggleRepeat,
                    modifier = Modifier.weight(1f),
                    icon = {
                        Icon(
                            imageVector = if (state.repeatMode == RepeatMode.ALL) {
                                Icons.Outlined.Repeat
                            } else {
                                Icons.Outlined.RepeatOne
                            },
                            contentDescription = null,
                            tint = LocalContentColor.current,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
                PillToggle(
                    text = if (state.sleepMinutes > 0) {
                        stringResource(R.string.sleep_minutes_fmt, state.sleepMinutes)
                    } else {
                        stringResource(R.string.echo_sleep_short)
                    },
                    active = state.sleepMinutes > 0,
                    accent = accent,
                    onClick = {
                        val next = when (state.sleepMinutes) {
                            0 -> 30
                            30 -> 60
                            else -> 0
                        }
                        onSetSleep(next)
                    },
                    modifier = Modifier.weight(1f),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = LocalContentColor.current,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
                PillToggle(
                    text = stringResource(R.string.echo_cover_short),
                    active = false,
                    accent = accent,
                    onClick = onEditCover,
                    modifier = Modifier.weight(1f),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Photo,
                            contentDescription = null,
                            tint = LocalContentColor.current,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

// ── 进度条：4dp 轨道 + 12dp 圆形滑块，支持点击跳转与横向拖动 ────────────────

@Composable
private fun SeekLine(
    fraction: Float,
    accent: Color,
    dim: Color,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onScrub: (Float) -> Unit,
    onScrubEnd: () -> Unit,
) {
    var dragging by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .height(28.dp)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width).coerceIn(0f, 1f)
                    onScrub(frac)
                    onScrubEnd()
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        dragging = true
                        onScrub((offset.x / size.width).coerceIn(0f, 1f))
                    },
                    onDragEnd = {
                        dragging = false
                        onScrubEnd()
                    },
                    onDragCancel = {
                        dragging = false
                        onScrubEnd()
                    },
                ) { change, _ ->
                    onScrub((change.position.x / size.width).coerceIn(0f, 1f))
                    change.consume()
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 4.dp.toPx()
            val y = size.height / 2f
            val x = size.width * fraction.coerceIn(0f, 1f)
            drawLine(dim, Offset(0f, y), Offset(size.width, y), stroke, StrokeCap.Round)
            drawLine(accent, Offset(0f, y), Offset(x, y), stroke, StrokeCap.Round)
            drawCircle(
                color = accent,
                radius = (if (dragging) 8.dp else 6.dp).toPx(),
                center = Offset(x, y),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = (if (dragging) 3.dp else 2.dp).toPx(),
                center = Offset(x, y),
            )
        }
    }
}

// 长按封面弹窗：输入网易云歌曲链接/ID → 获取封面图并持久化
@Composable
private fun CoverFetchDialog(
    onDismiss: () -> Unit,
    onSubmit: (input: String, onResult: (Boolean, String) -> Unit) -> Unit,
) {
    var input by remember { mutableStateOf("") }
    var fetching by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }

    LumiDialog(
        onDismissRequest = { if (!fetching) onDismiss() },
        title = stringResource(R.string.music_cover_title),
        actions = {
            LumiDialogButtons {
                SecondaryButton(
                    text = stringResource(R.string.s625fb2),
                    onClick = onDismiss,
                    enabled = !fetching,
                    modifier = Modifier.weight(1f),
                )
                PrimaryPillButton(
                    text = stringResource(R.string.music_cover_ok),
                    onClick = {
                        fetching = true
                        errorText = ""
                        onSubmit(input) { ok, message ->
                            fetching = false
                            if (ok) {
                                onDismiss()
                            } else {
                                errorText = message
                            }
                        }
                    },
                    enabled = !fetching && input.isNotBlank(),
                    loading = fetching,
                    modifier = Modifier.weight(1f),
                )
            }
        },
    ) {
        AppTextField(
            value = input,
            onValueChange = { input = it; errorText = "" },
            hint = stringResource(R.string.music_cover_hint),
            enabled = !fetching,
            isError = errorText.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        )
        if (errorText.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

// 添加音乐弹窗：双模式（网易云 id 解析 / 上传音源文件），逻辑对标网页端 music-add-dialog
@Composable
private fun MusicAddDialog(
    viewModel: MusicViewModel,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf("id") } // "id" = 链接解析；"file" = 上传音源
    var busy by remember { mutableStateOf(false) }
    var phaseRes by remember { mutableStateOf(0) } // 进行中阶段文案资源 id
    var resolved by remember { mutableStateOf(false) } // id 模式：已解析并预下载音源
    var resolvedNotice by remember { mutableStateOf("") }
    var fileNotice by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }

    var idInput by remember { mutableStateOf("") }
    var fileBytes by remember { mutableStateOf<ByteArray?>(null) }
    var fileExt by remember { mutableStateOf("mp3") }
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var done by remember { mutableStateOf(false) }
    var lyricCount by remember { mutableStateOf(0) }
    var showTokenDialog by remember { mutableStateOf(false) } // 标题 ⓘ：GitHub Token 设置

    // 成功后 2.6s 自动关闭（对齐网页端）
    LaunchedEffect(done) {
        if (done) {
            delay(2600)
            onDismiss()
        }
    }

    // SAF 选择音频文件：读 bytes + 60MB 校验 + 取文件名/扩展名
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalStateException(context.getString(R.string.music_add_err_read_file))
            if (bytes.size > MusicUploader.MAX_AUDIO_SIZE) {
                errorText = context.getString(R.string.music_add_err_too_large)
                return@runCatching
            }
            var name = uri.lastPathSegment ?: "audio"
            runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) c.getString(idx)?.let { name = it }
                    }
                }
            }
            fileBytes = bytes
            fileExt = name.substringAfterLast('.', "").lowercase().ifEmpty { "mp3" }
            fileNotice = context.getString(
                R.string.music_add_file_fmt,
                name,
                "%.1f".format(bytes.size / 1024f / 1024f),
            )
            errorText = ""
        }.onFailure {
            if (errorText.isEmpty()) errorText = context.getString(R.string.music_add_err_read_file)
        }
    }

    LumiDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = stringResource(R.string.music_add_title),
        // 标题右侧 ⓘ：GitHub Token 设置入口（应用内换 Token，免重编译）
        titleTrailing = {
            val interaction = remember { MutableInteractionSource() }
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = stringResource(R.string.music_token_edit),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(22.dp)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = { showTokenDialog = true },
                    ),
            )
        },
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            // 模式切换：选中 primary 底白字，未选中灰底
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModePill(
                    text = stringResource(R.string.music_add_mode_id),
                    selected = mode == "id",
                    enabled = !busy,
                    onClick = { mode = "id"; errorText = "" },
                )
                ModePill(
                    text = stringResource(R.string.music_add_mode_file),
                    selected = mode == "file",
                    enabled = !busy,
                    onClick = { mode = "file"; errorText = "" },
                )
            }
            Spacer(Modifier.height(14.dp))

            if (mode == "id") {
                Text(
                    text = stringResource(R.string.music_add_id_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                AppTextField(
                    value = idInput,
                    onValueChange = { idInput = it; errorText = "" },
                    hint = stringResource(R.string.music_add_id_hint),
                    enabled = !busy && !resolved,
                    isError = errorText.isNotEmpty(),
                    soft = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (!resolved) {
                    Spacer(Modifier.height(10.dp))
                    PrimaryPillButton(
                        text = stringResource(R.string.music_add_resolve),
                        onClick = {
                            busy = true
                            phaseRes = R.string.music_add_phase_resolving
                            errorText = ""
                            viewModel.resolveId(
                                idInput.trim(),
                                onPhase = { phaseRes = it },
                            ) { ok, msg, t, a ->
                                busy = false
                                phaseRes = 0
                                if (ok) {
                                    resolved = true
                                    resolvedNotice = msg
                                    if (title.isBlank()) title = t
                                    if (artist.isBlank()) artist = a
                                } else {
                                    errorText = msg
                                }
                            }
                        },
                        enabled = !busy && idInput.isNotBlank(),
                        loading = busy,
                        fullWidth = true,
                    )
                } else {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = resolvedNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                // file 模式：点击选文件
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                        .clickable(enabled = !busy) { filePicker.launch(arrayOf("audio/*")) }
                        .padding(horizontal = 14.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = fileNotice.ifEmpty { stringResource(R.string.music_add_file_pick) },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (fileNotice.isEmpty()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            AppTextField(
                value = title,
                onValueChange = { title = it; errorText = "" },
                hint = stringResource(R.string.music_add_title_hint),
                enabled = !busy && !done,
                isError = errorText.isNotEmpty(),
                soft = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            AppTextField(
                value = artist,
                onValueChange = { artist = it; errorText = "" },
                hint = stringResource(R.string.music_add_artist_hint),
                enabled = !busy && !done,
                isError = errorText.isNotEmpty(),
                soft = true,
                modifier = Modifier.fillMaxWidth(),
            )

            if (errorText.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Spacer(Modifier.height(16.dp))
            if (done) {
                // 成功态：对勾 + 提示（2.6s 后自动关闭）
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.music_add_done),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (lyricCount > 0) {
                            stringResource(R.string.music_add_lyrics_fmt, lyricCount)
                        } else {
                            stringResource(R.string.music_add_no_lyrics)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.music_add_deploy_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                PrimaryPillButton(
                    text = stringResource(R.string.music_add_submit),
                    onClick = {
                        // 校验顺序对齐网页端：元信息 → 音源
                        val validationError = when {
                            title.isBlank() || artist.isBlank() -> context.getString(R.string.music_add_err_need_meta)
                            mode == "id" && !resolved -> context.getString(R.string.music_add_err_need_resolve)
                            mode == "file" && fileBytes == null -> context.getString(R.string.music_add_err_need_file)
                            else -> ""
                        }
                        if (validationError.isNotEmpty()) {
                            errorText = validationError
                        } else {
                            busy = true
                            phaseRes = R.string.music_add_phase_lyrics
                            errorText = ""
                            viewModel.submitSong(
                                if (mode == "id") idInput.trim() else null,
                                fileBytes,
                                fileExt,
                                title.trim(),
                                artist.trim(),
                                onPhase = { phaseRes = it },
                            ) { ok, count, errMsg ->
                                busy = false
                                phaseRes = 0
                                if (ok) {
                                    done = true
                                    lyricCount = count
                                } else {
                                    errorText = errMsg
                                }
                            }
                        }
                    },
                    enabled = !busy,
                    loading = busy,
                    fullWidth = true,
                )
                if (busy && phaseRes != 0) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(phaseRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.music_add_foot),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
            }
        }
    }

    if (showTokenDialog) {
        GitHubTokenDialog(onDismiss = { showTokenDialog = false })
    }
}

// GitHub Token 设置弹窗：应用内注入 / 替换上传 Token（免改代码重编译），样式与统一弹层一致。
// Token 保存在应用私有 SharedPreferences，优先于编译内置值；清除后回退内置。
@Composable
private fun GitHubTokenDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val savedToken = remember { MusicUploader.savedToken(context) }
    var input by remember { mutableStateOf("") }

    LumiDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.music_token_title),
        actions = {
            LumiDialogButtons {
                if (savedToken != null) {
                    SecondaryButton(
                        text = stringResource(R.string.music_token_clear),
                        onClick = {
                            MusicUploader.clearToken(context)
                            Toast.makeText(context, R.string.music_token_cleared, Toast.LENGTH_SHORT).show()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                PrimaryPillButton(
                    text = stringResource(R.string.music_token_save),
                    onClick = {
                        MusicUploader.saveToken(context, input.trim())
                        Toast.makeText(context, R.string.music_token_saved, Toast.LENGTH_SHORT).show()
                        onDismiss()
                    },
                    enabled = input.isNotBlank(),
                    modifier = Modifier.weight(1f),
                )
            }
        },
    ) {
        Text(
            text = if (savedToken == null) {
                stringResource(R.string.music_token_desc_builtin)
            } else {
                stringResource(R.string.music_token_desc_custom, MusicUploader.maskToken(savedToken))
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        AppTextField(
            value = input,
            onValueChange = { input = it },
            hint = stringResource(R.string.music_token_hint),
            soft = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// 模式切换胶囊：选中品牌蓝底白字 / 未选中灰底（同操作胶囊风格）
@Composable
private fun ModePill(
    text: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val dark = LocalDarkTheme.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) {
                    if (dark) AccentPaper else AccentInk
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                },
            )
            .clickable(enabled = enabled && !selected) { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) {
                if (dark) AccentInk else Color.White
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}
