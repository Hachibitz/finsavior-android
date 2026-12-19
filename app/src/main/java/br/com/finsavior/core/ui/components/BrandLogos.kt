package br.com.finsavior.core.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.finsavior.R
import br.com.finsavior.core.ui.theme.AccentViolet
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextPrimary

@Composable
fun FinSaviorLogo(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Image(
        painter = painterResource(id = R.drawable.finsavior_logo),
        contentDescription = "FinSavior Logo",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun SaviIcon(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    Image(
        painter = painterResource(id = R.drawable.savi_logo),
        contentDescription = "Savi AI",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

/**
 * Avatar circular do usuário com borda em gradiente Indigo -> Violeta.
 * Suporta foto em base64 vinda do backend (com ou sem prefixo data:image/...).
 * Caso não exista foto ou falhe o decode, mostra as iniciais do usuário.
 */
@Composable
fun ProfileAvatar(
    name: String,
    base64Picture: String?,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    onClick: (() -> Unit)? = null
) {
    val bitmap = remember(base64Picture) {
        if (base64Picture.isNullOrBlank()) null
        else try {
            val clean = base64Picture.substringAfter("base64,", base64Picture)
            val bytes = Base64.decode(clean, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    val initials = remember(name) {
        name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "U" }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(PrimaryIndigo, AccentViolet)))
            .padding(2.dp)
            .clip(CircleShape)
            .background(SurfaceSlate)
            .border(1.dp, Color.Transparent, CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                color = TextPrimary
            )
        }
    }
}
