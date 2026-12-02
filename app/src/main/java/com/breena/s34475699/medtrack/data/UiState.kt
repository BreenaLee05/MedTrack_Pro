package com.breena.s34475699.medtrack.data

/**
 * References: Ed Lesson Part 7 Lab: Part 3b
 * */
sealed interface UiState {

    // Empty screen when the first screen is shown
    object Initial: UiState

    // Still Loading
    object Loading: UiState

    // Text has been generated
    data class Success(val outputText: String): UiState

    // There was an error generating text
    data class Error(val errorMessage: String): UiState

}