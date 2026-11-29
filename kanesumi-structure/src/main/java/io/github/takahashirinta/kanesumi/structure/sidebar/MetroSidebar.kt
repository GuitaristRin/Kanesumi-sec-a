package io.github.takahashirinta.kanesumi.structure.sidebar

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.anim.sokuou.SokuouTweens
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroDimens
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroTypography
import io.github.takahashirinta.kanesumi.core.theme.MetroIcon
import io.github.takahashirinta.kanesumi.core.theme.MetroText
import kotlin.math.abs

@Immutable
data class MetroSidebarItem(
    val icon: ImageVector,
    val label: String,
)

/**
 * Metro 风左侧导航栏（平板 / 折叠展开 / 车机等宽屏的常驻主导航），
 * 对应窄屏的 [io.github.takahashirinta.kanesumi.structure.bottomnav.MetroBottomNav]。
 *
 * 直角、无圆角、无 elevation。选中态是**左侧直角竖条**（indicatorColor），
 * 从旧项滑到新项；图标/文字颜色由同一条 Animatable 派生 alpha 连续 crossfade，
 * 不是"旧淡出新淡入"两段式。动画全部在 graphicsLayer 里读 Animatable，零重组。
 *
 * header / footer 为可选 slot（放品牌标题、用户信息、正在播放等）。系统栏 inset
 * 不代管 —— 调用方按需在 modifier 上套 padding。
 *
 * @param width 整栏宽度，默认 240dp（Apple Music iPad 侧栏量级）。
 * @param itemHeight 单项固定高度，指示条按此值做等距滑动。
 */
@Composable
fun MetroSidebar(
    items: List<MetroSidebarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 240.dp,
    containerColor: Color = LocalMetroColors.current.surface,
    selectedColor: Color = LocalMetroColors.current.onSurface,
    unselectedColor: Color = LocalMetroColors.current.onSurfaceVariant,
    indicatorColor: Color = LocalMetroColors.current.primary,
    itemHeight: Dp = LocalMetroDimens.current.controlHeight,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val indicatorProgress = remember { Animatable(selectedIndex.toFloat()) }

    LaunchedEffect(selectedIndex) {
        indicatorProgress.animateTo(
            targetValue = selectedIndex.toFloat(),
            animationSpec = SokuouTweens.IndicatorSlide,
        )
    }

    val itemHeightPx = with(LocalDensity.current) { itemHeight.toPx() }

    Column(
        modifier = modifier
            .width(width)
            .fillMaxHeight()
            .background(containerColor),
    ) {
        header?.invoke(this)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                items.forEachIndexed { index, item ->
                    MetroSidebarRow(
                        item = item,
                        selected = index == selectedIndex,
                        height = itemHeight,
                        selectedColor = selectedColor,
                        unselectedColor = unselectedColor,
                        // 每个项的 active alpha = 1 - |indicator - index|，clamp [0,1]。
                        // 指示条停在 index 时该项 alpha=1，滑动途中相邻两项各 0.5。
                        activeAlpha = {
                            (1f - abs(indicatorProgress.value - index.toFloat()))
                                .coerceIn(0f, 1f)
                        },
                        onClick = { onSelect(index) },
                    )
                }
            }

            // 选中指示条：左侧直角竖条，translationY 随 indicator 滑动。
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .width(3.dp)
                    .height(itemHeight)
                    .graphicsLayer {
                        translationY = indicatorProgress.value * itemHeightPx
                    }
                    .background(indicatorColor),
            )
        }

        footer?.invoke(this)
    }
}

@Composable
private fun MetroSidebarRow(
    item: MetroSidebarItem,
    selected: Boolean,
    height: Dp,
    selectedColor: Color,
    unselectedColor: Color,
    activeAlpha: () -> Float,
    onClick: () -> Unit,
) {
    val labelStyle = LocalMetroTypography.current.body
    val iconSize = LocalMetroDimens.current.iconSizeSmall

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clickable(role = Role.Tab, onClick = onClick)  // uses LocalIndication → MetroIndication
            .semantics {
                contentDescription = item.label
                this.selected = selected
            }
            .padding(start = 18.dp, end = LocalMetroDimens.current.spaceMedium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(contentAlignment = Alignment.Center) {
            MetroIcon(
                imageVector = item.icon,
                contentDescription = null,
                tint = unselectedColor,
                size = iconSize,
            )
            MetroIcon(
                imageVector = item.icon,
                contentDescription = null,
                tint = selectedColor,
                size = iconSize,
                modifier = Modifier.graphicsLayer { alpha = activeAlpha() },
            )
        }
        Spacer(Modifier.width(14.dp))
        // 两层文字只为叠层 alpha 换色；名称已在行上，读屏不再重复。
        Box(Modifier.clearAndSetSemantics { }) {
            MetroText(
                text = item.label,
                color = unselectedColor,
                style = labelStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            MetroText(
                text = item.label,
                color = selectedColor,
                style = labelStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer { alpha = activeAlpha() },
            )
        }
    }
}
