package com.campus.patrol.ui.track

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus.patrol.data.repository.TrackRepository
import com.campus.patrol.location.LocationTracker
import com.campus.patrol.model.TrackPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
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

    /** 离开轨迹页时停止定位，避免页面关闭后仍在后台记录 */
    override fun onCleared() {
        tracker.stop()
    }
}
