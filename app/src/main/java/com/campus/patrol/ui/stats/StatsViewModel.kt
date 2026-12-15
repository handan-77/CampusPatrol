package com.campus.patrol.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus.patrol.data.repository.InspectionRepository
import com.campus.patrol.model.InspectionRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

/** 筛选统计的汇总指标，全部由当前筛选结果计算得出 */
data class StatsSummary(
    val total: Int = 0,
    val devices: Int = 0,
    val rooms: Int = 0,
    val inspectors: Int = 0,
)

/**
 * 筛选统计页 ViewModel：订阅本地全部巡检记录，叠加教室关键词与起止日期筛选，
 * 再基于筛选结果实时计算统计指标。保存新记录后列表与统计会自动刷新。
 */
@HiltViewModel
class StatsViewModel @Inject constructor(
    repository: InspectionRepository,
) : ViewModel() {
    val records: StateFlow<List<InspectionRecord>> = repository.allRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** 教室关键词（模糊、忽略大小写） */
    val roomQuery = MutableStateFlow("")
    /** 起始日期文本 yyyy-MM-dd，空表示不限 */
    val startText = MutableStateFlow("")
    /** 结束日期文本 yyyy-MM-dd，空表示不限 */
    val endText = MutableStateFlow("")

    /** 按当前条件筛选后的记录，时间倒序 */
    val filtered: StateFlow<List<InspectionRecord>> =
        combine(records, roomQuery, startText, endText) { all, room, start, end ->
            val from = parseDay(start)
            val to = parseDay(end)?.let { it + DAY_MS - 1 }
            val keyword = room.trim()
            all.filter { r ->
                (keyword.isBlank() || r.room.contains(keyword, ignoreCase = true)) &&
                    (from == null || r.createdAt >= from) &&
                    (to == null || r.createdAt <= to)
            }.sortedByDescending { it.createdAt }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** 统计指标随筛选结果联动 */
    val summary: StateFlow<StatsSummary> = filtered.map { list ->
        StatsSummary(
            total = list.size,
            devices = list.map { it.deviceId }.distinct().size,
            rooms = list.map { it.room }.distinct().size,
            inspectors = list.map { it.inspector }.filter { it.isNotBlank() }.distinct().size,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsSummary())

    /** 一键清空全部筛选条件 */
    fun resetFilters() {
        roomQuery.value = ""
        startText.value = ""
        endText.value = ""
    }

    companion object {
        private const val DAY_MS = 24L * 60 * 60 * 1000
        private val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).apply { isLenient = false }

        /** 非法或空日期返回 null，表示不限；结束日期当日按 23:59:59.999 计 */
        private fun parseDay(text: String): Long? = try {
            if (text.isBlank()) null else dayFormat.parse(text.trim())?.time
        } catch (e: Exception) {
            null
        }
    }
}
