package io.github.takahashirinta.kanesumi.controls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroTypography
import io.github.takahashirinta.kanesumi.core.theme.MetroText

/** UWP `InfoBar` 的四档语义。 */
enum class MetroInfoBarSeverity { Informational, Success, Warning, Error }

/**
 * Metro 信息条 —— UWP `InfoBar`（v1 样式）的移动端形态。
 *
 * 取值出自一手源 `microsoft-ui-xaml/dev/InfoBar/InfoBar_themeresources_v1.xaml`：
 * 底色是四档**淡色**（浅色 `#F2F2F2` / `#DFF6DD` / `#FFF4CE` / `#FDE7E9`，暗色
 * `#2B2B2B` / `#393D1B` / `#433519` / `#442726`），图标与文字一律取正文高档色
 * （v1 里 `InfoBar*IconForeground` 全部指向 `SystemControlForegroundBaseHighBrush`），
 * 边框透明、零厚度；最小高 40dp，图标 20dp、上边距 10dp，关闭键 32dp 触区配 16dp 叉。
 *
 * 上一版把四种语义画成**满色色带**（底色 = 强调 / 绿 / 黄 / 红，文字反色），那是把
 * 「语义色」当填充用的臆断：真机 v1 只在图标与底色上体现语义，文字始终是正文色。
 * 2026-12-09 用模拟器截图对照发现满色版在深色强调色上发闷，遂按一手源改回淡底。
 *
 * 图标不用图标字体：四种语义各画一笔（圈内 i / 勾 / 三角叹号 / 圈内叹号），与
 * `MetroExpander` 的雪佛龙同一路数 —— 控件库只依赖 foundation / ui / runtime。
 * 直角、无描边、无投影、无 hover 光，符合移动端的平面化要求。
 */
@Composable
fun MetroInfoBar(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    severity: MetroInfoBarSeverity = MetroInfoBarSeverity.Informational,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
) {
    val colors = LocalMetroColors.current
    val typography = LocalMetroTypography.current
    val container = infoBarBackground(severity, light = colors.isLight)
    val content = colors.onSurface
    val bodyStyle = typography.caption

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(container)
            .defaultMinSize(minHeight = 40.dp)
            .padding(start = 12.dp, end = 0.dp),
        verticalAlignment = Alignment.Top,
    ) {
        SeverityGlyph(
            severity = severity,
            tint = content,
            modifier = Modifier.padding(top = 10.dp, end = 10.dp, bottom = 10.dp).size(20.dp),
        )
        Column(Modifier.weight(1f).padding(top = 10.dp, bottom = 10.dp, end = 12.dp)) {
            if (title != null) {
                MetroText(
                    text = title,
                    style = bodyStyle.copy(fontWeight = FontWeight.SemiBold),
                    color = content,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                MetroText(
                    text = message,
                    style = bodyStyle,
                    color = content,
                    modifier = Modifier.padding(top = 4.dp),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                MetroText(
                    text = message,
                    style = bodyStyle,
                    color = content,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (actionLabel != null && onAction != null) {
                MetroText(
                    // v1 把动作写成 HyperlinkButton，但 `InfoBarHyperlinkButtonForeground`
                    // 指向 BaseHigh —— 也就是说**动作链接与正文同色**，不是强调色。
                    // 这条不是口味：实测强调色压在四档淡底上只有 3.1–4.3:1（浅色警告
                    // #FFF4CE 4.28、暗色成功 #393D1B 3.13），低于正文 4.5:1 的门槛。
                    text = actionLabel,
                    style = bodyStyle.copy(fontWeight = FontWeight.SemiBold),
                    color = content,
                    maxLines = 1,
                    modifier = Modifier
                        .clickable(role = Role.Button, onClick = onAction)
                        .padding(top = 12.dp, bottom = 4.dp, end = 8.dp),
                )
            }
        }
        if (onClose != null) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .padding(4.dp)
                    .clickable(role = Role.Button, onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                CloseGlyph(tint = content, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/**
 * v1 四档淡底。浅色取 `InfoBar_themeresources_v1.xaml` 的 Light 段原值，暗色取 Dark 段原值；
 * 不引 `MaterialTheme`，也不把语义色当填充（那会让暗色主题下的色带发闷）。
 */
private fun infoBarBackground(severity: MetroInfoBarSeverity, light: Boolean): Color =
    if (light) {
        when (severity) {
            MetroInfoBarSeverity.Informational -> Color(0xFFF2F2F2)
            MetroInfoBarSeverity.Success -> Color(0xFFDFF6DD)
            MetroInfoBarSeverity.Warning -> Color(0xFFFFF4CE)
            MetroInfoBarSeverity.Error -> Color(0xFFFDE7E9)
        }
    } else {
        when (severity) {
            MetroInfoBarSeverity.Informational -> Color(0xFF2B2B2B)
            MetroInfoBarSeverity.Success -> Color(0xFF393D1B)
            MetroInfoBarSeverity.Warning -> Color(0xFF433519)
            MetroInfoBarSeverity.Error -> Color(0xFF442726)
        }
    }

/** 语义图标：圈内 i / 勾 / 三角叹号 / 圈内叹号（对应 v1 的 E946 / E930 / E783 / EA39）。 */
@Composable
private fun SeverityGlyph(
    severity: MetroInfoBarSeverity,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.6.dp.toPx()
        val dot = stroke * 0.9f
        when (severity) {
            MetroInfoBarSeverity.Success -> {
                drawLine(tint, Offset(w * 0.16f, h * 0.52f), Offset(w * 0.40f, h * 0.76f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.40f, h * 0.76f), Offset(w * 0.84f, h * 0.26f), stroke, StrokeCap.Round)
            }
            MetroInfoBarSeverity.Informational -> {
                drawCircle(tint, radius = w * 0.44f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = stroke))
                drawCircle(tint, radius = dot, center = Offset(w * 0.5f, h * 0.29f))
                drawLine(tint, Offset(w * 0.5f, h * 0.44f), Offset(w * 0.5f, h * 0.72f), stroke, StrokeCap.Round)
            }
            MetroInfoBarSeverity.Warning -> {
                val path = Path().apply {
                    moveTo(w * 0.5f, h * 0.08f)
                    lineTo(w * 0.96f, h * 0.88f)
                    lineTo(w * 0.04f, h * 0.88f)
                    close()
                }
                drawPath(path, tint, style = Stroke(width = stroke, join = StrokeJoin.Round))
                drawLine(tint, Offset(w * 0.5f, h * 0.38f), Offset(w * 0.5f, h * 0.62f), stroke, StrokeCap.Round)
                drawCircle(tint, radius = dot, center = Offset(w * 0.5f, h * 0.76f))
            }
            MetroInfoBarSeverity.Error -> {
                drawCircle(tint, radius = w * 0.44f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = stroke))
                drawLine(tint, Offset(w * 0.5f, h * 0.27f), Offset(w * 0.5f, h * 0.55f), stroke, StrokeCap.Round)
                drawCircle(tint, radius = dot, center = Offset(w * 0.5f, h * 0.72f))
            }
        }
    }
}

/** 关闭叉：两笔，与雪佛龙同一笔画粗细。 */
@Composable
private fun CloseGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.5.dp.toPx()
        drawLine(tint, Offset(w * 0.12f, h * 0.12f), Offset(w * 0.88f, h * 0.88f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.88f, h * 0.12f), Offset(w * 0.12f, h * 0.88f), stroke, StrokeCap.Round)
    }
}
