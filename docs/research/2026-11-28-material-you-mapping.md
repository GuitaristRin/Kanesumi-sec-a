# Material You 完整映射（试验）

目标：宿主（PezMax-One Android）把强调色接到系统主题色，走完整 Material You
映射。本轮经历两次推翻，最终机制以 material3 源码 + 真机 dump 双重核实。

## 证据链（按时间）

| 依据 | 内容 | 等级 |
|---|---|---|
| android-36 平台 jar `resources.arsc`（本机 `aapt2 dump`） | shade 只有 0/10/50/…/1000 十三档（无 _30 等中间档）；浅色 tone ≈ 100−shade/10 | 已核 |
| 真机 dump（Xperia XQ-ES72，API 36，sample 的 MetroDynamic logcat） | **夜模式配置下 neutral1_10 仍读出 #FFFBFF（近白）**：shade 阶梯与 config 完全无关，「夜模式中性档 tone 反转」是讹传 | 已核（实值） |
| material3-android 1.3.1 sources（Aliyun 镜像，`DynamicTonalPalette.android.kt`） | 深浅两套 scheme 读**同一批固定阶梯资源**；深色不是换配置而是换**槽位**；缺档（98/6/24 等）用 shade-600 做 CIE L* 手术补 tone；**API 34+ 改走成对资源 `system_*_light/dark`**（独立 id，无极性耦合） | 已核（源码） |

第一版的错误路径（供后人避坑）：先按检索摘要拼了不存在的 `_30` 档；再按
「jar 无 night config → 运行时反转」推测深色，被真机 dump 否掉；期间的
「uiMode 钉死」补丁方向也错了——资源根本不随 config 变，钉了也没用。

## 11-28 机制（已被 11-29 整改取代，保留作证据链）

| API | 路径 |
|---|---|
| 34+ | 成对资源直读：background/surface/surfaceVariant/primary/onBackground/onSurface/onSurfaceVariant/outlineVariant 各有 `_light`/`_dark` 独立 id，逐槽对齐 m3 `dynamicColorScheme34` |
| 31-33 | 固定阶梯 + 补档：primary 取 accent1_600/200（tone 40/80），其余走 neutral2 阶梯（v90=_100、v80=_200、v30=_700、v10=_900），v98/v6 由 neutral2_600 经 CIE L* 重定 tone 补出——即 m3 `dynamicColorScheme31` 的槽位 |
| <31 | 返回 null，回落由宿主定（PezMax 回落钴蓝） |

## 真机实值（XQ-ES72，API 36，壁纸为紫调）

shade 阶梯（两极性同值）：accent1_600=#5F5791、accent1_200=#C8BFFF、
neutral1_10=#FFFBFF、neutral1_50=#F4EFF7、neutral1_900=#1C1B20、
neutral2_100=#E5E0EC、neutral2_300=#ADA9B4、neutral2_700=#48454F、
neutral2_800=#312F38——阶梯 tone 模型逐档吻合。

成对资源读值见后续补测（fix 后的 dump 输出，logcat tag `MetroDynamic`）。

## 与 m3 的刻意分歧（Kanesumi 设计语言）

1. onPrimary 用 `metroContentColorFor` 按亮度选黑白，不用 m3 的固定配对。
2. pressTint 沿用 `light()/dark()` 极性模板——交互语言不随壁纸变（11-29 起 controlFill 与其他中性层一样只换色相）。

未消费槽位：accent2/accent3（M3 secondary/tertiary，MetroColors 无对应角色）、
error、surfaceContainer 系列（Kanesumi 无 tonal elevation 概念）。

## 负责人反馈（2026-11-28 深夜，整改未开始）

真机验收结论：机制已对（34+ 成对资源、深浅正确），但**映射思路没抓住核心**——
逐槽照搬 m3 的结果「基本就是把 M3 改成直角」。Metro 强在可读性：正文近黑近白、
层级分明、强调克制；m3 的中间调（onSurfaceVariant tone 30/80、壁纸原色的
primary tone 40）对比度低于 Kanesumi 手调板，观感发闷发灰。

整改方向（次日与负责人定稿，未动手）：

- 映射不是搬运 m3 槽位，而是**把系统色板按 Kanesumi 对比度纪律改造**：
  正文与次级文字的 tone 阈值重审（大概率压向两端）、surface 层级差找回、
  controlFill 干净化（surfaceContainer 系替代半透明黑叠加）。
- 强调色克制使用按 Ncrust 审计的量化流程过一遍（像素占比、对比度实测）。
- PezMax 侧另有**字号过小**问题（负责人：「有些字小的可怜」），与
  MetroTypography 尺度轴一起盘点，记在 PezMax-One `android/AGENTS.md` 已知缺口 10。
- Kanesumi HEAD `204baa7` 未升 PezMax pin（观感定稿后一次性升级 + Ncrust 回归）。

## 整改落地（2026-11-29）

负责人确认整改方向后实施（Kanesumi `refactor(core): 动态色改为 Kanesumi 明度加壁纸色相`）：

- **只取色相**：输入统一读 `system_accent1_500` 与 `system_neutral1_500`（API 31 起存在、与配置无关），
  34+ 成对资源与 31-33 阶梯补档两套路径一并删除。
- **明度沿用工厂板**：每个中性槽位保留 `light()` / `dark()` 的 CIE L*，表面色度 ≤ 6、文字 ≤ 2——
  对比度随工厂板一起受控，不再出现 tone 30/80 的中间调。
- **强调色**：取 accent1 色相，色度提到 ≥ 48（TonalSpot 的柔和色是发闷的另一半原因），
  从 L* 50（浅）/ 60（深）向两端找第一个对背景与表面都 ≥ 4.5:1 的明度；色度 < 10 视为无彩壁纸，退回出厂强调色。
- 独立复核（工作台证据目录 `kanesumi-sec-a-1.0-20261129/verify_palette.py`，不调用被测代码）：
  XQ-ES72 紫调与红 / 绿 / 黄 / 青 / 灰五组色相 × 深浅，正文 ≥ 16.6:1、次级 ≥ 7.2:1、强调 ≥ 4.5:1，全部通过。
- sample 启动打印 `MetroDynamic`：映射输入与两种极性的输出实值，真机验收用。

**未验收**：本机模拟器缺 Hypervisor 无法启动，真机未接；观感是否合格仍待负责人真机判定。

## 已知未决

1. 整改后的观感未经真机验收（见上节）。
2. 31-33 设备上 shade 500 的取值未经真机验证（当前只有 API 36 设备）。
3. `accent2/3` 是否升为正式角色，等有真实用例再议。

## 实现落点

- `kanesumi-core/theme/MetroColors.kt` 伴生对象：`MetroColors.system(context, dark)`，
  实现在同目录 `MetroDynamicColors.kt`（<31 返回 null）。曾以伴生扩展落地，
  消费方只 import 类时扩展不进作用域（PezMax-One 接线实测），归位进伴生对象。
- sample：启动即打映射输入与输出（tag `MetroDynamic`）；动态色页对照工厂板与系统板。
