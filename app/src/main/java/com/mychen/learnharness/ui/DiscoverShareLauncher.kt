package com.mychen.learnharness.ui

import android.content.Context
import android.content.Intent
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverShare

/**
 * 「个人发布」= 标记到本机“我的发布” + 打开系统分享面板。
 * 纯文本分享，不依赖额外存储权限或第三方 SDK；公共社区发布留待后续后端能力。
 */
fun shareDiscoverCard(context: Context, card: DiscoverCard): Boolean = runCatching {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, DiscoverShare.subject(card))
        putExtra(Intent.EXTRA_TEXT, DiscoverShare.text(card))
    }
    val chooser = Intent.createChooser(send, "分享这张知识卡").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
}.isSuccess
