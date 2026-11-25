package com.inryukan.mibotiquin.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.core.graphics.createBitmap
import android.graphics.BitmapFactory
import java.io.File

@Composable
fun ZoomableBoletaImage(ruta: String?, modifier: Modifier = Modifier) {
    val bitmap = remember(ruta) {
        if (ruta == null) return@remember null
        val archivo = File(ruta)
        if (!archivo.exists()) return@remember null
        val opciones = BitmapFactory.Options().apply { inSampleSize = 2 }
        BitmapFactory.decodeFile(ruta, opciones)?.asImageBitmap()
    }

    var escala by remember { mutableFloatStateOf(1f) }
    var desplazamientoX by remember { mutableFloatStateOf(0f) }
    var desplazamientoY by remember { mutableFloatStateOf(0f) }

    Box(modifier = modifier.fillMaxSize()) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Foto original de la boleta",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = escala,
                        scaleY = escala,
                        translationX = desplazamientoX,
                        translationY = desplazamientoY
                    )
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            escala = (escala * zoom).coerceIn(1f, 6f)
                            val limiteX = size.width * (escala - 1f) / 2f
                            val limiteY = size.height * (escala - 1f) / 2f
                            desplazamientoX = (desplazamientoX + pan.x).coerceIn(-limiteX, limiteX)
                            desplazamientoY = (desplazamientoY + pan.y).coerceIn(-limiteY, limiteY)
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                escala = 1f
                                desplazamientoX = 0f
                                desplazamientoY = 0f
                            }
                        )
                    }
            )
        } else {
            Text(
                text = "No hay foto de boleta adjunta a este retiro",
                modifier = Modifier.align(Alignment.Center),
                textAlign = TextAlign.Center
            )
        }
    }
}
