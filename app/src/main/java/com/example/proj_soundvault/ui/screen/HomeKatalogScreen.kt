package com.example.proj_soundvault.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proj_soundvault.data.model.AudioBrand
import com.example.proj_soundvault.data.model.ListingConstants
import com.example.proj_soundvault.data.model.ListingFilter
import com.example.proj_soundvault.data.model.ListingItem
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
import com.example.proj_soundvault.ui.theme.ClassicBlue400
import com.example.proj_soundvault.ui.theme.ClassicBlue50
import com.example.proj_soundvault.ui.theme.ClassicBlue500
import com.example.proj_soundvault.ui.theme.HeaderPillBorder
import com.example.proj_soundvault.ui.theme.HeaderPillDark
import com.example.proj_soundvault.ui.theme.IceBackground
import com.example.proj_soundvault.ui.theme.InkDark
import com.example.proj_soundvault.ui.theme.OutlineSoft
import com.example.proj_soundvault.ui.theme.SecondarySlate
import com.example.proj_soundvault.ui.theme.SlateText
import com.example.proj_soundvault.ui.theme.StatusAvailableBg
import com.example.proj_soundvault.ui.theme.StatusAvailableText
import com.example.proj_soundvault.ui.theme.StatusNeutralBg
import com.example.proj_soundvault.ui.theme.StatusNeutralText
import com.example.proj_soundvault.ui.theme.StatusPendingBg
import com.example.proj_soundvault.ui.theme.StatusPendingText
import com.example.proj_soundvault.ui.theme.SurfaceWhite
import com.example.proj_soundvault.ui.viewmodel.ListingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeCatalogScreen(
    listingViewModel: ListingViewModel,
    brands: List<AudioBrand>,
    userName: String = "",
    userRole: String = "",
    wishlistedItemIds: Set<Int> = emptySet(),
    onItemClick: (Int) -> Unit,
    onCreateClick: () -> Unit,
    onMyOffersClick: () -> Unit = {},
    onLogout: () -> Unit = {},
    onWishlistClick: (ListingItem) -> Unit = {},
    onTabSelected: (SoundVaultTab) -> Unit = { tab ->
        if (tab == SoundVaultTab.OFFERS) onMyOffersClick()
    }
) {
    val listings by listingViewModel.listings.collectAsState()
    val filterState by listingViewModel.filterState.collectAsState()
    val isLoading by listingViewModel.isLoading.collectAsState()
    val errorMessage by listingViewModel.errorMessage.collectAsState()
    val successMessage by listingViewModel.successMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        listingViewModel.loadListings()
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
                // 1. Classic Blue Hero Header (08B)
                ClassicBlueHeroHeader(bottomCornerRadius = 24.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SoundVault • Bursa Personal Audio",
                                color = ClassicBlue300,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Katalog Audio",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (userName.isNotBlank()) {
                                Text(
                                    text = buildString {
                                        append(userName)
                                        if (userRole.isNotBlank()) append(" • $userRole")
                                    },
                                    color = ClassicBlue200,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HeroCircleIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Pasang Listing Baru",
                                onClick = onCreateClick,
                                containerColor = ClassicBlue400,
                                borderColor = ClassicBlue300.copy(alpha = 0.4f)
                            )
                            HeroCircleIconButton(
                                icon = Icons.Rounded.Refresh,
                                contentDescription = "Muat Ulang",
                                onClick = { listingViewModel.loadListings() }
                            )
                            HeroCircleIconButton(
                                icon = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Logout",
                                onClick = { showLogoutDialog = true },
                                iconTint = Color(0xFFFCA5A5)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Search Pill Bar gelap transparan + tombol Multi-Filter (08B)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(HeaderPillDark)
                            .border(1.dp, HeaderPillBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = ClassicBlue300,
                            modifier = Modifier.size(19.dp)
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (filterState.search.isEmpty()) {
                                Text(
                                    text = "Cari \"Tangzu\", \"Moondrop\", \"1DD\"...",
                                    color = ClassicBlue200.copy(alpha = 0.78f),
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = filterState.search,
                                onValueChange = { listingViewModel.onSearchQueryChanged(it) },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                cursorBrush = SolidColor(ClassicBlue300),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (filterState.search.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "Hapus Pencarian",
                                tint = ClassicBlue200,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { listingViewModel.onSearchQueryChanged("") }
                            )
                        }
                        BadgedBox(
                            badge = {
                                val count = filterState.activeFilterCount()
                                if (count > 0) {
                                    Badge(
                                        containerColor = Color(0xFF3B82F6),
                                        contentColor = Color.White
                                    ) {
                                        Text(count.toString(), fontSize = 10.sp)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Multi-Filter Spesifikasi",
                                tint = ClassicBlue300,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { showFilterSheet = true }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Category Icon Strip di dalam header Classic Blue (08B)
                    val categoryItems = listOf(
                        null to "Semua",
                        "IEM" to "IEM",
                        "DAC_AMP" to "DAC/Amp",
                        "CABLE" to "Kabel",
                        "ACCESSORY" to "Aksesori"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categoryItems.forEach { (catKey, label) ->
                            val isSelected = filterState.category == catKey
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { listingViewModel.onCategorySelected(catKey) }
                                    .padding(vertical = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = categoryIcon(catKey),
                                    contentDescription = label,
                                    tint = if (isSelected) Color.White else ClassicBlue200.copy(alpha = 0.72f),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = label,
                                    color = if (isSelected) Color.White else ClassicBlue200.copy(alpha = 0.75f),
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                                Box(
                                    modifier = Modifier
                                        .width(26.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (isSelected) Color.White else Color.Transparent)
                                )
                            }
                        }
                    }
                }

                // 2. Main Catalog Grid Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when {
                        isLoading && listings.isEmpty() -> {
                            CircularProgressIndicator(
                                color = ClassicBlue500,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(bottom = 84.dp)
                            )
                        }

                        listings.isEmpty() -> {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .fillMaxWidth()
                                    .padding(start = 24.dp, end = 24.dp, bottom = 96.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Belum ada listing yang sesuai",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkDark,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Coba ubah kata kunci atau reset filter spesifikasi Anda.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateText,
                                    textAlign = TextAlign.Center
                                )
                                if (filterState.hasActiveFilters() || filterState.search.isNotBlank()) {
                                    Button(
                                        onClick = { listingViewModel.resetFilters() },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ClassicBlue500)
                                    ) {
                                        Text("Reset Semua Filter")
                                    }
                                }
                            }
                        }

                        else -> {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 14.dp,
                                    bottom = 118.dp
                                ),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                // Highlight Banner
                                item(span = { GridItemSpan(2) }) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(ClassicBlue500, Color(0xFF1D6BB0))
                                                )
                                            )
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = "✦ BURSA AUDIOPHILE TERPERCAYA",
                                                color = ClassicBlue300,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Nego Harga atau Beli Langsung",
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            color = Color.White,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.clickable(onClick = onCreateClick)
                                        ) {
                                            Text(
                                                text = "Jual Gear",
                                                color = ClassicBlue500,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }

                                // Section Heading
                                item(span = { GridItemSpan(2) }) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Katalog Terbaru",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkDark
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (filterState.hasActiveFilters()) {
                                                Text(
                                                    text = "Reset",
                                                    color = MaterialTheme.colorScheme.error,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.clickable { listingViewModel.resetFilters() }
                                                )
                                            }
                                            Text(
                                                text = "${listings.size} produk",
                                                color = ClassicBlue500,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                // 2-Column Product Cards
                                items(listings, key = { it.idItem }) { item ->
                                    ListingGridCard(
                                        item = item,
                                        isWishlisted = item.idItem in wishlistedItemIds,
                                        onClick = { onItemClick(item.idItem) },
                                        onWishlistClick = { onWishlistClick(item) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Floating Notch Navigation Bar (Aktif di Katalog)
            FloatingNotchBottomBar(
                selectedTab = SoundVaultTab.CATALOG,
                onTabSelected = onTabSelected,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    if (showFilterSheet) {
        MultiFilterBottomSheet(
            currentFilter = filterState,
            brands = brands,
            onDismiss = { showFilterSheet = false },
            onReset = {
                listingViewModel.resetFilters()
                showFilterSheet = false
            },
            onApply = { category, brandId, driver, connector, signature, condition ->
                listingViewModel.applyMultiFilter(
                    category = category,
                    brandId = brandId,
                    driverType = driver,
                    connectorType = connector,
                    soundSignature = signature,
                    itemCondition = condition
                )
                showFilterSheet = false
            }
        )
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
private fun ListingGridCard(
    item: ListingItem,
    isWishlisted: Boolean,
    onClick: () -> Unit,
    onWishlistClick: () -> Unit
) {
    val isSold = item.status.equals("SOLD", ignoreCase = true)
    val isNew = item.itemCondition.equals("NEW", ignoreCase = true)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Visual Header Kategori
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEAF2FA))
                    .padding(8.dp)
            ) {
                Surface(
                    color = if (isSold) StatusNeutralText else if (isNew) ClassicBlue500 else SecondarySlate,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = if (isSold) "SOLD" else item.itemCondition.uppercase(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .align(Alignment.TopEnd)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onWishlistClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isWishlisted) "Hapus dari Wishlist" else "Simpan Wishlist",
                        tint = if (isWishlisted) Color(0xFFDC2626) else SlateText,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Icon(
                    imageVector = categoryIcon(item.category),
                    contentDescription = item.formattedCategory(),
                    tint = ClassicBlue500.copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(38.dp)
                        .align(Alignment.Center)
                )
            }

            Text(
                text = "${item.brandName ?: "Merek #${item.brandId}"} • ${item.driverType}",
                color = ClassicBlue500,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = item.itemName,
                color = InkDark,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 17.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.formattedPrice(),
                    color = ClassicBlue500,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSold) StatusNeutralBg else Color.Transparent,
                    border = if (isSold) null else BorderStroke(1.dp, ClassicBlue500)
                ) {
                    Text(
                        text = if (isSold) "SOLD" else "NEGO",
                        color = if (isSold) StatusNeutralText else ClassicBlue500,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ListingStatusBadge(status: String) {
    val (bgColor, textColor) = when (status.uppercase()) {
        "AVAILABLE" -> StatusAvailableBg to StatusAvailableText
        "RESERVED" -> StatusPendingBg to StatusPendingText
        "SOLD" -> StatusNeutralBg to StatusNeutralText
        else -> StatusNeutralBg to StatusNeutralText
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = status.uppercase(),
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MultiFilterBottomSheet(
    currentFilter: ListingFilter,
    brands: List<AudioBrand>,
    onDismiss: () -> Unit,
    onReset: () -> Unit,
    onApply: (
        category: String?,
        brandId: Int?,
        driver: String?,
        connector: String?,
        signature: String?,
        condition: String?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedCategory by remember { mutableStateOf(currentFilter.category) }
    var selectedBrandId by remember { mutableStateOf(currentFilter.brandId) }
    var selectedDriver by remember { mutableStateOf(currentFilter.driverType) }
    var selectedConnector by remember { mutableStateOf(currentFilter.connectorType) }
    var selectedSignature by remember { mutableStateOf(currentFilter.soundSignature) }
    var selectedCondition by remember { mutableStateOf(currentFilter.itemCondition) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Multi-Filter Spesifikasi Audio",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = InkDark
            )

            // 1. Kategori
            FilterChipSection(
                label = "Kategori",
                options = ListingConstants.CATEGORIES.map {
                    it to when (it) {
                        "DAC_AMP" -> "DAC/Amp"
                        "CABLE" -> "Kabel"
                        "ACCESSORY" -> "Aksesori"
                        else -> it
                    }
                },
                selectedValue = selectedCategory,
                onSelect = { selectedCategory = it }
            )

            // 2. Merek Audio
            if (brands.isNotEmpty()) {
                Text(
                    text = "Merek Audio",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = SlateText
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedBrandId == null,
                        onClick = { selectedBrandId = null },
                        label = { Text("Semua") }
                    )
                    brands.forEach { brand ->
                        FilterChip(
                            selected = selectedBrandId == brand.idBrand,
                            onClick = {
                                selectedBrandId = if (selectedBrandId == brand.idBrand) null else brand.idBrand
                            },
                            label = { Text(brand.brandName) }
                        )
                    }
                }
            }

            // 3. Jenis Driver
            FilterChipSection(
                label = "Jenis Driver",
                options = ListingConstants.DRIVER_SUGGESTIONS.map { it to it },
                selectedValue = selectedDriver,
                onSelect = { selectedDriver = it }
            )

            // 4. Tipe Konektor
            FilterChipSection(
                label = "Tipe Konektor",
                options = ListingConstants.CONNECTOR_SUGGESTIONS.map { it to it },
                selectedValue = selectedConnector,
                onSelect = { selectedConnector = it }
            )

            // 5. Sound Signature
            FilterChipSection(
                label = "Sound Signature",
                options = ListingConstants.SIGNATURE_SUGGESTIONS.map { it to it },
                selectedValue = selectedSignature,
                onSelect = { selectedSignature = it }
            )

            // 6. Kondisi Barang (terpisah — Semua, Baru NEW, Bekas USED sesuai 13B & SRS)
            FilterChipSection(
                label = "Kondisi Barang",
                options = listOf("NEW" to "Baru (NEW)", "USED" to "Bekas (USED)"),
                selectedValue = selectedCondition,
                onSelect = { selectedCondition = it }
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReset,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OutlineSoft),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Reset", color = SlateText, fontWeight = FontWeight.Medium)
                }
                Button(
                    onClick = {
                        onApply(
                            selectedCategory,
                            selectedBrandId,
                            selectedDriver,
                            selectedConnector,
                            selectedSignature,
                            selectedCondition
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ClassicBlue500),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                ) {
                    Text("Terapkan Filter", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FilterChipSection(
    label: String,
    options: List<Pair<String, String>>,
    selectedValue: String?,
    onSelect: (String?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = SlateText
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedValue == null,
                onClick = { onSelect(null) },
                label = { Text("Semua") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ClassicBlue100,
                    selectedLabelColor = ClassicBlue500,
                    containerColor = ClassicBlue50
                )
            )
            options.forEach { (value, display) ->
                val selected = selectedValue == value
                FilterChip(
                    selected = selected,
                    onClick = { onSelect(if (selected) null else value) },
                    label = { Text(display) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ClassicBlue500,
                        selectedLabelColor = Color.White,
                        containerColor = ClassicBlue50
                    )
                )
            }
        }
    }
}
