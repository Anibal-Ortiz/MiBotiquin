package com.inryukan.mibotiquin.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter

@Composable
fun CajaBarcodeDisplay(
    codigoValor: String,
    formato: BarcodeFormat,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(codigoValor, formato) { generar(codigoValor, formato) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = "Código de barras $codigoValor",
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    } else {
        Text(
            text = "El valor no es representable en ${formato.name}",
            modifier = modifier.fillMaxWidth().padding(16.dp),
            textAlign = TextAlign.Center
        )
    }
}

private fun generar(valor: String, formato: BarcodeFormat): ImageBitmap? {
    if (valor.isBlank()) return null
    return runCatching {
        val ancho = 900
        val alto = 420
        val hints = mapOf(
            EncodeHintType.MARGIN to 6,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matriz = MultiFormatWriter().encode(valor, formato, ancho, alto, hints)
        val androidBitmap = android.graphics.Bitmap.createBitmap(
            ancho, alto, android.graphics.Bitmap.Config.ARGB_8888
        )
        for (y in 0 until alto) {
            for (x in 0 until ancho) {
                androidBitmap.setPixel(x, y, if (matriz[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
        androidBitmap.asImageBitmap()
    }.getOrNull()
}
