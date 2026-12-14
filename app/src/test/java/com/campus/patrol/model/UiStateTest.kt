package com.campus.patrol.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UiStateTest {
    @Test
    fun `four states are distinct`() {
        val loading: UiState<*> = UiState.Loading
        val empty: UiState<*> = UiState.Empty
        val success = UiState.Success(listOf("a", "b"))
        val error = UiState.Error("失败")
        assertTrue(loading is UiState.Loading)
        assertTrue(empty is UiState.Empty)
        assertTrue(success is UiState.Success)
        assertTrue(error is UiState.Error)
        assertEquals(2, success.data.size)
        assertEquals("失败", error.message)
    }
}
