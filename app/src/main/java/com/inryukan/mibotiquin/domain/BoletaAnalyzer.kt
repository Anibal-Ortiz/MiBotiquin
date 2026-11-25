package com.inryukan.mibotiquin.domain

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.android.gms.tasks.Tasks
import com.google.zxing.BarcodeFormat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.inryukan.mibotiquin.data.seed.BioequivalenteSeedRepository
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class ModoAnalisis { BOLETA, ENVASE }

data class BarcodeDetectado(
    val valor: String,
    val formato: BarcodeFormat,
    val formatoNombre: String
)

data class MedicamentoSugerido(
    val nombreComercial: String,
    val principioActivo: String,
    val dosisPresentacion: String,
    val esBioequivalente: Boolean,
    val evidencia: String
)

data class BoletaAnalysisResult(
    val rutaImagen: String,
    val codigos: List<BarcodeDetectado>,
    val fechas: List<String>,
    val montos: List<String>,
    val farmaciaSugerida: String?,
    val medicamentoSugerido: MedicamentoSugerido?,
    val lineasEvidencia: List<String>,
    val modo: ModoAnalisis = ModoAnalisis.BOLETA
)

/** Offline analysis of a boleta or a medicine box: bundled ML Kit models only. */
class BoletaAnalyzer(private val context: Context) {

    private val semilla by lazy { BioequivalenteSeedRepository(context) }

    suspend fun analizar(
        uri: Uri,
        modo: ModoAnalisis = ModoAnalisis.BOLETA
    ): BoletaAnalysisResult = withContext(Dispatchers.IO) {
        val bitmap = decodificar(uri, MAX_DIMENSION)
        val directorio = File(context.filesDir, "boletas").apply { mkdirs() }
        val prefijo = if (modo == ModoAnalisis.ENVASE) "envase" else "boleta"
        val archivo = File(directorio, "${prefijo}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(archivo).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
        }

        val image = InputImage.fromBitmap(bitmap, 0)
        val scanner = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
                .build()
        )
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        val codigosJob: Deferred<List<BarcodeDetectado>> = async {
            Tasks.await(scanner.process(image)).mapNotNull { barcode ->
                val valor = barcode.rawValue?.trim()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val formato = aFormatoZxing(barcode.format)
                BarcodeDetectado(valor, formato, formato.name)
            }.sortedWith(
                compareBy<BarcodeDetectado> { barcode ->
                    when (barcode.formato) {
                        BarcodeFormat.CODE_128 -> 0
                        BarcodeFormat.EAN_13 -> 1
                        else -> 2
                    }
                }.thenBy { it.valor }
            ).distinctBy { it.valor }
        }
        val textoJob: Deferred<String> = async {
            Tasks.await(recognizer.process(image)).text.orEmpty()
        }

        val codigos = codigosJob.await()
        val texto = textoJob.await()
        scanner.close()
        recognizer.close()

        BoletaAnalysisResult(
            rutaImagen = archivo.absolutePath,
            codigos = codigos,
            fechas = RegexBoleta.fechas(texto).take(20),
            montos = RegexBoleta.montos(texto).take(20),
            farmaciaSugerida = if (modo == ModoAnalisis.BOLETA) buscarFarmacia(texto) else null,
            medicamentoSugerido = sugerirMedicamento(texto),
            lineasEvidencia = texto.lines()
                .map { it.trim() }
                .filter { it.length in 4..90 }
                .take(12),
            modo = modo
        )
    }

    private fun sugerirMedicamento(texto: String): MedicamentoSugerido? {
        val coincidencia = semilla.buscarEnTexto(texto).firstOrNull()
        val principioDetectado = NormalizadorTexto.primerPrincipioEnTexto(
            texto,
            semilla.todos.map { it.principioActivo }.distinct()
        )
        val dosis = NormalizadorTexto.extraerDosis(texto)
        val presentacion = NormalizadorTexto.extraerPresentacion(texto)
        val dosisFinal = listOfNotNull(dosis, presentacion).joinToString(" · ")

        if (coincidencia == null && principioDetectado == null && dosisFinal.isBlank()) return null

        return MedicamentoSugerido(
            nombreComercial = coincidencia?.marcaComercial.orEmpty(),
            principioActivo = coincidencia?.principioActivo ?: principioDetectado.orEmpty(),
            dosisPresentacion = dosisFinal.ifBlank { coincidencia?.presentacion.orEmpty() },
            esBioequivalente = coincidencia?.bioequivalente ?: false,
            evidencia = buscarEvidencia(texto, coincidencia?.marcaComercial, principioDetectado)
        )
    }

    private fun buscarEvidencia(
        texto: String,
        marca: String?,
        principio: String?
    ): String {
        val sinEvidencia = "Sin línea de evidencia legible"
        val terminos = listOfNotNull(marca, principio)
            .flatMap { NormalizadorTexto.normalizar(it).split(Regex("[^a-z0-9]+")) }
            .filter { it.length >= 4 }
            .distinct()
        if (terminos.isEmpty()) return sinEvidencia
        return texto.lines()
            .map { it.trim() }
            .firstOrNull { linea ->
                val normalizada = NormalizadorTexto.normalizar(linea)
                terminos.any { normalizada.contains(it) }
            }
            ?.take(100)
            ?: sinEvidencia
    }

    private fun decodificar(uri: Uri, maxDimension: Int): Bitmap {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

        val mayorLado = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
        val sample = maxOf(1, mayoria(mayorLado, maxDimension))
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: error("No se pudo abrir la imagen seleccionada")
    }

    private fun mayoria(valor: Int, maximo: Int): Int {
        var resultado = 1
        while (valor / (resultado * 2) >= maximo) resultado *= 2
        return resultado
    }

    private fun buscarFarmacia(texto: String): String? = texto.lines()
        .map { it.trim() }
        .firstOrNull { linea ->
            linea.length in 4..60 && listOf("FARMACIA", "BOTICA", "DROGUERIA", "FARMA").any {
                linea.contains(it, ignoreCase = true)
            }
        }

    private fun aFormatoZxing(formato: Int): BarcodeFormat = when (formato) {
        Barcode.FORMAT_CODE_128 -> BarcodeFormat.CODE_128
        Barcode.FORMAT_CODE_39 -> BarcodeFormat.CODE_39
        Barcode.FORMAT_CODE_93 -> BarcodeFormat.CODE_93
        Barcode.FORMAT_CODABAR -> BarcodeFormat.CODABAR
        Barcode.FORMAT_EAN_13 -> BarcodeFormat.EAN_13
        Barcode.FORMAT_EAN_8 -> BarcodeFormat.EAN_8
        Barcode.FORMAT_UPC_A -> BarcodeFormat.UPC_A
        Barcode.FORMAT_UPC_E -> BarcodeFormat.UPC_E
        Barcode.FORMAT_ITF -> BarcodeFormat.ITF
        Barcode.FORMAT_QR_CODE -> BarcodeFormat.QR_CODE
        Barcode.FORMAT_PDF417 -> BarcodeFormat.PDF_417
        Barcode.FORMAT_DATA_MATRIX -> BarcodeFormat.DATA_MATRIX
        Barcode.FORMAT_AZTEC -> BarcodeFormat.AZTEC
        // ML Kit can read other symbologies; CODE_128 is the safe printable fallback.
        else -> BarcodeFormat.CODE_128
    }

    private companion object {
        const val MAX_DIMENSION = 1600
    }
}
