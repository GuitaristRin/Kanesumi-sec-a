package io.github.takahashirinta.kanesumi.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.core.insets.metroNavigationBarsPadding
import io.github.takahashirinta.kanesumi.core.insets.rememberBottomStackReservation
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroDimens
import io.github.takahashirinta.kanesumi.core.theme.MetroIcon
import io.github.takahashirinta.kanesumi.core.theme.MetroText

/**
 * Metro 风底部输入栏。直角、无圆角,挂 MetroBottomStack 自适应键盘/底部导航
 * 高度,读 navigationBars 安全区。取代 M3 的 BottomAppBar + TextField 组合。
 *
 * send 按钮:传入 [sendIcon] 时画图标(MetroIconButton),否则用文字 [sendText](默认走库内字符串资源,随系统语言)
 * MetroButton。图标不内置 -- controls 层零 M3,不依赖 material-icons-core,
 * icon 由调用方从自己的图标资产提供(Ncrust / Sakichan 各自有)。
 *
 * [rememberBottomStackReservation] 登记整条实测高度(不含系统导航栏 inset,与 MetroBottomNav
 * 同口径),多行输入长高时留白跟着变;内容侧 bottomOverlayPadding() 自动留白。此前要调用方
 * 传估计值 72dp,文字换行后输入栏会盖住列表末行。key 用 [reservationKey] 区分多实例。
 */
@Composable
fun MetroChatInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String = "",
    sendIcon: ImageVector? = null,
    sendContentDescription: String? = null,
    sendText: String = stringResource(R.string.kanesumi_send),
    reservationKey: Any = "kanesumi.chatInputBar",
) {
    val colors = LocalMetroColors.current
    val dimens = LocalMetroDimens.current
    val density = LocalDensity.current
    var barHeight by remember { mutableStateOf(0.dp) }
    rememberBottomStackReservation(key = reservationKey, height = barHeight)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface)
            .metroNavigationBarsPadding()
            .onSizeChanged { barHeight = with(density) { it.height.toDp() } }
            .padding(horizontal = dimens.spaceSmall, vertical = dimens.spaceSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceMicro),
    ) {
        MetroTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 40.dp),
            placeholder = placeholder,
            enabled = enabled,
            singleLine = false,
            maxLines = 5,
        )
        Spacer(Modifier.width(dimens.spaceMicro))
        val active = enabled && text.isNotBlank()
        if (sendIcon != null) {
            MetroIconButton(onClick = onSend, enabled = active) {
                MetroIcon(
                    imageVector = sendIcon,
                    contentDescription = sendContentDescription,
                    tint = if (active) colors.primary else colors.onSurfaceVariant,
                    size = dimens.iconSizeSmall,
                )
            }
        } else {
            MetroButton(
                text = sendText,
                onClick = onSend,
                enabled = active,
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
            )
        }
    }
}
