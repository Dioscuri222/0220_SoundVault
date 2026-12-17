package com.example.proj_soundvault.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proj_soundvault.data.model.ListingItem
import com.example.proj_soundvault.data.model.OfferConstants
import com.example.proj_soundvault.ui.components.RupiahThousandVisualTransformation
import com.example.proj_soundvault.ui.components.categoryIcon
import com.example.proj_soundvault.ui.theme.CardBorder
import com.example.proj_soundvault.ui.theme.ClassicBlue100
import com.example.proj_soundvault.ui.theme.ClassicBlue50
import com.example.proj_soundvault.ui.theme.ClassicBlue500
import com.example.proj_soundvault.ui.theme.InkDark
import com.example.proj_soundvault.ui.theme.MutedText
import com.example.proj_soundvault.ui.theme.OutlineMedium
import com.example.proj_soundvault.ui.theme.OutlineSoft
import com.example.proj_soundvault.ui.theme.SlateText
import com.example.proj_soundvault.ui.theme.SurfaceWhite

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
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Ajukan Penawaran",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = InkDark
            )

            // Ringkasan produk ber-ikon mini (10B)
            Surface(
                color = ClassicBlue50,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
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
                            imageVector = categoryIcon(listing.category),
                            contentDescription = null,
                            tint = ClassicBlue500,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${(listing.brandName ?: "Merek #${listing.brandId}").uppercase()} • ${listing.itemCondition.uppercase()}",
                            color = ClassicBlue500,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = listing.itemName,
                            color = InkDark,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Listing: ${listing.formattedPrice()}",
                            color = ClassicBlue500,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Segmented Pill Switcher (10B): Nego Harga vs Beli Langsung
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEAF2FA))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val isNego = selectedType == OfferConstants.TYPE_NEGO
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isNego) ClassicBlue500 else Color.Transparent)
                        .clickable {
                            selectedType = OfferConstants.TYPE_NEGO
                            localError = null
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nego Harga",
                        color = if (isNego) Color.White else SlateText,
                        fontSize = 12.sp,
                        fontWeight = if (isNego) FontWeight.Bold else FontWeight.Medium
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (!isNego) ClassicBlue500 else Color.Transparent)
                        .clickable {
                            selectedType = OfferConstants.TYPE_DIRECT_BUY
                            localError = null
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Beli Langsung",
                        color = if (!isNego) Color.White else SlateText,
                        fontSize = 12.sp,
                        fontWeight = if (!isNego) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }

            val offerFieldColors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = InkDark,
                unfocusedTextColor = InkDark,
                disabledTextColor = ClassicBlue500,
                focusedBorderColor = ClassicBlue500,
                unfocusedBorderColor = OutlineMedium,
                disabledBorderColor = OutlineSoft,
                focusedLabelColor = ClassicBlue500,
                unfocusedLabelColor = MutedText,
                disabledLabelColor = MutedText,
                focusedPlaceholderColor = MutedText,
                unfocusedPlaceholderColor = MutedText,
                focusedSupportingTextColor = MutedText,
                unfocusedSupportingTextColor = MutedText,
                disabledSupportingTextColor = MutedText,
                cursorColor = ClassicBlue500
            )

            if (selectedType == OfferConstants.TYPE_NEGO) {
                val rupiahVisualTransformation = remember { RupiahThousandVisualTransformation() }
                OutlinedTextField(
                    value = negoPriceInput,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }.trimStart('0').take(10)
                        negoPriceInput = digits
                        localError = null
                    },
                    label = { Text("NOMINAL HARGA TAWARAN") },
                    placeholder = { Text("Contoh: 250.000") },
                    prefix = {
                        Text(
                            text = "Rp ",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ClassicBlue500
                        )
                    },
                    textStyle = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkDark
                    ),
                    visualTransformation = rupiahVisualTransformation,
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
                    colors = offerFieldColors,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
            } else {
                OutlinedTextField(
                    value = listing.formattedPrice(),
                    onValueChange = {},
                    label = { Text("NOMINAL BELI LANGSUNG (TERKUNCI)") },
                    textStyle = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = ClassicBlue500,
                        textAlign = TextAlign.Center
                    ),
                    readOnly = true,
                    enabled = false,
                    singleLine = true,
                    supportingText = {
                        Text("Nominal otomatis dikunci sesuai harga listing penjual.")
                    },
                    colors = offerFieldColors,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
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
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, OutlineSoft),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(50.dp)
                ) {
                    Text("Batal", color = SlateText, fontWeight = FontWeight.Medium)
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
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ClassicBlue500,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1.5f)
                        .heightIn(min = 50.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = if (selectedType == OfferConstants.TYPE_DIRECT_BUY) {
                                "Kirim Beli Langsung"
                            } else {
                                "Kirim Penawaran Sekarang"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
