package com.campus.patrol.ui.track

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amap.api.maps.CameraUpdateFactory
import com.amap.api.maps.MapView
import com.amap.api.maps.MapsInitializer
import com.amap.api.maps.model.BitmapDescriptorFactory
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.LatLngBounds
import com.amap.api.maps.model.Marker
import com.amap.api.maps.model.MarkerOptions
import com.amap.api.maps.model.Polyline
import com.amap.api.maps.model.PolylineOptions
import com.campus.patrol.model.TrackPoint
import com.campus.patrol.ui.components.PatrolScaffold
import com.campus.patrol.ui.components.formatDateTime
import com.campus.patrol.util.CsvExporter
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** 还没有定位点时的默认视野：湖南师范大学桃花坪校区；定位成功后相机会跟随轨迹 */
private val DEFAULT_CENTER = LatLng(28.167165, 112.924651)
private const val DEFAULT_ZOOM = 15.5f
private const val FOLLOW_ZOOM = 17f
private const val METERS_PER_KM = 1000.0

/**
 * 巡检轨迹页：开始记录后持续获取定位点，在高德地图上实时绘制巡检路线；
 * 结束后可保存到本地数据库，或导出 CSV。
 */
@Composable
fun TrackScreen(
    onBack: () -> Unit,
    viewModel: TrackViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val points by viewModel.points.collectAsStateWithLifecycle()
    val running by viewModel.running.collectAsStateWithLifecycle()
    val saveEvents by viewModel.saveEvents.collectAsStateWithLifecycle()
    val savedTracks by viewModel.savedTracks.collectAsStateWithLifecycle()
    val replay by viewModel.replayPoints.collectAsStateWithLifecycle()

    val replaying = replay.isNotEmpty()
    val shownPoints = if (replaying) replay else points
    val shownRunning = running && !replaying
    var showSavedDialog by remember { mutableStateOf(false) }

    fun showMessage(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            viewModel.start()
        } else {
            showMessage("需要定位权限才能记录巡检轨迹")
        }
    }

    // 初次进入页面时 saveEvents 为 0，不提示
    LaunchedEffect(saveEvents) {
        if (saveEvents > 0) snackbarHostState.showSnackbar("轨迹已保存，共 ${viewModel.lastSavedPoints} 个定位点")
    }

    val stats = remember(shownPoints) { statsOf(shownPoints) }
    var fitRequest by remember { mutableIntStateOf(0) }

    PatrolScaffold(title = "巡检轨迹", onBack = onBack, snackbarHostState = snackbarHostState) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            StatusCard(
                running = shownRunning,
                replaying = replaying,
                stats = stats,
                savedCount = savedTracks.size,
                onOpenSaved = { showSavedDialog = true },
            )

            Box(modifier = Modifier.weight(1f)) {
                TrackMap(
                    points = shownPoints,
                    running = shownRunning,
                    fitRequest = fitRequest,
                    modifier = Modifier.fillMaxSize(),
                )
                SmallFloatingActionButton(
                    onClick = { fitRequest += 1 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CenterFocusStrong,
                        contentDescription = "回到轨迹",
                    )
                }
            }

            ActionBar(
                running = shownRunning,
                replaying = replaying,
                hasPoints = shownPoints.isNotEmpty(),
                onStart = {
                    permissionLauncher.launch(
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                    )
                },
                onStop = { viewModel.stop() },
                onSave = { viewModel.save() },
                onExport = {
                    if (CsvExporter.export(context, shownPoints) == null) showMessage("还没有定位点，无法导出")
                },
                onExitReplay = { viewModel.clearReplay() },
            )
        }
    }

    if (showSavedDialog) {
        AlertDialog(
            onDismissRequest = { showSavedDialog = false },
            title = { Text(text = "已保存轨迹") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (savedTracks.isEmpty()) {
                        Text(
                            text = "还没有保存过轨迹。结束记录后点「保存轨迹」，就可以在这里回看。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        savedTracks.forEach { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                ),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = formatDateTime(item.startTime),
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${item.pointCount} 个定位点 · 时长 ${formatDuration(item.durationMs)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Row {
                                        TextButton(onClick = {
                                            viewModel.loadSavedTrack(item.trackId)
                                            showSavedDialog = false
                                            showMessage("正在回看这条轨迹")
                                        }) {
                                            Text(text = "回看")
                                        }
                                        TextButton(onClick = {
                                            viewModel.deleteSavedTrack(item.trackId)
                                            showMessage("轨迹已删除")
                                        }) {
                                            Text(text = "删除", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSavedDialog = false }) {
                    Text(text = "关闭")
                }
            },
        )
    }
}

/** 顶部状态卡：记录状态 + 定位点数 + 距离 + 时长 */
@Composable
private fun StatusCard(
    running: Boolean,
    replaying: Boolean,
    stats: TrackStats,
    savedCount: Int,
    onOpenSaved: () -> Unit,
) {
    val statusColor = when {
        replaying -> MaterialTheme.colorScheme.primary
        running -> MaterialTheme.colorScheme.error
        stats.count > 0 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val statusText = when {
        replaying -> "回看中"
        running -> "记录中"
        stats.count > 0 -> "已结束"
        else -> "未开始"
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(statusColor, CircleShape),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = statusText, style = MaterialTheme.typography.titleSmall, color = statusColor)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${stats.count} 个定位点",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row {
                StatItem(label = "距离", value = formatDistance(stats.distanceMeters), modifier = Modifier.weight(1f))
                StatItem(label = "时长", value = formatDuration(stats.durationMillis), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onOpenSaved,
                modifier = Modifier.fillMaxWidth().height(44.dp),
            ) {
                Text(text = "已保存轨迹（$savedCount）")
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, style = MaterialTheme.typography.titleMedium)
    }
}

/** 地图上已添加的轨迹元素，更新时先移除再重画 */
private class TrackOverlay {
    var polyline: Polyline? = null
    var startMarker: Marker? = null
    var endMarker: Marker? = null

    fun clear() {
        polyline?.remove()
        startMarker?.remove()
        endMarker?.remove()
        polyline = null
        startMarker = null
        endMarker = null
    }
}

/**
 * 高德地图 + 轨迹图层。
 * 记录中相机跟随最新定位点；结束记录、点击“回到轨迹”或带着已有轨迹重新进入页面时，缩放到能看到整条路线。
 */
@Composable
private fun TrackMap(
    points: List<TrackPoint>,
    running: Boolean,
    fitRequest: Int,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val routeColor = MaterialTheme.colorScheme.primary
    val overlay = remember { TrackOverlay() }
    var handledFitRequest by remember { mutableIntStateOf(0) }

    // 高德 SDK 要求在创建地图前完成隐私合规授权，否则地图不会加载
    val mapView = remember {
        MapsInitializer.updatePrivacyShow(context, true, true)
        MapsInitializer.updatePrivacyAgree(context, true)
        MapView(context)
    }

    // 地图随页面生命周期暂停 / 恢复，离开页面时释放
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> {
                    mapView.onCreate(null)
                    mapView.map.uiSettings.isZoomControlsEnabled = true
                    mapView.map.uiSettings.isCompassEnabled = true
                    mapView.map.uiSettings.isScaleControlsEnabled = true
                }
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    AndroidView(factory = { mapView }, modifier = modifier)

    LaunchedEffect(points, running, fitRequest, routeColor) {
        val map = mapView.map
        overlay.clear()

        if (points.isEmpty()) {
            // 没有轨迹时始终回到学校默认视野（回看或清空后也适用）
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(DEFAULT_CENTER, DEFAULT_ZOOM))
            return@LaunchedEffect
        }

        val latLngs = points.map { LatLng(it.lat, it.lng) }
        overlay.endMarker = map.addMarker(
            MarkerOptions()
                .position(latLngs.last())
                .title(if (running) "当前位置" else "终点")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)),
        )
        if (latLngs.size >= 2) {
            overlay.startMarker = map.addMarker(
                MarkerOptions()
                    .position(latLngs.first())
                    .title("起点")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)),
            )
            overlay.polyline = map.addPolyline(
                PolylineOptions()
                    .addAll(latLngs)
                    .width(10f)
                    .color(routeColor.toArgb()),
            )
        }

        // 相机：记录中默认跟随最新点（点“回到轨迹”时改为显示整条路线）；未在记录时始终显示整条路线
        if (!running || fitRequest != handledFitRequest) {
            handledFitRequest = fitRequest
            if (latLngs.size >= 2) {
                val bounds = LatLngBounds.builder().apply { latLngs.forEach { include(it) } }.build()
                map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 80))
            } else {
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(latLngs.last(), FOLLOW_ZOOM))
            }
        } else {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(latLngs.last(), FOLLOW_ZOOM))
        }
    }
}

@Composable
private fun ActionBar(
    running: Boolean,
    replaying: Boolean,
    hasPoints: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onSave: () -> Unit,
    onExport: () -> Unit,
    onExitReplay: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            when {
                replaying -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = onExitReplay,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = MaterialTheme.shapes.large,
                        ) {
                            Text(text = "结束回看")
                        }
                        OutlinedButton(
                            onClick = onExport,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = MaterialTheme.shapes.large,
                        ) {
                            Text(text = "导出 CSV")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "正在回看已保存轨迹，开始/保存按钮已暂时停用。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                running -> Button(
                    onClick = onStop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(text = "结束记录", style = MaterialTheme.typography.titleMedium)
                }

                !hasPoints -> {
                    Button(
                        onClick = onStart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Text(text = "开始记录", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "开始后会持续记录你的位置，并在地图上绘制巡检路线。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                else -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onSave,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = MaterialTheme.shapes.large,
                        ) {
                            Text(text = "保存轨迹")
                        }
                        OutlinedButton(
                            onClick = onExport,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = MaterialTheme.shapes.large,
                        ) {
                            Text(text = "导出 CSV")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onStart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Text(text = "重新记录（清空当前轨迹）")
                    }
                }
            }
        }
    }
}

private data class TrackStats(
    val count: Int,
    val distanceMeters: Double,
    val durationMillis: Long,
)

private fun statsOf(points: List<TrackPoint>): TrackStats {
    var distance = 0.0
    for (i in 1 until points.size) distance += distanceMeters(points[i - 1], points[i])
    val duration = if (points.size >= 2) points.last().timestamp - points.first().timestamp else 0L
    return TrackStats(count = points.size, distanceMeters = distance, durationMillis = duration)
}

/** 两点间的球面距离（米） */
private fun distanceMeters(a: TrackPoint, b: TrackPoint): Double {
    val radius = 6_371_000.0
    val dLat = Math.toRadians(b.lat - a.lat)
    val dLng = Math.toRadians(b.lng - a.lng)
    val h = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sin(dLng / 2) * sin(dLng / 2)
    return 2 * radius * asin(sqrt(h))
}

private fun formatDistance(meters: Double): String =
    if (meters < METERS_PER_KM) String.format(Locale.CHINA, "%.0f 米", meters)
    else String.format(Locale.CHINA, "%.2f 公里", meters / METERS_PER_KM)

private fun formatDuration(millis: Long): String {
    val totalSeconds = millis / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.CHINA, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.CHINA, "%02d:%02d", minutes, seconds)
    }
}
