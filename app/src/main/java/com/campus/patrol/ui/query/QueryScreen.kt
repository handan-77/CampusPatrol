package com.campus.patrol.ui.query

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.Composable
import com.campus.patrol.ui.components.PatrolScaffold
import com.campus.patrol.ui.components.PlaceholderBody

/** 设备查询页（下一步接入 QueryViewModel，实现搜索框 + 加载/成功/空/失败四态） */
@Composable
fun QueryScreen(onBack: () -> Unit, onOpenForm: (String) -> Unit = {}) {
    PatrolScaffold(title = "设备查询", onBack = onBack) {
        PlaceholderBody(
            title = "设备查询",
            description = "输入教室号即可查询该教室的设备清单，点击设备进入巡检表单。页面正在开发中。",
            icon = Icons.Outlined.Search,
        )
    }
}
