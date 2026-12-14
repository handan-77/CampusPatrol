package com.campus.patrol.location

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.campus.patrol.model.TrackPoint
import com.campus.patrol.util.CoordTransform
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** 连续定位封装：开始/结束/保存，回调里直接做 WGS-84→GCJ-02 转换 */
@Singleton
class LocationTracker @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val client: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)
    private var callback: LocationCallback? = null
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
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
            .setMinUpdateIntervalMillis(1000L).build()
        callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { loc ->
                    val (lat, lng) = CoordTransform.wgs84ToGcj02(loc.latitude, loc.longitude)
                    _points.value = _points.value + TrackPoint(
                        trackId = trackId, lat = lat, lng = lng, timestamp = loc.time,
                    )
                }
            }
        }
        client.requestLocationUpdates(request, callback!!, android.os.Looper.getMainLooper())
        _running.value = true
    }

    fun stop() {
        callback?.let { client.removeLocationUpdates(it) }
        callback = null
        _running.value = false
    }

    fun snapshot(): List<TrackPoint> = _points.value
}
