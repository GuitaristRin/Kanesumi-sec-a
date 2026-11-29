package io.github.takahashirinta.kanesumi.controls

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import io.github.takahashirinta.kanesumi.anim.sokuou.MetroCubic
import io.github.takahashirinta.kanesumi.anim.sokuou.SokuouTweens
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroDimens

/**
 * Metro 风线性进度条（determinate）。直角、无圆角端帽 -- 取代 M3
 * LinearProgressIndicator 的圆角胶囊与 ripple 语义。轨道 surfaceVariant,
 * 填充 primary；高度默认与环形指示器线宽同档 (3dp),视觉上一家人。
 *
 * 进度源通常是离散的下载/上传回调,不逐帧连续 -- 每次目标变化把 Animatable
 * 拉向新值 (200ms MetroCubic,与 MetroTabRow 指示条同档),填充在 drawBehind
 * 里读 Animatable:逐帧只 invalidateDraw,零重组。
 *
 * a11y: ProgressBarRangeInfo 暴露当前值,读屏可报百分比;语义挂目标值而非
 * 动画中间值 -- 中间值逐帧变化只会让读屏刷屏。
 */
@Composable
fun MetroLinearProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = LocalMetroColors.current.primary,
    trackColor: Color = LocalMetroColors.current.surfaceVariant,
    height: Dp = LocalMetroDimens.current.progressStroke,
) {
    val target = progress.coerceIn(0f, 1f)
    val animated = remember { Animatable(target) }
    LaunchedEffect(target) {
        animated.animateTo(target, SokuouTweens.IndicatorSlide)
    }
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(target, 0f..1f) }
            .drawBehind {
                drawRect(trackColor)
                drawRect(color, size = Size(size.width * animated.value, size.height))
            },
    )
}

/**
 * 线性进度条（indeterminate）。几何与 [MetroLinearProgress] 同构,填充条为
 * 25% 宽的滑块,1.2s 线性循环 -- 与 [MetroProgressIndicator] 的 1s 线性旋转
 * 同一个"匀速循环"词汇,不做 UWP 五段弹跳(那段语汇属于 Windows 自家的
 * indeterminate,移植成本与信息量不成比例)。
 *
 * 滑块位移在 drawBehind 读 infiniteTransition 的 State,零重组。
 */
@Composable
fun MetroLinearProgressIndeterminate(
    modifier: Modifier = Modifier,
    color: Color = LocalMetroColors.current.primary,
    trackColor: Color = LocalMetroColors.current.surfaceVariant,
    height: Dp = LocalMetroDimens.current.progressStroke,
) {
    val transition = rememberInfiniteTransition(label = "metroLinearProgress")
    val slide = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "slide",
    )
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
            .drawBehind {
                drawRect(trackColor)
                val barWidth = size.width * 0.25f
                drawRect(
                    color = color,
                    topLeft = Offset((size.width - barWidth) * slide.value, 0f),
                    size = Size(barWidth, size.height),
                )
            },
    )
}
