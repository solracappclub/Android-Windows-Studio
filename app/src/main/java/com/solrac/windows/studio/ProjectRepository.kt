package com.solrac.windows.studio

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class StudioProject(
    val id: String,
    val name: String,
    val language: String,
    val fileName: String
)

class ProjectRepository(context: Context) {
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
