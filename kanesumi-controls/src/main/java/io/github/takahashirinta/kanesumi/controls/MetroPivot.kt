package io.github.takahashirinta.kanesumi.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroTypography
import io.github.takahashirinta.kanesumi.core.theme.MetroText
import kotlinx.coroutines.launch

/**
 * Metro 轴 —— UWP `Pivot` 的移动端形态：**标题行 + 可横滑的页**。
 *
 * 观感按 Win10 Mobile / Lumia 950：标题行高 48dp、等分整行、选中项取强调色并带
 * 2dp 满宽指示条，指示条按页偏移**连续滑动**（不是切页才跳）。页面之间横滑切换，
 * 这是 Lumia 上最标志性的手势 —— 设置页、邮件分类、Groove 的歌单都靠它。
 *
 * 与 [MetroTabRow] 的分工：TabRow 只给「一条可点的标题行」，页面切换由调用方自己接；
 * Pivot 自带 pager，连手势一起给。两者共用同一套标题度量与指示条语言，避免两套观感。
 *
 * 指示条位置用 `graphicsLayer` 读 `pagerState.currentPage + currentPageOffsetFraction`，
 * 在绘制阶段生效 —— 横滑时每帧只重绘指示条，不重组标题行与页内容。
 */
@Composable
fun MetroPivot(
    titles: List<String>,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    headerHeight: Dp = 48.dp,
    indicatorColor: Color = LocalMetroColors.current.primary,
    selectedColor: Color = LocalMetroColors.current.primary,
    unselectedColor: Color = LocalMetroColors.current.onSurfaceVariant,
    onPageChanged: ((Int) -> Unit)? = null,
    page: @Composable (index: Int) -> Unit,
) {
    val typography = LocalMetroTypography.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = initialPage) { titles.size }

    LaunchedEffect(pagerState.currentPage) {
        onPageChanged?.invoke(pagerState.currentPage)
    }

    Column(modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(headerHeight)) {
            val itemWidth = maxWidth / titles.size.coerceAtLeast(1)
            Row(Modifier.fillMaxWidth().height(headerHeight)) {
                titles.forEachIndexed { index, title ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable(role = Role.Tab) {
                                scope.launch { pagerState.animateScrollToPage(index) }
                            }
                            .semantics { selected = isSelected },
                        contentAlignment = Alignment.Center,
                    ) {
                        MetroText(
                            text = title,
                            style = typography.body,
                            color = if (isSelected) selectedColor else unselectedColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            // 指示条：随页偏移连续滑动，绘制期换算，避免每帧重组。
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(1f / titles.size.coerceAtLeast(1))
                    .height(2.dp)
                    .graphicsLayer {
                        translationX = (pagerState.currentPage + pagerState.currentPageOffsetFraction) *
                            itemWidth.toPx()
                    }
                    .background(indicatorColor),
            )
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            pageSpacing = 0.dp,
        ) { index ->
            page(index)
        }
    }
}

/** 轴页的内边距约定：与页面正文同一条 16dp 对齐线。 */
@Composable
fun MetroPivotPage(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) { content() }
}
