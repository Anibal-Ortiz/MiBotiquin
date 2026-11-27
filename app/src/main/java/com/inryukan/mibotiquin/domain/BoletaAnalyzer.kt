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
import com.inryukan.mibotiquin.data.predictor.MedicamentoPredictorRepository
import com.inryukan.mibotiquin.data.predictor.SugerenciaPredictor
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
    val dosisPresentacion: String,
    val evidencia: String
)

data class BoletaAnalysisResult(
    val rutaImagen: String,
    val codigos: List<BarcodeDetectado>,
    val fechas: List<String>,
    val fechaEmision: String? = null,
    val farmaciaSugerida: String?,
    val medicamentoSugerido: MedicamentoSugerido?,
    val medicamentosDetectados: List<SugerenciaPredictor> = emptyList(),
    /** Fecha de próximo despacho de cada medicamento detectado, en el mismo orden. */
    val fechasPorMedicamento: List<String> = emptyList(),
    val lineasEvidencia: List<String>,
    val modo: ModoAnalisis = ModoAnalisis.BOLETA
)

/** Offline analysis of a boleta or a medicine box: bundled ML Kit models only. */
class BoletaAnalyzer(private val context: Context) {

    private val predictor by lazy { MedicamentoPredictorRepository(context) }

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

        val detectados = predictor.sugerirVariosDesdeTexto(texto)
        val lineas = texto.lines().map { it.trim() }
        val fechasGenerales = RegexBoleta.fechas(texto)
        val fechasDespacho = lineas
            .filter {
                it.contains("PROX", ignoreCase = true) ||
                    it.contains("DESPACHO", ignoreCase = true) ||
                    it.contains("ESPACHO", ignoreCase = true)
            }
            .flatMap { RegexBoleta.fechas(it) }
        val fechas = (if (fechasDespacho.isNotEmpty()) fechasDespacho else fechasGenerales)
            .distinct()
            .take(20)
        val fechasPorMedicamento = detectados.map { sugerencia ->
            val nombre = NormalizadorTexto.normalizar(sugerencia.nombre)
            val indice = lineas.indexOfFirst { NormalizadorTexto.normalizar(it).contains(nombre) }
            if (indice < 0) {
                ""
            } else {
                (indice + 1 until minOf(indice + 5, lineas.size))
                    .firstNotNullOfOrNull { posicion ->
                        val linea = lineas[posicion]
                        if (linea.contains("PROX", ignoreCase = true) ||
                            linea.contains("DESPACHO", ignoreCase = true) ||
                            linea.contains("ESPACHO", ignoreCase = true)
                        ) RegexBoleta.fechas(linea).firstOrNull() else null
                    }
                    .orEmpty()
            }
        }
        BoletaAnalysisResult(
            rutaImagen = archivo.absolutePath,
            codigos = codigos,
            fechas = fechas,
            fechaEmision = if (modo == ModoAnalisis.BOLETA) RegexBoleta.fechaEmision(texto) else null,
            fechasPorMedicamento = fechasPorMedicamento,
            farmaciaSugerida = if (modo == ModoAnalisis.BOLETA) buscarFarmacia(texto) else null,
            medicamentoSugerido = detectados.firstOrNull()?.let { primera ->
                MedicamentoSugerido(
                    nombreComercial = primera.nombre,
                    dosisPresentacion = primera.presentacion,
                    evidencia = buscarEvidencia(texto, primera.nombre)
                )
            },
            medicamentosDetectados = detectados,
            lineasEvidencia = texto.lines()
                .map { it.trim() }
                .filter { it.length in 4..90 }
                .take(12),
            modo = modo
        )
    }

    private fun buscarEvidencia(texto: String, marca: String): String {
        val sinEvidencia = "Sin línea de evidencia legible"
        val terminos = NormalizadorTexto.normalizar(marca)
            .split(Regex("[^a-z0-9]+"))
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

    private fun buscarFarmacia(texto: String): String? {
        FarmaciasConocidas.detectar(texto)?.let { return it }
        return texto.lines()
            .map { it.trim() }
            .filter { linea ->
                linea.length in 4..60 &&
                    !linea.contains("GIRO", ignoreCase = true) &&
                    listOf("FARMACIA", "BOTICA", "DROGUERIA").any {
                        linea.contains(it, ignoreCase = true)
                    }
            }
            .firstOrNull()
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
