package io.github.takahashirinta.kanesumi.controls

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.MetroDisabledAlpha
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroTypography
import io.github.takahashirinta.kanesumi.core.theme.MetroText

/**
 * Metro 单选：20dp 圆环 + 8dp 内点，右侧标签。
 *
 * 为什么是圆的 —— UWP `RadioButton` 的正典几何就是圆环（唯一一个「不是直角」的基础控件），
 * 桌面扇区同样如此；Kanesumi 的直角铁律不覆盖这一颗。尺寸与 [MetroCheckBox] 同族
 * （20 / 1px / 8dp / 最小 32dp 高），并排摆放时基线与文字列对齐。
 *
 * 选中态用强调色画环 + 内点；禁用态整体降透明度、断开点击。
 */
@Composable
fun MetroRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalMetroColors.current
    val typography = LocalMetroTypography.current
    val ring = when {
        !enabled -> colors.onSurfaceVariant.copy(alpha = MetroDisabledAlpha)
        selected -> colors.primary
        else -> colors.divider
    }
    val labelColor = if (enabled) colors.onSurface else colors.onSurfaceVariant.copy(alpha = MetroDisabledAlpha)

    val draw = Modifier.drawBehind {
        val box = 20.dp.toPx()
        val stroke = 1.dp.toPx()
        val top = (size.height - box) / 2f
        val center = Offset(box / 2f, top + box / 2f)
        val radius = (box - stroke) / 2f
        drawCircle(color = ring, radius = radius, center = center, style = Stroke(width = stroke))
        if (selected) {
            drawCircle(color = ring, radius = box * 0.20f, center = center)
        }
    }

    val clickable = if (enabled && onClick != null) Modifier.clickable { onClick() } else Modifier

    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 120.dp, minHeight = 32.dp)
            .then(clickable)
            .then(draw)
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(20.dp))
        Spacer(Modifier.width(8.dp))
        MetroText(text = label, color = labelColor, style = typography.body)
    }
}
