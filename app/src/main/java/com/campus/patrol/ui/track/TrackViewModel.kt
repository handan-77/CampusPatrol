package com.campus.patrol.ui.track

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus.patrol.data.repository.TrackRepository
import com.campus.patrol.location.LocationTracker
import com.campus.patrol.model.TrackPoint
import com.campus.patrol.model.TrackSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrackViewModel @Inject constructor(
    val tracker: LocationTracker,
    private val repo: TrackRepository,
) : ViewModel() {
    private val _saveEvents = MutableStateFlow(0)
    val points = tracker.points
    val running = tracker.running

    /** 已保存轨迹列表，保存或删除后自动刷新 */
    val savedTracks: StateFlow<List<TrackSummary>> = repo.savedTracks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _replayPoints = MutableStateFlow<List<TrackPoint>>(emptyList())
    /** 回看中的轨迹点；空列表表示正在实时记录 */
    val replayPoints: StateFlow<List<TrackPoint>> = _replayPoints.asStateFlow()
    private var replayingId: Long? = null

    /** 每次保存成功后自增，页面据此提示“已保存” */
    val saveEvents = _saveEvents
    /** 最近一次保存的定位点数 */
    var lastSavedPoints: Int = 0
        private set

    fun start() = tracker.start()
    fun stop() = tracker.stop()

    fun save() = viewModelScope.launch {
        val snapshot = tracker.snapshot()
        repo.save(snapshot)
        lastSavedPoints = snapshot.size
        _saveEvents.value += 1
    }

    /** 载入一条已保存轨迹进行回看 */
    fun loadSavedTrack(trackId: Long) = viewModelScope.launch {
        replayingId = trackId
        _replayPoints.value = repo.points(trackId)
    }

    /** 退出回看，回到实时记录视图 */
    fun clearReplay() {
        replayingId = null
        _replayPoints.value = emptyList()
    }

    /** 删除一条已保存轨迹；若正在回看同一条，一并退出回看 */
    fun deleteSavedTrack(trackId: Long) = viewModelScope.launch {
        repo.deleteTrack(trackId)
        if (replayingId == trackId) clearReplay()
    }

    /** 离开轨迹页时停止定位，避免页面关闭后仍在后台记录 */
    override fun onCleared() {
        tracker.stop()
    }
}
