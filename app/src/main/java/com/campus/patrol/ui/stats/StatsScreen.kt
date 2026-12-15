package com.campus.patrol.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.campus.patrol.model.InspectionRecord
import com.campus.patrol.ui.components.InfoBanner
import com.campus.patrol.ui.components.PatrolScaffold
import com.campus.patrol.ui.components.formatDateTime

/**
 * 筛选统计页：顶部筛选条件 + 四项统计指标 + 命中的记录列表。
 * 所有数字都来自 StatsViewModel 对本地记录的实时计算，不是写死的演示数据。
 */
@Composable
fun StatsScreen(
    onBack: () -> Unit,
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val filtered by viewModel.filtered.collectAsStateWithLifecycle()
    val roomQuery by viewModel.roomQuery.collectAsStateWithLifecycle()
    val startText by viewModel.startText.collectAsStateWithLifecycle()
    val endText by viewModel.endText.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    PatrolScaffold(title = "筛选统计", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionTitle("筛选条件")
            OutlinedTextField(
                value = roomQuery,
                onValueChange = { viewModel.roomQuery.value = it },
                label = { Text("教室关键词") },
                placeholder = { Text("如：A101、多媒体") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = startText,
                    onValueChange = { viewModel.startText.value = it },
                    label = { Text("起始日期") },
                    placeholder = { Text("yyyy-MM-dd") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = endText,
                    onValueChange = { viewModel.endText.value = it },
                    label = { Text("结束日期") },
                    placeholder = { Text("yyyy-MM-dd") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            OutlinedButton(onClick = { viewModel.resetFilters() }) {
                Text("清空筛选")
            }

            SectionTitle("统计结果")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(label = "巡检记录", value = summary.total.toString(), modifier = Modifier.weight(1f))
                StatCard(label = "覆盖设备", value = summary.devices.toString(), modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(label = "覆盖教室", value = summary.rooms.toString(), modifier = Modifier.weight(1f))
                StatCard(label = "巡检人员", value = summary.inspectors.toString(), modifier = Modifier.weight(1f))
            }

            SectionTitle("命中记录（${filtered.size}）")
            if (filtered.isEmpty()) {
                InfoBanner(text = "当前条件下没有记录。先到「设备查询」选择设备并保存巡检表单，记录会同步到这里；或放宽筛选条件。")
            } else {
                filtered.forEach { record ->
                    MatchCard(record = record)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun MatchCard(record: InspectionRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "${record.deviceName} · ${record.room}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${formatDateTime(record.createdAt)}　巡检人：${record.inspector.ifBlank { "未填写" }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
