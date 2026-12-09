package io.github.takahashirinta.kanesumi.controls

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.anim.sokuou.SokuouPresets
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroTypography
import io.github.takahashirinta.kanesumi.core.theme.MetroText
import kotlin.math.roundToInt

/**
 * Metro 展开器 —— UWP `Expander` 的移动端形态。
 *
 * 观感按 Win10 Mobile / Lumia 950（用户 2026-12-09 指定）：直角、无边框、无投影；
 * 表头 48dp、标题 `bodyStrong`、右侧一枚 12dp 折线雪佛龙（展开时翻 180°）。
 * 表头按下走 `LocalIndication` 的方块闪切，不做 hover 光、不做圆角。
 *
 * 为什么不用 `AnimatedVisibility`：`kanesumi-controls` 只依赖 foundation / ui /
 * runtime，没有 `compose.animation` 的 `animation` 模块。这里用 `SubcomposeLayout`
 * 量一次内容高度、乘动画进度裁高度，进度由 [Animatable] 驱动且在 measure/layout
 * 阶段读取 —— 展开过程不重组任何子项，只重排一次。
 *
 * 雪佛龙用两条线画（不引图标字体 / 不引 material-icons）：`graphicsLayer` 里的
 * `rotationZ` 在绘制阶段读进度，同样不触发重组。
 */
@Composable
fun MetroExpander(
    header: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    initiallyExpanded: Boolean = false,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
    val progress = remember { Animatable(if (initiallyExpanded) 1f else 0f) }
    val colors = LocalMetroColors.current
    val typography = LocalMetroTypography.current

    LaunchedEffect(expanded) {
        progress.animateTo(if (expanded) 1f else 0f, SokuouPresets.QuickInteraction)
    }

    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clickable(role = Role.Button) {
                    expanded = !expanded
                    onExpandedChange?.invoke(expanded)
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                MetroText(
                    text = header,
                    style = typography.bodyStrong,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
                    MetroText(
                        text = subtitle,
                        style = typography.caption,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Chevron(
                tint = colors.onSurface,
                modifier = Modifier
                    .size(12.dp)
                    .graphicsLayer { rotationZ = 180f * progress.value },
            )
        }
        SubcomposeLayout(Modifier.fillMaxWidth()) { constraints ->
            val p = progress.value
            if (p <= 0.001f) {
                layout(constraints.maxWidth, 0) {}
            } else {
                val placeable = subcompose(Unit) {
                    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) { content() }
                }.first().measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
                val h = (placeable.height * p).roundToInt()
                layout(constraints.maxWidth, h) {
                    placeable.place(0, 0)
                }
            }
        }
    }
}

/** UWP 的 `ChevronDown`（Segoe MDL2 `\uE70D`）折线形态：两笔，2dp 圆头。 */
@Composable
private fun Chevron(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.5.dp.toPx()
        val top = h * 0.36f
        val mid = h * 0.66f
        drawLine(tint, Offset(w * 0.12f, top), Offset(w * 0.5f, mid), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.5f, mid), Offset(w * 0.88f, top), stroke, StrokeCap.Round)
    }
}
