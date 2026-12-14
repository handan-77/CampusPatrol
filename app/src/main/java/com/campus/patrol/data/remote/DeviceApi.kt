package com.campus.patrol.data.remote

import com.campus.patrol.model.Device
import retrofit2.http.GET
import retrofit2.http.Query

/** Retrofit 接口：真实 HTTP 请求 */
interface DeviceApi {
    @GET("devices")
    suspend fun query(@Query("room") room: String): List<Device>

    /** 表单页按 ID 取回完整 Device（坑4 兜底用） */
    @GET("devices/{id}")
    suspend fun getById(@retrofit2.http.Path("id") id: String): Device
}
