package io.github.takahashirinta.kanesumi.controls

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.takahashirinta.kanesumi.anim.sokuou.SokuouTweens
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors

/**
 * Metro 风对话框外壳。包一层 androidx.compose.ui.window.Dialog (foundation,
 * 非 M3),提供直角矩形 surface 容器 -- 无圆角、无 elevation、无默认 padding,
 * 调用方在 content 里用 MetroDivider / MetroListRow 等拼菜单式内容。
 *
 * usePlatformDefaultWidth = false 让我们用 widthDp 精确控宽,避免平台默认
 * 把 dialog 撑到不合理宽度。默认 280dp,约对应 Ncrust PlayAllDialog 的视觉
 * 宽度;覆盖 widthDp 即可。
 *
 * 取代 M3 AlertDialog (圆角 + 按钮 row 布局 + tonal elevation) -- Metro
 * 对话框更接近"菜单列":一列直角行 + 分隔线,没有显式确认/取消按钮槽。
 *
 * 入场:单一 progress 0->1 走 SokuouTweens.SheetAppear,graphicsLayer 内淡入 + 自下方 16dp
 * 上移(与 MetroBottomSheet 同一曲线,零重组)。此前内容随平台窗口直接出现,在 Kanesumi
 * 页面里显得突兀。退场仍由调用方移出组合决定(Dialog 无法在移出后继续绘制),保持硬切。
 */
@Composable
fun MetroDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    widthDp: Dp = 280.dp,
    containerColor: Color = LocalMetroColors.current.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val progress = remember { Animatable(0f) }
        LaunchedEffect(Unit) { progress.animateTo(1f, SokuouTweens.SheetAppear) }
        Column(
            modifier = modifier
                .width(widthDp)
                .graphicsLayer {
                    val t = progress.value
                    alpha = t
                    translationY = (1f - t) * 16.dp.toPx()
                }
                .background(containerColor),
        ) {
            content()
        }
    }
}
