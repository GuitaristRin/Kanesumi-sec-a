package io.github.takahashirinta.kanesumi.controls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import kotlin.math.cos
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Metro 评分控件 —— UWP `RatingControl` 的移动端形态。
 *
 * 观感按 Win10 Mobile / Lumia 950：五枚**直角五角星**（没有圆角化、没有投影），
 * 已选星填实、未选星只描边，星距 8dp，触控区最小 48dp。语义只由填充表达 ——
 * UWP 的 RatingControl 也是这样，靠字形 `RatingStarFill` / `RatingStar` 切换。
 *
 * 交互：点按与横向拖动都改值。[allowHalf] 打开后取半星档，否则整星档。
 * 点按落在第 i 格就取 `i+1`（半星档按格内位置取 `.5` / `1.0`），拖动连续改值 ——
 * 与 UWP「按住可扫」的手感一致。
 *
 * 星形自己画（不引图标字体 / 不引 material-icons）：十点星，外半径 0.5、
 * 内半径 0.47，起点在正上方。填充与描边用同一个 Path，填充按 [value] 的比例裁切，
 * 这样半星是「真半格」而不是换字形。
 */
@Composable
fun MetroRatingControl(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    max: Int = 5,
    allowHalf: Boolean = false,
    enabled: Boolean = true,
    starSize: Dp = 28.dp,
    gap: Dp = 8.dp,
    filledColor: Color = LocalMetroColors.current.primary,
    emptyColor: Color = LocalMetroColors.current.onSurfaceVariant,
) {
    val empty = if (enabled) emptyColor else emptyColor.copy(alpha = emptyColor.alpha * 0.5f)
    val filled = if (enabled) filledColor else filledColor.copy(alpha = filledColor.alpha * 0.5f)

    fun valueForX(x: Float, width: Float): Float {
        val slot = width / max
        val raw = (x / slot).coerceIn(0f, max.toFloat())
        val quantized = if (allowHalf) (raw * 2f).roundToInt() / 2f else raw.roundToInt().toFloat()
        return quantized.coerceIn(if (allowHalf) 0.5f else 1f, max.toFloat())
    }

    Canvas(
        modifier = modifier
            .size(
                width = starSize * max + gap * (max - 1),
                height = maxOf(48.dp, starSize),
            )
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..max.toFloat())
            }
            .pointerInput(enabled, allowHalf, max) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    onValueChange(valueForX(offset.x, size.width.toFloat()))
                }
            }
            .pointerInput(enabled, allowHalf, max) {
                if (!enabled) return@pointerInput
                detectDragGestures { change, _ ->
                    change.consume()
                    onValueChange(valueForX(change.position.x, size.width.toFloat()))
                }
            },
    ) {
        val starWidth = starSize.toPx()
        val spacing = gap.toPx()
        val totalWidth = starWidth * max + spacing * (max - 1)
        val originX = (size.width - totalWidth) / 2f
        val centerY = size.height / 2f
        val stroke = 1.3.dp.toPx()

        repeat(max) { index ->
            val left = originX + index * (starWidth + spacing)
            val top = centerY - starWidth / 2f
            val path = starPath(Rect(left, top, left + starWidth, top + starWidth))
            drawPath(path, empty, style = Stroke(width = stroke))
            val fill = (value - index).coerceIn(0f, 1f)
            if (fill > 0f) {
                clipRect(left = left, top = top, right = left + starWidth * fill, bottom = top + starWidth) {
                    drawPath(path, filled)
                }
            }
        }
    }
}

/** 十点星：外半径 0.5、内半径 0.47、首点在正上方。 */
private fun starPath(bounds: Rect): Path {
    val cx = bounds.center.x
    val cy = bounds.center.y
    val outer = bounds.width / 2f
    val inner = outer * 0.47f
    val path = Path()
    repeat(10) { i ->
        val angle = -PI / 2 + i * PI / 5
        val r = if (i % 2 == 0) outer else inner
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
