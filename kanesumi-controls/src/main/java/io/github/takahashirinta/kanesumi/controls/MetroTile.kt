package io.github.takahashirinta.kanesumi.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.core.theme.MetroDisabledAlpha
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroTypography
import io.github.takahashirinta.kanesumi.core.theme.MetroIcon
import io.github.takahashirinta.kanesumi.core.theme.MetroText

/** 磁贴尺寸：Lumia 950 / Win10 Mobile 的 START 屏三档（逻辑 dp）。 */
enum class MetroTileSize(val width: Dp, val height: Dp) {
    Small(72.dp, 72.dp),
    Medium(152.dp, 152.dp),
    Wide(312.dp, 152.dp),
}

/**
 * Metro 磁贴：Lumia START 屏的那块直角色板。
 *
 * 观感按 Win10 Mobile / Lumia 950（用户 2026-12-09 指定）：**满块强调色**、直角、
 * 图标贴左上、标签压左下、`8dp` 内边；没有阴影、没有圆角、没有渐变。按下走
 * `LocalIndication` 的方块闪切（不是 M3 的波纹）。
 *
 * 为什么磁贴是移动端「对齐」的关键：桌面扇区的卡片是「纸色卡 + 淡描边 + 侧栏」，
 * 移动端没有侧栏也没有鼠标悬停，START 磁贴才是 Lumia 语汇的入口形态 —— 大色块、
 * 一眼可点、按颜色分组。
 *
 * [live] 为 true 时标签不显示（UWP 的 live tile 用内容本身占据版面），留给 `content`。
 */
@Composable
fun MetroTile(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: MetroTileSize = MetroTileSize.Medium,
    icon: ImageVector? = null,
    background: Color = LocalMetroColors.current.primary,
    contentColor: Color = LocalMetroColors.current.onPrimary,
    enabled: Boolean = true,
    live: Boolean = false,
    content: (@Composable () -> Unit)? = null,
) {
    val typography = LocalMetroTypography.current
    val bg = if (enabled) background else background.copy(alpha = background.alpha * MetroDisabledAlpha)
    val fg = if (enabled) contentColor else contentColor.copy(alpha = contentColor.alpha * MetroDisabledAlpha)
    val base = modifier
        .size(size.width, size.height)
        .background(bg)
    val withClick = if (enabled) base.clickable(onClick = onClick) else base

    Box(modifier = withClick) {
        if (content != null) {
            Box(Modifier.fillMaxSize()) { content() }
        } else {
            Column(Modifier.fillMaxSize().padding(8.dp)) {
                if (icon != null) {
                    MetroIcon(imageVector = icon, contentDescription = null, tint = fg, size = tileIcon(size))
                }
                if (!live) {
                    androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                    MetroText(
                        text = label,
                        color = fg,
                        style = tileLabel(typography, size),
                    )
                }
            }
        }
        if (live && label.isNotEmpty()) {
            // live tile 仍要把标签留给无障碍：视觉上不占版面，语义上有。
            MetroText(text = label, color = Color.Transparent, style = typography.caption,
                modifier = Modifier.align(Alignment.BottomStart))
        }
    }
}

private fun tileIcon(size: MetroTileSize): Dp = when (size) {
    MetroTileSize.Small -> 24.dp
    MetroTileSize.Medium -> 40.dp
    MetroTileSize.Wide -> 40.dp
}

private fun tileLabel(typography: io.github.takahashirinta.kanesumi.core.theme.MetroTypography, size: MetroTileSize): TextStyle =
    when (size) {
        MetroTileSize.Small -> typography.caption
        MetroTileSize.Medium -> typography.bodyStrong
        MetroTileSize.Wide -> typography.body
    }
