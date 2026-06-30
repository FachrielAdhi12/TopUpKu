package com.example.topupku.ui.favorite

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FavGame(val id: String, val name: String, val category: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteScreen(onGameClick: (String) -> Unit) {
    val favGames = listOf(
        FavGame("mlbb", "Mobile Legends", "Mobile / MOBA"),
        FavGame("ff", "Free Fire", "Mobile / Battle Royale")
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Game Favorit", fontWeight = FontWeight.Bold) }) }
    ) { innerPadding ->
        if (favGames.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Belum ada game favorit.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(favGames) { game ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onGameClick(game.id) },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(game.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(game.category, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Favorit",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}