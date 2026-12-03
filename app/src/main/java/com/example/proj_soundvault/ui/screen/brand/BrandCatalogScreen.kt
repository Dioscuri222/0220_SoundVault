package com.example.proj_soundvault.ui.screen.brand

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proj_soundvault.data.model.AudioBrand
import com.example.proj_soundvault.ui.components.ClassicBlueHeroHeader
import com.example.proj_soundvault.ui.components.HeroCircleIconButton
import com.example.proj_soundvault.ui.components.ModernConfirmDialog
import com.example.proj_soundvault.ui.theme.CardBorder
import com.example.proj_soundvault.ui.theme.ClassicBlue100
import com.example.proj_soundvault.ui.theme.ClassicBlue200
import com.example.proj_soundvault.ui.theme.ClassicBlue300
import com.example.proj_soundvault.ui.theme.ClassicBlue400
import com.example.proj_soundvault.ui.theme.ClassicBlue500
import com.example.proj_soundvault.ui.theme.ErrorRed
import com.example.proj_soundvault.ui.theme.HeaderPillBorder
import com.example.proj_soundvault.ui.theme.HeaderPillDark
import com.example.proj_soundvault.ui.theme.IceBackground
import com.example.proj_soundvault.ui.theme.InkDark
import com.example.proj_soundvault.ui.theme.OutlineSoft
import com.example.proj_soundvault.ui.theme.SlateText
import com.example.proj_soundvault.ui.theme.SurfaceWhite
import com.example.proj_soundvault.ui.viewmodel.BrandViewModel

@Composable
fun BrandCatalogScreen(
    isAdmin: Boolean = false,
    userName: String = "",
    onLogout: () -> Unit = {},
    onNavigateBack: (() -> Unit)? = null,
    brandViewModel: BrandViewModel = viewModel()
) {
    val uiState by brandViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingBrand by remember { mutableStateOf<AudioBrand?>(null) }
    var deletingBrand by remember { mutableStateOf<AudioBrand?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            brandViewModel.clearSnackbar()
        }
    }

    Scaffold(
        containerColor = IceBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Classic Blue Header (03B)
            ClassicBlueHeroHeader(bottomCornerRadius = 24.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (onNavigateBack != null) {
                            HeroCircleIconButton(
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                onClick = onNavigateBack
                            )
                        }
                        Column {
                            Text(
                                text = "Katalog Merek Audio",
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${userName.ifBlank { "Pengguna" }} • ${if (isAdmin) "ADMIN" else "USER"}",
                                color = ClassicBlue200,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isAdmin) {
                            HeroCircleIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Tambah Merek",
                                onClick = {
                                    editingBrand = null
                                    showFormDialog = true
                                },
                                containerColor = ClassicBlue400,
                                borderColor = ClassicBlue300.copy(alpha = 0.4f)
                            )
                        }
                        HeroCircleIconButton(
                            icon = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Logout",
                            onClick = { showLogoutDialog = true },
                            iconTint = Color(0xFFFCA5A5)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Pill Bar gelap transparan
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(HeaderPillDark)
                        .border(1.dp, HeaderPillBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = ClassicBlue300,
                        modifier = Modifier.size(18.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (uiState.searchQuery.isEmpty()) {
                            Text(
                                text = "Cari nama merek atau negara asal...",
                                color = ClassicBlue200.copy(alpha = 0.78f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = uiState.searchQuery,
                            onValueChange = { brandViewModel.onSearchQueryChange(it) },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                            cursorBrush = SolidColor(ClassicBlue300),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (uiState.searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = "Hapus Pencarian",
                            tint = ClassicBlue200,
                            modifier = Modifier
                                .size(17.dp)
                                .clickable { brandViewModel.onSearchQueryChange("") }
                        )
                    }
                }
            }

            // Daftar Merek Audio
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    uiState.isLoading && uiState.brands.isEmpty() -> {
                        CircularProgressIndicator(
                            color = ClassicBlue500,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    uiState.errorMessage != null && uiState.brands.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = uiState.errorMessage!!,
                                color = ErrorRed
                            )
                            Button(
                                onClick = { brandViewModel.loadBrands() },
                                colors = ButtonDefaults.buttonColors(containerColor = ClassicBlue500)
                            ) {
                                Text("Coba Lagi")
                            }
                        }
                    }

                    uiState.brands.isEmpty() -> {
                        Text(
                            text = "Belum ada data merek audio.",
                            color = SlateText,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.brands, key = { it.idBrand }) { brand ->
                                BrandItemCardV2(
                                    brand = brand,
                                    isAdmin = isAdmin,
                                    onEdit = {
                                        editingBrand = brand
                                        showFormDialog = true
                                    },
                                    onDelete = { deletingBrand = brand }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog Tambah / Edit Merek V2 (05B)
    if (showFormDialog && isAdmin) {
        BrandFormDialogV2(
            initialBrand = editingBrand,
            onDismiss = { showFormDialog = false },
            onConfirm = { name, country, desc ->
                if (editingBrand == null) {
                    brandViewModel.createBrand(name, country, desc)
                } else {
                    brandViewModel.updateBrand(editingBrand!!.idBrand, name, country, desc)
                }
                showFormDialog = false
            }
        )
    }

    // Dialog Konfirmasi Hapus Merek V2 (06B)
    if (deletingBrand != null && isAdmin) {
        ModernConfirmDialog(
            title = "Hapus Merek Audio?",
            message = "Yakin ingin menghapus merek '${deletingBrand!!.brandName}'? Tindakan ini tidak dapat dibatalkan.",
            confirmText = "Hapus",
            dismissText = "Batal",
            icon = Icons.Rounded.Delete,
            isDestructive = true,
            onConfirm = {
                brandViewModel.deleteBrand(deletingBrand!!.idBrand)
                deletingBrand = null
            },
            onDismiss = { deletingBrand = null }
        )
    }

    // Dialog Konfirmasi Logout V2 (07B)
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
private fun BrandItemCardV2(
    brand: AudioBrand,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val initial = brand.brandName.trim().firstOrNull()?.uppercase() ?: "A"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Monogram Inisial Merek (03B)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEAF2FA)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    color = ClassicBlue500,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = brand.brandName,
                        color = InkDark,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = ClassicBlue100,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = brand.countryOrigin,
                            color = ClassicBlue500,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                if (!brand.description.isNullOrBlank()) {
                    Text(
                        text = brand.description,
                        color = SlateText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }

            if (isAdmin) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit Merek",
                            tint = ClassicBlue500,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Hapus Merek",
                            tint = ErrorRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandFormDialogV2(
    initialBrand: AudioBrand?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var brandName by remember { mutableStateOf(initialBrand?.brandName ?: "") }
    var countryOrigin by remember { mutableStateOf(initialBrand?.countryOrigin ?: "") }
    var description by remember { mutableStateOf(initialBrand?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEAF2FA)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (initialBrand == null) Icons.Rounded.Add else Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = ClassicBlue500,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = if (initialBrand == null) "Tambah Merek Audio" else "Edit Merek Audio",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = brandName,
                    onValueChange = { brandName = it },
                    label = { Text("Nama Merek (contoh: Tangzu)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = countryOrigin,
                    onValueChange = { countryOrigin = it },
                    label = { Text("Negara Asal (contoh: China)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi Singkat (Opsional)") },
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(brandName, countryOrigin, description) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ClassicBlue500)
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, OutlineSoft)
            ) {
                Text("Batal", color = SlateText)
            }
        }
    )
}
