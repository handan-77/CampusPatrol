package com.campus.patrol.location

import android.annotation.SuppressLint
import android.content.Context
import com.amap.api.location.AMapLocation
import com.amap.api.location.AMapLocationClient
import com.amap.api.location.AMapLocationClientOption
import com.campus.patrol.model.TrackPoint
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 连续定位封装（高德定位，国内真机无需谷歌服务）。
 * 高德返回的坐标已是 GCJ-02，与地图底图一致，无需再做坐标转换。
 */
@Singleton
class LocationTracker @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val client by lazy {
        // 高德 SDK 要求创建定位客户端前完成隐私合规声明
        AMapLocationClient.updatePrivacyShow(context, true, true)
        AMapLocationClient.updatePrivacyAgree(context, true)
        AMapLocationClient(context.applicationContext).apply {
            setLocationListener { location -> onLocation(location) }
        }
    }

    private var trackId = System.currentTimeMillis()
    private val _points = MutableStateFlow<List<TrackPoint>>(emptyList())
    val points: StateFlow<List<TrackPoint>> = _points
    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running

    @SuppressLint("MissingPermission") // 权限由 UI 层申请后再调用
    fun start() {
        if (_running.value) return
        trackId = System.currentTimeMillis()
        _points.value = emptyList()

        val option = AMapLocationClientOption().apply {
            // 纯 GPS：不依赖高德网络定位配额，校园室外演示稳定；真机无需谷歌服务
            locationMode = AMapLocationClientOption.AMapLocationMode.Device_Sensors
            interval = 2000L
            isOnceLocation = false
            isNeedAddress = false
            // 模拟器演示需要接受模拟定位；正式包禁止伪造位置
            isMockEnable = com.campus.patrol.BuildConfig.DEBUG
        }
        client.setLocationOption(option)
        client.startLocation()
        _running.value = true
    }

    private fun onLocation(location: AMapLocation?) {
        if (location == null || location.errorCode != 0 || !_running.value) return
        _points.value = _points.value + TrackPoint(
            trackId = trackId,
            lat = location.latitude,
            lng = location.longitude,
            timestamp = location.time,
        )
    }

    fun stop() {
        client.stopLocation()
        _running.value = false
    }

    fun snapshot(): List<TrackPoint> = _points.value
}
