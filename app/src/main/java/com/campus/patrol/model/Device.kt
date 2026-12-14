package com.campus.patrol.model

import kotlinx.serialization.Serializable

/**
 * 设备网络模型：对应后端 GET /devices?room=xxx 的 JSON
 * 文件路径: model/Device.kt
 */
@Serializable
data class Device(
    val id: String,
    val name: String,
    val room: String,
    val location: String,
    val type: String,
    val status: String,
)
