package com.example.proj_soundvault.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proj_soundvault.data.model.AudioBrand
import com.example.proj_soundvault.data.model.ListingConstants
import com.example.proj_soundvault.ui.components.ClassicBlueHeroHeader
import com.example.proj_soundvault.ui.components.HeroCircleIconButton
import com.example.proj_soundvault.ui.components.RupiahThousandVisualTransformation
import com.example.proj_soundvault.ui.theme.CardBorder
import com.example.proj_soundvault.ui.theme.ClassicBlue100
import com.example.proj_soundvault.ui.theme.ClassicBlue500
import com.example.proj_soundvault.ui.theme.IceBackground
import com.example.proj_soundvault.ui.theme.InkDark
import com.example.proj_soundvault.ui.theme.SlateText
import com.example.proj_soundvault.ui.theme.SurfaceWhite
import com.example.proj_soundvault.ui.viewmodel.ListingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditListingScreen(
    editItemId: Int? = null,
    brands: List<AudioBrand>,
    listingViewModel: ListingViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = editItemId != null
    val selectedListing by listingViewModel.selectedListing.collectAsState()
    val isSubmitting by listingViewModel.isSubmitting.collectAsState()
    val errorMessage by listingViewModel.errorMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    var selectedBrandId by remember { mutableStateOf<Int?>(null) }
    var itemName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("IEM") }
    var driverType by remember { mutableStateOf("") }
    var connectorType by remember { mutableStateOf("") }
    var soundSignature by remember { mutableStateOf("") }
    var itemCondition by remember { mutableStateOf("USED") }
    var priceText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    var brandExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(editItemId) {
        if (editItemId != null && selectedListing?.idItem != editItemId) {
            listingViewModel.loadListingDetail(editItemId)
        }
    }

    LaunchedEffect(selectedListing, isEditMode) {
        if (isEditMode && selectedListing != null && selectedListing?.idItem == editItemId) {
            val data = selectedListing!!
            selectedBrandId = data.brandId
            itemName = data.itemName
            category = data.category
            driverType = data.driverType
            connectorType = data.connectorType
            soundSignature = data.soundSignature
            itemCondition = data.itemCondition
            priceText = data.priceAsDouble().toLong().toString()
            description = data.description ?: ""
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            listingViewModel.clearMessages()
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
            // Classic Blue Form Header (12B)
            ClassicBlueHeroHeader(bottomCornerRadius = 22.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HeroCircleIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        onClick = onNavigateBack
                    )
                    Text(
                        text = if (isEditMode) "Edit Listing Audio" else "Pasang Listing Audio",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                validationError?.let { msg ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Kartu Form Utama
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Dropdown Merek Audio
                        val currentBrandLabel = brands.find { it.idBrand == selectedBrandId }?.let {
                            "${it.brandName} (${it.countryOrigin})"
                        } ?: "Pilih Merek Audio"

                        ExposedDropdownMenuBox(
                            expanded = brandExpanded,
                            onExpandedChange = { brandExpanded = !brandExpanded }
                        ) {
                            OutlinedTextField(
                                value = currentBrandLabel,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Merek Audio *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = brandExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = brandExpanded,
                                onDismissRequest = { brandExpanded = false }
                            ) {
                                brands.forEach { brand ->
                                    DropdownMenuItem(
                                        text = { Text("${brand.brandName} (${brand.countryOrigin})") },
                                        onClick = {
                                            selectedBrandId = brand.idBrand
                                            brandExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = itemName,
                            onValueChange = { itemName = it },
                            label = { Text("Nama Seri / Model Produk *") },
                            placeholder = { Text("Contoh: Tangzu Xuan NV") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // Kategori Chips (12B)
                        Text(
                            text = "Kategori *",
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
                            ListingConstants.CATEGORIES.forEach { cat ->
                                val selected = category == cat
                                FilterChip(
                                    selected = selected,
                                    onClick = { category = cat },
                                    label = {
                                        Text(
                                            when (cat) {
                                                "DAC_AMP" -> "DAC/Amp"
                                                "CABLE" -> "Kabel"
                                                "ACCESSORY" -> "Aksesori"
                                                else -> cat
                                            }
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ClassicBlue500,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        // Kondisi Barang Chips (NEW / USED)
                        Text(
                            text = "Kondisi Barang *",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = SlateText
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ListingConstants.CONDITIONS.forEach { cond ->
                                val selected = itemCondition == cond
                                FilterChip(
                                    selected = selected,
                                    onClick = { itemCondition = cond },
                                    label = { Text(if (cond == "NEW") "Baru (NEW)" else "Bekas (USED)") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ClassicBlue100,
                                        selectedLabelColor = ClassicBlue500
                                    )
                                )
                            }
                        }

                        // Driver & Konektor sejajar (12B)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = driverType,
                                onValueChange = { driverType = it },
                                label = { Text("Jenis Driver *") },
                                placeholder = { Text("1DD / Hybrid") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = connectorType,
                                onValueChange = { connectorType = it },
                                label = { Text("Konektor *") },
                                placeholder = { Text("2-Pin / MMCX") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = soundSignature,
                            onValueChange = { soundSignature = it },
                            label = { Text("Sound Signature *") },
                            placeholder = { Text("Contoh: Harman, Warm, Neutral, V-Shaped") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        val rupiahVisualTransformation = remember { RupiahThousandVisualTransformation() }
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { input ->
                                priceText = input.filter { it.isDigit() }.trimStart('0').take(10)
                            },
                            label = { Text("Harga (IDR) *") },
                            placeholder = { Text("Contoh: 290.000") },
                            prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = ClassicBlue500) },
                            visualTransformation = rupiahVisualTransformation,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Deskripsi & Kelengkapan (Opsional)") },
                            placeholder = { Text("Kelengkapan box, kabel, eartips, dan kondisi fisik...") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 96.dp),
                            maxLines = 5
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        val parsedPrice = priceText.toDoubleOrNull() ?: 0.0
                        if (selectedBrandId == null ||
                            itemName.isBlank() ||
                            driverType.isBlank() ||
                            connectorType.isBlank() ||
                            soundSignature.isBlank() ||
                            parsedPrice <= 0.0
                        ) {
                            validationError = "Input formulir tidak valid. Pastikan seluruh kolom wajib terisi dan harga > 0."
                            return@Button
                        }

                        validationError = null
                        if (isEditMode && editItemId != null) {
                            listingViewModel.updateListing(
                                id = editItemId,
                                brandId = selectedBrandId!!,
                                itemName = itemName,
                                category = category,
                                driverType = driverType,
                                connectorType = connectorType,
                                soundSignature = soundSignature,
                                itemCondition = itemCondition,
                                price = parsedPrice,
                                description = description,
                                onSuccess = onNavigateBack
                            )
                        } else {
                            listingViewModel.createListing(
                                brandId = selectedBrandId!!,
                                itemName = itemName,
                                category = category,
                                driverType = driverType,
                                connectorType = connectorType,
                                soundSignature = soundSignature,
                                itemCondition = itemCondition,
                                price = parsedPrice,
                                description = description,
                                onSuccess = onNavigateBack
                            )
                        }
                    },
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ClassicBlue500,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = if (isEditMode) "Simpan Perubahan" else "Simpan Listing",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}
