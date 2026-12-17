package com.example.proj_soundvault.ui.screen

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proj_soundvault.data.local.ReceiptFile
import com.example.proj_soundvault.data.local.ReceiptFileManager
import com.example.proj_soundvault.ui.components.ClassicBlueHeroHeader
import com.example.proj_soundvault.ui.components.HeroCircleIconButton
import com.example.proj_soundvault.ui.components.ModernConfirmDialog
import com.example.proj_soundvault.ui.theme.CardBorder
import com.example.proj_soundvault.ui.theme.ClassicBlue100
import com.example.proj_soundvault.ui.theme.ClassicBlue200
import com.example.proj_soundvault.ui.theme.ClassicBlue500
import com.example.proj_soundvault.ui.theme.ErrorRed
import com.example.proj_soundvault.ui.theme.IceBackground
import com.example.proj_soundvault.ui.theme.InkDark
import com.example.proj_soundvault.ui.theme.OutlineSoft
import com.example.proj_soundvault.ui.theme.SlateText
import com.example.proj_soundvault.ui.theme.SurfaceWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReceiptHistoryScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val fileManager = remember(context) { ReceiptFileManager(context) }
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var receipts by remember { mutableStateOf<List<ReceiptFile>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var previewTarget by remember { mutableStateOf<Pair<ReceiptFile, Bitmap?>?>(null) }
    var deletingTarget by remember { mutableStateOf<ReceiptFile?>(null) }

    fun reload() {
        coroutineScope.launch {
            isLoading = true
            receipts = withContext(Dispatchers.IO) { fileManager.listReceipts() }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { reload() }

    Scaffold(
        containerColor = IceBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            ClassicBlueHeroHeader(bottomCornerRadius = 24.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        HeroCircleIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            onClick = onNavigateBack
                        )
                        Column {
                            Text(
                                text = "Riwayat Kwitansi Lokal",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${receipts.size} berkas PDF tersimpan",
                                color = ClassicBlue200,
                                fontSize = 12.sp
                            )
                        }
                    }
                    HeroCircleIconButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = "Muat Ulang",
                        onClick = { reload() }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(
                            color = ClassicBlue500,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    receipts.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Belum ada kwitansi tersimpan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkDark,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Tekan tombol Cetak Kwitansi PDF pada transaksi berstatus Disetujui di halaman Penawaran Saya.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(receipts, key = { it.file.absolutePath }) { receipt ->
                                ReceiptFileCard(
                                    receipt = receipt,
                                    onPreview = {
                                        coroutineScope.launch {
                                            val bmp = withContext(Dispatchers.IO) {
                                                fileManager.renderPdfPreview(receipt.file)
                                            }
                                            if (bmp != null) {
                                                previewTarget = receipt to bmp
                                            } else {
                                                snackbarHostState.showSnackbar("Gagal membuka pratinjau PDF")
                                            }
                                        }
                                    },
                                    onDelete = { deletingTarget = receipt }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    previewTarget?.let { (receipt, bitmap) ->
        AlertDialog(
            onDismissRequest = { previewTarget = null },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = receipt.fileName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (bitmap != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CardBorder),
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 420.dp)
                        ) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Pratinjau Kwitansi PDF",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Text(
                        text = "Lokasi: ${receipt.file.parentFile?.name}/${receipt.fileName}",
                        fontSize = 11.sp,
                        color = SlateText,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { previewTarget = null },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ClassicBlue500,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Tutup", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    deletingTarget?.let { target ->
        ModernConfirmDialog(
            title = "Hapus Kwitansi Lokal",
            message = "Hapus berkas \"${target.fileName}\" dari perangkat Anda?",
            confirmText = "Hapus",
            dismissText = "Batal",
            icon = Icons.Rounded.Delete,
            isDestructive = true,
            onConfirm = {
                deletingTarget = null
                coroutineScope.launch {
                    val deleted = withContext(Dispatchers.IO) { fileManager.deleteReceipt(target.file) }
                    if (deleted) {
                        reload()
                        snackbarHostState.showSnackbar("Berkas kwitansi dihapus")
                    } else {
                        snackbarHostState.showSnackbar("Gagal menghapus berkas")
                    }
                }
            },
            onDismiss = { deletingTarget = null }
        )
    }
}

@Composable
private fun ReceiptFileCard(
    receipt: ReceiptFile,
    onPreview: () -> Unit,
    onDelete: () -> Unit
) {
    val dateLabel = remember(receipt.lastModified) {
        SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()).format(Date(receipt.lastModified))
    }
    val sizeKb = ((receipt.sizeBytes + 1023L) / 1024L).coerceAtLeast(1L)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPreview),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ClassicBlue100),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                    contentDescription = null,
                    tint = ClassicBlue500,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = receipt.fileName,
                    color = InkDark,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$dateLabel • ${sizeKb} KB",
                    color = SlateText,
                    fontSize = 11.sp
                )
            }

            OutlinedButton(
                onClick = onPreview,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, OutlineSoft),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Text("Lihat", color = ClassicBlue500, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Hapus Kwitansi",
                    tint = ErrorRed,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
