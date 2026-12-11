package com.solrac.windows.studio

import android.os.Bundle
import com.chaquo.python.Python
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AppBg = Color(0xFF0B1020)
private val Panel = Color(0xFF151D31)
private val Accent = Color(0xFF62D6C7)
private val Muted = Color(0xFF9AA8C2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = ProjectRepository(applicationContext)
        setContent { AndroidWindowsStudioApp(repository) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AndroidWindowsStudioApp(repository: ProjectRepository) {
    var selectedTab by remember { mutableStateOf("Editor") }
    var projects by remember { mutableStateOf(repository.listProjects()) }
    if (projects.isEmpty()) {
        val starter = repository.createProject("Mi primer proyecto", "Python")
        projects = listOf(starter)
    }
    var currentProject by remember { mutableStateOf(projects.first()) }
    var code by remember { mutableStateOf(repository.readCode(currentProject)) }
    var selectedFileName by remember { mutableStateOf(currentProject.fileName) }
    var showFiles by remember { mutableStateOf(false) }
    var currentBrowseFolder by remember { mutableStateOf("") }
    var newFileName by remember { mutableStateOf("") }
    var newFolderName by remember { mutableStateOf("") }
    var showRenameFile by remember { mutableStateOf(false) }
    var renameOldName by remember { mutableStateOf("") }
    var renameNewName by remember { mutableStateOf("") }
    var showProjects by remember { mutableStateOf(false) }
    var showNewProject by remember { mutableStateOf(false) }
    var newProjectName by remember { mutableStateOf("") }
    var newProjectLanguage by remember { mutableStateOf("Python") }
    var savedMessage by remember { mutableStateOf("Cambios pendientes") }
    var consoleOutput by remember { mutableStateOf("La consola está lista. Ejecuta un archivo Python o un script Java compatible.") }
    var isRunningCode by remember { mutableStateOf(false) }
    val consoleScope = rememberCoroutineScope()
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            repository.saveFile(currentProject, selectedFileName, code)
            val exported = repository.exportProject(uri, currentProject, selectedFileName, code)
            savedMessage = if (exported) "Proyecto exportado correctamente" else "No se pudo exportar el proyecto"
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val imported = repository.importProject(uri)
            if (imported != null) {
                repository.saveFile(currentProject, selectedFileName, code)
                projects = repository.listProjects()
                currentProject = imported
                selectedFileName = imported.fileName
                code = repository.readFile(imported, imported.fileName)
                savedMessage = "Proyecto importado correctamente"
            } else {
                savedMessage = "ZIP inválido o incompatible"
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            background = AppBg,
            surface = Panel,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = AppBg,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("ANDROID WINDOWS", fontSize = 12.sp, color = Accent, fontWeight = FontWeight.Bold)
                            Text("STUDIO", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    },
                    actions = {
                        IconButton(onClick = { showProjects = true }) {
                            Icon(Icons.Default.FolderOpen, contentDescription = "Proyectos", tint = Accent)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBg)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf("Editor", "Consola", "Windows").forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = {
                                Icon(
                                    imageVector = when (tab) {
                                        "Consola" -> Icons.Default.Terminal
                                        "Windows" -> Icons.Default.Computer
                                        else -> Icons.Default.Code
                                    },
                                    contentDescription = tab
                                )
                            },
                            label = { Text(tab) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Accent, indicatorColor = Accent.copy(alpha = 0.15f))
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("PROYECTO ACTUAL", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(currentProject.name, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = Accent.copy(alpha = .14f), shape = RoundedCornerShape(8.dp)) {
                                Text(currentProject.language.uppercase(), color = Accent, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(selectedFileName, color = Muted, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(savedMessage, color = Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = { currentBrowseFolder = ""; showFiles = true }) { Text("Archivos", color = Accent, fontSize = 12.sp) }
                            TextButton(onClick = { exportLauncher.launch("${currentProject.name}.zip") }) {
                                Text("Exportar ZIP", color = Accent, fontSize = 12.sp)
                            }
                            Button(
                                onClick = {
                                    repository.saveFile(currentProject, selectedFileName, code)
                                    savedMessage = "Guardado correctamente"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AppBg)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Guardar")
                            }
                        }
                    }
                }

                when (selectedTab) {
                    "Editor" -> {
                        Text("EDITOR DE CÓDIGO", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF080D18)), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("●", color = Color(0xFFFF6B6B))
                                    Text("  ●", color = Color(0xFFFFC857))
                                    Text("  ●", color = Accent)
                                    Spacer(Modifier.weight(1f))
                                    Text(selectedFileName, color = Muted, fontSize = 12.sp)
                                }
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = code,
                                    onValueChange = { code = it; savedMessage = "Cambios pendientes" },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp),
                                    textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = Color(0xFFD8E4FF)),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Accent,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent
                                    )
                                )
                            }
                        }
                        Button(
                            onClick = { repository.saveFile(currentProject, selectedFileName, code); savedMessage = "Guardado correctamente"; selectedTab = "Consola" },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AppBg)
                        ) { Icon(Icons.Default.Terminal, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Guardar y ver consola", fontWeight = FontWeight.Bold) }
                        Text("Tus proyectos y archivos se guardan en el almacenamiento privado de la app. La consola puede ejecutar Python y scripts Java compatibles; C++, C# y la compilación EXE llegarán después.", color = Muted, fontSize = 12.sp)
                    }
                    "Consola" -> {
                        Text("CONSOLA DE EJECUCIÓN", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Archivo: $selectedFileName · Lenguaje: ${currentProject.language}", color = Muted, fontSize = 12.sp)
                        Button(
                            onClick = {
                                if (currentProject.language !in listOf("Python", "Java")) {
                                    consoleOutput = "La ejecución local todavía no está disponible para ${currentProject.language}. Por ahora puedes ejecutar Python y scripts Java compatibles."
                                } else if (code.length > 100_000) {
                                    consoleOutput = "El archivo supera el límite de 100 KB para esta primera versión del ejecutor."
                                } else {
                                    repository.saveFile(currentProject, selectedFileName, code)
                                    isRunningCode = true
                                    consoleOutput = "Ejecutando $selectedFileName..."
                                    consoleScope.launch {
                                        val result = withContext(Dispatchers.IO) {
                                            try {
                                                if (currentProject.language == "Java") JavaRunner.run(code)
                                                else Python.getInstance().getModule("runner").callAttr("run_code", code).toString()
                                            } catch (error: Exception) {
                                                "No se pudo iniciar el motor: ${error.message ?: error.javaClass.simpleName}"
                                            }
                                        }
                                        consoleOutput = result
                                        isRunningCode = false
                                    }
                                }
                            },
                            enabled = !isRunningCode,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AppBg)
                        ) {
                            if (isRunningCode) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            else Icon(Icons.Default.Terminal, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isRunningCode) "Ejecutando..." else "Ejecutar archivo")
                        }
                        Card(colors = CardDefaults.cardColors(containerColor = Color.Black), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("SALIDA", color = Accent, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(10.dp))
                                Text(consoleOutput, color = Color(0xFFD8E4FF), fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                            }
                        }
                        Text("Aviso: ejecuta únicamente código que conozcas. Esta primera versión no aísla los programas ni admite input() interactivo; evita bucles infinitos y operaciones que consuman muchos recursos.", color = Muted, fontSize = 11.sp)
                    }
                    else -> {
                        Text("ENTORNO HÍBRIDO", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        EngineManagerPanel()
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Default.Computer, contentDescription = null, tint = Accent, modifier = Modifier.size(36.dp))
                                Text("Crear aplicaciones .EXE", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("La compilación para Windows utilizará un entorno remoto. Podrás preparar proyectos sin conexión y enviar la compilación cuando recuperes Internet.", color = Muted, fontSize = 13.sp)
                                Text("Estado: pendiente de conexión remota", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("VERSIÓN 0.10.2 · BASE HÍBRIDA", color = Muted, fontSize = 10.sp)
            }
        }


        if (showFiles) {
            val projectFolders = repository.listDirectories(currentProject, currentBrowseFolder)
            val projectFiles = repository.listFilesInDirectory(currentProject, currentBrowseFolder)
            AlertDialog(
                onDismissRequest = { showFiles = false },
                title = { Text("Archivos del proyecto") },
                text = {
                    Column(
                        modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Archivo abierto: $selectedFileName", color = Accent, fontSize = 12.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (currentBrowseFolder.isNotEmpty()) {
                                TextButton(onClick = { currentBrowseFolder = currentBrowseFolder.substringBeforeLast("/", "") }) { Text("← Atrás", color = Accent) }
                            }
                            Text(if (currentBrowseFolder.isBlank()) "Carpeta raíz" else "📁 $currentBrowseFolder", color = Muted, fontSize = 12.sp)
                        }
                        projectFolders.forEach { folderName ->
                            OutlinedButton(onClick = { currentBrowseFolder = folderName }, modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("📁", fontSize = 16.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(folderName.substringAfterLast("/"), color = Color.White, modifier = Modifier.weight(1f))
                                    Text("Abrir  ›", color = Accent, fontSize = 11.sp)
                                }
                            }
                        }
                        projectFiles.forEach { fileName ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = {
                                    repository.saveFile(currentProject, selectedFileName, code)
                                    selectedFileName = fileName
                                    code = repository.readFile(currentProject, fileName)
                                    savedMessage = "Archivo abierto"
                                    showFiles = false
                                }, modifier = Modifier.weight(1f)) {
                                    Text("📄 ${fileName.substringAfterLast("/")}", color = if (fileName == selectedFileName) Accent else Color.White)
                                }
                                if (fileName != currentProject.fileName) {
                                    TextButton(onClick = { renameOldName = fileName; renameNewName = fileName; showRenameFile = true }) { Text("Renombrar", color = Accent, fontSize = 10.sp) }
                                    TextButton(onClick = {
                                        if (repository.deleteFile(currentProject, fileName)) {
                                            if (selectedFileName == fileName) { selectedFileName = currentProject.fileName; code = repository.readFile(currentProject, selectedFileName) }
                                            savedMessage = "Archivo eliminado"
                                        } else savedMessage = "No se pudo eliminar"
                                    }) { Text("Eliminar", color = Color(0xFFFF8080), fontSize = 10.sp) }
                                }
                            }
                        }
                        if (projectFolders.isEmpty() && projectFiles.isEmpty()) Text("Esta carpeta está vacía.", color = Muted, fontSize = 12.sp)
                        Divider(color = Muted.copy(alpha = 0.25f))
                        OutlinedTextField(
                            value = newFileName,
                            onValueChange = { newFileName = it },
                            label = { Text("Nombre del nuevo archivo") },
                            placeholder = { Text("ejemplo.py") },
                            singleLine = true
                        )
                        Text("Se crearán dentro de la carpeta actual. También puedes escribir rutas como utils/tools.", color = Muted, fontSize = 11.sp)
                        OutlinedTextField(
                            value = newFolderName,
                            onValueChange = { newFolderName = it },
                            label = { Text("Nueva carpeta") },
                            placeholder = { Text("src/utils") },
                            singleLine = true
                        )
                        TextButton(onClick = {
                            val folderPath = listOf(currentBrowseFolder, newFolderName.trim()).filter { it.isNotBlank() }.joinToString("/")
                            if (repository.createFolder(currentProject, folderPath)) {
                                savedMessage = "Carpeta creada"
                                newFolderName = ""
                            } else {
                                savedMessage = "Ruta inválida o carpeta existente"
                            }
                        }) { Text("Crear carpeta", color = Accent) }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val requestedName = newFileName.trim()
                        val filePath = listOf(currentBrowseFolder, requestedName).filter { it.isNotBlank() }.joinToString("/")
                        if (repository.createFile(currentProject, filePath)) {
                            repository.saveFile(currentProject, selectedFileName, code)
                            selectedFileName = filePath
                            code = ""
                            newFileName = ""
                            savedMessage = "Archivo creado"
                            showFiles = false
                        } else {
                            savedMessage = "Nombre inválido o el archivo ya existe"
                        }
                    }) { Text("Crear archivo", color = Accent) }
                },
                dismissButton = {
                    TextButton(onClick = { showFiles = false }) { Text("Cerrar") }
                }
            )
        }


        if (showRenameFile) {
            AlertDialog(
                onDismissRequest = { showRenameFile = false },
                title = { Text("Renombrar o mover archivo") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Ruta actual: $renameOldName", color = Muted, fontSize = 12.sp)
                        OutlinedTextField(
                            value = renameNewName,
                            onValueChange = { renameNewName = it },
                            label = { Text("Nueva ruta") },
                            placeholder = { Text("src/nuevo_nombre.py") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (selectedFileName == renameOldName) {
                            repository.saveFile(currentProject, selectedFileName, code)
                        }
                        if (repository.renameFile(currentProject, renameOldName, renameNewName.trim())) {
                            if (selectedFileName == renameOldName) {
                                selectedFileName = renameNewName.trim()
                                code = repository.readFile(currentProject, selectedFileName)
                            }
                            savedMessage = "Archivo renombrado"
                            showRenameFile = false
                            showFiles = false
                        } else {
                            savedMessage = "No se pudo renombrar: revisa la ruta"
                        }
                    }) { Text("Guardar", color = Accent) }
                },
                dismissButton = {
                    TextButton(onClick = { showRenameFile = false }) { Text("Cancelar") }
                }
            )
        }

        if (showProjects) {
            AlertDialog(
                onDismissRequest = { showProjects = false },
                title = { Text("Mis proyectos") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showProjects = false; importLauncher.launch(arrayOf("application/zip", "application/octet-stream")) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Importar proyecto ZIP", color = Accent) }
                        projects.forEach { project ->
                            OutlinedButton(
                                onClick = {
                                    repository.saveFile(currentProject, selectedFileName, code)
                                    currentProject = project
                                    selectedFileName = project.fileName
                                    code = repository.readFile(project, project.fileName)
                                    savedMessage = "Proyecto abierto"
                                    showProjects = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(project.name, fontWeight = FontWeight.Bold)
                                    Text("${project.language} · ${project.fileName}", color = Muted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showProjects = false; showNewProject = true }) { Text("Nuevo proyecto", color = Accent) }
                },
                dismissButton = {
                    TextButton(onClick = { showProjects = false }) { Text("Cerrar") }
                }
            )
        }

        if (showNewProject) {
            AlertDialog(
                onDismissRequest = { showNewProject = false },
                title = { Text("Crear proyecto") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = newProjectName,
                            onValueChange = { newProjectName = it },
                            label = { Text("Nombre del proyecto") },
                            singleLine = true
                        )
                        Text("Lenguaje", color = Muted, fontSize = 12.sp)
                        listOf("Python", "C++", "C#", "Java").forEach { language ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = newProjectLanguage == language,
                                    onClick = { newProjectLanguage = language },
                                    colors = RadioButtonDefaults.colors(selectedColor = Accent)
                                )
                                Text(language)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val project = repository.createProject(newProjectName, newProjectLanguage)
                        projects = repository.listProjects()
                        repository.saveFile(currentProject, selectedFileName, code)
                        currentProject = project
                        selectedFileName = project.fileName
                        code = repository.readFile(project, project.fileName)
                        savedMessage = "Proyecto creado"
                        newProjectName = ""
                        newProjectLanguage = "Python"
                        showNewProject = false
                    }) { Text("Crear", color = Accent) }
                },
                dismissButton = {
                    TextButton(onClick = { showNewProject = false }) { Text("Cancelar") }
                }
            )
        }
    }
}
