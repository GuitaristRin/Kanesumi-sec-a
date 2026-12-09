package io.github.takahashirinta.kanesumi.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroColors
import io.github.takahashirinta.kanesumi.core.theme.LocalMetroTypography
import io.github.takahashirinta.kanesumi.core.theme.MetroText

/**
 * Metro 自动建议框 —— UWP `AutoSuggestBox` 的移动端形态。
 *
 * 输入框复用 [MetroTextField]；建议列表**就地展开**在输入框下方（直角、
 * `surfaceVariant` 底、每项 44dp、文字 16sp），点选后回填并收起。
 *
 * 与 UWP 的差异，写在这里免得被当成 bug：UWP 的建议列表是浮层（Popup，压在内容之上），
 * 移动端这里做成把下方内容顶下去的就地展开。理由两条 —— 一是 Popup 在真机上会和输入法
 * 争高度（列表被 IME 挡住一半），就地展开永远可见；二是少一层窗口，滚动时不会出现
 * 「浮层跟着手指漂」的问题。要浮层的场景（桌面式下拉）用 [MetroDropdownMenu]。
 *
 * 过滤不在控件里做：调用方传已经过滤好的 [suggestions]，控件只负责「有焦点 + 非空 +
 * 有建议」三件事的呈现与回填。这样拼音 / 分词 / 模糊匹配都能由调用方按数据源决定。
 */
@Composable
fun MetroAutoSuggestBox(
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<String>,
    onSuggestionChosen: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    maxSuggestions: Int = 5,
    suggestionLabel: String? = null,
) {
    val colors = LocalMetroColors.current
    val typography = LocalMetroTypography.current
    var focused by remember { mutableStateOf(false) }
    val showing = focused && value.isNotEmpty() && suggestions.isNotEmpty()

    Column(modifier.fillMaxWidth()) {
        MetroTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            placeholder = placeholder,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused },
        )
        if (showing) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceVariant)
                    .semantics { if (suggestionLabel != null) contentDescription = suggestionLabel },
            ) {
                suggestions.take(maxSuggestions).forEach { text ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .clickable(role = Role.Button) {
                                onSuggestionChosen(text)
                                focused = false
                            }
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MetroText(
                            text = text,
                            style = typography.body,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 最小可用的大小写不敏感子串过滤，给 sample 与调用方当默认实现用。
 *
 * 不放进控件本体：真应用多半要拼音首字母 / 分词 / 打分排序，控件内置一套反而会被绕开。
 */
fun metroSuggest(query: String, source: List<String>, limit: Int = 5): List<String> {
    if (query.isBlank()) return emptyList()
    return source.filter { it.contains(query, ignoreCase = true) }.take(limit)
}

/** 列表分隔用的 1px 直角线（UWP 的 MenuFlyoutSeparator 同款）。 */
@Composable
internal fun MetroHairline(color: Color = LocalMetroColors.current.divider) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Box(Modifier.fillMaxWidth().heightIn(min = 1.dp).background(color))
    }
}
