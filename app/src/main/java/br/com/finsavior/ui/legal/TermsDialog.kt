package br.com.finsavior.ui.legal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import br.com.finsavior.core.ui.components.GradientPrimaryButton
import br.com.finsavior.core.ui.theme.GlassBorder
import br.com.finsavior.core.ui.theme.PrimaryIndigo
import br.com.finsavior.core.ui.theme.SurfaceSlate
import br.com.finsavior.core.ui.theme.TextPrimary
import br.com.finsavior.core.ui.theme.TextSecondary
import br.com.finsavior.data.repository.TermsRepository

enum class LegalDocumentType {
    TERMS,
    PRIVACY
}

@Composable
fun TermsDialog(
    type: LegalDocumentType,
    termsRepository: TermsRepository,
    onDismiss: () -> Unit
) {
    var content by remember(type) { mutableStateOf("") }
    var loading by remember(type) { mutableStateOf(true) }

    LaunchedEffect(type) {
        loading = true
        content = try {
            if (type == LegalDocumentType.TERMS) {
                termsRepository.getTerms()
            } else {
                termsRepository.getPrivacyPolicy()
            }
        } catch (_: Exception) {
            "Não foi possível carregar o documento no momento. Tente novamente mais tarde."
        }
        loading = false
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = SurfaceSlate,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (type == LegalDocumentType.TERMS) {
                                Icons.Rounded.Description
                            } else {
                                Icons.Rounded.Shield
                            },
                            contentDescription = null,
                            tint = PrimaryIndigo
                        )
                        Text(
                            text = if (type == LegalDocumentType.TERMS) {
                                "Termos de Uso"
                            } else {
                                "Privacidade"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Fechar",
                            tint = TextSecondary
                        )
                    }
                }

                HorizontalDivider(color = GlassBorder)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            color = PrimaryIndigo,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        Text(
                            text = content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.verticalScroll(rememberScrollState())
                        )
                    }
                }

                HorizontalDivider(color = GlassBorder)

                Box(modifier = Modifier.padding(16.dp)) {
                    GradientPrimaryButton(text = "Entendi", onClick = onDismiss)
                }
            }
        }
    }
}
