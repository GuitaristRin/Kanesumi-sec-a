package io.github.takahashirinta.kanesumi.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 空间 token：库内 spacing / sizing 的唯一轴。此前各组件的 dp 默认值散落在
 * 各文件，主题只能换颜色和字体、改不了密度 —— 补成与 colors / typography /
 * indication 并列的第四轴后，宿主可以按设备与屏幕整套覆盖，组件不再各自
 * 为政。
 *
 * 默认值 = 迁移前各组件的字面量（视觉零变化）。新增组件的尺寸默认值必须
 * 引用这里的轴，不再散写 dp；组件私有几何（Switch 52×28、Dialog 280dp 宽
 * 这类没有跨组件语义的常量）不进 token，避免把参数表伪装成设计系统。
 */
@Immutable
data class MetroDimens(
    /** 常规图标（MetroIcon / MetroTopScrim 默认）。 */
    val iconSize: Dp = 24.dp,
    /** 密排图标：底栏 / 侧栏 / 输入栏内的 22dp 档。 */
    val iconSizeSmall: Dp = 22.dp,
    /** 按钮内联图标。 */
    val iconSizeInline: Dp = 18.dp,
    /** 最小触控 / 焦点目标（a11y 下限，MetroIconButton / MetroTopScrim）。 */
    val touchTarget: Dp = 48.dp,
    /** 控件最小高度：按钮 / tab 行 / 侧栏行共用的一档。 */
    val controlHeight: Dp = 48.dp,
    /** 底部导航默认高度。 */
    val navBarHeight: Dp = 56.dp,
    /** 进度指示默认直径。 */
    val progressSize: Dp = 36.dp,
    /** 进度指示线宽。 */
    val progressStroke: Dp = 3.dp,
    /** 密排间距：组件内部 4dp 档（发送条 spacedBy / scrim 内衬）。 */
    val spaceMicro: Dp = 4.dp,
    /** 组内间距：图标-文字间隙 / 输入栏 padding 的 8dp 档。 */
    val spaceSmall: Dp = 8.dp,
    /** 控件内边距：TextField / 列表行 leading 间隙的 12dp 档。 */
    val spaceMedium: Dp = 12.dp,
    /** 页面与列表外边距：按钮 / 菜单项 / 顶栏的 16dp 档。 */
    val spaceLarge: Dp = 16.dp,
    /** 宽屏留白与详情页大间距的 24dp 档。 */
    val spaceXLarge: Dp = 24.dp,
    /** 窄屏内容限宽（MetroResponsiveContent）。 */
    val contentMaxWidth: Dp = 360.dp,
    /** 窄 / 宽屏分界。 */
    val wideBreakpoint: Dp = 600.dp,
)

/** 第四轴 CompositionLocal，经 [MetroTheme] 注入；默认值即上表。 */
val LocalMetroDimens = staticCompositionLocalOf { MetroDimens() }
