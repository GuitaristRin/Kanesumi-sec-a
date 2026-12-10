package io.github.takahashirinta.kanesumi.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.controls.MetroAutoSuggestBox
import io.github.takahashirinta.kanesumi.controls.MetroButton
import io.github.takahashirinta.kanesumi.controls.MetroButtonKind
import io.github.takahashirinta.kanesumi.controls.MetroCheckBox
import io.github.takahashirinta.kanesumi.controls.MetroCommand
import io.github.takahashirinta.kanesumi.controls.MetroCommandBar
import io.github.takahashirinta.kanesumi.controls.MetroDivider
import io.github.takahashirinta.kanesumi.controls.MetroDropdownMenu
import io.github.takahashirinta.kanesumi.controls.MetroDropdownMenuItem
import io.github.takahashirinta.kanesumi.controls.MetroExpander
import io.github.takahashirinta.kanesumi.controls.MetroIconButton
import io.github.takahashirinta.kanesumi.controls.MetroInfoBar
import io.github.takahashirinta.kanesumi.controls.MetroInfoBarSeverity
import io.github.takahashirinta.kanesumi.controls.MetroLinearProgress
import io.github.takahashirinta.kanesumi.controls.MetroLinearProgressIndeterminate
import io.github.takahashirinta.kanesumi.controls.MetroListRow
import io.github.takahashirinta.kanesumi.controls.MetroPivot
import io.github.takahashirinta.kanesumi.controls.MetroPivotPage
import io.github.takahashirinta.kanesumi.controls.MetroProgressIndicator
import io.github.takahashirinta.kanesumi.controls.MetroRadioButton
import io.github.takahashirinta.kanesumi.controls.MetroRatingControl
import io.github.takahashirinta.kanesumi.controls.MetroSlider
import io.github.takahashirinta.kanesumi.controls.MetroSurface
import io.github.takahashirinta.kanesumi.controls.MetroSwitch
import io.github.takahashirinta.kanesumi.controls.MetroTabItem
import io.github.takahashirinta.kanesumi.controls.MetroTabRow
import io.github.takahashirinta.kanesumi.controls.MetroTextField
import io.github.takahashirinta.kanesumi.controls.MetroTile
import io.github.takahashirinta.kanesumi.controls.MetroTileSize
import io.github.takahashirinta.kanesumi.controls.metroSuggest
import io.github.takahashirinta.kanesumi.core.insets.bottomOverlayPadding
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroTypography
import io.github.takahashirinta.kanesumi.core.theme.MetroColors
import io.github.takahashirinta.kanesumi.core.theme.MetroIcon
import io.github.takahashirinta.kanesumi.core.theme.MetroText
import io.github.takahashirinta.kanesumi.core.theme.MetroTheme
import io.github.takahashirinta.kanesumi.structure.MetroAppBar
import io.github.takahashirinta.kanesumi.structure.bottomnav.MetroBottomNav
import io.github.takahashirinta.kanesumi.structure.bottomnav.MetroBottomNavItem
import io.github.takahashirinta.kanesumi.structure.sidebar.MetroSidebar
import io.github.takahashirinta.kanesumi.structure.sidebar.MetroSidebarItem

/**
 * 组件规格表（Spec）：逐件陈列 Kanesumi 的控件与令牌，**同一份布局在浅色 / 深色下并排**，
 * 用来做视觉对齐 —— 对照检查边界、层次、禁用态和强调色的可读性。
 *
 * 与「控件」页的分工：那一页是产品化的示例（播放设置、动作菜单），看的是整体观感；
 * 这一页是体检表，每个控件只出现一次、带名字，换主题时不需要来回切换。
 *
 * 对照开关在页面顶部；窄屏上下叠、宽屏左右并排（[SpecCanvas]）。
 */
@Composable
internal fun SpecSheet(header: @Composable () -> Unit) {
    var compare by rememberSaveable { mutableStateOf(true) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = bottomOverlayPadding()) {
        item { header() }
        item { SpecIntro(compare) { compare = it } }
        item { SpecSection(R.string.spec_typography) }
        item { SpecTypeScale() }
        item { SpecSection(R.string.spec_colors) }
        item { SpecColorGrid(compare) }
        item { SpecSection(R.string.spec_icons) }
        item { SpecCanvas(compare) { IconSamples() } }
        item { SpecSection(R.string.spec_buttons) }
        item { SpecCanvas(compare) { ButtonSamples() } }
        item { SpecSection(R.string.spec_inputs) }
        item { SpecCanvas(compare) { InputSamples() } }
        item { SpecSection(R.string.spec_feedback) }
        item { SpecCanvas(compare) { FeedbackSamples() } }
        item { SpecSection(R.string.spec_structure) }
        item { SpecCanvas(compare) { StructureSamples() } }
        item { SpecSection(R.string.spec_navigation) }
        item { SpecCanvas(compare) { NavigationSamples() } }
        item { SpecSection(R.string.spec_actions) }
        item { SpecCanvas(compare) { ActionSamples() } }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun SpecIntro(compare: Boolean, onToggle: (Boolean) -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MetroText(
            stringResource(R.string.spec_intro),
            color = LocalMetroColors.current.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            MetroText(
                stringResource(R.string.spec_compare),
                style = LocalMetroTypography.current.caption,
                color = LocalMetroColors.current.onSurfaceVariant,
            )
            Spacer(Modifier.width(12.dp))
            MetroSwitch(checked = compare, onCheckedChange = onToggle)
        }
    }
}

@Composable
private fun SpecSection(title: Int) {
    MetroText(
        stringResource(title),
        style = LocalMetroTypography.current.subtitle,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 10.dp),
    )
}

/**
 * 一块样本区：关闭对照时跟随当前主题；打开时把同一份 [content] 渲染两遍，
 * 分别套 [MetroColors.light] / [MetroColors.dark]。窄屏上下、宽屏左右。
 */
@Composable
private fun SpecCanvas(compare: Boolean, content: @Composable () -> Unit) {
    if (!compare) {
        Column(Modifier.fillMaxWidth().background(LocalMetroColors.current.background)) {
            Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) { content() }
        }
        return
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 600.dp) {
            Row(Modifier.fillMaxWidth()) {
                SpecPane(Modifier.weight(1f), R.string.spec_light, MetroColors.light(), content)
                SpecPane(Modifier.weight(1f), R.string.spec_dark, MetroColors.dark(), content)
            }
        } else {
            Column(Modifier.fillMaxWidth()) {
                SpecPane(Modifier.fillMaxWidth(), R.string.spec_light, MetroColors.light(), content)
                SpecPane(Modifier.fillMaxWidth(), R.string.spec_dark, MetroColors.dark(), content)
            }
        }
    }
}

@Composable
private fun SpecPane(
    modifier: Modifier,
    label: Int,
    colors: MetroColors,
    content: @Composable () -> Unit,
) {
    MetroTheme(colors = colors) {
        Column(modifier.background(colors.background).padding(horizontal = 16.dp, vertical = 10.dp)) {
            MetroText(
                stringResource(label),
                style = LocalMetroTypography.current.label,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun SpecTypeScale() {
    val typography = LocalMetroTypography.current
    val colors = LocalMetroColors.current
    val rows = listOf(
        "header" to typography.header,
        "pageHeading" to typography.pageHeading,
        "title" to typography.title,
        "subtitle" to typography.subtitle,
        "body" to typography.body,
        "bodyStrong" to typography.bodyStrong,
        "caption" to typography.caption,
        "label" to typography.label,
    )
    Column(
        Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        rows.forEach { (name, style) ->
            Row(verticalAlignment = Alignment.Bottom) {
                MetroText("Aa", style = style, color = colors.onSurface)
                Spacer(Modifier.width(12.dp))
                MetroText(
                    "$name · ${style.fontSize.value.toInt()}/${style.lineHeight.value.toInt()}sp",
                    style = typography.label,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

private data class ColorToken(val name: String, val color: Color)

@Composable
private fun SpecColorGrid(compare: Boolean) {
    val tokens: (MetroColors) -> List<ColorToken> = { colors ->
        listOf(
            ColorToken("background", colors.background),
            ColorToken("surface", colors.surface),
            ColorToken("surfaceVariant", colors.surfaceVariant),
            ColorToken("divider", colors.divider),
            ColorToken("primary", colors.primary),
            ColorToken("onPrimary", colors.onPrimary),
            ColorToken("onBackground", colors.onBackground),
            ColorToken("onSurface", colors.onSurface),
            ColorToken("onSurfaceVariant", colors.onSurfaceVariant),
            ColorToken("controlFill", colors.controlFill),
            ColorToken("error", colors.error),
            ColorToken("success", colors.success),
            ColorToken("warning", colors.warning),
        )
    }

    if (!compare) {
        ColorTokenGrid(tokens(LocalMetroColors.current), Modifier.padding(horizontal = 16.dp))
        return
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 600.dp) {
            Row(Modifier.fillMaxWidth()) {
                ColorPane(Modifier.weight(1f), R.string.spec_light, MetroColors.light(), tokens(MetroColors.light()))
                ColorPane(Modifier.weight(1f), R.string.spec_dark, MetroColors.dark(), tokens(MetroColors.dark()))
            }
        } else {
            Column(Modifier.fillMaxWidth()) {
                ColorPane(Modifier.fillMaxWidth(), R.string.spec_light, MetroColors.light(), tokens(MetroColors.light()))
                ColorPane(Modifier.fillMaxWidth(), R.string.spec_dark, MetroColors.dark(), tokens(MetroColors.dark()))
            }
        }
    }
}

@Composable
private fun ColorPane(modifier: Modifier, label: Int, colors: MetroColors, tokens: List<ColorToken>) {
    MetroTheme(colors = colors) {
        Column(modifier.background(colors.background).padding(16.dp)) {
            MetroText(
                stringResource(label),
                style = LocalMetroTypography.current.label,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            ColorTokenGrid(tokens, Modifier)
        }
    }
}

@Composable
private fun ColorTokenGrid(tokens: List<ColorToken>, modifier: Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        tokens.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { token -> ColorCell(token, Modifier.weight(1f)) }
                if (row.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ColorCell(token: ColorToken, modifier: Modifier) {
    val colors = LocalMetroColors.current
    Column(modifier) {
        Box(Modifier.fillMaxWidth().height(36.dp).background(token.color))
        Spacer(Modifier.height(4.dp))
        MetroText(token.name, style = LocalMetroTypography.current.label, color = colors.onSurface, maxLines = 1)
        MetroText(
            "#%08X".format(token.color.toArgb()),
            style = LocalMetroTypography.current.label,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun IconSamples() {
    val colors = LocalMetroColors.current
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf(16, 20, 24, 32).forEach { size ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MetroIcon(Icons.Filled.Search, contentDescription = null, tint = colors.onSurface, size = size.dp)
                Spacer(Modifier.height(4.dp))
                MetroText(
                    "${size}dp",
                    style = LocalMetroTypography.current.label,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            MetroIcon(Icons.Filled.Star, contentDescription = null, tint = colors.primary, size = 24.dp)
            Spacer(Modifier.height(4.dp))
            MetroText("primary", style = LocalMetroTypography.current.label, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun ButtonSamples() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            MetroButton(stringResource(R.string.spec_btn_standard), {})
            MetroButton(stringResource(R.string.spec_btn_accent), {}, kind = MetroButtonKind.Accent)
            MetroButton(stringResource(R.string.spec_btn_text), {}, kind = MetroButtonKind.Text)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            MetroButton(stringResource(R.string.spec_btn_disabled), {}, enabled = false)
            MetroButton(
                stringResource(R.string.spec_btn_disabled),
                {},
                kind = MetroButtonKind.Accent,
                enabled = false,
            )
            MetroIconButton(onClick = {}) {
                MetroIcon(Icons.Filled.PlayArrow, contentDescription = null, size = 22.dp)
            }
            MetroIconButton(onClick = {}, enabled = false) {
                MetroIcon(Icons.Filled.PlayArrow, contentDescription = null, size = 22.dp)
            }
        }
    }
}

@Composable
private fun InputSamples() {
    var text by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(true) }
    var checkbox by remember { mutableStateOf(true) }
    var radio by remember { mutableStateOf(true) }
    var slider by remember { mutableStateOf(0.42f) }
    var rating by remember { mutableStateOf(3.5f) }
    val library = remember { listOf("空间习作 1", "空间习作 2", "晨光", "静室") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MetroTextField(
            value = text,
            onValueChange = { text = it },
            singleLine = true,
            placeholder = stringResource(R.string.spec_input_placeholder),
            modifier = Modifier.fillMaxWidth(),
        )
        MetroTextField(
            value = "已填写",
            onValueChange = {},
            singleLine = true,
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
        )
        MetroTextField(
            value = "",
            onValueChange = {},
            singleLine = true,
            enabled = false,
            placeholder = stringResource(R.string.spec_btn_disabled),
            modifier = Modifier.fillMaxWidth(),
        )
        MetroSwitch(checked = checked, onCheckedChange = { checked = it })
        MetroCheckBox(checked = checkbox, onCheckedChange = { checkbox = it }, label = stringResource(R.string.spec_checked))
        MetroCheckBox(checked = false, onCheckedChange = null, label = stringResource(R.string.spec_btn_disabled))
        MetroRadioButton(selected = radio, onClick = { radio = true }, label = stringResource(R.string.spec_selected))
        MetroRadioButton(selected = !radio, onClick = { radio = false }, label = stringResource(R.string.spec_unselected))
        MetroRadioButton(selected = false, onClick = null, label = stringResource(R.string.spec_btn_disabled))
        MetroSlider(value = slider, onValueChange = { slider = it })
        MetroRatingControl(value = rating, onValueChange = { rating = it }, allowHalf = true)
        AutoSuggestSample(query, { query = it }, library)
    }
}

/** 规格页的自建议盒：选中只回填，不触发导航。 */
@Composable
private fun AutoSuggestSample(value: String, onChange: (String) -> Unit, source: List<String>) {
    MetroAutoSuggestBox(
        value = value,
        onValueChange = onChange,
        suggestions = metroSuggest(value, source),
        onSuggestionChosen = onChange,
        placeholder = stringResource(R.string.spec_input_placeholder),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun FeedbackSamples() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MetroInfoBar(stringResource(R.string.spec_info_info), severity = MetroInfoBarSeverity.Informational)
        MetroInfoBar(stringResource(R.string.spec_info_success), severity = MetroInfoBarSeverity.Success)
        MetroInfoBar(stringResource(R.string.spec_info_warning), severity = MetroInfoBarSeverity.Warning)
        MetroInfoBar(
            stringResource(R.string.spec_info_error),
            severity = MetroInfoBarSeverity.Error,
            actionLabel = stringResource(R.string.infobar_action),
            onAction = {},
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            MetroProgressIndicator(Modifier.size(24.dp))
            Spacer(Modifier.width(16.dp))
            MetroText(stringResource(R.string.spec_progress), style = LocalMetroTypography.current.label,
                color = LocalMetroColors.current.onSurfaceVariant)
        }
        MetroLinearProgress(progress = 0.62f, modifier = Modifier.fillMaxWidth())
        MetroLinearProgressIndeterminate(modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun StructureSamples() {
    val colors = LocalMetroColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MetroDivider()
        MetroListRow(
            title = stringResource(R.string.spec_row_title),
            subtitle = stringResource(R.string.spec_row_subtitle),
            leading = { Box(Modifier.size(72.dp).background(colors.surfaceVariant)) },
            trailing = { MetroIcon(Icons.Filled.Favorite, null, tint = colors.primary, size = 20.dp) },
            onClick = {},
        )
        MetroSurface(containerColor = colors.surfaceVariant) {
            Box(Modifier.fillMaxWidth().padding(12.dp)) {
                MetroText(stringResource(R.string.spec_surface), style = LocalMetroTypography.current.body)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetroTile(label = "Small", onClick = {}, size = MetroTileSize.Small)
            MetroTile(label = "Medium", onClick = {}, size = MetroTileSize.Medium)
        }
        MetroExpander(
            header = stringResource(R.string.spec_expander),
            subtitle = stringResource(R.string.spec_expander_sub),
            initiallyExpanded = true,
            modifier = Modifier.fillMaxWidth(),
        ) {
            MetroText(
                stringResource(R.string.spec_expander_body),
                style = LocalMetroTypography.current.caption,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NavigationSamples() {
    var tab by remember { mutableIntStateOf(0) }
    var navIndex by remember { mutableIntStateOf(0) }
    val colors = LocalMetroColors.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MetroAppBar(
            applyStatusBarsPadding = false,
            title = stringResource(R.string.spec_app_bar),
            containerColor = colors.background,
        )
        MetroTabRow(
            items = listOf(
                MetroTabItem(stringResource(R.string.tab_all)),
                MetroTabItem(stringResource(R.string.tab_albums)),
                MetroTabItem(stringResource(R.string.tab_songs)),
            ),
            selectedIndex = tab,
            onSelect = { tab = it },
            modifier = Modifier.fillMaxWidth(),
        )
        Box(Modifier.fillMaxWidth().height(180.dp)) {
            MetroPivot(
                titles = listOf(
                    stringResource(R.string.tab_all),
                    stringResource(R.string.tab_albums),
                    stringResource(R.string.tab_songs),
                ),
            ) { index ->
                MetroPivotPage {
                    MetroText(
                        "${index + 1} · ${stringResource(R.string.pivot_note)}",
                        style = LocalMetroTypography.current.caption,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth()) {
            MetroBottomNav(
                items = listOf(
                    MetroBottomNavItem(Icons.Filled.PlayArrow, stringResource(R.string.tab_songs)),
                    MetroBottomNavItem(Icons.Filled.Search, stringResource(R.string.spec_btn_text)),
                    MetroBottomNavItem(Icons.Filled.Star, stringResource(R.string.tab_albums)),
                    MetroBottomNavItem(Icons.Filled.Favorite, stringResource(R.string.spec_checked)),
                ),
                selectedIndex = navIndex,
                onSelect = { navIndex = it },
                // 规格页里的样本不该改变整页的底部留白（它只是被看一眼，不是真的导航条）。
                autoReserveBottomStack = false,
            )
        }
        Box(Modifier.fillMaxWidth().height(220.dp)) {
            MetroSidebar(
                items = listOf(
                    MetroSidebarItem(Icons.Filled.PlayArrow, stringResource(R.string.tab_songs)),
                    MetroSidebarItem(Icons.Filled.Search, stringResource(R.string.spec_btn_text)),
                    MetroSidebarItem(Icons.Filled.Star, stringResource(R.string.tab_albums)),
                ),
                selectedIndex = navIndex,
                onSelect = { navIndex = it },
                width = 200.dp,
            )
        }
    }
}

@Composable
private fun ActionSamples() {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MetroCommandBar(
            commands = listOf(
                MetroCommand(stringResource(R.string.command_share), {}, Icons.Filled.Share),
                MetroCommand(stringResource(R.string.command_favorite), {}, Icons.Filled.Favorite),
                MetroCommand(stringResource(R.string.command_delete), {}, Icons.Filled.Delete),
            ),
            showOverflow = false,
        )
        Box {
            MetroButton(
                text = stringResource(R.string.spec_menu),
                onClick = { expanded = true },
                kind = MetroButtonKind.Text,
            )
            MetroDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                MetroDropdownMenuItem(
                    text = stringResource(R.string.play_now),
                    onClick = { expanded = false },
                    leading = { MetroIcon(Icons.Filled.PlayArrow, null, size = 20.dp) },
                )
                MetroDivider()
                MetroDropdownMenuItem(
                    text = stringResource(R.string.add_library),
                    onClick = { expanded = false },
                    leading = { MetroIcon(Icons.Filled.Star, null, size = 20.dp) },
                )
            }
        }
    }
}
