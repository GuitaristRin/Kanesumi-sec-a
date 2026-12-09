package io.github.takahashirinta.kanesumi.structure

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Indication
import io.github.takahashirinta.kanesumi.core.insets.metroStatusBarsPadding
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroDimens
import io.github.takahashirinta.kanesumi.core.theme.MetroIcon

/**
 * 顶部黑色渐隐 scrim + 悬浮裸图标。所有覆盖满屏图片的二级页面(专辑详情 /
 * 艺人详情 / WebView 登录 / About)共用此组件,保证"任何底图上白色图标可读"
 * 的一致性 —— scrim 顶部 alpha 0.55 向下渐隐到透明,图标本身无背板。
 *
 * 48dp 触控区符合无障碍最低触控尺寸。indication 默认 null: 跳转页的返回
 * 箭头不做按动反馈(直角闪切在导航动作上显得多余); 需要反馈的调用方
 * 显式传 LocalIndication.current。
 */
@Composable
fun MetroTopScrim(
    icon: ImageVector,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.TopStart,
    scrimHeight: Dp = 120.dp,
    scrimAlphaTop: Float = 0.55f,
    iconColor: Color = Color.White,
    iconSize: Dp = LocalMetroDimens.current.iconSize,
    indication: Indication? = null,
) {
    val dimens = LocalMetroDimens.current
    Box(modifier = modifier.fillMaxWidth()) {
        // Gradient scrim：Brush 在 drawWithCache 里按尺寸缓存，滚动 / 重绘不再每帧新建
        // shader（`Brush.verticalGradient` 每次调用都会 allocate 一个 LinearGradient）。
        // endY 显式取 size.height —— 默认的 POSITIVE_INFINITY 只在部分尺寸上凑巧对。
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(scrimHeight)
                .drawWithCache {
                    // 三段：前 30% 保持顶部浓度（返程箭头压在这一段，需要底色稳住对比度），
                    // 之后线性收到全透明。旧的默认 endY=∞ 会让 shader 退化成整块平涂，
                    // 看着像色带；显式 endY 之后必须给平台期，否则箭头落到 alpha≈0.35 处变虚。
                    val brush = Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = scrimAlphaTop),
                        0.3f to Color.Black.copy(alpha = scrimAlphaTop * 0.9f),
                        1f to Color.Transparent,
                        startY = 0f,
                        endY = size.height,
                    )
                    onDrawBehind { drawRect(brush) }
                }
        )
        // Floating icon
        Box(
            modifier = Modifier
                .align(alignment)
                .metroStatusBarsPadding()
                .padding(horizontal = dimens.spaceMicro, vertical = dimens.spaceMicro)
                .size(dimens.touchTarget)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = indication,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            MetroIcon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconColor,
                size = iconSize,
            )
        }
    }
}
