package io.github.takahashirinta.kanesumi.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * 字号阶梯。只有一套语义命名，按「这段字在页面里承担什么角色」取样式：
 *
 * | 样式 | sp / 行高 | 字重 | 用途 |
 * |---|---|---|---|
 * | header | 46 / 56 | Light | 封面级大标题 |
 * | pageHeading | 34 / 44 | Light | 页面标题（MetroAppBar） |
 * | title | 24 / 32 | Regular | 区块标题、对话框标题 |
 * | subtitle | 20 / 28 | Regular | 次级标题、卡片主文 |
 * | body | 16 / 24 | Regular | 正文、列表主文字、按钮 |
 * | bodyStrong | 16 / 24 | SemiBold | 正文里需要强调的一行 |
 * | caption | 14 / 20 | Regular | 列表副文字、说明 |
 * | label | 13 / 18 | Regular | 导航标签、角标——全库最小字号 |
 *
 * 为什么是这些数（2026-11-29 重构）：PezMax 真机反馈旧阶梯的 caption 13 / label 11
 * 「小的可怜」，正文 15 也低于 Android 16sp 的阅读惯例。新阶梯正文 16、下限 13，
 * 行高约 1.4× 字号——中文字面比拉丁文满，行距要更松才不挤。
 * 字重：34sp 及以上保留 Light（主仓 §112 的 Kanesumi 标题气质）；24sp 以下的中文 Light
 * 在手机上笔画发虚，标题改 Regular，强调用 bodyStrong 的字重而不是颜色。
 *
 * 旧的 M3 尺度轴（bodyLarge / bodySmall …）与 UWP 别名（base / subheader）
 * 只作为弃用别名保留到 1.0，参 docs/MIGRATION.md。
 */
@Immutable
data class MetroTypography(
    val header: TextStyle = style(46, 56, FontWeight.Light),
    val pageHeading: TextStyle = style(34, 44, FontWeight.Light),
    val title: TextStyle = style(24, 32),
    val subtitle: TextStyle = style(20, 28),
    val body: TextStyle = style(16, 24),
    val bodyStrong: TextStyle = style(16, 24, FontWeight.SemiBold),
    val caption: TextStyle = style(14, 20),
    val label: TextStyle = style(13, 18),
) {
    // 弃用别名按字号就近映射；除 headlineMedium 28 → title 24 外都不变小。
    @Deprecated("改用语义轴", ReplaceWith("title"))
    val headlineMedium: TextStyle get() = title

    @Deprecated("改用语义轴", ReplaceWith("title"))
    val titleLarge: TextStyle get() = title

    @Deprecated("改用语义轴", ReplaceWith("bodyStrong"))
    val titleMedium: TextStyle get() = bodyStrong

    @Deprecated("改用语义轴", ReplaceWith("body"))
    val bodyLarge: TextStyle get() = body

    @Deprecated("改用语义轴", ReplaceWith("caption"))
    val bodyMedium: TextStyle get() = caption

    @Deprecated("改用语义轴", ReplaceWith("label"))
    val bodySmall: TextStyle get() = label

    @Deprecated("UWP 别名，与 pageHeading 相同", ReplaceWith("pageHeading"))
    val subheader: TextStyle get() = pageHeading

    @Deprecated("UWP 别名", ReplaceWith("bodyStrong"))
    val base: TextStyle get() = bodyStrong
}

private fun style(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontSize = size.sp, lineHeight = lineHeight.sp, fontWeight = weight)
