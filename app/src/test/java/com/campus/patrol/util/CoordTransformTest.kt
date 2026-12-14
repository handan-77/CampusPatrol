package com.campus.patrol.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 坐标转换单元测试（报告证据：证明 WGS-84→GCJ-02 转换正确、境外坐标不被误转）。
 * 参考值由标准 GCJ-02 算法对同一Algorithm计算得出，精度 1e-6。
 */
class CoordTransformTest {

    private fun assertLatLng(expectedLat: Double, expectedLng: Double, lat: Double, lng: Double) {
        assertEquals("纬度偏差过大", expectedLat, lat, 1e-6)
        assertEquals("经度偏差过大", expectedLng, lng, 1e-6)
    }

    @Test
    fun `beijing tiananmen wgs84 to gcj02`() {
        val (lat, lng) = CoordTransform.wgs84ToGcj02(39.908491, 116.374328)
        assertLatLng(39.909879, 116.380553, lat, lng)
    }

    @Test
    fun `changsha wgs84 to gcj02`() {
        val (lat, lng) = CoordTransform.wgs84ToGcj02(28.228208, 112.938808)
        assertLatLng(28.224700, 112.944258, lat, lng)
    }

    @Test
    fun `shanghai wgs84 to gcj02`() {
        val (lat, lng) = CoordTransform.wgs84ToGcj02(31.230416, 121.473701)
        assertLatLng(31.228474, 121.478224, lat, lng)
    }

    @Test
    fun `out of china keeps unchanged`() {
        val (lat, lng) = CoordTransform.wgs84ToGcj02(35.689487, 139.691706) // 东京
        assertLatLng(35.689487, 139.691706, lat, lng)
    }

    @Test
    fun `offset magnitude meaningful not zero`() {
        // 国内点必须产生可见偏移（300~600 米量级），否则等于没转
        val (lat, lng) = CoordTransform.wgs84ToGcj02(39.908491, 116.374328)
        val dLat = kotlin.math.abs(lat - 39.908491)
        val dLng = kotlin.math.abs(lng - 116.374328)
        assertTrue("纬度偏移应大于 0.0005 度", dLat > 0.0005)
        assertTrue("经度偏移应大于 0.003 度", dLng > 0.003)
    }
}
