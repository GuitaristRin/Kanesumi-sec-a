package io.github.takahashirinta.kanesumi.controls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroTypography
import io.github.takahashirinta.kanesumi.core.theme.MetroDisabledAlpha
import io.github.takahashirinta.kanesumi.core.theme.MetroIcon
import io.github.takahashirinta.kanesumi.core.theme.MetroText

/**
 * 命令栏条目。`primary = false` 的条目进溢出菜单（Win10 Mobile 的 `...`）。
 *
 * [icon] 为空时只在溢出菜单里出文字项；溢出菜单不画图标槽位，避免一列空白。
 */
@Immutable
data class MetroCommand(
    val label: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val primary: Boolean = true,
)

/**
 * Metro 命令栏 —— UWP `CommandBar` 的移动端形态。
 *
 * 观感按 Win10 Mobile / Lumia 950 的底栏：高 56dp、满宽、底取 `surface`、
 * 主命令**图标在上、标签在下**、均分整行；右侧一枚 `⋯` 打开溢出菜单。没有任何
 * 圆角、投影或悬浮背板 —— Win10 Mobile 的命令栏就是贴着底边的一条色块。
 *
 * 溢出菜单复用 [MetroDropdownMenu]（Popup + 直角 surfaceVariant），锚到右下角，
 * 也就是贴在命令栏上沿展开；选中即关闭并回调，点外面 / 返回键由 Popup 的
 * `focusable = true` 兜住。
 *
 * 为什么均分而不是右对齐：桌面 UWP 的 CommandBar 把命令挤在右边，手机上一行只有
 * 三四件，均分才好点。Lumia 的底栏（Groove / 照片）都是均分。
 */
@Composable
fun MetroCommandBar(
    commands: List<MetroCommand>,
    modifier: Modifier = Modifier,
    background: Color = LocalMetroColors.current.surface,
    showOverflow: Boolean = true,
) {
    val colors = LocalMetroColors.current
    val primary = commands.filter { it.primary }
    val overflow = commands.filterNot { it.primary }
    var expanded by remember { mutableStateOf(false) }
    val hasOverflow = showOverflow && overflow.isNotEmpty()

    Box(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(background)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            primary.forEach { command ->
                CommandButton(command, colors.onSurface, Modifier.weight(1f))
            }
            if (hasOverflow) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clickable(role = Role.Button) { expanded = true },
                    contentAlignment = Alignment.Center,
                ) {
                    OverflowGlyph(tint = colors.onSurface, modifier = Modifier.size(20.dp))
                }
            }
        }
        if (hasOverflow) {
            MetroDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                alignment = Alignment.BottomEnd,
                modifier = Modifier.padding(end = 8.dp),
            ) {
                overflow.forEach { command ->
                    MetroDropdownMenuItem(
                        text = command.label,
                        enabled = command.enabled,
                        onClick = {
                            expanded = false
                            command.onClick()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CommandButton(command: MetroCommand, tint: Color, modifier: Modifier = Modifier) {
    val typography = LocalMetroTypography.current
    val alpha = if (command.enabled) 1f else MetroDisabledAlpha
    Column(
        modifier = modifier
            .height(56.dp)
            .clickable(enabled = command.enabled, role = Role.Button, onClick = command.onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val icon = command.icon
        if (icon != null) {
            MetroIcon(
                imageVector = icon,
                contentDescription = null,
                tint = tint.copy(alpha = tint.alpha * alpha),
                size = 20.dp,
            )
        }
        MetroText(
            text = command.label,
            style = typography.label,
            color = tint.copy(alpha = tint.alpha * alpha),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/** 溢出键：三枚方点，直角（不用图标字体）。 */
@Composable
private fun OverflowGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val r = 1.6.dp.toPx()
        val cy = size.height / 2f
        val gap = size.width * 0.3f
        repeat(3) { index ->
            drawCircle(tint, radius = r, center = Offset(size.width / 2f + (index - 1) * gap, cy))
        }
    }
}
