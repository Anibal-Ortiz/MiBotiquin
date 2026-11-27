package com.inryukan.mibotiquin.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun CampoTexto(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    tipo: KeyboardType = KeyboardType.Text,
    unaLinea: Boolean = true
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        modifier = modifier.fillMaxWidth(),
        singleLine = unaLinea,
        maxLines = if (unaLinea) 1 else 4,
        keyboardOptions = KeyboardOptions(keyboardType = tipo)
    )
}

/** Ruled, writable line used inside the prescription sheet. */
@Composable
fun CampoHoja(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    tipo: KeyboardType = KeyboardType.Text,
    unaLinea: Boolean = true
) {
    val colorLinea = MaterialTheme.colorScheme.outline
    val colorTexto = MaterialTheme.colorScheme.onSurface
    Column(modifier.fillMaxWidth()) {
        Text(
            etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        BasicTextField(
            value = valor,
            onValueChange = onCambio,
            singleLine = unaLinea,
            maxLines = if (unaLinea) 1 else 4,
            keyboardOptions = KeyboardOptions(keyboardType = tipo),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colorTexto),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .drawBehind {
                    val y = size.height - 1.dp.toPx()
                    drawLine(
                        color = colorLinea,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                },
            decorationBox = { inner ->
                Box {
                    if (valor.isEmpty()) {
                        Text(
                            "Escribe aquí…",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                            )
                        )
                    }
                    inner()
                }
            }
        )
    }
}
