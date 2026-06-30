package com.example.topupku.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.topupku.data.model.Product
import com.example.topupku.utils.Resource

// 1. Data model untuk Fitur Utama
data class FeatureItem(val title: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onProductClick: (String) -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val bestSellerResource by viewModel.bestSellerProducts.collectAsState()

    // Daftar Fitur Utama
    val featureList = listOf(
        FeatureItem("Game & Voucher", Icons.Default.SportsEsports),
        FeatureItem("Pulsa & Data", Icons.Default.PhoneAndroid),
        FeatureItem("Tagihan", Icons.AutoMirrored.Filled.ReceiptLong),
        FeatureItem("E-Wallet", Icons.Default.AccountBalanceWallet)
    )

    Scaffold(
        topBar = {
            // TopBar dikosongkan agar header bisa ikut ter-scroll (tertutup saat di-scroll)
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = 32.dp,
                start = 16.dp,
                end = 16.dp
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            // Header Custom (Ikut ter-scroll sesuai gambar)
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo (Placeholder mirip ikon gambar)
                    Icon(
                        imageVector = Icons.Default.Token,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    // App Name
                    Text(
                        text = "TopUpKu",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(modifier = Modifier.weight(1f))

                    // Action Icons: Theme, Search, Notification
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DarkMode,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Banner Promosi
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Diskon Kilat Game Favoritmu!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Fitur Utama (Game, Pulsa, Tagihan, E-Wallet)
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    featureList.forEach { feature ->
                        CategoryItem(feature)
                    }
                }
            }

            // Judul Section Produk terlaris
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(18.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Produk terlaris",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Container Daftar Produk Terlaris
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        when (val resource = bestSellerResource) {
                            is Resource.Loading -> {
                                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                }
                            }
                            is Resource.Error -> {
                                Text(
                                    text = "Gagal memuat data: ${resource.message}",
                                    modifier = Modifier.padding(16.dp),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            is Resource.Success -> {
                                val products = resource.data
                                if (products.isEmpty()) {
                                    Text(
                                        text = "Tidak ada produk terlaris",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                } else {
                                    products.forEachIndexed { index, product ->
                                        ProductItemRow(
                                            rank = index + 1,
                                            product = product,
                                            onClick = { onProductClick(product.id) }
                                        )
                                        if (index < products.size - 1) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(horizontal = 16.dp),
                                                thickness = 0.5.dp,
                                                color = Color.LightGray.copy(alpha = 0.5f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            // Spacer bawah agar tidak terpotong navbar
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun CategoryItem(feature: FeatureItem) {
    Column(
        modifier = Modifier
            .width(72.dp)
            .clickable { /* Handle Click */ },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Icon(
                imageVector = feature.icon,
                contentDescription = feature.title,
                modifier = Modifier.padding(14.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = feature.title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            lineHeight = 14.sp
        )
    }
}

// 2. Komponen Baris Produk Terlaris
@Composable
fun ProductItemRow(rank: Int, product: Product, onClick: () -> Unit) {
    // Tentukan ikon berdasarkan kategori (Mendukung variasi kata)
    val categoryLower = product.category.lowercase()
    val (icon, bgColor) = when {
        categoryLower.contains("game") || categoryLower.contains("voucher") -> 
            Icons.Default.SportsEsports to Color(0xFFE8F0FE)
        
        categoryLower.contains("pulsa") || categoryLower.contains("data") || categoryLower.contains("paket") -> 
            Icons.Default.PhoneAndroid to Color(0xFFFFF4E5)

        categoryLower.contains("pln") || categoryLower.contains("pdam") || 
        categoryLower.contains("pbb") || categoryLower.contains("samsat") || 
        categoryLower.contains("wifi") || categoryLower.contains("tagihan") -> 
            Icons.AutoMirrored.Filled.ReceiptLong to Color(0xFFFFEBEE)
        
        categoryLower.contains("wallet") || categoryLower.contains("dana") || 
        categoryLower.contains("ovo") || categoryLower.contains("gopay") || 
        categoryLower.contains("shopee") -> 
            Icons.Default.AccountBalanceWallet to Color(0xFFE0F7F9)

        else -> Icons.Default.ShoppingCart to Color(0xFFF1F1F1)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Rank
        Text(
            text = rank.toString(),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(24.dp)
        )

        // Icon Box
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(8.dp),
            color = bgColor
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.padding(8.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Name & Sold Count
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = product.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            val displaySoldCount = when {
                product.soldCount >= 1000 -> {
                    val kValue = product.soldCount / 1000.0
                    if (kValue % 1 == 0.0) "${kValue.toInt()}k Terjual"
                    else "${String.format("%.1f", kValue)}k Terjual"
                }
                else -> "${product.soldCount} Terjual"
            }
            Text(
                text = displaySoldCount,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
