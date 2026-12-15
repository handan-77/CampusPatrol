package com.campus.patrol.ui.form

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.runtime.Composable
import com.campus.patrol.ui.components.PatrolScaffold
import com.campus.patrol.ui.components.PlaceholderBody

/** 巡检表单页（下一步接入 FormViewModel，实现备注输入 + 拍照/相册最多 3 张 + 保存） */
@Composable
fun FormScreen(onBack: () -> Unit, onSaved: () -> Unit = {}) {
    PatrolScaffold(title = "巡检表单", onBack = onBack) {
        PlaceholderBody(
            title = "巡检表单",
            description = "显示设备信息，填写巡检备注，支持拍照或从相册选图（最多 3 张），保存后写入本地数据库。页面正在开发中。",
            icon = Icons.Outlined.PhotoCamera,
        )
    }
}
