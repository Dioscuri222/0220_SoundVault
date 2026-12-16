package com.example.proj_soundvault.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proj_soundvault.data.model.OfferConstants
import com.example.proj_soundvault.ui.components.ClassicBlueHeroHeader
import com.example.proj_soundvault.ui.components.HeroCircleIconButton
import com.example.proj_soundvault.ui.components.ModernConfirmDialog
import com.example.proj_soundvault.ui.components.categoryIcon
import com.example.proj_soundvault.ui.theme.CardBorder
import com.example.proj_soundvault.ui.theme.ClassicBlue100
import com.example.proj_soundvault.ui.theme.ClassicBlue400
import com.example.proj_soundvault.ui.theme.ClassicBlue500
import com.example.proj_soundvault.ui.theme.IceBackground
import com.example.proj_soundvault.ui.theme.InkDark
import com.example.proj_soundvault.ui.theme.MutedText
import com.example.proj_soundvault.ui.theme.SlateText
import com.example.proj_soundvault.ui.theme.SurfaceWhite
import com.example.proj_soundvault.ui.viewmodel.ListingViewModel
import com.example.proj_soundvault.ui.viewmodel.OfferViewModel

@Composable
fun ItemDetailScreen(
    itemId: Int,
    currentUserId: Int,
    currentUserRole: String,
    listingViewModel: ListingViewModel,
    offerViewModel: OfferViewModel? = null,
    isWishlisted: Boolean = false,
    onToggleWishlist: () -> Unit = {},
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onNavigateToMyOffers: () -> Unit = {}
) {
    val item by listingViewModel.selectedListing.collectAsState()
    val isLoading by listingViewModel.isLoading.collectAsState()
    val isSubmitting by listingViewModel.isSubmitting.collectAsState()
    val errorMessage by listingViewModel.errorMessage.collectAsState()
    val successMessage by listingViewModel.successMessage.collectAsState()

    val offerUiState = offerViewModel?.uiState?.collectAsState()?.value

    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showOfferSheet by remember { mutableStateOf(false) }
    var initialOfferType by remember { mutableStateOf(OfferConstants.TYPE_NEGO) }

    LaunchedEffect(itemId) {
        listingViewModel.loadListingDetail(itemId)
        offerViewModel?.loadPendingOutgoingItemIds()
    }

    LaunchedEffect(errorMessage, successMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            listingViewModel.clearMessages()
        }
        successMessage?.let {
            snackbarHostState.showSnackbar(it)
            listingViewModel.clearMessages()
        }
    }

    LaunchedEffect(offerUiState?.errorMessage, offerUiState?.successMessage) {
        offerUiState?.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            offerViewModel?.clearMessages()
        }
        offerUiState?.successMessage?.let {
            val result = snackbarHostState.showSnackbar(
                message = it,
                actionLabel = "Lihat Penawaran"
            )
            offerViewModel?.clearMessages()
            if (result == SnackbarResult.ActionPerformed) {
                onNavigateToMyOffers()
            }
        }
    }

    val isAdmin = currentUserRole.equals("ADMIN", ignoreCase = true)
    val isOwnerOrAdmin = item != null && (item!!.sellerId == currentUserId || isAdmin)
    val isSold = item?.status.equals("SOLD", ignoreCase = true)
    val canMakeOffer = item != null &&
            item!!.status.equals("AVAILABLE", ignoreCase = true) &&
            item!!.sellerId != currentUserId &&
            !isAdmin
    val hasPendingOffer = item != null &&
            offerUiState?.pendingOutgoingItemIds?.contains(item!!.idItem) == true

    Scaffold(
        containerColor = IceBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (canMakeOffer) {
                Surface(
                    color = SurfaceWhite,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    if (hasPendingOffer) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {},
                                enabled = false,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp)
                            ) {
                                Text("Menunggu Konfirmasi", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                            Button(
                                onClick = onNavigateToMyOffers,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ClassicBlue500,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Lihat Tawaran", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    initialOfferType = OfferConstants.TYPE_NEGO
                                    showOfferSheet = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.5.dp, ClassicBlue500),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Tawar Harga", color = ClassicBlue500, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    initialOfferType = OfferConstants.TYPE_DIRECT_BUY
                                    showOfferSheet = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ClassicBlue500,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Beli Langsung", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when {
                isLoading && item == null -> {
                    CircularProgressIndicator(
                        color = ClassicBlue500,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                item == null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Detail produk tidak ditemukan", color = InkDark, fontWeight = FontWeight.SemiBold)
                        OutlinedButton(onClick = { listingViewModel.loadListingDetail(itemId) }) {
                            Text("Coba Lagi")
                        }
                    }
                }

                else -> {
                    val listing = item!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // 1. Classic Blue Hero Showcase (09B)
                        ClassicBlueHeroHeader(bottomCornerRadius = 28.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HeroCircleIconButton(
                                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Kembali",
                                    onClick = onNavigateBack
                                )
                                Text(
                                    text = "Detail Produk Audio",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    HeroCircleIconButton(
                                        icon = if (isWishlisted) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = if (isWishlisted) "Hapus dari Wishlist" else "Simpan ke Wishlist",
                                        onClick = onToggleWishlist,
                                        iconTint = if (isWishlisted) Color(0xFFFCA5A5) else Color.White
                                    )
                                    if (isOwnerOrAdmin) {
                                        HeroCircleIconButton(
                                            icon = Icons.Rounded.Edit,
                                            contentDescription = "Edit Listing",
                                            onClick = { onEditClick(itemId) },
                                            enabled = !isSold && !isSubmitting
                                        )
                                        HeroCircleIconButton(
                                            icon = Icons.Rounded.Delete,
                                            contentDescription = "Hapus Listing",
                                            onClick = { showDeleteDialog = true },
                                            iconTint = Color(0xFFFCA5A5),
                                            enabled = !isSubmitting
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = categoryIcon(listing.category),
                                    contentDescription = listing.formattedCategory(),
                                    tint = Color.White.copy(alpha = 0.92f),
                                    modifier = Modifier.size(56.dp)
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ListingStatusBadge(status = listing.status)
                                    Surface(
                                        color = ClassicBlue400,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = listing.formattedCondition().uppercase(),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 2. Detail Content Sheet
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = (listing.brandName ?: "Merek #${listing.brandId}").uppercase(),
                                    color = ClassicBlue500,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = listing.itemName,
                                    color = InkDark,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = listing.formattedPrice(),
                                    color = ClassicBlue500,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            // Grid 2x2 Spesifikasi Teknis Audio (09B)
                            Text(
                                text = "Spesifikasi Teknis Audio",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SpecGridTile(
                                    label = "Jenis Driver",
                                    value = listing.driverType,
                                    modifier = Modifier.weight(1f)
                                )
                                SpecGridTile(
                                    label = "Tipe Konektor",
                                    value = listing.connectorType,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SpecGridTile(
                                    label = "Sound Signature",
                                    value = listing.soundSignature,
                                    modifier = Modifier.weight(1f)
                                )
                                SpecGridTile(
                                    label = "Kategori",
                                    value = listing.formattedCategory(),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Deskripsi & Kelengkapan
                            Surface(
                                color = SurfaceWhite,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Deskripsi & Kelengkapan",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkDark
                                    )
                                    Text(
                                        text = listing.description?.takeIf { it.isNotBlank() }
                                            ?: "Tidak ada catatan tambahan dari penjual.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SlateText
                                    )
                                }
                            }

                            // Kartu Penjual ber-avatar inisial (09B)
                            val sellerName = listing.sellerName ?: "User #${listing.sellerId}"
                            val initials = sellerName
                                .split(" ")
                                .filter { it.isNotBlank() }
                                .take(2)
                                .joinToString("") { it.first().uppercase() }
                                .ifBlank { "SV" }

                            Surface(
                                color = SurfaceWhite,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(ClassicBlue100),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = initials,
                                            color = ClassicBlue500,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = sellerName,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkDark
                                        )
                                        Text(
                                            text = buildString {
                                                append("Penjual SoundVault")
                                                if (!listing.sellerPhone.isNullOrBlank()) {
                                                    append(" • ${listing.sellerPhone}")
                                                }
                                            },
                                            fontSize = 12.sp,
                                            color = SlateText
                                        )
                                    }
                                }
                            }

                            if (isSold) {
                                Surface(
                                    color = SurfaceWhite,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Barang ini sudah terjual (SOLD) dan tidak dapat diubah atau ditawar.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateText,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // BottomSheet Pengajuan Penawaran (UI-07 V2)
    val currentListing = item
    if (showOfferSheet && currentListing != null && offerViewModel != null) {
        OfferBottomSheet(
            listing = currentListing,
            initialOfferType = initialOfferType,
            isSubmitting = offerUiState?.isSubmitting == true,
            onDismiss = { showOfferSheet = false },
            onSubmit = { offerType, offeredPrice ->
                offerViewModel.submitOffer(
                    itemId = currentListing.idItem,
                    offerType = offerType,
                    offeredPrice = offeredPrice,
                    onSuccess = { showOfferSheet = false }
                )
            }
        )
    }

    // Dialog Konfirmasi Hapus V2 (REQ-21 & NFR-6)
    if (showDeleteDialog) {
        ModernConfirmDialog(
            title = "Hapus Listing Audio?",
            message = "Apakah Anda yakin ingin menghapus produk ini? Tindakan ini tidak dapat dibatalkan.",
            confirmText = "Hapus",
            dismissText = "Batal",
            icon = Icons.Rounded.Delete,
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                listingViewModel.deleteListing(
                    id = itemId,
                    onSuccess = onNavigateBack
                )
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun SpecGridTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = SurfaceWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                color = MutedText
            )
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = InkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
