package com.example.proj_soundvault.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proj_soundvault.data.model.WishlistItem
import com.example.proj_soundvault.ui.components.ClassicBlueHeroHeader
import com.example.proj_soundvault.ui.components.FloatingNotchBottomBar
import com.example.proj_soundvault.ui.components.HeroCircleIconButton
import com.example.proj_soundvault.ui.components.ModernConfirmDialog
import com.example.proj_soundvault.ui.components.SoundVaultTab
import com.example.proj_soundvault.ui.components.categoryIcon
import com.example.proj_soundvault.ui.theme.CardBorder
import com.example.proj_soundvault.ui.theme.ClassicBlue100
import com.example.proj_soundvault.ui.theme.ClassicBlue200
import com.example.proj_soundvault.ui.theme.ClassicBlue300
import com.example.proj_soundvault.ui.theme.ClassicBlue50
import com.example.proj_soundvault.ui.theme.ClassicBlue500
import com.example.proj_soundvault.ui.theme.ErrorRed
import com.example.proj_soundvault.ui.theme.HeaderPillBorder
import com.example.proj_soundvault.ui.theme.HeaderPillDark
import com.example.proj_soundvault.ui.theme.IceBackground
import com.example.proj_soundvault.ui.theme.InkDark
import com.example.proj_soundvault.ui.theme.OutlineSoft
import com.example.proj_soundvault.ui.theme.SlateText
import com.example.proj_soundvault.ui.theme.StatusAvailableBg
import com.example.proj_soundvault.ui.theme.StatusAvailableText
import com.example.proj_soundvault.ui.theme.StatusNeutralBg
import com.example.proj_soundvault.ui.theme.StatusNeutralText
import com.example.proj_soundvault.ui.theme.SurfaceWhite
import com.example.proj_soundvault.ui.viewmodel.WishlistViewModel

@Composable
fun WishlistScreen(
    wishlistViewModel: WishlistViewModel,
    onItemClick: (Int) -> Unit,
    onTabSelected: (SoundVaultTab) -> Unit
) {
    val uiState by wishlistViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var editingItem by remember { mutableStateOf<WishlistItem?>(null) }
    var deletingItem by remember { mutableStateOf<WishlistItem?>(null) }

    LaunchedEffect(Unit) {
        wishlistViewModel.loadWishlists()
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            wishlistViewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            wishlistViewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = IceBackground,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 92.dp)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                ClassicBlueHeroHeader(bottomCornerRadius = 24.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Wishlist Saya",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${uiState.items.size} produk tersimpan",
                                color = ClassicBlue200,
                                fontSize = 12.sp
                            )
                        }
                        HeroCircleIconButton(
                            icon = Icons.Rounded.Refresh,
                            contentDescription = "Muat Ulang",
                            onClick = { wishlistViewModel.loadWishlists() }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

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
                                    text = "Cari produk, merek, atau catatan...",
                                    color = ClassicBlue200.copy(alpha = 0.78f),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = uiState.searchQuery,
                                onValueChange = { wishlistViewModel.onSearchQueryChanged(it) },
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
                                    .clickable { wishlistViewModel.onSearchQueryChanged("") }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when {
                        uiState.isLoading && uiState.items.isEmpty() -> {
                            CircularProgressIndicator(
                                color = ClassicBlue500,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(bottom = 84.dp)
                            )
                        }

                        uiState.items.isEmpty() -> {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .fillMaxWidth()
                                    .padding(start = 24.dp, end = 24.dp, bottom = 96.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (uiState.searchQuery.isBlank()) {
                                        "Wishlist masih kosong"
                                    } else {
                                        "Wishlist tidak ditemukan"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkDark,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (uiState.searchQuery.isBlank()) {
                                        "Tekan ikon hati pada produk di Katalog untuk menyimpannya di sini."
                                    } else {
                                        "Coba ubah kata kunci pencarian Anda."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        else -> {
                            LazyColumn(
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 14.dp,
                                    bottom = 118.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(uiState.items, key = { it.idWishlist }) { wishlist ->
                                    WishlistItemCard(
                                        item = wishlist,
                                        isSubmitting = uiState.isSubmitting,
                                        onClick = { onItemClick(wishlist.itemId) },
                                        onEditNotes = { editingItem = wishlist },
                                        onDelete = { deletingItem = wishlist }
                                    )
                                }
                            }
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

    editingItem?.let { target ->
        WishlistNotesDialog(
            itemName = target.itemName,
            initialNotes = target.notes.orEmpty(),
            isSubmitting = uiState.isSubmitting,
            onDismiss = { editingItem = null },
            onSave = { newNotes ->
                wishlistViewModel.updateNotes(target.idWishlist, newNotes)
                editingItem = null
            }
        )
    }

    deletingItem?.let { target ->
        ModernConfirmDialog(
            title = "Hapus dari Wishlist",
            message = "Hapus \"${target.itemName}\" dari daftar wishlist Anda?",
            confirmText = "Hapus",
            dismissText = "Batal",
            icon = Icons.Rounded.Delete,
            isDestructive = true,
            onConfirm = {
                wishlistViewModel.deleteWishlist(target.idWishlist)
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }
}

@Composable
private fun WishlistItemCard(
    item: WishlistItem,
    isSubmitting: Boolean,
    onClick: () -> Unit,
    onEditNotes: () -> Unit,
    onDelete: () -> Unit
) {
    val isAvailable = item.itemStatus.equals("AVAILABLE", ignoreCase = true)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ClassicBlue100),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(item.category),
                        contentDescription = null,
                        tint = ClassicBlue500,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${item.brandName.uppercase()} • ${item.itemCondition.uppercase()}",
                        color = ClassicBlue500,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.itemName,
                        color = InkDark,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.formattedPrice(),
                        color = ClassicBlue500,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Surface(
                    color = if (isAvailable) StatusAvailableBg else StatusNeutralBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = item.itemStatus.uppercase(),
                        color = if (isAvailable) StatusAvailableText else StatusNeutralText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (!item.notes.isNullOrBlank()) {
                Surface(
                    color = ClassicBlue50,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Catatan: ${item.notes}",
                        color = SlateText,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Penjual: ${item.sellerName}",
                    color = SlateText,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onEditNotes,
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, OutlineSoft),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = ClassicBlue500,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Catatan", color = ClassicBlue500, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onDelete,
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Hapus Wishlist",
                            tint = ErrorRed,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WishlistNotesDialog(
    itemName: String,
    initialNotes: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var notes by remember(initialNotes) { mutableStateOf(initialNotes) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Catatan Wishlist",
                fontWeight = FontWeight.Bold,
                color = InkDark,
                fontSize = 17.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = itemName, color = SlateText, fontSize = 12.sp)
                OutlinedTextField(
                    value = notes,
                    onValueChange = { if (it.length <= 200) notes = it },
                    placeholder = { Text("Tulis catatan singkat (opsional)...") },
                    supportingText = { Text("${notes.length}/200 karakter") },
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(notes.trim()) },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = ClassicBlue500),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isSubmitting,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, OutlineSoft)
            ) {
                Text("Batal", color = SlateText)
            }
        }
    )
}
