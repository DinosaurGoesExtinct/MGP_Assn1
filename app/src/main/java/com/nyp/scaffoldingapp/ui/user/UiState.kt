package com.nyp.scaffoldingapp.ui.user

import com.nyp.scaffoldingapp.userData.User

/** Every state the screen can be in. Nothing else is possible. */

sealed interface UiState {
    object Loading : com.nyp.scaffoldingapp.ui.user.UiState
    data class Ready(val user: User) : com.nyp.scaffoldingapp.ui.user.UiState
    data class Failed(val message: String) : com.nyp.scaffoldingapp.ui.user.UiState
}