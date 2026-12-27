package com.mychen.learnharness.network

import kotlinx.serialization.json.Json

/** 解析模型服务返回的 JSON 时使用的宽松配置（未知字段忽略、容忍非严格 JSON）。 */
internal val NetworkJson: Json = Json {
    ignoreUnknownKeys = true
    isLenient = true
}
