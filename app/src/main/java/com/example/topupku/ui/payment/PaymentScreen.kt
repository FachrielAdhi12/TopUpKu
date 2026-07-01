package com.example.topupku.ui.payment

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.topupku.utils.Resource

data class PaymentMethod(val id: String, val name: String, val iconRes: Int? = null)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    productId: String,
    productName: String,
    targetId: String,
    nominalName: String,
    nominalPrice: String,
    onBackClick: () -> Unit,
    onPayClick: (String) -> Unit
) {
    var selectedMethodId by remember { mutableStateOf("") }
    
    // State untuk mengontrol folder mana yang terbuka (Awalnya tertutup semua)
    var expandedCategory by remember { mutableStateOf<String?>(null) }
    
    val paymentCategories = mapOf(
        "E-Wallet" to listOf(
            PaymentMethod("dana", "DANA"),
            PaymentMethod("ovo", "OVO"),
            PaymentMethod("gopay", "GOPAY")
        ),
        "BANK" to listOf(
            PaymentMethod("bca_tf", "Bank BCA"),
            PaymentMethod("mandiri_tf", "Bank Mandiri"),
            PaymentMethod("bni_tf", "Bank BNI")
        ),
        "Akun Virtual" to listOf(
            PaymentMethod("bca_va", "BCA Virtual Account"),
            PaymentMethod("mandiri_va", "Mandiri Virtual Account"),
            PaymentMethod("bni_va", "BNI Virtual Account")
        ),
        "QRIS" to listOf(
            PaymentMethod("qris", "QRIS (Semua Pembayaran)")
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pembayaran", fontWeight = FontWeight.Bold) },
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
            LazyColumn(modifier = Modifier.weight(1f)) {
                // Ringkasan Pesanan
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Ringkasan Pesanan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Produk", color = Color.Gray)
                                Text(productName.uppercase(), fontWeight = FontWeight.SemiBold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("ID Tujuan", color = Color.Gray)
                                Text(targetId, fontWeight = FontWeight.SemiBold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Item", color = Color.Gray)
                                Text(nominalName, fontWeight = FontWeight.SemiBold)
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Bayar", fontWeight = FontWeight.Bold)
                                Text(nominalPrice, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)
                            }
                        }
                    }
                }

                // Pilih Metode Pembayaran
                item {
                    Text("Pilih Metode Pembayaran", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))
                }

                paymentCategories.forEach { (categoryName, methods) ->
                    val isExpanded = expandedCategory == categoryName
                    
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            )
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { 
                                            expandedCategory = if (isExpanded) null else categoryName 
                                        }
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(categoryName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = null
                                    )
                                }
                                
                                if (isExpanded) {
                                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                                        methods.forEach { method ->
                                            val isSelected = method.id == selectedMethodId
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 4.dp)
                                                    .clickable { selectedMethodId = method.id },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else Color.Transparent,
                                                border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        if (categoryName == "QRIS") {
                                                            Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                                                            Spacer(Modifier.width(12.dp))
                                                        }
                                                        Text(method.name, fontSize = 14.sp)
                                                    }
                                                    if (isSelected) {
                                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tombol Bayar
            Button(
                onClick = { onPayClick(selectedMethodId) },
                enabled = selectedMethodId.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(top = 16.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Bayar Sekarang", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
