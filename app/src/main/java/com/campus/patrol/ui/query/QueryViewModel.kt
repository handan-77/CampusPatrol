package com.campus.patrol.ui.query

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus.patrol.data.repository.DeviceRepository
import com.campus.patrol.model.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QueryViewModel @Inject constructor(private val repo: DeviceRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<*>>(UiState.Empty)
    val state: StateFlow<UiState<*>> = _state

    fun query(room: String) = viewModelScope.launch {
        _state.value = UiState.Loading
        _state.value = repo.query(room)
    }
}
