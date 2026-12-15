package com.campus.patrol.ui.detail

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus.patrol.data.repository.InspectionRepository
import com.campus.patrol.model.RecordWithPhotos
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

/** 记录详情：按导航携带的记录 ID 从仓库读取，删除时一并清理照片文件 */
@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: InspectionRepository,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val recordId: Long = savedStateHandle.get<Long>("id") ?: -1L

    private val _detail = MutableStateFlow<RecordWithPhotos?>(null)
    val detail: StateFlow<RecordWithPhotos?> = _detail.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _deleted = MutableStateFlow(false)
    val deleted: StateFlow<Boolean> = _deleted.asStateFlow()

    init {
        viewModelScope.launch {
            _detail.value = repository.detail(recordId)
            _loading.value = false
        }
    }

    fun delete() = viewModelScope.launch {
        _detail.value?.photos?.forEach { photo ->
            runCatching {
                if (photo.path.startsWith(context.filesDir.absolutePath)) File(photo.path).delete()
            }
        }
        repository.delete(recordId)
        _deleted.value = true
    }
}
