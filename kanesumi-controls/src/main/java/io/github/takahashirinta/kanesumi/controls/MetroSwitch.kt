package io.github.takahashirinta.kanesumi.controls

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlin.math.abs
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.anim.sokuou.SokuouPresets
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import kotlinx.coroutines.launch

/**
 * Metro 风开关。直角矩形 track + 直角矩形 thumb -- 取代 M3 Switch 的胶囊
 * 圆角 + ripple。52×28dp,与 Ncrust UserScreen 现有手滚版同尺寸。
 *
 * 交互对齐 UWP ToggleSwitch:tap 翻转 + 水平拖拽跟手。释放决策做了两档:
 * - 位移 < 15% (约 3.6dp thumb travel):当 tap 处理翻转当前状态。覆盖
 *   "手指微抖越过 touchSlop 但用户其实想 tap"的场景 -- 不会出现"点了
 *   但 thumb 只抖了一下没翻过去"。
 * - 位移 >= 15%:按最终 localProgress 就近吸附 (>= 0.5 = on,否则 off)。
 * 拖拽期间用 isDragging 抑制 LaunchedEffect(checked) 的外部动画,不让
 * 它跟拖拽 delta 打架。
 *
 * pointerInput(Unit) 里的 awaitEachGesture 闭包只在首帧创建,如果直接
 * 引用 [checked] / [onCheckedChange] 会拿到冻结的旧值 -- 会导致"tap 只
 * 生效第一次"、"从 on 拖回 off 不发回调"等 bug。用 rememberUpdatedState
 * 把两者包成随重组更新的 State,闭包读 .value 就永远是新的。
 *
 * 单一 progress: Animatable<Float> (0=off,1=on) 驱动 track 颜色、border
 * 颜色、thumb 位移、thumb 颜色,全部在 drawBehind 内读取 -- 严格零重组,
 * 每次翻转/拖拽只 invalidateDraw。动画走 SokuouPresets.ToggleFlip (220ms
 * MetroCubic),与 UWP toggle 时长对齐。
 *
 * thumb 在空轨道上取正文色，强调轨道上取较高对比度的黑/白。几何保持直角。
 */
@Composable
fun MetroSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    checkedColor: Color = LocalMetroColors.current.primary,
    // Off 轨道留空，保留与深浅主题对应的强轮廓。
    uncheckedTrackColor: Color = Color.Transparent,
    uncheckedBorderColor: Color = LocalMetroColors.current.onSurfaceVariant,
) {
    // 空轨道使用正文前景；强调轨道上的 thumb 按 UWP `ToggleSwitchKnobFillOn` 恒为白
    // （WinUI 2 主题字典：On 档白、Off 档浅色主题近黑 / 暗色主题白）。此处此前用
    // `metroContentColorFor` 取反色，暗色主题下蓝轨道上会得到一个**黑**thumb，与真机
    // 观感相反（2026-12-09 模拟器截图对比发现）。
    val offThumbColor = LocalMetroColors.current.onSurface
    val onThumbColor = Color.White
    val progress = remember { Animatable(if (checked) 1f else 0f) }
    var isDragging by remember { mutableStateOf(false) }
    val animScope = rememberCoroutineScope()

    // 闭包永远读到当前 checked / onCheckedChange,不被 pointerInput(Unit) 首帧冻结。
    val currentChecked by rememberUpdatedState(checked)
    val currentOnCheckedChange by rememberUpdatedState(onCheckedChange)

    LaunchedEffect(checked) {
        if (!isDragging) {
            progress.animateTo(if (checked) 1f else 0f, SokuouPresets.ToggleFlip)
        }
    }

    Box(
        modifier = modifier
            .width(52.dp)
            .height(28.dp)
            .semantics {
                role = Role.Switch
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
                onClick { onCheckedChange(!checked); true }
            }
            .pointerInput(Unit) {
                // travelPx 用 pointerInput 的 Density 现算,拿到的是 drawBehind 里
                // 同一套常量 (52 - 3*2 - 22 = 24dp) 的像素值。手指 delta -> progress
                // 就用它做比例映射。
                val travelPx = (52.dp - 3.dp * 2 - 22.dp).toPx()
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ ->
                        change.consume()
                    }
                    if (drag == null) {
                        // 没越过 touchSlop 就抬起 = tap。动画由 LaunchedEffect(checked) 兜。
                        currentOnCheckedChange(!currentChecked)
                    } else {
                        isDragging = true
                        // 记下 tap 时的 on/off 位置 (语义起点,不是当前动画中位) --
                        // 用来判"总位移是否小到该按 tap 处理"。
                        val initialProgress = if (currentChecked) 1f else 0f
                        // 越过 slop 那一下的 delta 也要吃进去,不然起手有丢帧感。
                        var localProgress = (progress.value + drag.positionChange().x / travelPx)
                            .coerceIn(0f, 1f)
                        animScope.launch { progress.snapTo(localProgress) }
                        horizontalDrag(drag.id) { change ->
                            localProgress = (localProgress + change.positionChange().x / travelPx)
                                .coerceIn(0f, 1f)
                            animScope.launch { progress.snapTo(localProgress) }
                            change.consume()
                        }
                        // 释放决策:位移 < 15% = tap 意图 (手指微抖越过 slop),翻转当前状态。
                        // 否则按最终位置就近吸附 -- >= 0.5 = on,否则 off。
                        val displacement = abs(localProgress - initialProgress)
                        val targetChecked = if (displacement < 0.15f) {
                            !currentChecked
                        } else {
                            localProgress >= 0.5f
                        }
                        val target = if (targetChecked) 1f else 0f
                        isDragging = false
                        // 无论 checked 是否翻转,都本地 animateTo 一次 -- 因为释放位置几乎
                        // 不会正好在 0/1 上,得让 thumb 滑到端点。
                        animScope.launch { progress.animateTo(target, SokuouPresets.ToggleFlip) }
                        if (targetChecked != currentChecked) {
                            currentOnCheckedChange(targetChecked)
                        }
                    }
                }
            }
            .drawBehind {
                val p = progress.value
                // 参 Lumia Off：中空轨道；主题前景分档，视觉帧只在 draw 中叠 alpha。
                drawRect(uncheckedTrackColor)
                val strokeWidth = 2.dp.toPx()
                drawRect(color = uncheckedBorderColor,
                    topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
                    size = Size(size.width - strokeWidth, size.height - strokeWidth),
                    style = Stroke(width = strokeWidth))
                drawRect(checkedColor.copy(alpha = checkedColor.alpha * p))
                val padPx = 3.dp.toPx()
                val thumbW = 22.dp.toPx()
                val travel = size.width - padPx * 2f - thumbW
                val thumbX = padPx + travel * p
                drawRect(
                    color = if (p >= 0.5f) onThumbColor else offThumbColor,
                    topLeft = Offset(thumbX, padPx),
                    size = Size(thumbW, size.height - padPx * 2f),
                )
            },
    )
}
