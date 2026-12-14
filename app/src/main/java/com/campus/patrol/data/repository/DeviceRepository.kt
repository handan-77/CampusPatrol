package com.campus.patrol.data.repository

import com.campus.patrol.data.remote.DeviceApi
import com.campus.patrol.model.Device
import com.campus.patrol.model.UiState
import javax.inject.Inject
import javax.inject.Singleton

/** 设备仓库：内存缓存 + 四态判定，UI 只依赖它 */
@Singleton
class DeviceRepository @Inject constructor(private val api: DeviceApi) {
    private val cache = mutableMapOf<String, Device>()

    suspend fun query(room: String): UiState<List<Device>> = try {
        val list = api.query(room)
        list.forEach { cache[it.id] = it }
        if (list.isEmpty()) UiState.Empty else UiState.Success(list)
    } catch (e: Exception) {
        UiState.Error(e.message ?: "网络请求失败")
    }

    /** 表单页按 ID 取完整 Device：先查缓存，未命中再访问网络 */
    suspend fun getDevice(id: String): Device =
        cache[id] ?: api.getById(id).also { cache[it.id] = it }
}
