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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.MetroDisabledAlpha
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroTypography
import io.github.takahashirinta.kanesumi.core.theme.MetroText

/**
 * Metro 复选：20dp 直角方框 + 1px 描边 + 8dp 间距 + 右侧标签。
 *
 * 取值照桌面 `kanesumi-controls/src/check_box.rs`：`CHECKBOX_SIZE = 20`、
 * `CHECKBOX_STROKE = 1`、`CHECKBOX_BOX_GAP = 8`、`CHECKBOX_MIN_HEIGHT = 32`、
 * `CHECKBOX_MIN_WIDTH = 120`。勾选态是**实心强调色 + 白色对勾**（UWP 的行为），
 * 不是 M3 的「填充 + 圆角 + ripple」—— 直角不圆，按压走 `LocalIndication` 的方块闪切。
 *
 * 触控区最小 32dp 高（Win10 移动端 44dp 物理 ≈ 22dp 逻辑，这里给足手指余量）。
 * 未勾 / 勾选 / 禁用三态的几何完全一致，只有颜色变 —— 切换不重排。
 */
@Composable
fun MetroCheckBox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalMetroColors.current
    val typography = LocalMetroTypography.current
    val strokeColor = if (enabled) colors.divider else colors.onSurfaceVariant.copy(alpha = MetroDisabledAlpha)
    val boxFill = when {
        !enabled -> colors.controlFill.copy(alpha = MetroDisabledAlpha)
        checked -> colors.primary
        else -> Color.Transparent
    }
    val markColor = if (enabled) colors.onPrimary else colors.onSurfaceVariant.copy(alpha = MetroDisabledAlpha)
    val labelColor = if (enabled) colors.onSurface else colors.onSurfaceVariant.copy(alpha = MetroDisabledAlpha)

    val draw = Modifier.drawBehind {
        val box = 20.dp.toPx()
        val stroke = 1.dp.toPx()
        val top = (size.height - box) / 2f
        // 框：先铺底（勾选态是实心强调色），再描 1px 边。描边内缩半个线宽，避免被裁掉。
        if (boxFill != Color.Transparent) {
            drawRect(color = boxFill, topLeft = Offset(0f, top), size = Size(box, box))
        }
        drawRect(
            color = strokeColor,
            topLeft = Offset(stroke / 2f, top + stroke / 2f),
            size = Size(box - stroke, box - stroke),
            style = Stroke(width = stroke),
        )
        // 对勾：两段折线，坐标按 20dp 框归一化（UWP 的勾形比 M3 更靠左上）。
        if (checked) {
            val path = Path().apply {
                moveTo(box * 0.24f, top + box * 0.52f)
                lineTo(box * 0.42f, top + box * 0.70f)
                lineTo(box * 0.78f, top + box * 0.30f)
            }
            drawPath(path, color = markColor, style = Stroke(width = box * 0.12f))
        }
    }

    val clickable = if (enabled && onCheckedChange != null) {
        Modifier.clickable { onCheckedChange(!checked) }
    } else {
        Modifier
    }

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
