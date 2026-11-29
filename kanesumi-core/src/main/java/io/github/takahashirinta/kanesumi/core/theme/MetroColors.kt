package io.github.takahashirinta.kanesumi.core.theme

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

val DefaultMetroAccent = Color(0xFF2D6FE0)

/** 禁用态前景的不透明度。0.38 只有 2.2:1，读不出字；0.5 浅色 3.1:1、深色 4.4:1，仍明显弱于可用态。 */
const val MetroDisabledAlpha = 0.5f

/**
 * Kanesumi 配色：中性分层 + 单一强调色 + 一组不随强调色变化的语义状态色。
 *
 * 用工厂取完整方案：[light]（MetroTheme 默认）、[dark]、[system]（跟随壁纸）。
 * 直接调用构造函数时，未给的字段取暗色方案的值——这是 0.x 的历史语义，参数顺序也保持不变；
 * 新字段一律追加在末尾。
 *
 * 对比度纪律（[light] / [dark] 的取值依据，WCAG 相对亮度）：
 * 正文 ≥ 15:1，次级文字对背景 ≥ 7:1、对控件底 ≥ 4.5:1，强调色作文字 ≥ 4.5:1。
 */
@Immutable
data class MetroColors(
    val background: Color = Color(0xFF000000),
    val surface: Color = Color(0xFF171717),
    val surfaceVariant: Color = Color(0xFF333333),
    val divider: Color = Color(0xFF333333),
    val primary: Color = Color(0xFF3982FF),
    val onPrimary: Color = metroContentColorFor(primary),
    val onBackground: Color = Color.White,
    val onSurface: Color = Color.White,
    val onSurfaceVariant: Color = Color(0xFFB3B3B3),
    val pressTint: Color = Color(0x22FFFFFF),
    // 追加而不插入参数；Ncrust 的显式配色仍以其 surfaceVariant 作为控件底。
    val controlFill: Color = surfaceVariant,
    // 语义状态色（正典 §Ⅲ.3）：取 WinUI SystemFillColor Critical / Success / Caution，
    // 按背景明暗选档，自定义配色不传也拿到可读的一组。
    val error: Color = if (background.luminance() > 0.5f) Color(0xFFC42B1C) else Color(0xFFFF99A4),
    val success: Color = if (background.luminance() > 0.5f) Color(0xFF0F7B0F) else Color(0xFF6CCB5F),
    val warning: Color = if (background.luminance() > 0.5f) Color(0xFF9D5D00) else Color(0xFFFCE100),
) {
    val isLight: Boolean get() = background.luminance() > 0.5f

    /** 放在 [container] 上的前景色：已知底色用配对角色，其余按黑白对比度选。 */
    fun contentColorFor(container: Color): Color = when (container) {
        primary -> onPrimary
        controlFill, surface, surfaceVariant, Color.Transparent -> onSurface
        background -> onBackground
        else -> metroContentColorFor(container)
    }

    companion object {
        /** 浅色方案（默认）。中性色参主仓 colors.rs；次级文字与控件底按上面的对比度纪律加深 / 减淡。 */
        fun light(accent: Color = DefaultMetroAccent): MetroColors = MetroColors(
            background = Color(0xFFFAFAFA),
            surface = Color.White,
            surfaceVariant = Color(0xFFF0F0F0),
            divider = Color(0xFFD6D6D6),
            primary = accent,
            onBackground = Color(0xFF1A1A1A),
            onSurface = Color(0xFF1A1A1A),
            // #5A5F66 只有 6.2:1，压到 7:1 以上；层级仍由 L* 36 对正文 L* 10 拉开。
            onSurfaceVariant = Color(0xFF50555C),
            pressTint = Color(0x22000000),
            // 黑 20% 叠在白上是 #C8C8C8：按钮成片发灰，占位字只剩 3.9:1。
            controlFill = Color(0xFFE0E0E0),
        )

        /** 暗色方案：参主仓 K-79 的 Lumia 中性层——纯黑内容、#171717 表面、#333333 控件，强调色取 Light1。 */
        fun dark(accent: Color = DefaultMetroAccent): MetroColors = MetroColors(primary = lightAccent(accent))

        /**
         * 跟随系统壁纸取色（Android 12+），SDK < 31 返回 null，回落用哪套方案由宿主决定。
         *
         * 只从系统色板取**色相**，明度全部沿用 [light] / [dark]：中性层带一点壁纸色调，
         * 强调色取壁纸主色并调到可读明度。不逐槽搬 Material You——它的中间调
         * （次级文字 tone 30/80、强调 tone 40）比 Kanesumi 对比度纪律低一档，
         * 真机上发闷（2026-11-28 负责人验收不通过）。参 docs/research/2026-11-28-material-you-mapping.md。
         *
         * 壁纸变化不会自动触发重组，下次进入主题时刷新，与 material3 动态色一致。
         */
        fun system(context: Context, dark: Boolean): MetroColors? = systemColors(context, dark)
    }
}

/** 比较实际黑白对比度，避免绿色/琥珀等强调底仍被强制配白字。 */
fun metroContentColorFor(container: Color): Color {
    val luminance = container.luminance()
    return if ((luminance + 0.05f) / 0.05f >= 1.05f / (luminance + 0.05f)) Color.Black else Color.White
}

// 主仓 accent.rs 的 Light1 模型：保留色相，V 越界后降低饱和度；并非 Windows 闭源色相算法。
internal fun lightAccent(base: Color): Color {
    val high = maxOf(base.red, base.green, base.blue)
    val low = minOf(base.red, base.green, base.blue)
    val delta = high - low
    val hue = when {
        delta == 0f -> 0f
        high == base.red -> ((base.green - base.blue) / delta).mod(6f)
        high == base.green -> (base.blue - base.red) / delta + 2f
        else -> (base.red - base.green) / delta + 4f
    } * 60f
    val scaled = high * 1.17f
    val saturation = if (high == 0f) 0f else delta / high
    return Color.hsv(hue, (saturation * if (scaled > 1f) 2f - scaled else 1f).coerceIn(0f, 1f),
        scaled.coerceIn(0f, 1f), base.alpha)
}
