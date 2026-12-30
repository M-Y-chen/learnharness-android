package com.mychen.learnharness.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.mychen.learnharness.ui.components.LearnIconButton
import com.mychen.learnharness.ui.theme.LearnIcons

/**
 * 主 Tab（发现 / 云图 / 对话）的紧凑顶栏。
 *
 * 底部导航已标出当前 Tab，主页面不再重复大标题与 slogan；只保留左上角自绘菜单图标
 * 和必要的上下文信息/操作（如云图计数、发现页刷新与「⋯」隐藏菜单）。
 * 二级页面仍使用带标题的顶栏（图标同样全部为自绘 LearnIcons）。
 */
@Composable
fun PrimaryTabHeader(
    onOpenMenu: () -> Unit,
    menuTag: String,
    modifier: Modifier = Modifier,
    title: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().height(52.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LearnIconButton(
            icon = LearnIcons.Menu,
            contentDescription = "打开菜单",
            onClick = onOpenMenu,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag(menuTag),
        )
        if (title != null) {
            Spacer(Modifier.width(4.dp))
            title()
        }
        Spacer(Modifier.weight(1f))
        trailing?.invoke(this)
    }
}
