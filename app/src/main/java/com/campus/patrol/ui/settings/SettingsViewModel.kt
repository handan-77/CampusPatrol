package com.campus.patrol.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus.patrol.data.local.UserPrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 设置页 ViewModel：巡检人姓名与主题模式都从 UserPrefs 读写，改动即时持久化，
 * 关闭重开 App 仍然保留。
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPrefs: UserPrefs,
) : ViewModel() {
    val inspector: StateFlow<String> = userPrefs.inspector.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), "",
    )

    val themeMode: StateFlow<String> = userPrefs.themeMode.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), "system",
    )

    fun saveInspector(name: String) = viewModelScope.launch {
        userPrefs.save(name.trim())
    }

    fun setTheme(mode: String) = viewModelScope.launch {
        userPrefs.saveTheme(mode)
    }
}
