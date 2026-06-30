package com.example.topupku.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Beranda", Icons.Default.Home)
    object Favorite : Screen("favorite", "Favorit", Icons.Default.Favorite)
    object History : Screen("history", "Riwayat", Icons.Default.History)

    // UBAH DI SINI: Judul diubah dari "Profil" menjadi "Akun"
    object Profile : Screen("profile", "Akun", Icons.Default.Person)
}