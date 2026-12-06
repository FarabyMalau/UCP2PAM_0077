package com.example.ternakku.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object AddHewan : Screen("add_hewan")
    object EditHewan : Screen("edit_hewan/{hewanId}") {
        fun createRoute(hewanId: Int) = "edit_hewan/$hewanId"
    }
}