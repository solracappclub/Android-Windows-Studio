package com.solrac.windows.studio

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Offline-first queue for Windows build requests.
 *
 * It snapshots project files into a private ZIP so later edits do not change
 * a build that is already waiting for the remote Windows worker.
 */
class WindowsBuildQueue(context: Context, private val repository: ProjectRepository) {
    private val root = File(context.applicationContext.filesDir, "windows_builds").apply { mkdirs() }
    private val index = File(root, "queue.json")

    data class BuildJob(
        val id: String,
        val projectName: String,
        val language: String,
        val outputName: String,
        val archiveName: String,
        val createdAt: Long,
        val status: String
    )

    data class QueueResult(val job: BuildJob?, val message: String)

    @Synchronized
    fun enqueue(project: StudioProject, activeFileName: String, activeCode: String): QueueResult {
        if (project.language !in SUPPORTED_LANGUAGES) {
            return QueueResult(null, "Este lenguaje todavía no tiene un perfil de compilación Windows.")
        }
        val files = repository.listFiles(project)
        if (files.isEmpty() || files.size > MAX_FILES) {
            return QueueResult(null, "El proyecto debe contener entre 1 y $MAX_FILES archivos.")
        }
        if (project.fileName !in files) {
            return QueueResult(null, "No se encontró el archivo principal del proyecto.")
        }
        if ("aws-build.json" in files) {
            return QueueResult(null, "El archivo aws-build.json está reservado para los metadatos de compilación; cambia su nombre e inténtalo de nuevo.")
        }

        val id = UUID.randomUUID().toString()
        val jobFolder = File(root, id).apply { mkdirs() }
        val archive = File(jobFolder, "source.zip")
        val outputName = when (project.language) {
            "Python", "C++", "C#" -> safeOutputName(project.name) + ".exe"
            "Java" -> safeOutputName(project.name) + ".jar"
            else -> return QueueResult(null, "Lenguaje no compatible.")
        }

        return try {
            var totalBytes = 0
            ZipOutputStream(archive.outputStream().buffered()).use { zip ->
                val manifest = JSONObject().apply {
                    put("schemaVersion", 1)
                    put("projectName", project.name)
                    put("language", project.language)
                    put("mainFile", project.fileName)
                    put("targetPlatform", "windows")
                    put("outputName", outputName)
                    put("buildProfile", buildProfile(project.language))
                }
                zip.putNextEntry(ZipEntry("aws-build.json"))
                zip.write(manifest.toString(2).toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                files.forEach { name ->
                    val source = if (name == activeFileName) activeCode else repository.readFile(project, name)
                    val bytes = source.toByteArray(Charsets.UTF_8)
                    totalBytes += bytes.size
                    if (bytes.size > MAX_FILE_BYTES || totalBytes > MAX_TOTAL_BYTES) {
                        throw IllegalStateException("El proyecto supera el límite de tamaño para una solicitud de compilación.")
                    }
                    zip.putNextEntry(ZipEntry(name))
                    zip.write(bytes)
                    zip.closeEntry()
                }
            }

            val job = BuildJob(
                id = id,
                projectName = project.name,
                language = project.language,
                outputName = outputName,
                archiveName = "source.zip",
                createdAt = System.currentTimeMillis(),
                status = "PENDING_REMOTE"
            )
            saveJobs(listJobs() + job)
            QueueResult(job, "Proyecto preparado. La solicitud quedó guardada en la cola local; falta conectar el servicio de compilación Windows.")
        } catch (error: Exception) {
            jobFolder.deleteRecursively()
            QueueResult(null, error.message ?: "No se pudo preparar el proyecto.")
        }
    }

    @Synchronized
    fun listJobs(): List<BuildJob> {
        if (!index.exists()) return emptyList()
        return try {
            val array = JSONArray(index.readText())
            (0 until array.length()).mapNotNull { i ->
                val item = array.optJSONObject(i) ?: return@mapNotNull null
                BuildJob(
                    id = item.optString("id"),
                    projectName = item.optString("projectName"),
                    language = item.optString("language"),
                    outputName = item.optString("outputName"),
                    archiveName = item.optString("archiveName", "source.zip"),
                    createdAt = item.optLong("createdAt"),
                    status = item.optString("status", "PENDING_REMOTE")
                )
            }.filter { job ->
                job.id.matches(Regex("[A-Fa-f0-9-]{36}")) &&
                    job.archiveName == "source.zip" &&
                    File(File(root, job.id), "source.zip").isFile
            }.sortedByDescending { it.createdAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveJobs(jobs: List<BuildJob>) {
        val array = JSONArray()
        jobs.forEach { job ->
            array.put(JSONObject().apply {
                put("id", job.id)
                put("projectName", job.projectName)
                put("language", job.language)
                put("outputName", job.outputName)
                put("archiveName", job.archiveName)
                put("createdAt", job.createdAt)
                put("status", job.status)
            })
        }
        val temp = File(root, "queue.json.tmp")
        temp.writeText(array.toString(2))
        if (!temp.renameTo(index)) {
            index.writeText(temp.readText())
            temp.delete()
        }
    }

    private fun buildProfile(language: String): String = when (language) {
        "Python" -> "python-pyinstaller-windows-x64"
        "C++" -> "cpp-mingw-windows-x64"
        "C#" -> "dotnet-windows-x64"
        "Java" -> "java-jar-windows"
        else -> "unsupported"
    }

    private fun safeOutputName(value: String): String {
        val cleaned = value.trim().replace(Regex("[^A-Za-z0-9._-]+"), "_")
            .trim('.', '_', '-').take(60)
        return cleaned.ifBlank { "MiPrograma" }
    }

    companion object {
        private val SUPPORTED_LANGUAGES = setOf("Python", "C++", "C#", "Java")
        private const val MAX_FILES = 100
        private const val MAX_FILE_BYTES = 2 * 1024 * 1024
        private const val MAX_TOTAL_BYTES = 5 * 1024 * 1024
    }
}
