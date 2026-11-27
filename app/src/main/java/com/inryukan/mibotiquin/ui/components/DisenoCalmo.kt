package com.inryukan.mibotiquin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inryukan.mibotiquin.ui.theme.Decorative
import com.inryukan.mibotiquin.ui.theme.DecorativeDark
import com.inryukan.mibotiquin.ui.theme.GradientBottom
import com.inryukan.mibotiquin.ui.theme.GradientDarkBottom
import com.inryukan.mibotiquin.ui.theme.GradientDarkTop
import com.inryukan.mibotiquin.ui.theme.GradientTop

/** Soft gradient background with two subtle decorative blobs. */
@Composable
fun FondoCalmo(
    contenido: @Composable BoxScope.() -> Unit
) {
    val oscuro = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (oscuro) {
                        listOf(GradientDarkTop, GradientDarkBottom)
                    } else {
                        listOf(GradientTop, GradientBottom)
                    }
                )
            )
            .drawBehind {
                val color = if (oscuro) DecorativeDark else Decorative
                drawCircle(color = color.copy(alpha = 0.35f), radius = size.minDimension * 0.42f, center = androidx.compose.ui.geometry.Offset(size.width * 0.92f, -size.height * 0.06f))
                drawCircle(color = color.copy(alpha = 0.22f), radius = size.minDimension * 0.34f, center = androidx.compose.ui.geometry.Offset(-size.width * 0.1f, size.height * 0.72f))
            }
    ) {
        contenido()
    }
}

/** Prescription-shaped card: Rx stamp, dashed tear line and soft elevation. */
@Composable
fun TarjetaReceta(
    modifier: Modifier = Modifier,
    cabecera: @Composable () -> Unit,
    contenido: @Composable () -> Unit
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Box(Modifier.fillMaxWidth().padding(18.dp)) {
            androidx.compose.foundation.layout.Column {
                androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "℞",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.padding(8.dp))
                    cabecera()
                }
                LineaPunteada()
                contenido()
            }
        }
    }
}

@Composable
private fun LineaPunteada() {
    val color = MaterialTheme.colorScheme.outline
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .drawBehind {
                val y = size.height / 2
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(0f, y),
                    end = androidx.compose.ui.geometry.Offset(size.width, y),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                )
            }
    )
}

/** Soft primary button used across the app. */
@Composable
fun BotonCalmo(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp)
    ) {
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

/** Soft informational card for summaries and sections. */
@Composable
fun TarjetaSuave(
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(Modifier.fillMaxWidth().padding(18.dp)) { contenido() }
    }
}
