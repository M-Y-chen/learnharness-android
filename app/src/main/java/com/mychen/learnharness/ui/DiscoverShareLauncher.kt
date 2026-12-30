package com.mychen.learnharness.ui

import android.content.Context
import com.mychen.learnharness.domain.discover.DiscoverCard

/**
 * 分享发现卡：把卡片渲染成一张分享图（插画 + 标题 + 导语 + 正文 + 来源），
 * 经 FileProvider 只读 URI 交给系统分享面板，可发送到支持图片的 App / 社交媒体。
 *
 * 1.9.2 起不再有「个人发布」：分享不保存任何状态、不写公共存储、不申请存储权限。
 */
fun shareDiscoverCard(context: Context, card: DiscoverCard): Boolean =
    DiscoverShareImage.share(context, card)
