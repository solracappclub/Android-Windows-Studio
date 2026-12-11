package com.solrac.windows.studio

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class StudioProject(
    val id: String,
    val name: String,
    val language: String,
    val fileName: String
)

class ProjectRepository(context: Context) {
    private val appContext = context.applicationContext
    private val root = File(context.filesDir, "studio_projects").apply { mkdirs() }
    private val indexFile = File(root, "projects.json")

    fun listProjects(): List<StudioProject> {
        if (!indexFile.exists()) return emptyList()
        return try {
            val array = JSONArray(indexFile.readText())
            (0 until array.length()).mapNotNull { i ->
                val item = array.optJSONObject(i) ?: return@mapNotNull null
                StudioProject(
                    id = item.optString("id"),
                    name = item.optString("name"),
                    language = item.optString("language", "Python"),
                    fileName = item.optString("fileName", "main.py")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun createProject(name: String, language: String = "Python"): StudioProject {
        val safeName = name.trim().ifBlank { "Nuevo proyecto" }
        val id = "${System.currentTimeMillis()}_${(1000..9999).random()}"
        val fileName = when (language) {
            "C++" -> "main.cpp"
            "C#" -> "Program.cs"
            "Java" -> "Main.java"
            else -> "main.py"
        }
        val project = StudioProject(id, safeName, language, fileName)
        val folder = File(root, id).apply { mkdirs() }
        File(folder, fileName).writeText(templateFor(language))
        saveIndex(listProjects() + project)
        return project
    }

    fun readCode(project: StudioProject): String {
        val file = File(File(root, project.id), project.fileName)
        return if (file.exists()) file.readText() else templateFor(project.language)
    }

    fun saveCode(project: StudioProject, code: String) {
        val folder = File(root, project.id).apply { mkdirs() }
        File(folder, project.fileName).writeText(code)
    }

    fun exportProject(uri: Uri, project: StudioProject, currentFileName: String, currentCode: String): Boolean {
        return try {
            val fileNames = listFiles(project)
            if (fileNames.isEmpty() || fileNames.size > 100) return false
            appContext.contentResolver.openOutputStream(uri)?.use { output ->
                ZipOutputStream(output).use { zip ->
                    val manifest = JSONObject().apply {
                        put("name", project.name)
                        put("language", project.language)
                        put("mainFile", project.fileName)
                        put("files", JSONArray(fileNames))
                    }
                    zip.putNextEntry(ZipEntry("project.json"))
                    zip.write(manifest.toString(2).toByteArray(Charsets.UTF_8))
                    zip.closeEntry()
                    var totalBytes = 0
                    fileNames.forEach { fileName ->
                        val content = if (fileName == currentFileName) currentCode else readFile(project, fileName)
                        val bytes = content.toByteArray(Charsets.UTF_8)
                        totalBytes += bytes.size
                        if (bytes.size > 2 * 1024 * 1024 || totalBytes > 5 * 1024 * 1024) throw IllegalStateException("Project too large")
                        zip.putNextEntry(ZipEntry(fileName))
                        zip.write(bytes)
                        zip.closeEntry()
                    }
                }
            } ?: return false
            true
        } catch (_: Exception) {
            false
        }
    }

    fun importProject(uri: Uri): StudioProject? {
        return try {
            val entries = mutableMapOf<String, ByteArray>()
            var totalBytes = 0
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                ZipInputStream(input).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        val entryName = entry.name
                        if (!entry.isDirectory && (entryName == "project.json" || isSafeRelativePath(entryName))) {
                            if (entries.size >= 101 || entries.containsKey(entryName)) return null
                            val buffer = ByteArray(8192)
                            val output = ByteArrayOutputStream()
                            var entryBytes = 0
                            while (true) {
                                val count = zip.read(buffer)
                                if (count == -1) break
                                entryBytes += count
                                totalBytes += count
                                if (entryBytes > 2 * 1024 * 1024 || totalBytes > 5 * 1024 * 1024) return null
                                output.write(buffer, 0, count)
                            }
                            entries[entryName] = output.toByteArray()
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            } ?: return null

            val manifestBytes = entries["project.json"] ?: return null
            val manifest = JSONObject(String(manifestBytes, Charsets.UTF_8))
            val name = manifest.optString("name", "Proyecto importado").take(80)
            val language = manifest.optString("language", "Python")
            if (language !in listOf("Python", "C++", "C#", "Java")) return null
            val mainFile = manifest.optString("mainFile")
            val expectedFile = when (language) {
                "C++" -> "main.cpp"
                "C#" -> "Program.cs"
                "Java" -> "Main.java"
                else -> "main.py"
            }
            if (mainFile != expectedFile) return null
            val source = entries[mainFile] ?: return null
            val project = createProject(name, language)
            val declaredFiles = manifest.optJSONArray("files")
            val filesToImport = if (declaredFiles != null) {
                (0 until declaredFiles.length()).mapNotNull { declaredFiles.optString(it).takeIf { fileName -> isSafeRelativePath(fileName) && fileName != "project.json" } }
            } else {
                listOf(mainFile)
            }
            if (filesToImport.size > 100 || mainFile !in filesToImport) return null
            filesToImport.distinct().forEach { fileName ->
                val bytes = entries[fileName] ?: return null
                if (!saveFile(project, fileName, String(bytes, Charsets.UTF_8))) return null
            }
            project
        } catch (_: Exception) {
            null
        }
    }

    // Devuelve rutas relativas de todos los archivos del proyecto, incluidas subcarpetas.
    fun listFiles(project: StudioProject): List<String> {
        val folder = projectFolder(project) ?: return emptyList()
        return folder.walkTopDown()
            .filter { it.isFile && it != File(folder, "project.json") }
            .mapNotNull { file ->
                val relative = file.relativeTo(folder).invariantSeparatorsPath
                relative.takeIf { isSafeRelativePath(it) }
            }
            .sortedWith(compareBy<String> { it != project.fileName }.thenBy { it.lowercase() })
            .toList()
    }

    // Devuelve las subcarpetas directas de la ubicación abierta en el explorador.
    fun listDirectories(project: StudioProject, relativePath: String = ""): List<String> {
        val folder = (if (relativePath.isBlank()) projectFolder(project) else projectDirectory(project, relativePath)) ?: return emptyList()
        if (!folder.isDirectory) return emptyList()
        return folder.listFiles()
            ?.filter { it.isDirectory && it.canonicalFile.parentFile == folder.canonicalFile }
            ?.map { child -> if (relativePath.isBlank()) child.name else relativePath + "/" + child.name }
            ?.filter { isSafeRelativePath(it) }
            ?.sortedBy { it.substringAfterLast("/").lowercase() }
            ?: emptyList()
    }

    // Devuelve solo los archivos de la carpeta abierta, no los de sus subcarpetas.
    fun listFilesInDirectory(project: StudioProject, relativePath: String = ""): List<String> {
        val folder = (if (relativePath.isBlank()) projectFolder(project) else projectDirectory(project, relativePath)) ?: return emptyList()
        if (!folder.isDirectory) return emptyList()
        return folder.listFiles()
            ?.filter { it.isFile && it.canonicalFile.parentFile == folder.canonicalFile && it.name != "project.json" }
            ?.map { file -> if (relativePath.isBlank()) file.name else relativePath + "/" + file.name }
            ?.filter { isSafeRelativePath(it) }
            ?.sortedWith(compareBy<String> { it != project.fileName }.thenBy { it.substringAfterLast("/").lowercase() })
            ?: emptyList()
    }

    fun createFolder(project: StudioProject, relativePath: String): Boolean {
        val folder = projectDirectory(project, relativePath) ?: return false
        return try { !folder.exists() && folder.mkdirs() } catch (_: Exception) { false }
    }

    fun readFile(project: StudioProject, fileName: String): String {
        val file = projectFile(project, fileName) ?: return ""
        return if (file.isFile && file.length() <= 2L * 1024 * 1024) file.readText() else ""
    }

    fun saveFile(project: StudioProject, fileName: String, content: String): Boolean {
        val file = projectFile(project, fileName) ?: return false
        if (content.toByteArray(Charsets.UTF_8).size > 2 * 1024 * 1024) return false
        return try {
            file.parentFile?.mkdirs()
            file.writeText(content)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun createFile(project: StudioProject, fileName: String): Boolean {
        val file = projectFile(project, fileName) ?: return false
        return try {
            file.parentFile?.mkdirs()
            if (file.exists()) false else file.createNewFile()
        } catch (_: Exception) {
            false
        }
    }

    fun deleteFile(project: StudioProject, fileName: String): Boolean {
        if (fileName == project.fileName) return false
        val file = projectFile(project, fileName) ?: return false
        return try { file.isFile && file.delete() } catch (_: Exception) { false }
    }

    fun renameFile(project: StudioProject, oldName: String, newName: String): Boolean {
        if (oldName == project.fileName) return false
        val source = projectFile(project, oldName) ?: return false
        val target = projectFile(project, newName) ?: return false
        return try {
            target.parentFile?.mkdirs()
            source.isFile && !target.exists() && source.renameTo(target)
        } catch (_: Exception) { false }
    }

    private fun projectFolder(project: StudioProject): File? {
        if (!project.id.matches(Regex("[A-Za-z0-9_-]{1,80}"))) return null
        val folder = File(root, project.id).canonicalFile
        return if (folder.parentFile == root.canonicalFile) folder else null
    }

    private fun projectDirectory(project: StudioProject, relativePath: String): File? {
        if (!isSafeRelativePath(relativePath)) return null
        val folder = projectFolder(project) ?: return null
        val target = File(folder, relativePath).canonicalFile
        val rootPath = folder.canonicalPath + File.separator
        return if (target.canonicalPath.startsWith(rootPath)) target else null
    }

    private fun projectFile(project: StudioProject, fileName: String): File? {
        if (!isSafeRelativePath(fileName)) return null
        val target = projectDirectory(project, fileName) ?: return null
        return if (target.parentFile?.isDirectory != false) target else null
    }

    private fun isSafeRelativePath(path: String): Boolean {
        if (path.isBlank() || path.length > 240 || path.startsWith("/") || path.contains("\\\\") || path.contains(":")) return false
        val parts = path.split("/")
        return parts.size <= 8 && parts.all { part ->
            part.matches(Regex("[A-Za-z0-9_.-]{1,80}")) && part != "." && part != ".."
        }
    }

    private fun saveIndex(projects: List<StudioProject>) {
        val array = JSONArray()
        projects.forEach { project ->
            array.put(JSONObject().apply {
                put("id", project.id)
                put("name", project.name)
                put("language", project.language)
                put("fileName", project.fileName)
            })
        }
        indexFile.writeText(array.toString(2))
    }

    private fun templateFor(language: String): String = when (language) {
        "C++" -> "#include <iostream>\n\nint main() {\n    std::cout << \"Hola Windows!\" << std::endl;\n    return 0;\n}"
        "C#" -> "using System;\n\nclass Program {\n    static void Main() {\n        Console.WriteLine(\"Hola Windows!\");\n    }\n}"
        "Java" -> "public class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hola Windows!\");\n    }\n}"
        else -> "print(\"Hola Windows!\")\n"
    }
}
