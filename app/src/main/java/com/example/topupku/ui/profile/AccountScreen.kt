package com.example.topupku.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(onLogoutClick: () -> Unit) { // TAMBAHKAN PARAMETER DI SINI
    Scaffold(
        topBar = { TopAppBar(title = { Text("Akun Saya", fontWeight = FontWeight.Bold) }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar Placeholder
            Box(
                modifier = Modifier.size(100.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Avatar",
                    modifier = Modifier.size(60.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Fachriel Adhi", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(text = "fachriel@example.com", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(32.dp))

            // Opsi Menu Profil
            Card(modifier = Modifier.fillMaxWidth()) {
                Column {
                    ListItem(headlineContent = { Text("Pengaturan Akun") })
                    HorizontalDivider()
                    ListItem(headlineContent = { Text("Hubungi Bantuan") })
                    HorizontalDivider()

                    // UBAH DI SINI: Tambahkan modifier clickable untuk memicu logout
                    ListItem(
                        headlineContent = { Text("Keluar Akun", color = MaterialTheme.colorScheme.error) },
                        modifier = Modifier.clickable { onLogoutClick() }
                    )
                }
            }
        }
    }
}