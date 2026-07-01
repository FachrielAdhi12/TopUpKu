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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.topupku.utils.FavoriteManager
import com.example.topupku.utils.Resource

import java.util.Locale

// Data model tiruan untuk pilihan nominal top-up
data class NominalItem(val id: String, val name: String, val price: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    productId: String?, 
    onBackClick: () -> Unit, 
    onCheckoutClick: (String, String, String, String, String) -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    var targetId by remember { mutableStateOf("") }
    var selectedNominalId by remember { mutableStateOf("") }
    
    val productResource by viewModel.product.collectAsState()
    
    val context = LocalContext.current
    val favoriteManager = remember { FavoriteManager(context) }
    var isFav by remember { mutableStateOf(false) }

    LaunchedEffect(productId) {
        productId?.let { 
            viewModel.getProductDetail(it)
            isFav = favoriteManager.isFavorite(it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    when (val res = productResource) {
                        is Resource.Success -> Text(text = res.data.name, fontWeight = FontWeight.Bold)
                        else -> Text(text = "Detail Produk", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (productId != null) {
                        IconButton(
                            onClick = {
                                favoriteManager.toggleFavorite(productId)
                                isFav = !isFav
                            }
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Simpan ke favorit",
                                tint = if (isFav) Color.Red else Color.Gray
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val res = productResource) {
            is Resource.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is Resource.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Gagal memuat: ${res.message}")
                }
            }
            is Resource.Success -> {
                val product = res.data
                val labelText = when {
                    product.category.lowercase().contains("game") -> "Masukkan Player ID"
                    product.category.lowercase().contains("pulsa") -> "Masukkan Nomor HP"
                    product.category.lowercase().contains("tagihan") -> "Masukkan No. Pelanggan"
                    product.category.lowercase().contains("wallet") -> "Masukkan No. HP Akun"
                    else -> "Masukkan ID Tujuan"
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        // Header Info Produk
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(64.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                if (product.iconUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = product.iconUrl,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(text = product.name, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                Text(text = "Proses Instan 24 Jam", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // 1. Input ID Pengguna
                        Text(text = "1. $labelText", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        OutlinedTextField(
                            value = targetId,
                            onValueChange = { targetId = it },
                            placeholder = { Text("Contoh: 12345678") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 24.dp),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        // 2. Pilih Nominal
                        Text(text = "2. Pilih Nominal", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        val nominalList = product.nominals
                        
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            items(nominalList) { item ->
                                val isSelected = item.id == selectedNominalId
                                val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f)
                                val formattedPrice = "Rp ${String.format(Locale.getDefault(), "%,d", item.price).replace(',', '.')}"

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(if (isSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
                                        .clickable { selectedNominalId = item.id },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else Color.Transparent
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(text = item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = formattedPrice, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // 3. Tombol Beli
                    Button(
                        onClick = {
                            val selectedNominal = product.nominals.find { it.id == selectedNominalId }
                            if (selectedNominal != null) {
                                val formattedPrice = "Rp ${String.format(Locale.getDefault(), "%,d", selectedNominal.price).replace(',', '.')}"
                                onCheckoutClick(
                                    product.id,
                                    product.name,
                                    targetId,
                                    selectedNominal.name,
                                    formattedPrice
                                )
                            }
                        },
                        enabled = targetId.isNotEmpty() && selectedNominalId.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(top = 16.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Beli Sekarang", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
