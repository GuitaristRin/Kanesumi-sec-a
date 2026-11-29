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
