package com.tokobangunan.buildcraft.presentation.estimator

import androidx.compose.foundation.layout.heightIn
import com.tokobangunan.buildcraft.domain.model.EstimationResult
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.presentation.theme.AccentTeal
import com.tokobangunan.buildcraft.presentation.theme.AmberPrimary
import com.tokobangunan.buildcraft.presentation.theme.NavyBackground
import com.tokobangunan.buildcraft.presentation.theme.SlateBorder
import com.tokobangunan.buildcraft.presentation.theme.SlateCard
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstimatorScreen(
    viewModel: EstimatorViewModel,
    onNavigateToCart: () -> Unit,
    onOpenARPreview: (Product) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val availableProducts by viewModel.availableProducts.collectAsState()
    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    var showSaveProjectDialog by remember { mutableStateOf(false) }
    var projectNameInput by remember { mutableStateOf("Renovasi Rumah") }
    var roomNameInput by remember { mutableStateOf("Ruang Tamu") }

    var expandedProductDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            // Edge-to-edge (targetSdk 37): jauhkan konten dari status bar, navigation bar, dan keyboard.
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Smart Material Estimator",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Hitung kebutuhan dus keramik & kaleng cat secara transparan",
            fontSize = 12.sp,
            color = Color(0xFF94A3B8)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Pemilihan Produk
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SlateCard)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Pilih Produk Material:", fontSize = 13.sp, color = AmberPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = expandedProductDropdown,
                    onExpandedChange = { expandedProductDropdown = !expandedProductDropdown }
                ) {
                    OutlinedTextField(
                        value = state.selectedProduct.name,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedProductDropdown) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = NavyBackground,
                            unfocusedContainerColor = NavyBackground,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    ExposedDropdownMenu(
                        expanded = expandedProductDropdown,
                        onDismissRequest = { expandedProductDropdown = false },
                        modifier = Modifier.background(SlateCard)
                    ) {
                        availableProducts.forEach { p ->
                            DropdownMenuItem(
                                text = {
                                    val price = if (p.hasVerifiedPrice) currencyFormatter.format(p.price) + "/" + p.unitLabel else "harga perlu diverifikasi"
                                    Text("${p.name} ($price)", color = Color.White, fontSize = 13.sp)
                                },
                                onClick = {
                                    viewModel.selectProduct(p)
                                    expandedProductDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Input Dimensi Ruangan
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SlateCard)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Dimensi Area / Ruangan:", fontSize = 13.sp, color = AmberPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(10.dp))
                state.arAreaM2?.let { area ->
                    // Luas dari bidang ARCore dipakai langsung; mengetik ukuran manual akan menggantinya.
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Luas dari AR: %.2f m²%s".format(area, state.arAreaLabel?.let { " ($it)" } ?: ""),
                            color = Color.White,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { viewModel.clearArArea() },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Pakai ukuran manual", color = AmberPrimary, fontSize = 12.sp) }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = state.lengthMText,
                        onValueChange = { viewModel.onLengthChanged(it) },
                        label = { Text("Panjang (m)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                    OutlinedTextField(
                        value = state.widthMText,
                        onValueChange = { viewModel.onWidthChanged(it) },
                        label = { Text("Lebar (m)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = state.heightMText,
                        onValueChange = { viewModel.onHeightChanged(it) },
                        label = { Text("Tinggi Dinding (m)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                    OutlinedTextField(
                        value = state.doorWindowAreaM2Text,
                        onValueChange = { viewModel.onDoorWindowChanged(it) },
                        label = { Text("Kurangi Pintu/Jendela (m²)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Opsi Cadangan Potongan (Keramik) atau Lapisan (Cat)
                val isPaint = state.selectedProduct.category == Category.CAT_INTERIOR || state.selectedProduct.category == Category.CAT_EKSTERIOR
                if (!isPaint) {
                    Text("Cadangan Potongan Keramik (Waste Factor):", fontSize = 12.sp, color = Color(0xFFCBD5E1))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5.0, 10.0, 15.0).forEach { pct ->
                            FilterChip(
                                selected = state.wastePercentage == pct,
                                onClick = { viewModel.onWastePercentageChanged(pct) },
                                label = { Text("${pct.toInt()}% ${if (pct == 10.0) "(Standar)" else if (pct == 15.0) "(Diagonal)" else ""}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberPrimary,
                                    selectedLabelColor = NavyBackground,
                                    containerColor = NavyBackground,
                                    labelColor = Color.White
                                )
                            )
                        }
                    }
                } else {
                    Text("Jumlah Lapisan Cat:", fontSize = 12.sp, color = Color(0xFFCBD5E1))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 2, 3).forEach { c ->
                            FilterChip(
                                selected = state.coats == c,
                                onClick = { viewModel.onCoatsChanged(c) },
                                label = { Text("$c Lapis ${if (c == 2) "(Standar)" else ""}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberPrimary,
                                    selectedLabelColor = NavyBackground,
                                    containerColor = NavyBackground,
                                    labelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Ringkasan Hasil Kalkulasi & Rincian Transparansi Biaya
        state.estimationResult?.let { res ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Rincian Estimasi Biaya & Kebutuhan:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AmberPrimary)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Luas Area Bersih:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                        Text("%.2f m²".format(res.netAreaM2), color = Color.White, fontWeight = FontWeight.SemiBold)
                    }

                    if (res.wastePercentage > 0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Cadangan Potongan (%.0f%%):".format(res.wastePercentage), color = Color(0xFFCBD5E1), fontSize = 13.sp)
                            Text("+ %.2f m²".format(res.grossAreaM2 - res.netAreaM2), color = AmberPrimary)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Luas Dihitung:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                        Text("%.2f m²".format(res.grossAreaM2), color = Color.White, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SlateBorder))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Kebutuhan Utama:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            requirementLabel(res),
                            color = Color(0xFF38BDF8),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Biaya Material Utama:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                        Text(
                            if (res.priceVerified && res.unitsKnown) currencyFormatter.format(res.totalMaterialCost) else PRICE_UNVERIFIED,
                            color = Color.White
                        )
                    }

                    if (res.groutOrPrimerUnits > 0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            val label = if (res.product.category == Category.CAT_INTERIOR || res.product.category == Category.CAT_EKSTERIOR) {
                                "Cat Dasar Primer (${res.groutOrPrimerUnits} kaleng):"
                            } else {
                                "Semen Nat Grout (${res.groutOrPrimerUnits} kg):"
                            }
                            Text(label, color = Color(0xFFCBD5E1), fontSize = 12.sp)
                            Text(
                                if (res.priceVerified) currencyFormatter.format(res.groutOrPrimerCost) else PRICE_UNVERIFIED,
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SlateBorder))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TOTAL ESTIMASI BIAYA:", color = AmberPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            if (res.priceVerified && res.unitsKnown) currencyFormatter.format(res.estimatedTotalCost) else PRICE_UNVERIFIED,
                            color = AccentTeal,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = res.breakdownNote,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons: Simpan Proyek, Masukkan Keranjang, & Buka AR
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val canBuy = res.priceVerified && res.unitsKnown && res.unitsRequired > 0
                Button(
                    onClick = { viewModel.addEstimationToCart() },
                    enabled = canBuy,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = NavyBackground)
                ) {
                    Icon(Icons.Default.AddShoppingCart, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (canBuy) "Masukkan ${res.unitsRequired} ${res.product.unitLabel} ke Keranjang"
                        else "Keranjang: harga/kemasan perlu diverifikasi",
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showSaveProjectDialog = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Simpan Proyek", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = { onOpenARPreview(res.product) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF38BDF8))
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Preview AR", fontSize = 12.sp)
                    }
                }
            }
        }

        // Notification Badges
        if (state.addToCartSuccess) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F766E))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Berhasil ditambahkan ke keranjang belanja!", color = Color.White, fontSize = 13.sp)
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onNavigateToCart) {
                        Text("Lihat Keranjang", color = AmberPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (state.saveProjectSuccess) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0369A1))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simulasi tersimpan di menu Daftar Proyek!", color = Color.White, fontSize = 13.sp)
                }
            }
        }

        // Dialog Simpan Proyek
        if (showSaveProjectDialog) {
            AlertDialog(
                onDismissRequest = { showSaveProjectDialog = false },
                title = { Text("Simpan Simulasi Ruangan", color = Color.White) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = projectNameInput,
                            onValueChange = { projectNameInput = it },
                            label = { Text("Nama Proyek") },
                            colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = roomNameInput,
                            onValueChange = { roomNameInput = it },
                            label = { Text("Nama Ruangan") },
                            colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        viewModel.saveAsProject(projectNameInput, roomNameInput)
                        showSaveProjectDialog = false
                    }) {
                        Text("Simpan")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSaveProjectDialog = false }) {
                        Text("Batal")
                    }
                },
                containerColor = SlateCard
            )
        }
    }
}

private const val PRICE_UNVERIFIED = "PERLU DIVERIFIKASI"

/** "3 Kaleng", "12,5 liter (ukuran kaleng perlu diverifikasi)", "34 keping (isi dus perlu diverifikasi)". */
private fun requirementLabel(res: EstimationResult): String = when {
    res.unitsKnown -> "${res.unitsRequired} ${res.product.unitLabel}"
    res.litersRequired != null -> "%.1f liter (ukuran kaleng perlu diverifikasi)".format(res.litersRequired)
    res.piecesRequired != null -> "${res.piecesRequired} keping (isi dus perlu diverifikasi)"
    else -> PRICE_UNVERIFIED
}
