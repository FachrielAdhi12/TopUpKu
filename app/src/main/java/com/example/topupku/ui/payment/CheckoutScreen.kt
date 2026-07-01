package com.example.topupku.ui.payment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.topupku.utils.Resource
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    productId: String,
    productName: String,
    targetId: String,
    nominalName: String,
    nominalPrice: String,
    methodId: String,
    onBackClick: () -> Unit,
    onFinishClick: () -> Unit,
    viewModel: CheckoutViewModel = viewModel()
) {
    val saveStatus by viewModel.saveStatus.collectAsState()
    
    // Jika berhasil simpan, langsung ke halaman riwayat
    LaunchedEffect(saveStatus) {
        if (saveStatus is Resource.Success) {
            onFinishClick()
            viewModel.resetStatus()
        }
    }

    val transactionId = remember { "TRX${Random.nextInt(100000, 999999)}" }
    val vaNumber = when(methodId) {
        "bca_va" -> "80777" + targetId.take(5)
        "mandiri_va" -> "88001" + targetId.take(5)
        "bni_va" -> "98882" + targetId.take(5)
        else -> "081234567890"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Konfirmasi Bayar", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Status Pending
                Surface(
                    color = Color(0xFFFFF4E5),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "Menunggu Pembayaran",
                        color = Color(0xFFB76E00),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(text = nominalPrice, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Text(text = "ID Transaksi: $transactionId", fontSize = 12.sp, color = Color.Gray)

                Spacer(modifier = Modifier.height(32.dp))

                // Detail Box
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Metode Pembayaran", fontSize = 14.sp, color = Color.Gray)
                        Text(methodId.uppercase(), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        if (methodId == "qris") {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(150.dp))
                                Text("Scan kode QR di atas", fontSize = 12.sp, color = Color.Gray)
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (methodId.contains("va")) "Nomor Virtual Account" else "Nomor Rekening/HP",
                                        fontSize = 14.sp,
                                        color = Color.Gray
                                    )
                                    Text(text = vaNumber, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, letterSpacing = 1.sp)
                                }
                                IconButton(onClick = { /* Copy to clipboard */ }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Instruksi singkat
                Text(
                    text = "Silakan lakukan pembayaran sebelum 24 jam agar pesanan Anda diproses secara otomatis.",
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Button(
                onClick = {
                    viewModel.saveTransaction(
                        productName = productName, // Simpan nama asli, bukan ID
                        targetId = targetId,
                        nominalName = nominalName,
                        price = nominalPrice,
                        methodId = methodId
                    )
                },
                enabled = saveStatus !is Resource.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (saveStatus is Resource.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Saya Sudah Bayar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
