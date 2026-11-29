package io.github.takahashirinta.kanesumi.core.theme

import android.content.Context
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.luminance
import kotlin.math.pow
import kotlin.math.roundToInt

val DefaultMetroAccent = Color(0xFF2D6FE0)

/** 禁用态前景的不透明度。0.38 只有 2.2:1，读不出字；0.5 浅色 3.1:1、深色 4.4:1，仍明显弱于可用态。 */
const val MetroDisabledAlpha = 0.5f

/**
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

    fun contentColorFor(container: Color): Color = when (container) {
        primary -> onPrimary
        controlFill, surface, surfaceVariant -> onSurface
        background -> onBackground
        Color.Transparent -> onSurface
        else -> metroContentColorFor(container)
    }

    companion object {
        /** 参主仓 K-79：纯黑内容、#171717 chrome、#333333 控件，强调色暗色取 Light1。 */
        fun dark(accent: Color = DefaultMetroAccent): MetroColors = MetroColors(primary = lightAccent(accent))

        /**
         * 试验性 Material You 完整映射：读框架公开资源 `@android:color/system_*`
         * 的壁纸派生色，映射进 MetroColors 的语义槽。不经 material3 —— 库的零 M3
         * 铁律不破；资源本身是公开 API 面。
         *
         * 机制（真机 dump + material3 源码双重核实，见
         * docs/research/2026-11-28-material-you-mapping.md）：
         * - **API 34+**：深浅色是成对的独立资源（`system_background_light` /
         *   `system_background_dark` 等），任意配置下都能读，没有极性耦合；
         *   逐槽取 material3 `dynamicLight/DarkColorScheme34` 的同名槽位。
         * - **API 31-33**：只有 0/10/50/…/1000 十三档固定 tone 阶梯
         *   （shade N ≈ tone 100−N/10，与 config 无关——真机实测夜模式下
         *   neutral1_10 仍是近白，勿信「夜模式 tone 反转」的以讹传讹）。
         *   m3 的做法是对缺档（98/6 等）用 CIE L* 色调手术在 shade-600 的
         *   色相色度上补档，照搬其公式（Apache-2.0）。
         *
         * 与 m3 的两处刻意分歧，都源自 Kanesumi 自己的设计语言：
         * - onPrimary 用 [metroContentColorFor] 按亮度选黑白 —— Ncrust 验证过的
         *   对比度做法，不信任 onPrimary 固定配对在极端强调色下的表现；
         * - pressTint / controlFill 沿用 light()/dark() 的极性模板 —— 按压反馈与
         *   控件底色是交互语言不是主题色，不随壁纸变。
         *
         * 返回 null 当 SDK < 31：没有权威取色来源，回落策略（用哪个预设）是宿主
         * 的产品决策，库不代答。壁纸变更不会自动触发重组，强调色在下次进入主题
         * 时刷新 —— 与 material3 动态色的行为一致。
         */
        fun system(context: Context, dark: Boolean): MetroColors? = when {
            Build.VERSION.SDK_INT >= 34 -> fromPairedResources(context, dark)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> fromTonalShades(context, dark)
            else -> null
        }

        /** API 34+：深浅色成对资源直读，槽位对齐 material3 dynamicColorScheme34。 */
        private fun fromPairedResources(context: Context, dark: Boolean): MetroColors {
            fun shade(id: Int): Color = Color(context.resources.getColor(id, context.theme))
            return if (dark) MetroColors(
                background = shade(android.R.color.system_background_dark),
                surface = shade(android.R.color.system_surface_dark),
                surfaceVariant = shade(android.R.color.system_surface_variant_dark),
                divider = shade(android.R.color.system_outline_variant_dark),
                primary = shade(android.R.color.system_primary_dark),
                onBackground = shade(android.R.color.system_on_background_dark),
                onSurface = shade(android.R.color.system_on_surface_dark),
                onSurfaceVariant = shade(android.R.color.system_on_surface_variant_dark),
                pressTint = Color(0x22FFFFFF),
            ) else MetroColors(
                background = shade(android.R.color.system_background_light),
                surface = shade(android.R.color.system_surface_light),
                surfaceVariant = shade(android.R.color.system_surface_variant_light),
                divider = shade(android.R.color.system_outline_variant_light),
                primary = shade(android.R.color.system_primary_light),
                onBackground = shade(android.R.color.system_on_background_light),
                onSurface = shade(android.R.color.system_on_surface_light),
                onSurfaceVariant = shade(android.R.color.system_on_surface_variant_light),
                pressTint = Color(0x22000000),
                controlFill = Color.Black.copy(alpha = 0.2f),
            )
        }

        /**
         * API 31-33：固定 tone 阶梯 + 缺档补 tone。MetroColors 用到的槽位取
         * material3 `dynamicLight/DarkColorScheme31` 的同名槽位
         * （primary = accent 阶梯 40/80，其余全走 neutralVariant 阶梯）。
         */
        private fun fromTonalShades(context: Context, dark: Boolean): MetroColors {
            fun shade(id: Int): Color = Color(context.resources.getColor(id, context.theme))
            val primary40 = shade(android.R.color.system_accent1_600)
            val primary80 = shade(android.R.color.system_accent1_200)
            val variant98 = shade(android.R.color.system_neutral2_600).withTone(98f)
            val variant90 = shade(android.R.color.system_neutral2_100)
            val variant80 = shade(android.R.color.system_neutral2_200)
            val variant30 = shade(android.R.color.system_neutral2_700)
            val variant10 = shade(android.R.color.system_neutral2_900)
            val variant6 = shade(android.R.color.system_neutral2_600).withTone(6f)
            return if (dark) MetroColors(
                background = variant6,
                surface = variant6,
                surfaceVariant = variant30,
                divider = variant30,
                primary = primary80,
                onBackground = variant90,
                onSurface = variant90,
                onSurfaceVariant = variant80,
                pressTint = Color(0x22FFFFFF),
            ) else MetroColors(
                background = variant98,
                surface = variant98,
                surfaceVariant = variant90,
                divider = variant80,
                primary = primary40,
                onBackground = variant10,
                onSurface = variant10,
                onSurfaceVariant = variant30,
                pressTint = Color(0x22000000),
                controlFill = Color.Black.copy(alpha = 0.2f),
            )
        }

        /** 浅色方案（默认）。中性色参主仓 colors.rs；次级文字与控件底按对比度纪律加深 / 减淡。 */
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
    }
}

/** 比较实际黑白对比度，避免绿色/琥珀等强调底仍被强制配白字。 */
fun metroContentColorFor(container: Color): Color {
    val luminance = container.luminance()
    return if ((luminance + 0.05f) / 0.05f >= 1.05f / (luminance + 0.05f)) Color.Black else Color.White
}

// 主仓 accent.rs 的 Light1 模型：保留色相，V 越界后降低饱和度；并非 Windows 闭源色相算法。
private fun lightAccent(base: Color): Color {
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

/**
 * 把颜色重定到 CIE L* = [tone]，保色相与色度。API 31-33 的 shade 阶梯缺
 * 98/6 这类 tone，m3 的补档法就是在 shade-600 的 Lab 坐标上改 L* ——
 * 公式移植自 material3 DynamicTonalPalette.android.kt 的 setLuminance（AOSP，
 * Apache-2.0），含 monet 的 labInvf / delinearized 助手。
 */
private fun Color.withTone(tone: Float): Color {
    if ((tone < 0.0001f) or (tone > 99.9999f)) {
        val y = 100f * labInvf((tone + 16f) / 116f)
        val component = delinearized(y)
        return Color(component, component, component)
    }
    val sLab = convert(ColorSpaces.CieLab)
    return Color(tone, sLab.component2(), sLab.component3(), colorSpace = ColorSpaces.CieLab)
        .convert(ColorSpaces.Srgb)
}

/** monet ColorUtil.java 的 L* 反函数，见 m3 同名私有实现。 */
private fun labInvf(ft: Float): Float {
    val e = 216f / 24389f
    val kappa = 24389f / 27f
    val ft3 = ft * ft * ft
    return if (ft3 > e) ft3 else (116f * ft - 16f) / kappa
}

/** monet ColorUtils.java 的去线性化，见 m3 同名私有实现。 */
private fun delinearized(rgbComponent: Float): Int {
    val normalized = rgbComponent / 100f
    val d: Double = if (normalized <= 0.0031308f) {
        (normalized * 12.92f).toDouble()
    } else {
        1.055 * normalized.toDouble().pow(1.0 / 2.4) - 0.055
    }
    return (d * 255.0).roundToInt().coerceIn(0, 255)
}
