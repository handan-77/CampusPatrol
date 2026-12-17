package com.campus.backend

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@Serializable
data class Device(
    val id: String, val name: String, val room: String,
    val location: String, val type: String, val status: String,
)

/** 测试数据：四个教室，覆盖正常/维修/空教室 */
private val DEVICES = listOf(
    Device("D101", "投影仪", "教一-101", "讲台左侧", "多媒体", "正常"),
    Device("D102", "空调", "教一-101", "后墙", "电器", "正常"),
    Device("D201", "投影仪", "教二-201", "讲台", "多媒体", "维修"),
    Device("D202", "音响", "教二-201", "讲台右侧", "多媒体", "正常"),
    Device("D301", "日光灯", "教三-301", "天花板", "照明", "正常"),
)

/**
 * 加载态演示开关：查询 room=slow 时后端故意延迟 6 秒再返回。
 * 与 demo-evidence/README.md「查询 slow，后端延迟 6 秒响应」的证据口径一致，
 * 无需临时改代码或调慢模拟器网络即可复现 App 的 Loading 态。
 */
private const val SLOW_DELAY_MS = 6000L

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") { module() }.start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) { json() }
    install(CORS) {
        allowHeader(HttpHeaders.ContentType)
        anyHost()
    }
    routing {
        /** 健康检查：验收/答辩时一眼确认后端存活，不依赖具体业务数据 */
        get("/health") { call.respondText("OK") }
        get("/devices") {
            val room = call.request.queryParameters["room"] ?: ""
            // 仅 slow 关键字触发延迟；延迟结束后仍返回全部真实设备，形成「加载 → 成功」完整过渡
            if (room == "slow") delay(SLOW_DELAY_MS)
            call.respond(
                DEVICES.filter { room.isBlank() || room == "slow" || it.room.contains(room) }
            )
        }
        get("/devices/{id}") {
            val id = call.parameters["id"]
            val device = DEVICES.firstOrNull { it.id == id }
            if (device != null) call.respond(device)
            else call.respond(HttpStatusCode.NotFound)
        }
    }
}
