package com.campus.patrol.data.repository

import com.campus.patrol.data.remote.DeviceApi
import com.campus.patrol.model.Device
import com.campus.patrol.model.UiState
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

/** 设备仓库：内存缓存 + 四态判定，UI 只依赖它 */
@Singleton
class DeviceRepository @Inject constructor(private val api: DeviceApi) {
    private val cache = mutableMapOf<String, Device>()

    suspend fun query(room: String): UiState<Device> = try {
        val list = api.query(room)
        list.forEach { cache[it.id] = it }
        if (list.isEmpty()) UiState.Empty else UiState.Success(list)
    } catch (e: Exception) {
        // 原始异常（含 IP、端口、堆栈）只进日志，界面展示用户能看懂的中文提示
        e.printStackTrace()
        UiState.Error(friendlyMessage(e))
    }

    /** 把底层网络异常翻译成用户可理解的提示，避免失败态直接暴露英文技术文案 */
    private fun friendlyMessage(e: Exception): String = when (e) {
        is SocketTimeoutException -> "连接超时，请确认后端服务已启动后重试"
        is ConnectException -> "连接不上服务，请确认后端已启动后重试"
        is UnknownHostException -> "无法解析服务器地址，请检查网络设置"
        is IOException -> "网络异常，请检查网络连接后重试"
        else -> "查询失败，请稍后重试"
    }

    /** 表单页按 ID 取完整 Device：先查缓存，未命中再访问网络 */
    suspend fun getDevice(id: String): Device =
        cache[id] ?: api.getById(id).also { cache[it.id] = it }
}
