package com.example.proj_soundvault.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.proj_soundvault.data.model.ListingItem
import com.example.proj_soundvault.data.model.OfferConstants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferBottomSheet(
    listing: ListingItem,
    initialOfferType: String = OfferConstants.TYPE_NEGO,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (offerType: String, offeredPrice: Double?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedType by remember(initialOfferType) { mutableStateOf(initialOfferType) }
    var negoPriceInput by remember(listing.idItem) { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Ajukan Penawaran",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Ringkasan produk yang ditawar
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = listing.brandName ?: "Merek #${listing.brandId}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = listing.itemName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Harga Listing: ${listing.formattedPrice()}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Pilihan tipe penawaran: NEGO vs DIRECT_BUY
            Text(
                text = "Metode Pengajuan",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedType == OfferConstants.TYPE_NEGO,
                    onClick = {
                        selectedType = OfferConstants.TYPE_NEGO
                        localError = null
                    },
                    label = { Text("Nego Harga") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedType == OfferConstants.TYPE_DIRECT_BUY,
                    onClick = {
                        selectedType = OfferConstants.TYPE_DIRECT_BUY
                        localError = null
                    },
                    label = { Text("Beli Langsung") },
                    modifier = Modifier.weight(1f)
                )
            }

            if (selectedType == OfferConstants.TYPE_NEGO) {
                OutlinedTextField(
                    value = negoPriceInput,
                    onValueChange = { input ->
                        negoPriceInput = input.filter { it.isDigit() }
                        localError = null
                    },
                    label = { Text("Nominal Harga Tawaran (Rp)") },
                    placeholder = { Text("Contoh: 180000") },
                    prefix = { Text("Rp ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = localError != null,
                    supportingText = {
                        if (localError != null) {
                            Text(localError!!, color = MaterialTheme.colorScheme.error)
                        } else {
                            Text("Masukkan nominal tawaran lebih dari Rp 0.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            } else {
                OutlinedTextField(
                    value = listing.formattedPrice(),
                    onValueChange = {},
                    label = { Text("Nominal Beli Langsung (Terkunci)") },
                    readOnly = true,
                    enabled = false,
                    singleLine = true,
                    supportingText = {
                        Text("Nominal otomatis dikunci sesuai harga listing penjual.")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Batal")
                }

                Button(
                    onClick = {
                        if (selectedType == OfferConstants.TYPE_DIRECT_BUY) {
                            onSubmit(OfferConstants.TYPE_DIRECT_BUY, listing.priceAsDouble())
                        } else {
                            val parsed = negoPriceInput.toDoubleOrNull()
                            if (parsed == null || parsed <= 0.0) {
                                localError = "Nominal tawaran harus lebih dari 0"
                            } else {
                                onSubmit(OfferConstants.TYPE_NEGO, parsed)
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = if (selectedType == OfferConstants.TYPE_DIRECT_BUY) {
                                "Kirim Beli Langsung"
                            } else {
                                "Kirim Penawaran"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
