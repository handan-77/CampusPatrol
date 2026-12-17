package com.campus.patrol.ui.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus.patrol.data.local.UserPrefs
import com.campus.patrol.data.repository.DeviceRepository
import com.campus.patrol.data.repository.InspectionRepository
import com.campus.patrol.model.Device
import com.campus.patrol.model.InspectionRecord
import com.campus.patrol.model.Photo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val deviceRepo: DeviceRepository,
    private val inspectionRepo: InspectionRepository,
    private val userPrefs: UserPrefs,
) : ViewModel() {
    private val deviceId = savedStateHandle.get<String>("deviceId") ?: ""
    val device = MutableStateFlow<Device?>(null)
    /** 设备信息是否仍在加载：用于区分“加载中”和“加载失败” */
    val deviceLoading = MutableStateFlow(true)
    val photos = MutableStateFlow<List<Photo>>(emptyList())
    val saved = MutableStateFlow(false)
    /** 正在写入数据库：按钮据此禁用，避免连点生成重复记录 */
    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()

    /** 当前巡检人姓名（本机设置），保存时写入记录 */
    val inspector: StateFlow<String> = userPrefs.inspector.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        "",
    )

    init {
        viewModelScope.launch {
            device.value = runCatching { deviceRepo.getDevice(deviceId) }.getOrNull()
            deviceLoading.value = false
        }
    }

    /** 两种来源合计最多 3 张 */
    fun addPhoto(path: String): Boolean {
        if (photos.value.size >= 3) return false
        photos.value = photos.value + Photo(recordId = 0, path = path)
        return true
    }

    /** 移除一张尚未保存的照片 */
    fun removePhoto(photo: Photo) {
        photos.value = photos.value.filterNot { it.path == photo.path }
    }

    fun save(note: String) = viewModelScope.launch {
        if (_saving.value) return@launch          // 防重复提交
        val d = device.value ?: return@launch
        _saving.value = true
        try {
            val inspector = userPrefs.inspector.first()
            val record = InspectionRecord(
                deviceId = d.id, deviceName = d.name, room = d.room,
                address = d.location, inspector = inspector, note = note,
            )
            inspectionRepo.save(record, photos.value)
            saved.value = true
        } finally {
            _saving.value = false
        }
    }
}
