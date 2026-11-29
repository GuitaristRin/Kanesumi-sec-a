# 0.x → 1.0 迁移

1.0 定型前的最后一轮重构（2026-11-29）。目标：默认就好读，用法只有一种写法。
能用 `@Deprecated(ReplaceWith)` 过渡的成员保留到 1.0 正式版再删，IDE 的 Alt+Enter 可以一键替换；
参数改名 Kotlin 没有过渡手段，直接改名，按下表替换。

## 字号阶梯

只留一套语义命名，整体放大：正文 15 → 16sp，最小字号 11 → 13sp。数值与理由见
`MetroTypography` 的 KDoc。

| 旧 | 新 | 旧 → 新字号 |
|---|---|---|
| `headlineMedium` | `title` | 28 → 24 |
| `titleLarge` | `title` | 22 → 24 |
| `titleMedium` | `bodyStrong` | 16 Light → 16 SemiBold |
| `bodyLarge` | `body` | 16 → 16 |
| `bodyMedium` | `caption` | 14 → 14 |
| `bodySmall` | `label` | 12 → 13 |
| `subheader` | `pageHeading` | 34 → 34 |
| `base` | `bodyStrong` | 15 ExtraBold → 16 SemiBold |

未改名的样式也变了：`title` 22 Light → 24 Regular，`subtitle` 20 → 20，`body` 15 → 16，
`caption` 13 → 14，`label` 11 → 13，`pageHeading` 行高 42 → 44。
`MetroTypography(...)` 的构造参数顺序随之改变，位置参数调用需改成具名参数。

## 参数命名

1.0 的命名约定，新组件同样遵守：

- **尺寸不带单位后缀**：`size` / `width` / `height` / `maxWidth` / `strokeWidth`，类型已经是 `Dp`。
- **组件自己的底色叫 `containerColor`**，前景叫 `contentColor`。
- **选中态**：`selectedIndex` + `onSelect(index)`；颜色 `selectedColor` / `unselectedColor`。
- **关闭**：调用方决定是否移除的叫 `onDismissRequest`（Dialog / DropdownMenu / SelectorFlyout）；
  组件先播完退场动画再通知的叫 `onDismiss`（BottomSheet / Drawer）——两者时序不同，故意不统一。
- 位置参数只用于前两三个必填参数，其余一律具名；`MetroButton.kind` 移到 `modifier` 之后。

| 组件 | 旧参数 | 新参数 |
|---|---|---|
| `MetroIcon` | `sizeDp` | `size` |
| `MetroIconButton` | `touchTargetDp` | `size` |
| `MetroSurface` | `color` | `containerColor` |
| `MetroDialog` | `widthDp` | `width` |
| `MetroDropdownMenu` | `maxWidthDp` | `maxWidth` |
| `MetroDropdownMenuItem` | `textColor` | `contentColor` |
| `MetroSelectorFlyout` | `itemHeightDp` / `maxWidthDp` / `maxHeightDp` / `activeColor` | `itemHeight` / `maxWidth` / `maxHeight` / `selectedColor` |
| `MetroSwitch` | `accentColor` / `trackOffColor` / `borderOffColor` | `checkedColor` / `uncheckedTrackColor` / `uncheckedBorderColor` |
| `MetroTabRow` | `selectedTabIndex` / `onTabSelected` / `activeColor` / `inactiveColor` / `heightDp` / `activeTextStyle` | `selectedIndex` / `onSelect` / `selectedColor` / `unselectedColor` / `height` / `selectedTextStyle` |
| `MetroLinearProgress`（含 Indeterminate） | `progressColor` / `heightDp` | `color` / `height` |
| `MetroProgressIndicator` | `sizeDp` / `strokeDp` | `size` / `strokeWidth` |
| `MetroResponsiveContent` | `maxWidthDp` | `maxWidth` |
| `MetroBottomSheet` | `sheetColor` | `containerColor` |
| `MetroDrawer` | `drawerColor` / `drawerWidth` | `containerColor` / `width` |
| `MetroShell` | `background` | `containerColor` |
| `MetroAppBar` | `color` | `containerColor` |
| `MetroTopScrim` | `scrimHeightDp` / `iconSizeDp` | `scrimHeight` / `iconSize` |
| `MetroBottomNav` | `onSelected` / `activeColor` / `inactiveColor` / `heightDp` | `onSelect` / `selectedColor` / `unselectedColor` / `height` |
| `MetroSidebar` | `onSelected` / `backgroundColor` / `activeColor` / `inactiveColor` / `rowHeight` | `onSelect` / `containerColor` / `selectedColor` / `unselectedColor` / `itemHeight` |
| `rememberBottomStackReservation` | `heightDp` | `height` |
| `MetroChatInputBar` | `measuredHeightDp` | 删除：组件自己实测高度登记 |

只用位置参数传前几个必填参数的调用（如 `MetroTabRow(items, tab, { tab = it })`）不受影响。
