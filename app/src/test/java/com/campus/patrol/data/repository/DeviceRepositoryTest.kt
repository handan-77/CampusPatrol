package com.campus.patrol.data.repository

import com.campus.patrol.data.remote.DeviceApi
import com.campus.patrol.model.Device
import com.campus.patrol.model.UiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException

/** 网络四态单测：用假 API 注入，不依赖真实网络 */
@OptIn(ExperimentalCoroutinesApi::class)
class DeviceRepositoryTest {

    private fun device(id: String) = Device(id, "投影仪", "教一-101", "讲台", "多媒体", "正常")

    @Test
    fun `query success maps to Success`() = runTest {
        val api = object : DeviceApi {
            override suspend fun query(room: String) = listOf(device("D101"))
            override suspend fun getById(id: String) = device(id)
        }
        val repo = DeviceRepository(api)
        val state = repo.query("教一-101")
        assertTrue(state is UiState.Success)
        assertEquals(1, (state as UiState.Success).data.size)
    }

    @Test
    fun `query empty maps to Empty`() = runTest {
        val api = object : DeviceApi {
            override suspend fun query(room: String) = emptyList<Device>()
            override suspend fun getById(id: String) = device(id)
        }
        val repo = DeviceRepository(api)
        assertTrue(repo.query("不存在的教室") is UiState.Empty)
    }

    @Test
    fun `query failure maps to Error with friendly message`() = runTest {
        val api = object : DeviceApi {
            override suspend fun query(room: String): List<Device> = throw RuntimeException("网络断了")
            override suspend fun getById(id: String) = device(id)
        }
        val repo = DeviceRepository(api)
        val state = repo.query("教一-101")
        assertTrue(state is UiState.Error)
        // 失败态不暴露底层英文异常，只给中文提示
        assertEquals("查询失败，请稍后重试", (state as UiState.Error).message)
    }

    @Test
    fun `connection refused shows backend hint`() = runTest {
        val api = object : DeviceApi {
            override suspend fun query(room: String): List<Device> =
                throw ConnectException("failed to connect to /10.0.2.2 (port 8080)")
            override suspend fun getById(id: String) = device(id)
        }
        val state = DeviceRepository(api).query("教一-101") as UiState.Error
        assertEquals("连接不上服务，请确认后端已启动后重试", state.message)
    }

    @Test
    fun `timeout shows backend hint`() = runTest {
        val api = object : DeviceApi {
            override suspend fun query(room: String): List<Device> =
                throw SocketTimeoutException("failed to connect after 10000ms")
            override suspend fun getById(id: String) = device(id)
        }
        val state = DeviceRepository(api).query("教一-101") as UiState.Error
        assertEquals("连接超时，请确认后端服务已启动后重试", state.message)
    }

    @Test
    fun `getDevice caches after query`() = runTest {
        var networkCalls = 0
        val api = object : DeviceApi {
            override suspend fun query(room: String): List<Device> {
                networkCalls++; return listOf(device("D101"))
            }
            override suspend fun getById(id: String): Device {
                networkCalls++; return device(id)
            }
        }
        val repo = DeviceRepository(api)
        repo.query("教一-101")           // 填满缓存
        val d = repo.getDevice("D101")   // 应命中缓存，不发第二次网络请求
        assertEquals("D101", d.id)
        assertEquals("缓存命中后不应再请求网络", 1, networkCalls)
    }
}
