# 共享资产与设计 token

> 上位：Kanesumi 主仓 `docs/ASSET_UNIFICATION_PLAN.md`；真源仓 `Kanesumi-assets` 的 `docs/TOKENS.md`。

## §Ⅰ 真源

设计 token 与控件底纹的真源在 `ProjectArcturius/Kanesumi-assets`，本仓以子模块
`third_party/kanesumi-assets` 引入：

- `generated/kotlin/MetroTokens.kt`：颜色、排版、几何、缓动、时长。
- `kotlin/…/MetroGlyphs.kt`：控件底纹图形（Compose `ImageVector`）。

`kanesumi-core/build.gradle.kts` 已把这两个目录加入 `main` 源集，Gradle 直接编译生成物，
零拷贝、不手抄。新机器先 `git submodule update --init --recursive`。

## §Ⅱ 用法

- 时长 / 曲线 / 颜色一律从 `MetroTokens` 取，控件里不再写裸数值。
- 控件需要 chevron / 勾 / 关闭 / 汉堡 / 更多 / 星等底纹时用 `MetroGlyphs`，不借 Material Icons。
- 语义图标（文件、设备、应用等）仍由调用方提供，属宿主主题。

## §Ⅲ 已知分叉（待对齐，需实机截图）

本仓部分动画时长仍沿用旧值，与主仓一手源不一致；切换前需视觉验收：

| token | 本仓现值 | 主仓一手源 |
|---|---|---|
| `quickSwitch` | 180ms | 167ms |
| `toggleFlip` | 220ms | 150ms |

对齐时改引用 `MetroTokens.DURATION_*`，并附控件截图；不要只改数字不验证手感。

## §Ⅳ 升级子模块

```bash
git -C third_party/kanesumi-assets fetch origin
git -C third_party/kanesumi-assets checkout <新提交>
git add third_party/kanesumi-assets
```

然后跑 `./gradlew :kanesumi-core:compileDebugKotlin` 确认生成物可编。

## §Ⅴ 指针

本仓的资产子模块路径固定为 `third_party/kanesumi-assets`，当前钉 `b05370d`。升级时先推
`Kanesumi-assets/main`，再 `checkout` 新提交并 `git add third_party/kanesumi-assets`。
**不得新建第二个资产仓或另写一份 token。** 跨仓规矩见 Kanesumi 主仓 `docs/REPO_MAP.md`。
