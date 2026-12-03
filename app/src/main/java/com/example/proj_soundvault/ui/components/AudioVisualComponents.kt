package com.example.proj_soundvault.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.proj_soundvault.ui.theme.ClassicBlue400
import com.example.proj_soundvault.ui.theme.ClassicBlue500
import com.example.proj_soundvault.ui.theme.ClassicBlue600
import com.example.proj_soundvault.ui.theme.ClassicBlue700
import com.example.proj_soundvault.ui.theme.ErrorRed
import com.example.proj_soundvault.ui.theme.ErrorSoftBg
import com.example.proj_soundvault.ui.theme.HeaderPillDark
import com.example.proj_soundvault.ui.theme.InkDark
import com.example.proj_soundvault.ui.theme.OutlineSoft
import com.example.proj_soundvault.ui.theme.SlateText
import com.example.proj_soundvault.ui.theme.SurfaceWhite

val ClassicBlueHeroGradient = Brush.verticalGradient(
    colors = listOf(ClassicBlue500, ClassicBlue600)
)

val ClassicBlueDeepGradient = Brush.verticalGradient(
    colors = listOf(ClassicBlue500, ClassicBlue700)
)

val ClassicBlueButtonGradient = Brush.horizontalGradient(
    colors = listOf(ClassicBlue500, ClassicBlue400)
)

fun categoryIcon(category: String?): ImageVector = when (category?.uppercase()) {
    "IEM" -> Icons.Rounded.Headphones
    "DAC_AMP" -> Icons.Rounded.GraphicEq
    "CABLE" -> Icons.Rounded.Cable
    "ACCESSORY" -> Icons.Rounded.Inventory2
    else -> Icons.Rounded.Headphones
}

@Composable
fun ClassicBlueHeroHeader(
    modifier: Modifier = Modifier,
    bottomCornerRadius: Dp = 24.dp,
    deepGradient: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = bottomCornerRadius, bottomEnd = bottomCornerRadius))
            .background(if (deepGradient) ClassicBlueDeepGradient else ClassicBlueHeroGradient)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        content = content
    )
}

@Composable
fun HeroCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = HeaderPillDark,
    iconTint: Color = Color.White,
    borderColor: Color? = null,
    enabled: Boolean = true
) {
    val baseModifier = modifier
        .size(38.dp)
        .clip(CircleShape)
        .background(containerColor.copy(alpha = if (enabled) 1f else 0.5f))
        .then(
            if (borderColor != null) Modifier.border(1.dp, borderColor, CircleShape) else Modifier
        )
        .clickable(enabled = enabled, onClick = onClick)

    Box(modifier = baseModifier, contentAlignment = Alignment.Center) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint.copy(alpha = if (enabled) 1f else 0.5f),
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
fun ModernConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String = "Batal",
    icon: ImageVector,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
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
                        .background(if (isDestructive) ErrorSoftBg else Color(0xFFEAF2FA)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isDestructive) ErrorRed else ClassicBlue500,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
            }
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateText
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) ErrorRed else ClassicBlue500,
                    contentColor = Color.White
                )
            ) {
                Text(confirmText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft)
            ) {
                Text(dismissText, color = SlateText, fontWeight = FontWeight.Medium)
            }
        }
    )
}

/**
 * VisualTransformation pemisah ribuan otomatis format Rupiah (contoh: "3750000" -> "3.750.000").
 * State mentah tetap digit murni sehingga aman dikirim sebagai DECIMAL(12, 2) sesuai SRS REQ-23.
 */
class RupiahThousandVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val formatted = buildString {
            val len = raw.length
            for (i in raw.indices) {
                append(raw[i])
                val remaining = len - 1 - i
                if (remaining > 0 && remaining % 3 == 0) {
                    append('.')
                }
            }
        }

        val origToTrans = IntArray(raw.length + 1)
        val transToOrig = IntArray(formatted.length + 1)
        var origIdx = 0
        for (transIdx in formatted.indices) {
            transToOrig[transIdx] = origIdx
            if (formatted[transIdx] != '.') {
                origToTrans[origIdx] = transIdx
                origIdx++
            }
        }
        origToTrans[raw.length] = formatted.length
        transToOrig[formatted.length] = raw.length

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return origToTrans[offset.coerceIn(0, raw.length)]
            }

            override fun transformedToOriginal(offset: Int): Int {
                return transToOrig[offset.coerceIn(0, formatted.length)]
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
