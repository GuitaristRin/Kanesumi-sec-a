package io.github.takahashirinta.kanesumi.controls

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroTypography
import io.github.takahashirinta.kanesumi.core.theme.MetroText

/**
 * Metro 枢纽页 —— Lumia / Win10 Mobile 的 `Hub` 版式：竖着滚的**分区**，
 * 每个分区一段标题 + 一行横着滚的卡片。
 *
 * 为什么移动端需要它：START 磁贴管「入口」，枢纽页管「内容聚合」—— Lumia 的
 * 照片 / 音乐 / 人脉都是这个结构（分区标题在左，卡片向右溢出屏幕，暗示还能滑）。
 * 桌面扇区的等价物是「侧栏 + 网格」，手机上侧栏没地方放，横向溢出才是那根线索。
 *
 * 用法是 [LazyListScope] 的扩展，直接写进 [MetroHub] 的尾随 lambda：
 * ```
 * MetroHub {
 *     metroHubSection("最近", count = items.size) { index -> Card(items[index]) }
 * }
 * ```
 * 分区标题 20sp、上下留白 16dp / 8dp，卡片间距 8dp，左侧 16dp 对齐线；卡片横向
 * 溢出到屏幕外（右缘不留内边距），这就是「还有更多」的暗示。
 */
@Composable
fun MetroHub(
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 16.dp),
        content = content,
    )
}

/**
 * 一个枢纽分区：标题（+ 可选副标题）+ 一行横滑卡片。
 *
 * [count] 为 0 时只出标题 —— 保留版面节奏，避免空行把下一个分区顶上标题位。
 */
fun LazyListScope.metroHubSection(
    title: String,
    count: Int,
    subtitle: String? = null,
    headerTrailing: (@Composable () -> Unit)? = null,
    itemContent: @Composable (index: Int) -> Unit,
) {
    item(key = "hub-header-$title") {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MetroText(
                    text = title,
                    style = LocalMetroTypography.current.subtitle,
                    color = LocalMetroColors.current.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                headerTrailing?.invoke()
            }
            if (subtitle != null) {
                MetroText(
                    text = subtitle,
                    style = LocalMetroTypography.current.caption,
                    color = LocalMetroColors.current.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
    if (count > 0) {
        item(key = "hub-row-$title") {
            // 右侧不留内边距：卡片溢出到屏幕外，是「还能继续滑」的唯一视觉线索。
            LazyRow(
                contentPadding = PaddingValues(start = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(count) { index -> itemContent(index) }
            }
        }
    } else {
        item(key = "hub-empty-$title") { Spacer(Modifier.height(0.dp)) }
    }
}
