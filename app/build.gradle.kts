import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// 账号/语音的运行期配置：从环境变量或 local.properties 读取（两者都不入库），写入 BuildConfig。
// 缺少配置时构建仍成功，账号功能在应用内显示“未配置”，不崩溃。
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.isFile) file.inputStream().use { load(it) }
}

fun configValue(name: String): String =
    (System.getenv(name) ?: localProperties.getProperty(name) ?: "").trim()

fun buildConfigString(value: String): String =
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "com.mychen.learnharness"
    compileSdk = 36

    defaultConfig {
        // applicationId 保留 com.mychen.qingxue（与 1.0.0 的 com.mychen.learnharness 不同，旧数据不会自动迁移）；namespace 保留内部代码包。
        applicationId = "com.mychen.qingxue"
        minSdk = 26
        targetSdk = 36
        versionCode = 16
        versionName = "1.9.6-preview"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // 账号后端（用户自建 Supabase 项目）：只放 URL 与 anon/publishable key，绝不放 service_role。
        buildConfigField("String", "SUPABASE_URL", buildConfigString(configValue("SUPABASE_URL")))
        buildConfigField("String", "SUPABASE_ANON_KEY", buildConfigString(configValue("SUPABASE_ANON_KEY")))
        // DeepSeek 云端语音识别服务地址（可覆盖以便本地 mock/代理测试；不是密钥）。
        buildConfigField(
            "String",
            "DEEPSEEK_ASR_BASE_URL",
            buildConfigString(configValue("DEEPSEEK_ASR_BASE_URL").ifBlank { "https://api.deepseek.com" }),
        )
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            // MVP：release 使用本机 debug 签名，便于直接安装验证。
            // 正式发布前必须由发布负责人用独立的发布 keystore 重新签名（见 README）。
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        jniLibs {
            // sherpa-onnx AAR 含 4 个 ABI；APK 只保留 arm64-v8a（真机）与 x86_64（模拟器/单元测试），
            // 排除 armeabi-v7a 与 x86 以显著减小安装包（本地语音识别需要 64 位设备）。
            excludes += setOf("lib/armeabi-v7a/**", "lib/x86/**")
        }
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "/META-INF/LICENSE.md",
                "/META-INF/LICENSE-notice.md",
                "/META-INF/INDEX.LIST",
                "/META-INF/DEPENDENCIES",
                "/META-INF/io.netty.versions.properties",
            )
        }
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.jvmArgs("-Xmx2g", "-Dfile.encoding=UTF-8")
                it.maxHeapSize = "2g"
            }
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.core.splashscreen)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    // 本地离线语音识别：sherpa-onnx（SenseVoiceSmall），模型由用户在设置页按需下载，不随 APK 打包。
    implementation(files("libs/sherpa-onnx-2.0.4.aar"))

    // Markdown + LaTeX rendering (AndroidView + Markwon).
    implementation(libs.markwon.core)
    implementation(libs.markwon.inline.parser)
    implementation(libs.markwon.ext.latex)
    implementation(libs.markwon.ext.tables)
    implementation(libs.markwon.linkify)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core.ktx)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
}
