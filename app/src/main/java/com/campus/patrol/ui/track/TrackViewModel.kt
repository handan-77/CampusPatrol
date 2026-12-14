package com.campus.patrol.ui.track

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus.patrol.data.repository.TrackRepository
import com.campus.patrol.location.LocationTracker
import com.campus.patrol.model.TrackPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrackViewModel @Inject constructor(
    val tracker: LocationTracker,
    private val repo: TrackRepository,
) : ViewModel() {
    val points = tracker.points
    val running = tracker.running

    fun start() = tracker.start()
    fun stop() = tracker.stop()

    fun save() = viewModelScope.launch { repo.save(tracker.snapshot()) }
}
