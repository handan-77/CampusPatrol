package com.campus.patrol.model

/**
 * 网络请求四态密封类：直接对应验收要求的"加载/成功/空数据/失败"
 * 文件路径: model/UiState.kt
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: List<T>) : UiState<T>
    data object Empty : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
}
