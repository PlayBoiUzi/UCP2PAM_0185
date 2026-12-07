package com.example.ucp2pam_0185.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ucp2pam_0185.ui.theme.StatusAvailableBg
import com.example.ucp2pam_0185.ui.theme.StatusAvailableText
import com.example.ucp2pam_0185.ui.theme.StatusSoldBg
import com.example.ucp2pam_0185.ui.theme.StatusSoldText
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp ${formatter.format(amount)}"
}

fun livestockEmoji(jenis: String): String {
    val lower = jenis.lowercase()
    return when {
        "sapi" in lower -> "🐄"
        "kambing" in lower -> "🐐"
        "domba" in lower || "biri" in lower -> "🐑"
        "ayam" in lower -> "🐓"
        "bebek" in lower || "itik" in lower -> "🦆"
        "kerbau" in lower -> "🐃"
        "kuda" in lower -> "🐎"
        "kelinci" in lower -> "🐇"
        else -> "🐾"
    }
}

@Composable
fun LivestockAvatar(
    jenis: String,
    size: Dp = 52.dp,
    fontSize: TextUnit = 24.sp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = livestockEmoji(jenis),
            fontSize = fontSize
        )
    }
}

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val isAvailable = status.equals("tersedia", ignoreCase = true)
    val bgColor = if (isAvailable) StatusAvailableBg else StatusSoldBg
    val textColor = if (isAvailable) StatusAvailableText else StatusSoldText
    val label = if (isAvailable) "Tersedia" else "Terjual"

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}
