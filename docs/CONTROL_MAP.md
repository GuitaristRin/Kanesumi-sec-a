# 控件名对照表（桌面扇区 ↔ 移动扇区）

两侧共用 Kanesumi 设计语言但后端不同：桌面扇区（本仓，Rust + 自绘 Scene）与移动扇区
（`GuitaristRin/Kanesumi-sec-a`，Kotlin + Compose）。同一件控件在两边**代码名一致**（`Metro*`），
差异只允许出现在「移动端没有对应形态」的地方，且必须在表里写清理由。

维护规则：

1. 新增控件先在本表登记再做实现；两边名字不一致时以**桌面侧一半为基准**，移动侧加限定词
   （如 `MetroCommandBar` 合并了桌面的 `command_bar_flyout` + `app_bar_button`）。
2. 表里出现「—」时必须写明为什么移动端不做，不允许留空。
3. 取值（尺寸 / 时长 / 色值）一律以一手源为准，两侧各自引用自己的实现文件，不互相抄数字。

## 一、一一对应

| 桌面（`kanesumi-controls`） | 移动（`kanesumi-controls`） | 备注 |
|---|---|---|
| `button.rs` | `MetroButton` | 移动端多一档 `MetroButtonKind.Accent` |
| `check_box.rs` | `MetroCheckBox` | 直角框 + 白勾，两侧同值 |
| `radio_buttons.rs` | `MetroRadioButton` | 圆环 + 内点（UWP 单选本就不是直角） |
| `switch.rs` | `MetroSwitch` | On 态滑块两侧都恒白（`ToggleSwitchKnobFillOn`） |
| `slider.rs` | `MetroSlider` | 8×24dp 竖矩形滑块 |
| `expander.rs` | `MetroExpander` | 表头 48dp、雪佛龙翻 180° |
| `info_bar.rs` | `MetroInfoBar` | 四档淡底，动作链接与正文同色 |
| `rating_control.rs` | `MetroRatingControl` | 五枚直角星，半星按值裁切 |
| `auto_suggest_box.rs` | `MetroAutoSuggestBox` | 移动端建议列表就地展开（浮层会与 IME 争高） |
| `text_field.rs` / `text_box.rs` | `MetroTextField` | 移动端合并单行 / 多行 |
| `icon_button.rs` | `MetroIconButton` | 48dp 触控区 |
| `dropdown_menu.rs` / `flyout.rs` / `popup.rs` | `MetroDropdownMenu` | 移动端只保留 Popup 直出一层 |
| `tab_row.rs` | `MetroTabRow` | 标题行 + 滑动指示条 |
| `pager_control.rs` / `pips_pager.rs` | `MetroPivot` | 移动端把「标题行 + 页」合成一件，自带横滑手势 |
| `list_view_control.rs` / `list_view` | `MetroListRow` | 移动端行高 72dp、无边框 |
| `progress.rs` | `MetroLinearProgress` / `MetroProgressIndicator` | 移动端拆环 / 条两件 |
| `divider` | `MetroDivider` | 1px 直角线 |
| `dialog.rs` | `MetroDialog` | 移动端为全宽直角面板，无阴影 |
| `navigation_view.rs` | `MetroDrawer` + 底部导航 | 桌面侧栏在手机上没地方放，改为抽屉或底栏 |

## 二、移动端独有

| 移动（`kanesumi-controls`） | 说明 |
|---|---|
| `MetroTile` | Lumia START 磁贴：`Small 72` / `Medium 152` / `Wide 312`，满块强调色 |
| `MetroHub` | 枢纽页：竖滚分区 + 横滑卡片行，桌面侧对应 `tile_grid` 的网格 |
| `MetroCommandBar` | Win10 Mobile 底栏：图标在上、标签在下、均分整行 + `...` 溢出 |
| `MetroTopScrim` | 满屏底图页的顶部渐隐 + 裸返回箭头（`structure` 模块） |
| `MetroBottomSheet` / `MetroSelectorFlyout` | 移动端的弹出层形态，桌面侧是 `flyout` / `selector_flyout` 的浮出面板 |
| `MetroChatInputBar` / `MetroLyricsPanel` | 两个业务形态，桌面侧无对应物 |

## 三、移动端不做

| 桌面控件 | 为什么移动端不做 |
|---|---|
| `reveal_style.rs`（Reveal 光） | 移动端按用户裁定排除光效，只有底色 + 1px 描边 + 按下闪切（参 `docs/ALIGN_2026-12-09.md` §三）。 |
| `title_bar.rs` / `ssd_chrome.rs` / `hc`（窗口外框 / 标题栏 / 装饰） | 手机没有窗口装饰，系统栏由 insets 承担。 |
| `menu_bar.rs` / `appmenu`（全局菜单） | 移动端没有全局菜单栏，命令进 `MetroCommandBar` 的溢出菜单。 |
| `breadcrumb_bar.rs` / `two_pane_view.rs` / `split_view.rs` | 窄屏放不下双栏与面包屑，改用页栈前进后退。 |
| `calendar_view.rs` / `date_picker` / `color_picker` / `number_box` | 移动端应交给系统的日期 / 颜色选择器，不自绘一套。 |
| `osd.rs` / `notice_row.rs` / `notification_card.rs` | 桌面外壳的提示通道，移动端用 `MetroInfoBar` 或系统 Toast。 |
| `parallax_view.rs` / `teaching_tip.rs` / `tooltip.rs` | 悬停 / 指针语义依赖鼠标，触屏无 hover。 |
