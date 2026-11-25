package com.inryukan.mibotiquin.data.backup

import android.content.Context
import android.net.Uri
import com.inryukan.mibotiquin.data.repository.BotiquinRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class BackupManager(
    private val context: Context,
    private val repository: BotiquinRepository
) {
    private val directorioBoletas: File
        get() = File(context.filesDir, "boletas").apply { mkdirs() }

    suspend fun exportar(destino: Uri) = withContext(Dispatchers.IO) {
        val payload = repository.exportarDatos()
        val stream = context.contentResolver.openOutputStream(destino)
            ?: error("No se pudo abrir el destino del respaldo")
        ZipOutputStream(stream).use { zip ->
            zip.putNextEntry(ZipEntry("database.json"))
            zip.write(payload.toJson().toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            directorioBoletas.listFiles()
                ?.filter { it.isFile && it.name.endsWith(".jpg", ignoreCase = true) }
                ?.forEach { archivo ->
                    zip.putNextEntry(ZipEntry("boletas/${archivo.name}"))
                    archivo.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
        }
    }

    suspend fun importar(origen: Uri) = withContext(Dispatchers.IO) {
        val entradas = linkedMapOf<String, ByteArray>()
        val stream = context.contentResolver.openInputStream(origen)
            ?: error("No se pudo abrir el archivo de respaldo")
        ZipInputStream(stream).use { zip ->
            var entrada = zip.nextEntry
            while (entrada != null) {
                if (!entrada.isDirectory) {
                    entradas[entrada.name] = zip.readBytes()
                }
                zip.closeEntry()
                entrada = zip.nextEntry
            }
        }
        val json = entradas["database.json"]
            ?: error("El ZIP no contiene database.json")
        val payload = BackupPayload.fromJson(String(json, Charsets.UTF_8))
        repository.importarDatos(payload)

        val directorio = directorioBoletas
        entradas.filterKeys { it.startsWith("boletas/") && it.length > "boletas/".length }
            .forEach { (nombre, bytes) ->
                val nombreArchivo = File(nombre).name
                if (nombreArchivo.isNotBlank()) {
                    File(directorio, nombreArchivo).writeBytes(bytes)
                }
            }
    }
}
