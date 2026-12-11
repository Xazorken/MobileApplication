package com.tokobangunan.buildcraft.presentation.account

import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.Border
import com.tokobangunan.buildcraft.presentation.theme.Surface as SurfaceColor
import com.tokobangunan.buildcraft.presentation.theme.Canvas
import com.tokobangunan.buildcraft.presentation.theme.Success
import com.tokobangunan.buildcraft.presentation.theme.Sage800
import com.tokobangunan.buildcraft.presentation.theme.Sage50
import com.tokobangunan.buildcraft.presentation.theme.ForestInk
import com.tokobangunan.buildcraft.presentation.theme.Forest
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Layar Profil & Pengaturan Akun ("Akun").
 */
@Composable
fun AccountScreen(
    cartCount: Int,
    onNavigateToCart: () -> Unit,
    onNavigateToProjects: () -> Unit,
    onNavigateToEstimator: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToLicenses: () -> Unit = {},
    onBack: () -> Unit = {},
    /** Fase 7: pengaturan tampilan (null = bagian Tampilan disembunyikan). */
    appearance: (@Composable () -> Unit)? = null,
) {
    val darkHeaderBg = Canvas
    val accentOrange = Forest

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(darkHeaderBg)
            // Edge-to-edge (targetSdk 37): area status bar tetap gelap & daftar tidak menggulir di baliknya.
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            bottom = 120.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        )
    ) {
        // === HEADER PROFIL ===
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                // Top Row: Back button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali ke Beranda",
                            tint = TextPrimaryDs
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Profil & Pengaturan",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDs
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                // Avatar Circle
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Forest),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Avatar Pengguna",
                        tint = TextOnDark,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Xazorken (Project Lead)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDs
                )

                Text(
                    text = "valentinoirving230206@gmail.com",
                    fontSize = 13.sp,
                    color = TextSecondaryDs
                )

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(accentOrange.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "BuildAR Pro Member",
                        color = ForestInk,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatBox(number = "4", label = "Kontributor", color = ForestInk)
                    StatBox(number = cartCount.toString(), label = "Keranjang", color = ForestInk)
                    StatBox(number = "Aktif", label = "Status Toko", color = Success)
                }

                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // === BODY SHEET PUTIH ===
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceColor,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Akses Cepat & Layanan",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDs
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    AccountMenuItem(
                        icon = Icons.Default.ShoppingCart,
                        iconBg = Sage50,
                        iconTint = Sage800,
                        title = "Keranjang Belanja",
                        subtitle = "$cartCount item siap dipesan / pickup",
                        onClick = onNavigateToCart
                    )

                    AccountMenuItem(
                        icon = Icons.Default.Folder,
                        iconBg = Sage50,
                        iconTint = Sage800,
                        title = "Daftar Proyek / Simulasi Ruangan",
                        subtitle = "Lihat estimasi dan denah yang tersimpan",
                        onClick = onNavigateToProjects
                    )

                    AccountMenuItem(
                        icon = Icons.Default.Calculate,
                        iconBg = Sage50,
                        iconTint = Sage800,
                        title = "Smart Material Estimator",
                        subtitle = "Kalkulator dus keramik & kaleng cat",
                        onClick = onNavigateToEstimator
                    )

                    AccountMenuItem(
                        icon = Icons.Default.QrCodeScanner,
                        iconBg = Sage50,
                        iconTint = Sage800,
                        title = "Scan Barcode / OCR Label Produk",
                        subtitle = "Pindai label kemasan cat & keramik",
                        onClick = onNavigateToScanner
                    )

                    AccountMenuItem(
                        icon = Icons.Default.Info,
                        iconBg = Sage50,
                        iconTint = Sage800,
                        title = "Tentang & Lisensi",
                        subtitle = "Sumber model 3D & foto produk, atribusi lisensi",
                        onClick = onNavigateToLicenses
                    )

                    if (appearance != null) {
                        Spacer(modifier = Modifier.height(20.dp))
                        appearance()
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Tim Pengembang & Informasi Proyek",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDs
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Canvas),
                        border = BorderStroke(1.dp, Border),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            ContributorRow(name = "Xazorken", role = "Repository Owner / Lead")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Border)
                            ContributorRow(name = "Christian Anthony Sucipto", role = "Collaborator / UI & Checkout")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Border)
                            ContributorRow(name = "Calvin3C", role = "Collaborator / Estimator & ML Kit")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Border)
                            ContributorRow(name = "Steven Christopher Martin", role = "Collaborator / IKEA Dataset & AR")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "BuildAR v1.0.0 — Final Project Mobile Application Programming",
                        fontSize = 11.sp,
                        color = TextSecondaryDs,
                        modifier = Modifier.fillMaxWidth(),
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun StatBox(number: String, label: String, color: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, Border),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.width(96.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = number,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                color = TextPrimaryDs
            )
        }
    }
}

@Composable
fun AccountMenuItem(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimaryDs
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextSecondaryDs
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = "Buka",
            tint = TextPrimaryDs,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
fun ContributorRow(name: String, role: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryDs
        )
        Text(
            text = role,
            fontSize = 11.sp,
            color = TextSecondaryDs
        )
    }
}
