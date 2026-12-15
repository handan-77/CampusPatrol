package com.campus.patrol.ui.query

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.campus.patrol.model.Device
import com.campus.patrol.model.UiState
import com.campus.patrol.ui.components.PatrolScaffold

/** 后端测试数据里的示例教室，点击即可快速查询 */
private val sampleRooms = listOf("教一-101", "教二-201", "教三-301")

/**
 * 设备查询页：输入教室号 → 调用后端接口 → 展示 加载 / 成功 / 空数据 / 失败 四种状态。
 * 点击某台设备进入巡检表单（带上设备 ID）。
 */
@Composable
fun QueryScreen(
    onBack: () -> Unit,
    onOpenForm: (String) -> Unit,
    viewModel: QueryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var input by rememberSaveable { mutableStateOf("") }
    var searched by rememberSaveable { mutableStateOf(false) }

    fun doSearch(room: String = input) {
        val keyword = room.trim()
        if (keyword.isEmpty()) return
        input = keyword
        searched = true
        viewModel.query(keyword)
    }

    PatrolScaffold(title = "设备查询", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("教室号") },
                placeholder = { Text("例如：101") },
                singleLine = true,
                shape = MaterialTheme.shapes.extraLarge,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { doSearch() }),
                trailingIcon = {
                    IconButton(onClick = { doSearch() }) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "查询",
                        )
                    }
                },
            )

            // 还没查询时，给出示例教室帮助上手
            if (!searched) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "试试这些教室",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    sampleRooms.forEach { room ->
                        AssistChip(
                            onClick = { doSearch(room) },
                            label = { Text(room) },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (searched) {
                when (val s = state) {
                    is UiState.Loading -> CenterBox { CircularProgressIndicator() }
                    is UiState.Success -> DeviceList(
                        devices = s.data.filterIsInstance<Device>(),
                        onOpenForm = onOpenForm,
                    )
                    is UiState.Empty -> StateView(
                        icon = Icons.Outlined.SearchOff,
                        title = "未找到设备",
                        description = "该教室暂无设备记录，换个教室号试试。",
                    )
                    is UiState.Error -> StateView(
                        icon = Icons.Outlined.CloudOff,
                        title = "查询失败",
                        description = s.message,
                        action = "重试",
                        onAction = { doSearch() },
                    )
                }
            }
        }
    }
}

@Composable
private fun CenterBox(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
        content = { content() },
    )
}

@Composable
private fun StateView(
    icon: ImageVector,
    title: String,
    description: String,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (action != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onAction) { Text(action) }
        }
    }
}

@Composable
private fun DeviceList(devices: List<Device>, onOpenForm: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = "共 ${devices.size} 台设备，点击设备开始巡检",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        items(devices, key = { it.id }) { device ->
            DeviceCard(device = device, onClick = { onOpenForm(device.id) })
        }
    }
}

/** 设备状态配色：正常为绿，其余（如维修）为橙色提醒 */
private val StatusOkColor = Color(0xFF1B5E20)
private val StatusOkBg = Color(0xFFC8E6C9)
private val StatusWarnColor = Color(0xFF8D5A00)
private val StatusWarnBg = Color(0xFFFFE0B2)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeviceCard(device: Device, onClick: () -> Unit) {
    val ok = device.status == "正常"
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Devices,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = device.name, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${device.room} · ${device.location} · ${device.type}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusChip(text = device.status, ok = ok)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = "去巡检",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatusChip(text: String, ok: Boolean) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (ok) StatusOkBg else StatusWarnBg,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (ok) StatusOkColor else StatusWarnColor,
        )
    }
}
