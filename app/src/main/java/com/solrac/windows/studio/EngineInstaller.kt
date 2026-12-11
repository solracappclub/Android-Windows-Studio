package com.solrac.windows.studio

import android.content.Context
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.zip.ZipInputStream

/**
 * Secure package installer. Only use URLs and SHA-256 digests from a trusted
 * project release manifest. Packages are stored in app-private storage.
 */
class EngineInstaller(context: Context) {
    private val root = File(context.applicationContext.filesDir, "engines")

    data class Package(
        val id: String,
        val version: String,
        val downloadUrl: String,
        val sha256: String
    )

    data class InstallResult(
        val success: Boolean,
        val message: String,
        val directory: File? = null
    )

    fun isInstalled(id: String, version: String): Boolean {
        if (!isSafeId(id) || !isSafeId(version)) return false
        val parent = File(root, id).canonicalFile
        val target = File(parent, version).canonicalFile
        return target.isDirectory && target.parentFile == parent
    }

    fun install(
        pkg: Package,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): InstallResult {
        if (!isSafeId(pkg.id) || !isSafeId(pkg.version)) {
            return InstallResult(false, "Identificador o versión no válidos.")
        }
        if (!pkg.downloadUrl.startsWith("https://", ignoreCase = true)) {
            return InstallResult(false, "Solo se permiten descargas HTTPS.")
        }
        if (!pkg.sha256.matches(Regex("[a-fA-F0-9]{64}"))) {
            return InstallResult(false, "El SHA-256 del paquete no es válido.")
        }

        val engineRoot = File(root, pkg.id)
        val target = File(engineRoot, pkg.version)
        val staging = File(engineRoot, "." + pkg.version + ".staging")
        val archive = File(engineRoot, "." + pkg.version + ".download")
        var connection: HttpURLConnection? = null

        return try {
            engineRoot.mkdirs()
            if (target.exists()) return InstallResult(false, "Esta versión ya está instalada.", target)
            if (staging.exists()) staging.deleteRecursively()
            archive.delete()

            connection = (URL(pkg.downloadUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 30000
                instanceFollowRedirects = true
                requestMethod = "GET"
            }
            connection.connect()
            if (!connection.url.protocol.equals("https", ignoreCase = true)) {
                throw IllegalStateException("La descarga fue redirigida a una conexión no segura.")
            }
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("El servidor respondió HTTP " + connection.responseCode + ".")
            }

            val expectedLength = connection.contentLengthLong
            if (expectedLength > MAX_ARCHIVE_BYTES) {
                throw IllegalStateException("El paquete supera el límite de descarga.")
            }

            var downloaded = 0L
            BufferedInputStream(connection.inputStream).use { input ->
                BufferedOutputStream(archive.outputStream()).use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        downloaded += count
                        if (downloaded > MAX_ARCHIVE_BYTES) {
                            throw IllegalStateException("El paquete supera el límite de descarga.")
                        }
                        output.write(buffer, 0, count)
                        onProgress(downloaded, expectedLength)
                    }
                }
            }

            val actualHash = sha256(archive)
            if (!actualHash.equals(pkg.sha256, ignoreCase = true)) {
                throw IllegalStateException("La verificación SHA-256 falló. El paquete fue rechazado.")
            }

            staging.mkdirs()
            extractSafely(archive, staging)
            if (target.exists() || !staging.renameTo(target)) {
                throw IllegalStateException("No se pudo finalizar la instalación.")
            }
            archive.delete()
            InstallResult(true, "Motor instalado y verificado.", target)
        } catch (error: Exception) {
            staging.deleteRecursively()
            archive.delete()
            InstallResult(false, error.message ?: "No se pudo instalar el motor.")
        } finally {
            connection?.disconnect()
        }
    }

    private fun extractSafely(archive: File, destination: File) {
        var entries = 0
        var totalBytes = 0L
        ZipInputStream(BufferedInputStream(archive.inputStream())).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entries++
                if (entries > MAX_ENTRIES) throw IllegalStateException("El paquete contiene demasiados archivos.")

                val name = entry.name
                if (!isSafeArchivePath(name)) throw IllegalStateException("El paquete contiene una ruta no permitida.")
                val output = File(destination, name).canonicalFile
                val rootPath = destination.canonicalPath + File.separator
                if (!output.path.startsWith(rootPath)) {
                    throw IllegalStateException("Se detectó una ruta fuera de la carpeta de instalación.")
                }

                if (entry.isDirectory) {
                    output.mkdirs()
                } else {
                    output.parentFile?.mkdirs()
                    var fileBytes = 0L
                    BufferedOutputStream(output.outputStream()).use { stream ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val count = zip.read(buffer)
                            if (count < 0) break
                            fileBytes += count
                            totalBytes += count
                            if (fileBytes > MAX_FILE_BYTES || totalBytes > MAX_EXTRACTED_BYTES) {
                                throw IllegalStateException("El contenido descomprimido supera el límite permitido.")
                            }
                            stream.write(buffer, 0, count)
                        }
                    }
                }
                zip.closeEntry()
            }
        }
        if (entries == 0) throw IllegalStateException("El paquete ZIP está vacío.")
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(32 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun isSafeId(value: String): Boolean =
        value.matches(Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,63}")) && value != "." && value != ".."

    private fun isSafeArchivePath(value: String): Boolean {
        if (value.isBlank() || value.length > 240 || value.startsWith("/") ||
            value.startsWith("\\\\") || value.contains("\\\\") || value.contains(":")
        ) return false
        val normalized = value.removeSuffix("/")
        if (normalized.isBlank()) return false
        return normalized.split("/").all { part ->
            part.isNotBlank() && part != "." && part != ".." &&
                part.matches(Regex("[A-Za-z0-9_.@+-]{1,100}"))
        }
    }

    companion object {
        private const val MAX_ARCHIVE_BYTES = 300L * 1024 * 1024
        private const val MAX_EXTRACTED_BYTES = 500L * 1024 * 1024
        private const val MAX_FILE_BYTES = 100L * 1024 * 1024
        private const val MAX_ENTRIES = 2000
    }
}
