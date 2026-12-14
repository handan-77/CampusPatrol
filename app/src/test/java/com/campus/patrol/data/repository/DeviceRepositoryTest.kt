package com.campus.patrol.data.repository

import com.campus.patrol.data.remote.DeviceApi
import com.campus.patrol.model.Device
import com.campus.patrol.model.UiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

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
    fun `query failure maps to Error with message`() = runTest {
        val api = object : DeviceApi {
            override suspend fun query(room: String): List<Device> = throw RuntimeException("网络断了")
            override suspend fun getById(id: String) = device(id)
        }
        val repo = DeviceRepository(api)
        val state = repo.query("教一-101")
        assertTrue(state is UiState.Error)
        assertEquals("网络断了", (state as UiState.Error).message)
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
