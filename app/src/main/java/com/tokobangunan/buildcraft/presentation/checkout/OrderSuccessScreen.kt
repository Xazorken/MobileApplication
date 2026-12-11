package com.tokobangunan.buildcraft.presentation.checkout

import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.Border
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.Canvas
import com.tokobangunan.buildcraft.presentation.theme.Success
import com.tokobangunan.buildcraft.presentation.theme.ForestInk
import com.tokobangunan.buildcraft.presentation.theme.Forest
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokobangunan.buildcraft.data.local.entity.OrderEntity
import java.text.NumberFormat
import java.util.Locale

@Composable
fun OrderSuccessScreen(
    orderId: String,
    checkoutViewModel: CheckoutViewModel,
    onBackToCatalog: () -> Unit
) {
    var order by remember { mutableStateOf<OrderEntity?>(null) }
    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    LaunchedEffect(orderId) {
        order = checkoutViewModel.getOrderById(orderId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Canvas)
            // Edge-to-edge (targetSdk 37): jauhkan konten dari status bar & navigation bar.
            .safeDrawingPadding()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = Success
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Pesanan Berhasil Dibuat!",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryDs
        )
        Text(
            text = "Tunjukkan tiket ini kepada kasir/petugas gudang toko bangunan",
            fontSize = 12.sp,
            color = TextSecondaryDs,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Kartu Tiket Pickup
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("KODE BOOKING PICKUP", fontSize = 12.sp, color = ForestInk, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = orderId,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    color = TextPrimaryDs
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Barcode / QR Simulation Box
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .border(2.dp, ForestInk, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = "QR Code Tiket",
                            modifier = Modifier.size(110.dp),
                            tint = Color(0xFF0F172A)
                        )
                        Text(
                            text = orderId,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF0F172A),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                order?.let { ord ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Lokasi Cabang:", fontSize = 12.sp, color = TextSecondaryDs)
                            Text(ord.storeBranchName, fontSize = 12.sp, color = TextPrimaryDs, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Jadwal Ambil:", fontSize = 12.sp, color = TextSecondaryDs)
                            Text(ord.pickupDate, fontSize = 12.sp, color = TextPrimaryDs)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Nama Pemesan:", fontSize = 12.sp, color = TextSecondaryDs)
                            Text(ord.customerName, fontSize = 12.sp, color = TextPrimaryDs)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Border))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Pembayaran di Kasir:", fontSize = 13.sp, color = ForestInk, fontWeight = FontWeight.Bold)
                            Text(currencyFormatter.format(ord.totalAmount), fontSize = 15.sp, color = Success, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onBackToCatalog,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = TextOnDark)
        ) {
            Text("Kembali ke Halaman Utama", fontWeight = FontWeight.Bold)
        }
    }
}
