package io.github.takahashirinta.kanesumi.controls

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.MetroDisabledAlpha
import kotlin.math.roundToInt

/**
 * Metro 滑杆：2dp 细轨 + 8×24dp 直角滑块，按下 / 拖动跟手。
 *
 * 取值照桌面 `kanesumi-controls/src/slider.rs`：`TRACK_H = 2`、`THUMB = 8×24`、
 * 轨道 alpha 0.4（悬停 0.6）、最小高 32、最小宽 120。**没有** M3 的圆头轨道、
 * 外扩波纹和 4dp 轨道 —— 细轨 + 竖矩形滑块是 Win10 / Lumia 的观感。
 *
 * 性能：拖动只写 [mutableFloatStateOf]，值**只在 `drawBehind` 里读**，全程零重组
 * （仓库铁律 2）。`pointerInput` 闭包用 `rememberUpdatedState` 取最新的回调与范围，
 * 不用 `remember(value)` 重建手势（重建会丢正在进行的拖动）。
 *
 * [steps] > 1 时吸附到 `steps` 个等距档位；否则连续。
 */
@Composable
fun MetroSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
) {
    val colors = LocalMetroColors.current
    val currentOnChange by rememberUpdatedState(onValueChange)
    val currentRange by rememberUpdatedState(valueRange)
    val currentSteps by rememberUpdatedState(steps)
    // 绘制用的当前值 + 拖动标志：手势里写，`drawBehind` 里读（零重组）。
    // 非拖动时外部 `value` 是真源，每次重组同步过来；拖动中以手指为准，不被外部覆盖。
    var local by remember { mutableFloatStateOf(value) }
    var dragging by remember { mutableFloatStateOf(0f) }
    if (dragging < 0.5f && local != value) local = value

    val gesture = if (!enabled) {
        Modifier
    } else {
        Modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val track = size.width.toFloat()
                fun report(x: Float) {
                    val lo = currentRange.start
                    val hi = currentRange.endInclusive
                    val t = ((x / track).coerceIn(0f, 1f))
                    var v = lo + (hi - lo) * t
                    val n = currentSteps
                    if (n > 1) {
                        val step = (hi - lo) / (n - 1)
                        v = lo + ((v - lo) / step).roundToInt() * step
                    }
                    local = v
                    currentOnChange(v)
                }
                dragging = 1f
                report(down.position.x)
                drag(down.id) { change ->
                    report(change.position.x)
                    change.consume()
                }
                dragging = 0f
            }
        }
    }

    val draw = Modifier.drawBehind {
        val trackH = 2.dp.toPx()
        val thumbW = 8.dp.toPx()
        val thumbH = 24.dp.toPx()
        val cy = size.height / 2f
        val lo = valueRange.start
        val hi = valueRange.endInclusive
        val span = (hi - lo).takeIf { it != 0f } ?: 1f
        val t = ((local - lo) / span).coerceIn(0f, 1f)
        val x = thumbW / 2f + t * (size.width - thumbW)
        val alpha = if (dragging > 0.5f) 0.6f else MetroDisabledAlpha
        // 轨道：未填充段用低 alpha 的 onSurface，已填充段用强调色。
        drawRect(
            color = colors.onSurface.copy(alpha = alpha),
            topLeft = Offset(0f, cy - trackH / 2f),
            size = Size(size.width, trackH),
        )
        drawRect(
            color = colors.primary,
            topLeft = Offset(0f, cy - trackH / 2f),
            size = Size(x, trackH),
        )
        // 滑块：竖矩形，压在轨道上（直角；UWP 的滑块就是这个形状）。
        val thumbColor = if (enabled) colors.primary else colors.onSurfaceVariant.copy(alpha = MetroDisabledAlpha)
        drawRect(
            color = thumbColor,
            topLeft = Offset(x - thumbW / 2f, cy - thumbH / 2f),
            size = Size(thumbW, thumbH),
        )
    }

    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .defaultMinSize(minWidth = 120.dp, minHeight = 32.dp)
            .then(gesture)
            .then(draw),
    )
}
