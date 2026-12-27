package com.mychen.learnharness

import android.app.Application

class LearnHarnessApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
