# Material You 完整映射首版（试验）

目标：宿主（PezMax-One Android）把强调色接到系统主题色，走完整 Material You
映射而不是只换 primary 槽位。本轮交付 `MetroColors.system(context, dark)` 首版
映射，**试验性质**：槽位对照已有依据，观感结论待真机截图验收后迭代。

## 证据坐标与等级

| 依据 | 内容 | 等级 |
|---|---|---|
| [material-components-android Color.md](https://github.com/material-components/material-components-android/blob/master/docs/theming/Color.md) | 浅色 primary = `system_accent1_600`、深色 primary = `system_accent1_200` | 已核（官方文档检索摘要） |
| android-36 平台 jar `resources.arsc`（本机 `aapt2 dump resources` 实测） | 档位只有 0/10/50/100/200…1000 共 13 档，**没有 _30 等中间档**；浅色 config 实值 neutral1_10=#FEFBFF(tone≈99)、neutral1_900=#1A1B20(tone≈10)、accent1_600=#475D92(tone≈40) → 浅色 tone ≈ 100−shade/10；jar 只带浅色 config，无 night 条目 | 已核（本机实测） |
| 深色档位值 | 运行时按 tone 反转生成（shade N ≈ tone N/10），依据是生态里 values-night 用 neutral1_10 得近黑的通用做法；jar 里查不到深色实值 | 推测——真机截图验收前不算数 |
| 框架资源本体 | `@android:color/system_*` 为 API 31 起公开资源，theme-resolved，深浅两套自动切换 | 已核（公开 API 面） |

## 首版槽位映射

| MetroColors 槽 | 浅色资源 | 深色资源 | 说明 |
|---|---|---|---|
| background | system_neutral1_50 (tone≈95) | system_neutral1_10 (深 tone≈10) | 浅色同 m3；深色为生态通用暗底档 |
| surface | system_neutral1_0 (白) | system_neutral2_10 | **改编**：浅色取 neutral1_0 保留「表面比背景亮一档」的 Kanesumi 层级（m3 与 background 同档） |
| surfaceVariant | system_neutral2_100 (tone≈90) | system_neutral2_300 (深 tone≈30) | |
| divider | system_neutral2_200 (tone≈80) | system_neutral2_300 | 深色与 surfaceVariant 同档，沿用 Kanesumi 默认暗板的既有约定 |
| primary | system_accent1_600 (tone≈40) | system_accent1_200 (tone≈80) | 同 m3 |
| onPrimary | metroContentColorFor(primary) | 同左 | **改编**：按亮度选黑白，不信任固定配对在极端强调色下的表现 |
| onBackground / onSurface | system_neutral1_900 (tone≈10) | system_neutral1_900 (深 tone≈90) | |
| onSurfaceVariant | system_neutral2_700 (tone≈30) | system_neutral2_800 (深 tone≈80) | |
| pressTint | 0x22000000 | 0x22FFFFFF | **改编**：按压反馈是交互语言，不随壁纸变 |
| controlFill | 黑 20% alpha | surfaceVariant | **改编**：同上，沿用 light()/dark() 模板 |

未消费的槽位：accent2/accent3（M3 secondary/tertiary，MetroColors 无对应角色）、
error（无 error 角色体系，暂不引入）。

## 已知未决

1. **观感未验收**。模拟器因缺 Android Emulator hypervisor driver 停摆
   （2026-11-28 起），首轮只能真机（sample →「工具」→ 动态色页）。验收点：
   浅色 surface 与 background 层级是否仍可辨、divider 在中性壁纸上是否可见、
   极端壁纸色（素白/纯黑）下 onPrimary 黑白选择是否符合预期。
2. `system_accent2/3` 是否值得映射成新角色（如 secondaryAccent）——等有真实
   用例再议，避免预抽象。
3. Kanesumi `light()/dark()` 工厂的中性板与动态映射并存，两套中性色观感不同：
   预设走手调板、跟随系统走壁纸板，是完整 Material You 的固有代价（宿主已拍板）。

## 实现落点

- `kanesumi-core/theme/MetroColors.kt` 伴生对象：`MetroColors.system(context, dark)`，
  API < 31 返回 null，回落由宿主定。曾以独立文件的伴生扩展落地，消费方只 import
  `MetroColors` 类时扩展不进作用域（PezMax-One 接线实测），归位进伴生对象。
- sample：动态色页（预设 vs 跟随系统并排），截图走 `tools/run_limited.py` 串行约束。
