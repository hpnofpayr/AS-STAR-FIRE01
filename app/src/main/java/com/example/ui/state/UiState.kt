package com.example.ui.state

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MainTab(val route: String) {
    HOME("home"),
    MOMENTS("moments"),
    AUDIO("audio"),
    GAME("game"),
    MESSAGES("messages"),
    PROFILE("profile"),
}

enum class ProfileSubScreen {
    STORE,
    VIP,
    WALLET,
    RESELLERS,
    EVENTS,
    ADMIN_PANEL,
    RANKINGS,
    MOMENTS,
    CP_HUB,
    FAMILY_HUB,
    MANAGER_PANEL,
    EDIT_PROFILE,
    INVENTORY,
    ADMIN_ASSETS,
    CREATE_ROOM,
    ADMIN_CONTENT,
    GAMES_HUB,
    MUSIC_LIBRARY,
    FACE_VERIFY,
    COIN_TRADING,
    COIN_SELLER_WITHDRAWAL,
    PRIVACY_CENTER,
}
