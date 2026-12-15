package com.campus.patrol.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus.patrol.data.repository.InspectionRepository
import com.campus.patrol.model.InspectionRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** 巡检历史：直接订阅仓库的 Flow，保存新记录后列表会自动刷新 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    repository: InspectionRepository,
) : ViewModel() {
    val records: StateFlow<List<InspectionRecord>> = repository.allRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
