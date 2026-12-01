package com.example.proj_soundvault.ui.screen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.proj_soundvault.data.model.OfferConstants
import com.example.proj_soundvault.data.model.TransactionOffer
import com.example.proj_soundvault.ui.viewmodel.OfferViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyOffersScreen(
    offerViewModel: OfferViewModel,
    onNavigateBack: () -> Unit,
    onOfferAccepted: () -> Unit = {}
) {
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

    val selectedTabIndex = if (uiState.activeTab == OfferConstants.TAB_OUTGOING) 0 else 1

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Penawaran Saya", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { offerViewModel.loadOffers() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tab Penawaran Keluar (Pembeli) & Penawaran Masuk (Penjual)
            TabRow(selectedTabIndex = selectedTabIndex) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { offerViewModel.onTabSelected(OfferConstants.TAB_OUTGOING) },
                    text = { Text("Penawaran Keluar", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { offerViewModel.onTabSelected(OfferConstants.TAB_INCOMING) },
                    text = { Text("Penawaran Masuk", fontWeight = FontWeight.SemiBold) }
                )
            }

            // Kolom pencarian dengan debounce 300 ms
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { offerViewModel.onSearchQueryChanged(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                placeholder = { Text("Cari nama produk atau merek...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { offerViewModel.onSearchQueryChanged("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus Pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Chip filter status penawaran
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedStatus == null,
                    onClick = { offerViewModel.onStatusSelected(null) },
                    label = { Text("Semua") }
                )
                OfferConstants.STATUSES.forEach { status ->
                    FilterChip(
                        selected = uiState.selectedStatus == status,
                        onClick = {
                            val next = if (uiState.selectedStatus == status) null else status
                            offerViewModel.onStatusSelected(next)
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
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isLoading && uiState.offers.isEmpty() -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }

                    uiState.offers.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (uiState.activeTab == OfferConstants.TAB_OUTGOING) {
                                    "Belum ada penawaran keluar."
                                } else {
                                    "Belum ada penawaran masuk."
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Ubah filter status atau ajukan penawaran dari halaman detail produk.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.offers, key = { it.idOffer }) { offer ->
                                OfferItemCard(
                                    offer = offer,
                                    isIncoming = uiState.activeTab == OfferConstants.TAB_INCOMING,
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
                                            snackbarHostState.showSnackbar(
                                                "Fitur cetak kwitansi PDF untuk transaksi #${offer.idOffer} akan diaktifkan pada Week 14."
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog Konfirmasi Pembatalan Penawaran oleh Pembeli (REQ-30)
    pendingCancelOffer?.let { offer ->
        AlertDialog(
            onDismissRequest = { pendingCancelOffer = null },
            title = { Text("Batalkan Penawaran?") },
            text = {
                Text(
                    "Yakin ingin membatalkan penawaran sebesar ${offer.formattedOfferedPrice()} untuk \"${offer.itemName ?: "Produk #${offer.itemId}"}\"?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = offer.idOffer
                        pendingCancelOffer = null
                        offerViewModel.cancelOffer(id)
                    }
                ) {
                    Text("Ya, Batalkan", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancelOffer = null }) {
                    Text("Tidak")
                }
            }
        )
    }

    // Dialog Konfirmasi Terima / Tolak Penawaran oleh Penjual (REQ-28 & REQ-29)
    pendingRespondAction?.let { (offer, action) ->
        val isAccept = action == OfferConstants.STATUS_ACCEPTED
        AlertDialog(
            onDismissRequest = { pendingRespondAction = null },
            title = {
                Text(if (isAccept) "Terima Penawaran?" else "Tolak Penawaran?")
            },
            text = {
                Text(
                    if (isAccept) {
                        "Menerima tawaran ${offer.formattedOfferedPrice()} dari ${offer.buyerName ?: "Pembeli"} akan mengubah status produk menjadi SOLD dan menolak otomatis seluruh tawaran PENDING lainnya."
                    } else {
                        "Yakin ingin menolak tawaran ${offer.formattedOfferedPrice()} dari ${offer.buyerName ?: "Pembeli"}?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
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
                    colors = if (isAccept) {
                        ButtonDefaults.buttonColors()
                    } else {
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    }
                ) {
                    Text(if (isAccept) "Ya, Terima" else "Ya, Tolak", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRespondAction = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun OfferItemCard(
    offer: TransactionOffer,
    isIncoming: Boolean,
    isSubmitting: Boolean,
    onCancelClick: () -> Unit,
    onAcceptClick: () -> Unit,
    onRejectClick: () -> Unit,
    onPrintReceiptClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = offer.brandName ?: "Merek Audio",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                OfferStatusBadge(status = offer.status)
            }

            Text(
                text = offer.itemName ?: "Produk #${offer.itemId}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tawaran (${offer.formattedOfferType()})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = offer.formattedOfferedPrice(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                if (!offer.listingPrice.isNullOrBlank()) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Harga Listing",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = offer.formattedListingPrice(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            HorizontalDivider()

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
                    if (!counterpartPhone.isNullOrBlank()) {
                        append(" ($counterpartPhone)")
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Tombol aksi sesuai peran & status
            when {
                !isIncoming && offer.status.equals(OfferConstants.STATUS_PENDING, ignoreCase = true) -> {
                    OutlinedButton(
                        onClick = onCancelClick,
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Batalkan Penawaran", fontWeight = FontWeight.SemiBold)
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
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Tolak", fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onAcceptClick,
                            enabled = !isSubmitting,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Terima", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                offer.status.equals(OfferConstants.STATUS_ACCEPTED, ignoreCase = true) -> {
                    FilledTonalButton(
                        onClick = onPrintReceiptClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            Icons.Default.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cetak Kwitansi (Week 14)", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun OfferStatusBadge(status: String) {
    val (bgColor, textColor, label) = when (status.uppercase()) {
        OfferConstants.STATUS_PENDING -> Triple(Color(0xFFFFF3CD), Color(0xFF856404), "Menunggu")
        OfferConstants.STATUS_ACCEPTED -> Triple(Color(0xFFD1E7DD), Color(0xFF0F5132), "Disetujui")
        OfferConstants.STATUS_REJECTED -> Triple(Color(0xFFF8D7DA), Color(0xFF842029), "Ditolak")
        OfferConstants.STATUS_CANCELLED -> Triple(Color(0xFFE2E3E5), Color(0xFF41464B), "Dibatalkan")
        OfferConstants.STATUS_COMPLETED -> Triple(Color(0xFFCFE2FF), Color(0xFF084298), "Selesai")
        else -> Triple(Color(0xFFE2E3E5), Color(0xFF41464B), status)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
