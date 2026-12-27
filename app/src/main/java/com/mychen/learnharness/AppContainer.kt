package com.mychen.learnharness

import android.content.Context
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.data.store.SettingsStorage
import com.mychen.learnharness.data.store.SharedPreferencesSettingsStorage
import com.mychen.learnharness.network.ChatService
import com.mychen.learnharness.network.OpenAiClient
import java.io.File

/** 手动依赖容器（无 Hilt/Dagger）：仓库、设置存储、模型客户端各一个。 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val repository: LearnRepository = LearnRepository(
        directory = File(appContext.filesDir, "learnharness-data"),
    )

    val settingsStorage: SettingsStorage = SharedPreferencesSettingsStorage(appContext)

    val chatService: ChatService = OpenAiClient()
}
