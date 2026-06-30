package com.example.topupku.ui.detail

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Data model tiruan untuk pilihan nominal top-up
data class NominalItem(val id: String, val name: String, val price: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(gameId: String?, onBackClick: () -> Unit, onCheckoutClick: () -> Unit) {
    var userId by remember { mutableStateOf("") }
    var selectedNominalId by remember { mutableStateOf("") }

    // Daftar nominal tiruan
    val nominalList = listOf(
        NominalItem("nom1", "50 Diamonds", "Rp 15.000"),
        NominalItem("nom2", "100 Diamonds", "Rp 30.000"),
        NominalItem("nom3", "250 Diamonds", "Rp 75.000"),
        NominalItem("nom4", "500 Diamonds", "Rp 145.000")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Top Up ${gameId?.uppercase() ?: ""}", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // 1. Input ID Pengguna
                Text(text = "1. Masukkan Target ID", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                OutlinedTextField(
                    value = userId,
                    onValueChange = { userId = it },
                    label = { Text("ID Pengguna (e.g. 12345678)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 24.dp),
                    shape = RoundedCornerShape(8.dp)
                )

                // 2. Pilih Nominal
                Text(text = "2. Pilih Nominal Top Up", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    items(nominalList) { item ->
                        val isSelected = item.id == selectedNominalId
                        val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(2.dp, borderColor, RoundedCornerShape(8.dp))
                                .clickable { selectedNominalId = item.id },
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = item.price, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // 3. Tombol Beli / Konfirmasi
            Button(
                onClick = onCheckoutClick,
                enabled = userId.isNotEmpty() && selectedNominalId.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "Lanjut ke Pembayaran", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}