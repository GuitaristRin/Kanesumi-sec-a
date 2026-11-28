package io.github.takahashirinta.kanesumi.core.theme

import android.content.Context
import android.os.Build
import androidx.compose.ui.graphics.Color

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
 */
fun MetroColors.Companion.system(context: Context, dark: Boolean): MetroColors? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    fun shade(id: Int): Color = Color(context.resources.getColor(id, context.theme))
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
