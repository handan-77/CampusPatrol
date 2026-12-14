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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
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
    val photos = MutableStateFlow<List<Photo>>(emptyList())
    val saved = MutableStateFlow(false)

    init {
        viewModelScope.launch { device.value = runCatching { deviceRepo.getDevice(deviceId) }.getOrNull() }
    }

    /** 两种来源合计最多 3 张 */
    fun addPhoto(path: String): Boolean {
        if (photos.value.size >= 3) return false
        photos.value = photos.value + Photo(recordId = 0, path = path)
        return true
    }

    fun save(note: String) = viewModelScope.launch {
        val d = device.value ?: return@launch
        val inspector = userPrefs.inspector.first()
        val record = InspectionRecord(
            deviceId = d.id, deviceName = d.name, room = d.room,
            address = d.location, inspector = inspector, note = note,
        )
        inspectionRepo.save(record, photos.value)
        saved.value = true
    }
}
