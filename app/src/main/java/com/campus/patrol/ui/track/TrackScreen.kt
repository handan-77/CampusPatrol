package com.campus.patrol.ui.track

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Route
import androidx.compose.runtime.Composable
import com.campus.patrol.ui.components.PatrolScaffold
import com.campus.patrol.ui.components.PlaceholderBody

/** 巡检轨迹页（下一步接入 TrackViewModel，在高德地图上绘制轨迹与点位） */
@Composable
fun TrackScreen(onBack: () -> Unit) {
    PatrolScaffold(title = "巡检轨迹", onBack = onBack) {
        PlaceholderBody(
            title = "巡检轨迹",
            description = "开始巡检后记录定位点，在高德地图上绘制巡检路线与设备点位，支持保存轨迹。页面正在开发中。",
            icon = Icons.Outlined.Route,
        )
    }
}
