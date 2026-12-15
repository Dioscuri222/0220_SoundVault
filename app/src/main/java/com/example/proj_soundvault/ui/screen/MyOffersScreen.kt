package com.example.proj_soundvault.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proj_soundvault.data.local.ReceiptFileManager
import com.example.proj_soundvault.data.model.OfferConstants
import com.example.proj_soundvault.data.model.TransactionOffer
import com.example.proj_soundvault.ui.components.ClassicBlueHeroHeader
import com.example.proj_soundvault.ui.components.FloatingNotchBottomBar
import com.example.proj_soundvault.ui.components.HeroCircleIconButton
import com.example.proj_soundvault.ui.components.ModernConfirmDialog
import com.example.proj_soundvault.ui.components.SoundVaultTab
import com.example.proj_soundvault.ui.theme.CardBorder
import com.example.proj_soundvault.ui.theme.ClassicBlue100
import com.example.proj_soundvault.ui.theme.ClassicBlue200
import com.example.proj_soundvault.ui.theme.ClassicBlue300
import com.example.proj_soundvault.ui.theme.ClassicBlue50
import com.example.proj_soundvault.ui.theme.ClassicBlue500
import com.example.proj_soundvault.ui.theme.ClassicBlue700
import com.example.proj_soundvault.ui.theme.ErrorRed
import com.example.proj_soundvault.ui.theme.HeaderPillBorder
import com.example.proj_soundvault.ui.theme.HeaderPillDark
import com.example.proj_soundvault.ui.theme.IceBackground
import com.example.proj_soundvault.ui.theme.InkDark
import com.example.proj_soundvault.ui.theme.MutedText
import com.example.proj_soundvault.ui.theme.SlateText
import com.example.proj_soundvault.ui.theme.StatusAcceptedBg
import com.example.proj_soundvault.ui.theme.StatusAcceptedStrip
import com.example.proj_soundvault.ui.theme.StatusAcceptedText
import com.example.proj_soundvault.ui.theme.StatusCompletedBg
import com.example.proj_soundvault.ui.theme.StatusCompletedText
import com.example.proj_soundvault.ui.theme.StatusNeutralBg
import com.example.proj_soundvault.ui.theme.StatusNeutralText
import com.example.proj_soundvault.ui.theme.StatusPendingBg
import com.example.proj_soundvault.ui.theme.StatusPendingStrip
import com.example.proj_soundvault.ui.theme.StatusPendingText
import com.example.proj_soundvault.ui.theme.StatusRejectedBg
import com.example.proj_soundvault.ui.theme.StatusRejectedText
import com.example.proj_soundvault.ui.theme.SurfaceWhite
import com.example.proj_soundvault.ui.viewmodel.OfferViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MyOffersScreen(
    offerViewModel: OfferViewModel,
    onNavigateBack: () -> Unit,
    onOfferAccepted: () -> Unit = {},
    onOpenReceipts: () -> Unit = {},
    onTabSelected: (SoundVaultTab) -> Unit = { tab ->
        if (tab == SoundVaultTab.CATALOG) onNavigateBack()
    }
) {
    val context = LocalContext.current
    val receiptManager = remember(context) { ReceiptFileManager(context) }
    val uiState by offerViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var pendingCancelOffer by remember { mutableStateOf<TransactionOffer?>(null) }
    var pendingRespondAction by remember { mutableStateOf<Pair<TransactionOffer, String>?>(null) }

    LaunchedEffect(Unit) {
        offerViewModel.loadOffers()
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            offerViewModel.clearMessages()
        }
        uiState.successMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            offerViewModel.clearMessages()
        }
    }

    val isOutgoing = uiState.activeTab == OfferConstants.TAB_OUTGOING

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
                // 1. Classic Blue Header + Segmented Pill Tab + Search Pill (11B)
                ClassicBlueHeroHeader(bottomCornerRadius = 24.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Penawaran Saya",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HeroCircleIconButton(
                                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                contentDescription = "Riwayat Kwitansi",
                                onClick = onOpenReceipts
                            )
                            HeroCircleIconButton(
                                icon = Icons.Rounded.Refresh,
                                contentDescription = "Muat Ulang",
                                onClick = { offerViewModel.loadOffers() }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Segmented Pill Tab (Penawaran Keluar | Penawaran Masuk)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(HeaderPillDark)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isOutgoing) Color.White else Color.Transparent)
                                .clickable { offerViewModel.onTabSelected(OfferConstants.TAB_OUTGOING) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Penawaran Keluar",
                                color = if (isOutgoing) ClassicBlue500 else ClassicBlue200,
                                fontSize = 12.sp,
                                fontWeight = if (isOutgoing) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (!isOutgoing) Color.White else Color.Transparent)
                                .clickable { offerViewModel.onTabSelected(OfferConstants.TAB_INCOMING) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Penawaran Masuk",
                                color = if (!isOutgoing) ClassicBlue500 else ClassicBlue200,
                                fontSize = 12.sp,
                                fontWeight = if (!isOutgoing) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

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
                                    text = "Cari nama produk atau merek...",
                                    color = ClassicBlue200.copy(alpha = 0.78f),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = uiState.searchQuery,
                                onValueChange = { offerViewModel.onSearchQueryChanged(it) },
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
                                    .clickable { offerViewModel.onSearchQueryChanged("") }
                            )
                        }
                    }
                }

                // 2. Status Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedStatus == null,
                        onClick = { offerViewModel.onStatusSelected(null) },
                        label = { Text("Semua") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ClassicBlue500,
                            selectedLabelColor = Color.White,
                            containerColor = SurfaceWhite
                        )
                    )
                    OfferConstants.STATUSES.forEach { status ->
                        val selected = uiState.selectedStatus == status
                        FilterChip(
                            selected = selected,
                            onClick = {
                                offerViewModel.onStatusSelected(if (selected) null else status)
                            },
                            label = {
                                Text(
                                    when (status) {
                                        OfferConstants.STATUS_PENDING -> "Menunggu"
                                        OfferConstants.STATUS_ACCEPTED -> "Disetujui"
                                        OfferConstants.STATUS_REJECTED -> "Ditolak"
                                        OfferConstants.STATUS_CANCELLED -> "Dibatalkan"
                                        OfferConstants.STATUS_COMPLETED -> "Selesai"
                                        else -> status
                                    }
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ClassicBlue500,
                                selectedLabelColor = Color.White,
                                containerColor = SurfaceWhite
                            )
                        )
                    }
                }

                // 3. Offers List
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when {
                        uiState.isLoading && uiState.offers.isEmpty() -> {
                            CircularProgressIndicator(
                                color = ClassicBlue500,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(bottom = 84.dp)
                            )
                        }

                        uiState.offers.isEmpty() -> {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .fillMaxWidth()
                                    .padding(start = 24.dp, end = 24.dp, bottom = 96.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isOutgoing) "Belum ada penawaran keluar." else "Belum ada penawaran masuk.",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkDark,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Ubah filter status atau ajukan penawaran dari halaman detail produk.",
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
                                    top = 2.dp,
                                    bottom = 118.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(uiState.offers, key = { it.idOffer }) { offer ->
                                    OfferItemCardV2(
                                        offer = offer,
                                        isIncoming = !isOutgoing,
                                        isSubmitting = uiState.isSubmitting,
                                        onCancelClick = { pendingCancelOffer = offer },
                                        onAcceptClick = {
                                            pendingRespondAction = offer to OfferConstants.STATUS_ACCEPTED
                                        },
                                        onRejectClick = {
                                            pendingRespondAction = offer to OfferConstants.STATUS_REJECTED
                                        },
                                        onPrintReceiptClick = {
                                            coroutineScope.launch {
                                                val result = withContext(Dispatchers.IO) {
                                                    receiptManager.exportReceipt(offer)
                                                }
                                                result.onSuccess { exported ->
                                                    if (offer.status.equals(OfferConstants.STATUS_ACCEPTED, ignoreCase = true)) {
                                                        offerViewModel.completeOffer(offer.idOffer)
                                                    }
                                                    val action = snackbarHostState.showSnackbar(
                                                        message = "Kwitansi tersimpan: ${exported.fileName}",
                                                        actionLabel = "Lihat"
                                                    )
                                                    if (action == SnackbarResult.ActionPerformed) {
                                                        onOpenReceipts()
                                                    }
                                                }.onFailure { err ->
                                                    snackbarHostState.showSnackbar(
                                                        err.message ?: "Gagal menyimpan kwitansi PDF"
                                                    )
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Floating Notch Navigation Bar (Aktif di Penawaran)
            FloatingNotchBottomBar(
                selectedTab = SoundVaultTab.OFFERS,
                onTabSelected = onTabSelected,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    // Dialog Konfirmasi Batalkan Penawaran (REQ-30)
    pendingCancelOffer?.let { offer ->
        ModernConfirmDialog(
            title = "Batalkan Penawaran?",
            message = "Yakin ingin membatalkan penawaran sebesar ${offer.formattedOfferedPrice()} untuk \"${offer.itemName ?: "Produk #${offer.itemId}"}\"?",
            confirmText = "Ya, Batalkan",
            dismissText = "Tidak",
            icon = Icons.Rounded.Cancel,
            isDestructive = true,
            onConfirm = {
                val id = offer.idOffer
                pendingCancelOffer = null
                offerViewModel.cancelOffer(id)
            },
            onDismiss = { pendingCancelOffer = null }
        )
    }

    // Dialog Konfirmasi Terima / Tolak Penawaran (REQ-28 & REQ-29)
    pendingRespondAction?.let { (offer, action) ->
        val isAccept = action == OfferConstants.STATUS_ACCEPTED
        ModernConfirmDialog(
            title = if (isAccept) "Terima Penawaran?" else "Tolak Penawaran?",
            message = if (isAccept) {
                "Menerima tawaran ${offer.formattedOfferedPrice()} dari ${offer.buyerName ?: "Pembeli"} akan mengubah status produk menjadi SOLD dan menolak otomatis seluruh tawaran PENDING lainnya."
            } else {
                "Yakin ingin menolak tawaran ${offer.formattedOfferedPrice()} dari ${offer.buyerName ?: "Pembeli"}?"
            },
            confirmText = if (isAccept) "Ya, Terima" else "Ya, Tolak",
            dismissText = "Batal",
            icon = if (isAccept) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
            isDestructive = !isAccept,
            onConfirm = {
                val id = offer.idOffer
                pendingRespondAction = null
                offerViewModel.respondOffer(
                    offerId = id,
                    action = action,
                    onSuccess = {
                        if (isAccept) onOfferAccepted()
                    }
                )
            },
            onDismiss = { pendingRespondAction = null }
        )
    }
}

@Composable
private fun OfferItemCardV2(
    offer: TransactionOffer,
    isIncoming: Boolean,
    isSubmitting: Boolean,
    onCancelClick: () -> Unit,
    onAcceptClick: () -> Unit,
    onRejectClick: () -> Unit,
    onPrintReceiptClick: () -> Unit
) {
    val accentStripColor = when (offer.status.uppercase()) {
        OfferConstants.STATUS_PENDING -> StatusPendingStrip
        OfferConstants.STATUS_ACCEPTED -> StatusAcceptedStrip
        OfferConstants.STATUS_REJECTED -> ErrorRed
        OfferConstants.STATUS_COMPLETED -> ClassicBlue500
        else -> StatusNeutralText
    }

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
                .height(IntrinsicSize.Min)
        ) {
            // Strip warna status di sisi kiri kartu (11B)
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accentStripColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${(offer.brandName ?: "AUDIO").uppercase()} • ${offer.formattedOfferType().uppercase()}",
                        color = ClassicBlue500,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    OfferStatusBadgeV2(status = offer.status)
                }

                Text(
                    text = offer.itemName ?: "Produk #${offer.itemId}",
                    color = InkDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                // Kotak perbandingan Harga Tawaran vs Harga Listing (11B)
                Surface(
                    color = ClassicBlue50,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tawaran: ${offer.formattedOfferedPrice()}",
                            color = ClassicBlue500,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (!offer.listingPrice.isNullOrBlank()) {
                            Text(
                                text = "Listing: ${offer.formattedListingPrice()}",
                                color = MutedText,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                val counterpartLabel = if (isIncoming) "Pembeli" else "Penjual"
                val counterpartName = if (isIncoming) {
                    offer.buyerName ?: "User #${offer.buyerId}"
                } else {
                    offer.sellerName ?: "User #${offer.sellerId ?: "-"}"
                }
                val counterpartPhone = if (isIncoming) offer.buyerPhone else offer.sellerPhone

                Text(
                    text = buildString {
                        append("$counterpartLabel: $counterpartName")
                        if (!counterpartPhone.isNullOrBlank()) append(" ($counterpartPhone)")
                    },
                    fontSize = 12.sp,
                    color = SlateText
                )

                // Tombol aksi sesuai peran & status
                when {
                    !isIncoming && offer.status.equals(OfferConstants.STATUS_PENDING, ignoreCase = true) -> {
                        OutlinedButton(
                            onClick = onCancelClick,
                            enabled = !isSubmitting,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, ErrorRed),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                        ) {
                            Text("Batalkan Penawaran", fontWeight = FontWeight.Bold)
                        }
                    }

                    isIncoming && offer.status.equals(OfferConstants.STATUS_PENDING, ignoreCase = true) -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRejectClick,
                                enabled = !isSubmitting,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.2.dp, ErrorRed),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                            ) {
                                Text("Tolak", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = onAcceptClick,
                                enabled = !isSubmitting,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ClassicBlue500)
                            ) {
                                Text("Terima", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    offer.status.equals(OfferConstants.STATUS_ACCEPTED, ignoreCase = true) -> {
                        FilledTonalButton(
                            onClick = onPrintReceiptClick,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = ClassicBlue100,
                                contentColor = ClassicBlue700
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cetak Kwitansi (Week 14)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfferStatusBadgeV2(status: String) {
    val (bgColor, textColor, label) = when (status.uppercase()) {
        OfferConstants.STATUS_PENDING -> Triple(StatusPendingBg, StatusPendingText, "Menunggu")
        OfferConstants.STATUS_ACCEPTED -> Triple(StatusAcceptedBg, StatusAcceptedText, "Disetujui")
        OfferConstants.STATUS_REJECTED -> Triple(StatusRejectedBg, StatusRejectedText, "Ditolak")
        OfferConstants.STATUS_CANCELLED -> Triple(StatusNeutralBg, StatusNeutralText, "Dibatalkan")
        OfferConstants.STATUS_COMPLETED -> Triple(StatusCompletedBg, StatusCompletedText, "Selesai")
        else -> Triple(StatusNeutralBg, StatusNeutralText, status)
    }

    Surface(color = bgColor, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
