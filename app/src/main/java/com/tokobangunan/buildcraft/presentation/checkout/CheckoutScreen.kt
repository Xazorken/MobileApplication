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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokobangunan.buildcraft.presentation.cart.CartViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    checkoutViewModel: CheckoutViewModel,
    cartViewModel: CartViewModel,
    onOrderCompleted: (orderId: String) -> Unit,
    onBack: () -> Unit
) {
    val uiState by checkoutViewModel.uiState.collectAsState()
    val cartItems by cartViewModel.cartItems.collectAsState()
    val totalPrice by cartViewModel.totalPrice.collectAsState()
    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    var expandedBranchDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Canvas)
            // Edge-to-edge (targetSdk 37): jauhkan konten dari status bar, navigation bar, dan keyboard.
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = TextPrimaryDs)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Alur Pickup Toko Bangunan",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDs
                )
                Text(
                    text = "Konfirmasi pesanan dan pilih cabang untuk pengambilan barang",
                    fontSize = 11.sp,
                    color = TextSecondaryDs
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Pilih Cabang Toko Bangunan
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Storefront, contentDescription = null, tint = ForestInk)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pilih Cabang Toko Bangunan:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryDs)
                }

                Spacer(modifier = Modifier.height(10.dp))

                ExposedDropdownMenuBox(
                    expanded = expandedBranchDropdown,
                    onExpandedChange = { expandedBranchDropdown = !expandedBranchDropdown }
                ) {
                    OutlinedTextField(
                        value = uiState.selectedBranch,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedBranchDropdown) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Canvas,
                            unfocusedContainerColor = Canvas,
                            focusedTextColor = TextPrimaryDs,
                            unfocusedTextColor = TextPrimaryDs
                        )
                    )

                    ExposedDropdownMenu(
                        expanded = expandedBranchDropdown,
                        onDismissRequest = { expandedBranchDropdown = false },
                        modifier = Modifier.background(Surface)
                    ) {
                        checkoutViewModel.storeBranches.forEach { branch ->
                            DropdownMenuItem(
                                text = { Text(branch, color = TextPrimaryDs, fontSize = 12.sp) },
                                onClick = {
                                    checkoutViewModel.selectBranch(branch)
                                    expandedBranchDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Data Pelanggan / Mandor Proyek
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Informasi Pengambil / Pemesan:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ForestInk)
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = uiState.customerName,
                    onValueChange = { checkoutViewModel.onNameChanged(it) },
                    label = { Text("Nama Pemesan / Mandor") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(focusedTextColor = TextPrimaryDs, unfocusedTextColor = TextPrimaryDs)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = uiState.customerPhone,
                    onValueChange = { checkoutViewModel.onPhoneChanged(it) },
                    label = { Text("No. WhatsApp / Telepon") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(focusedTextColor = TextPrimaryDs, unfocusedTextColor = TextPrimaryDs)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = uiState.pickupDate,
                    onValueChange = { checkoutViewModel.onPickupDateChanged(it) },
                    label = { Text("Perkiraan Jadwal Pengambilan") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(focusedTextColor = TextPrimaryDs, unfocusedTextColor = TextPrimaryDs)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = uiState.notes,
                    onValueChange = { checkoutViewModel.onNotesChanged(it) },
                    label = { Text("Catatan Muat (misal: Bawa Pick-up / Truk)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(focusedTextColor = TextPrimaryDs, unfocusedTextColor = TextPrimaryDs)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Ringkasan Pesanan
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Ringkasan Item Toko (${cartItems.size} produk):", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryDs)
                Spacer(modifier = Modifier.height(8.dp))

                cartItems.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${item.quantity}x ${item.productName}", fontSize = 12.sp, color = TextSecondaryDs, modifier = Modifier.weight(1f))
                        Text(currencyFormatter.format(item.unitPrice * item.quantity), fontSize = 12.sp, color = TextPrimaryDs, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Border))
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TOTAL TAGIHAN:", color = ForestInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        currencyFormatter.format(totalPrice),
                        color = Success,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                checkoutViewModel.submitPickupOrder(cartItems, totalPrice) { orderId ->
                    onOrderCompleted(orderId)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = TextOnDark),
            enabled = cartItems.isNotEmpty()
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Konfirmasi Pesanan & Terbitkan Tiket", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}
