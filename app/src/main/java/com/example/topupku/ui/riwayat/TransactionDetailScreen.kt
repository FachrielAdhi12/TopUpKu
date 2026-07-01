package com.example.topupku.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Pending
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
import com.example.topupku.data.model.Transaction
import com.example.topupku.utils.Resource
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    transactionId: String,
    onBackClick: () -> Unit,
    viewModel: HistoryViewModel = viewModel()
) {
    val transactionResource by viewModel.filteredTransactions.collectAsState()
    val transaction = (transactionResource as? Resource.Success<List<Transaction>>)?.data?.find { it.id == transactionId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Transaksi", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (transaction == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Status Transaksi", color = Color.Gray, fontSize = 12.sp)
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    color = if (transaction.status.contains("Berhasil")) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = transaction.status,
                                        color = if (transaction.status.contains("Berhasil")) Color(0xFF2E7D32) else Color(0xFFE65100),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            
                            // Visual separator or icon could go here
                            Icon(
                                imageVector = if (transaction.status.contains("Berhasil")) Icons.Default.CheckCircle else Icons.Default.Pending,
                                contentDescription = null,
                                tint = if (transaction.status.contains("Berhasil")) Color(0xFF2E7D32) else Color(0xFFE65100),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        
                        HorizontalDivider(modifier = Modifier.padding(vertical = 20.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
                        
                        Text("Detail Pembelian", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 16.dp))
                        
                        DetailRow("Produk", transaction.productName.uppercase())
                        DetailRow("Nominal", transaction.nominalName)
                        DetailRow("ID Tujuan", transaction.targetId)
                        DetailRow("Metode Pembayaran", transaction.paymentMethod.uppercase())
                        
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
                        
                        DetailRow("Total Bayar", transaction.price, isBold = true, primaryColor = true)
                        DetailRow("ID Transaksi", transaction.id, showCopy = true)
                        
                        val date = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault()).format(transaction.timestamp.toDate())
                        DetailRow("Waktu Transaksi", date)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Jika Anda memiliki kendala, silakan hubungi Customer Service kami dengan menyertakan ID Transaksi.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@Composable
fun DetailRow(
    label: String, 
    value: String, 
    isBold: Boolean = false, 
    primaryColor: Boolean = false,
    showCopy: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
            Text(
                text = value,
                fontWeight = if (isBold) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = if (isBold) 16.sp else 14.sp,
                color = if (primaryColor) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End
            )
            if (showCopy) {
                IconButton(onClick = { /* Copy */ }, modifier = Modifier.size(24.dp).padding(start = 4.dp)) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                }
            }
        }
    }
}
