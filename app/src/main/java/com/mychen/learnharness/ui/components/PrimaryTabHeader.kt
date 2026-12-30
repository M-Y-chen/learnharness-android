package com.mychen.learnharness.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/**
 * 主 Tab（发现 / 云图 / 对话）的紧凑顶栏。
 *
 * 底部导航已标出当前 Tab，主页面不再重复大标题与 slogan；只保留左上角菜单入口
 * 和必要的上下文信息（如云图计数）。二级页面仍使用带标题的 TopAppBar。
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
        modifier = modifier.fillMaxWidth().height(48.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onOpenMenu, modifier = Modifier.testTag(menuTag)) {
            Icon(Icons.Default.Menu, contentDescription = "打开菜单", tint = MaterialTheme.colorScheme.onSurface)
        }
        if (title != null) {
            Spacer(Modifier.width(2.dp))
            title()
        }
        Spacer(Modifier.weight(1f))
        trailing?.invoke(this)
    }
}
