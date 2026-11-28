package io.github.takahashirinta.kanesumi.core.theme

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

val DefaultMetroAccent = Color(0xFF2D6FE0)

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
    val onSurfaceVariant: Color = Color(0xFF9AA0A6),
    val pressTint: Color = Color(0x22FFFFFF),
    // 追加而不插入参数；Ncrust 的显式配色仍以其 surfaceVariant 作为控件底。
    val controlFill: Color = surfaceVariant,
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
         * 试验性 Material You 完整映射：API 31+ 从框架公开资源 `@android:color/system_*`
         * 读壁纸派生色，映射进 MetroColors 的语义槽。不经 material3 —— 库的零 M3 铁律
         * 不破；框架资源本身是 API 31 起公开的稳定面。
         *
         * 档位模型（依据 android-36 平台 jar 的 resources.arsc 实测浅色值 +
         * tone 反转推深色，逐槽记录见 docs/research/2026-11-28-material-you-mapping.md）：
         * - 浅色 config：shade N ≈ tone (100 − N/10)，如 accent1_600 = tone 40；
         * - 深色 config：中性档 tone 反转（shade N ≈ tone N/10），accent 档不变；
         *   故深色 background 取 neutral1_10（≈tone 10 的近黑），onBackground 取
         *   neutral1_900（≈tone 90 的浅灰）。深色实际观感是真机验收点。
         *
         * 与 m3 的三处刻意分歧，都源自 Kanesumi 自己的设计语言：
         * - surface（浅色）取 neutral1_0 而非与 background 同档 —— 保留 Kanesumi
         *   「表面比背景亮一档」的层级；
         * - onPrimary 用 [metroContentColorFor] 按亮度选黑白 —— Ncrust 验证过的
         *   对比度做法，不信任 onPrimary 固定配对在极端强调色下的表现；
         * - pressTint / controlFill 沿用 light()/dark() 的极性模板 —— 按压反馈与
         *   控件底色是交互语言不是主题色，不随壁纸变。
         *
         * 返回 null 当 SDK < 31：没有权威取色来源，回落策略（用哪个预设）是宿主
         * 的产品决策，库不代答。壁纸变更不会自动触发重组，强调色在下次进入主题
         * 时刷新 —— 与 material3 动态色的行为一致。
         *
         * 读取 config 必须钉死极性：system_* 资源按 uiMode 配置解析（夜模式下
         * 中性档 tone 反转），而宿主的深浅常常由设置驱动、与系统夜模式相反 ——
         * 直接用宿主 context 读，浅色系统里读出夜色板、反之亦然，整板全错
         * （真机实锤过）。createConfigurationContext 把 uiMode 与 [dark] 对齐。
         */
        fun system(context: Context, dark: Boolean): MetroColors? {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
            val config = Configuration(context.resources.configuration)
            config.uiMode = (config.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                (if (dark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO)
            val themed = context.createConfigurationContext(config)
            fun shade(id: Int): Color = Color(themed.resources.getColor(id, themed.theme))
            return if (dark) MetroColors(
                background = shade(android.R.color.system_neutral1_10),
                surface = shade(android.R.color.system_neutral2_10),
                surfaceVariant = shade(android.R.color.system_neutral2_300),
                divider = shade(android.R.color.system_neutral2_300),
                primary = shade(android.R.color.system_accent1_200),
                onBackground = shade(android.R.color.system_neutral1_900),
                onSurface = shade(android.R.color.system_neutral1_900),
                onSurfaceVariant = shade(android.R.color.system_neutral2_800),
                pressTint = Color(0x22FFFFFF),
            ) else MetroColors(
                background = shade(android.R.color.system_neutral1_50),
                surface = shade(android.R.color.system_neutral1_0),
                surfaceVariant = shade(android.R.color.system_neutral2_100),
                divider = shade(android.R.color.system_neutral2_200),
                primary = shade(android.R.color.system_accent1_600),
                onBackground = shade(android.R.color.system_neutral1_900),
                onSurface = shade(android.R.color.system_neutral1_900),
                onSurfaceVariant = shade(android.R.color.system_neutral2_700),
                pressTint = Color(0x22000000),
                controlFill = Color.Black.copy(alpha = 0.2f),
            )
        }

        /** 参主仓 colors.rs；尚未验收的浅色候选值不提前移植。 */
        fun light(accent: Color = DefaultMetroAccent): MetroColors = MetroColors(
            background = Color(0xFFFAFAFA),
            surface = Color.White,
            surfaceVariant = Color(0xFFF0F0F0),
            divider = Color(0xFFD6D6D6),
            primary = accent,
            onBackground = Color(0xFF1A1A1A),
            onSurface = Color(0xFF1A1A1A),
            onSurfaceVariant = Color(0xFF5A5F66),
            pressTint = Color(0x22000000),
            controlFill = Color.Black.copy(alpha = 0.2f),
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
