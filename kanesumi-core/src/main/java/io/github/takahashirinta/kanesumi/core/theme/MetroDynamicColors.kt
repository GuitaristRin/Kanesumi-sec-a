package io.github.takahashirinta.kanesumi.core.theme

import android.content.Context
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.luminance
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

// MetroColors.system 的实现：Kanesumi 明度 + 壁纸色相。
//
// 两个输入都用 shade 500 —— API 31 起就有、与深浅配置无关（真机 dump 已核，
// 参 docs/research/2026-11-28-material-you-mapping.md），一条路径覆盖 31+，
// 不再分 34+ 成对资源与 31-33 阶梯补档两套逻辑。

/** 中性层最多带这么多色度（CIE LCh）：看得出壁纸色调，仍读作灰。 */
private const val SurfaceChromaMax = 6f

/** 文字几乎不带色：近黑近白才是 Kanesumi 可读性的来源。 */
private const val TextChromaMax = 2f

/** 强调色的最低色度。系统 accent1 是 TonalSpot 的柔和色，直接用就是「发闷」的那一半原因。 */
private const val AccentChromaMin = 48f

/** 低于此色度视为无彩壁纸（灰 / 黑白照片）。 */
private const val AccentChromaNeutral = 10f

/** 强调色作文字 / 指示条时对表面的最低对比度（WCAG AA 正文）。 */
private const val AccentContrastMin = 4.5f

internal fun systemColors(context: Context, dark: Boolean): MetroColors? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    fun read(id: Int) = Color(context.resources.getColor(id, context.theme))
    return wallpaperTinted(
        base = if (dark) MetroColors.dark() else MetroColors.light(),
        accent = read(android.R.color.system_accent1_500),
        neutral = read(android.R.color.system_neutral1_500),
    )
}

/** 保留 [base] 每个槽位的明度，换上壁纸色相；状态色与按压色不随壁纸变。 */
internal fun wallpaperTinted(base: MetroColors, accent: Color, neutral: Color): MetroColors {
    val hue = neutral.toLch()
    fun surface(c: Color) = c.retinted(hue, minOf(hue.chroma, SurfaceChromaMax))
    fun text(c: Color) = c.retinted(hue, minOf(hue.chroma, TextChromaMax))
    val background = surface(base.background)
    val surface = surface(base.surface)
    val primary = readableAccent(accent, base.primary, listOf(background, surface), lighten = !base.isLight)
    return base.copy(
        background = background,
        surface = surface,
        surfaceVariant = surface(base.surfaceVariant),
        divider = surface(base.divider),
        controlFill = surface(base.controlFill),
        primary = primary,
        onPrimary = metroContentColorFor(primary),
        onBackground = text(base.onBackground),
        onSurface = text(base.onSurface),
        onSurfaceVariant = text(base.onSurfaceVariant),
    )
}

/**
 * 从中等明度出发，浅色往暗、深色往亮走，取第一个对所有底色都够对比度的明度。
 * 壁纸近乎无彩时色相没有意义，硬拉色度会凭空造出一个颜色，退回出厂强调色。
 */
private fun readableAccent(accent: Color, fallback: Color, grounds: List<Color>, lighten: Boolean): Color {
    val source = accent.toLch()
    if (source.chroma < AccentChromaNeutral) return fallback
    val chroma = maxOf(source.chroma, AccentChromaMin)
    var tone = if (lighten) 60f else 50f
    while (tone in 0f..100f) {
        val candidate = lchInGamut(tone, chroma, source.hue)
        if (grounds.all { contrast(candidate, it) >= AccentContrastMin }) return candidate
        tone += if (lighten) 2f else -2f
    }
    return fallback
}

private class Lch(val tone: Float, val chroma: Float, val hue: Float)

private fun Color.toLch(): Lch {
    val lab = convert(ColorSpaces.CieLab)
    return Lch(lab.red, hypot(lab.green, lab.blue), atan2(lab.blue, lab.green))
}

private fun Color.retinted(hue: Lch, chroma: Float): Color =
    lchInGamut(toLch().tone, chroma, hue.hue).copy(alpha = alpha)

/**
 * 降色度直到落进 sRGB，保明度与色相。Lab→sRGB 越界时 Compose 会逐分量裁剪，
 * 裁剪后明度会变、色相会偏；用往返比较判出越界，再降色度重试。
 */
private fun lchInGamut(tone: Float, chroma: Float, hue: Float): Color {
    // 端点不带色：Lab→sRGB 在 L* 0 附近裁剪后往返误差仍小于阈值，纯黑会被染成 #030009
    // （XQ-ES72 实测），丢掉 Lumia 方案的 OLED 纯黑。
    if (tone <= 1f || tone >= 99f) return lch(tone, 0f, hue)
    var c = chroma
    while (c > 0f) {
        val out = lch(tone, c, hue)
        val back = out.toLch()
        if (abs(back.tone - tone) < 0.5f && abs(back.chroma - c) < 1f) return out
        c -= 1f
    }
    return lch(tone, 0f, hue)
}

private fun lch(tone: Float, chroma: Float, hue: Float): Color =
    Color(tone.coerceIn(0f, 100f), chroma * cos(hue), chroma * sin(hue), colorSpace = ColorSpaces.CieLab)
        .convert(ColorSpaces.Srgb)

private fun contrast(a: Color, b: Color): Float {
    val la = a.luminance(); val lb = b.luminance()
    return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}
