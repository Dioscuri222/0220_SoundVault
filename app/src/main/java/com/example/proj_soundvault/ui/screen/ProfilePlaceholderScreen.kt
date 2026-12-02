package com.example.proj_soundvault.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proj_soundvault.ui.components.ClassicBlueHeroHeader
import com.example.proj_soundvault.ui.components.FloatingNotchBottomBar
import com.example.proj_soundvault.ui.components.ModernConfirmDialog
import com.example.proj_soundvault.ui.components.SoundVaultTab
import com.example.proj_soundvault.ui.theme.CardBorder
import com.example.proj_soundvault.ui.theme.ClassicBlue100
import com.example.proj_soundvault.ui.theme.ClassicBlue200
import com.example.proj_soundvault.ui.theme.ClassicBlue500
import com.example.proj_soundvault.ui.theme.ErrorRed
import com.example.proj_soundvault.ui.theme.IceBackground
import com.example.proj_soundvault.ui.theme.InkDark
import com.example.proj_soundvault.ui.theme.SlateText
import com.example.proj_soundvault.ui.theme.SurfaceWhite

@Composable
fun WishlistPlaceholderScreen(
    onTabSelected: (SoundVaultTab) -> Unit
) {
    Scaffold(containerColor = IceBackground) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                ClassicBlueHeroHeader(bottomCornerRadius = 24.dp) {
                    Text(
                        text = "Wishlist Saya",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Simpan gear audio incaran Anda",
                        color = ClassicBlue200,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(ClassicBlue100),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FavoriteBorder,
                                    contentDescription = null,
                                    tint = ClassicBlue500,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = "Wishlist — Week 13",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )
                            Text(
                                text = "Fitur penyimpanan dan pencarian Wishlist (SRS 3.6) akan terhubung penuh ke API pada Week 13.",
                                fontSize = 13.sp,
                                color = SlateText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            FloatingNotchBottomBar(
                selectedTab = SoundVaultTab.WISHLIST,
                onTabSelected = onTabSelected,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
fun ProfileScreen(
    userName: String,
    userEmail: String,
    userRole: String,
    onOpenBrands: () -> Unit,
    onOpenOffers: () -> Unit,
    onLogout: () -> Unit,
    onTabSelected: (SoundVaultTab) -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    val displayName = userName.ifBlank { "Pengguna SoundVault" }
    val initials = displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "SV" }

    Scaffold(containerColor = IceBackground) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Classic Blue Profile Hero Header (15B)
                ClassicBlueHeroHeader(bottomCornerRadius = 28.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(CircleShape)
                                .background(ClassicBlue100)
                                .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                color = ClassicBlue500,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = displayName,
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = buildString {
                                if (userEmail.isNotBlank()) append("$userEmail • ")
                                append(userRole.ifBlank { "USER" })
                            },
                            color = ClassicBlue200,
                            fontSize = 12.sp
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp)
                        .padding(bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Menu Pintasan Akun
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ProfileMenuRow(
                                icon = Icons.Rounded.Headphones,
                                title = "Katalog Merek Audio",
                                subtitle = "Lihat & kelola daftar merek IEM/DAC",
                                onClick = onOpenBrands
                            )
                            HorizontalDivider(color = CardBorder)
                            ProfileMenuRow(
                                icon = Icons.Rounded.LocalOffer,
                                title = "Riwayat Penawaran & Transaksi",
                                subtitle = "Pantau penawaran keluar dan masuk",
                                onClick = onOpenOffers
                            )
                        }
                    }

                    // Tombol Logout (07B)
                    OutlinedButton(
                        onClick = { showLogoutDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, ErrorRed),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Keluar dari Akun (Logout)", fontWeight = FontWeight.Bold)
                    }
                }
            }

            FloatingNotchBottomBar(
                selectedTab = SoundVaultTab.PROFILE,
                onTabSelected = onTabSelected,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    if (showLogoutDialog) {
        ModernConfirmDialog(
            title = "Konfirmasi Logout",
            message = "Apakah Anda yakin ingin keluar dari akun SoundVault?",
            confirmText = "Ya, Keluar",
            dismissText = "Tidak",
            icon = Icons.AutoMirrored.Rounded.Logout,
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ClassicBlue100),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ClassicBlue500,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = InkDark,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = SlateText,
                fontSize = 11.sp
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = SlateText
        )
    }
}
