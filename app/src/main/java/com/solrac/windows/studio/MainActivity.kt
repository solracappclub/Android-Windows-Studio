package com.solrac.windows.studio

import android.os.Bundle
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
    var showProjects by remember { mutableStateOf(false) }
    var showNewProject by remember { mutableStateOf(false) }
    var newProjectName by remember { mutableStateOf("") }
    var newProjectLanguage by remember { mutableStateOf("Python") }
    var savedMessage by remember { mutableStateOf("Cambios pendientes") }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            val exported = repository.exportProject(uri, currentProject, code)
            savedMessage = if (exported) "Proyecto exportado correctamente" else "No se pudo exportar el proyecto"
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val imported = repository.importProject(uri)
            if (imported != null) {
                repository.saveCode(currentProject, code)
                projects = repository.listProjects()
                currentProject = imported
                code = repository.readCode(imported)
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
                            Text(currentProject.fileName, color = Muted, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(savedMessage, color = Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = { exportLauncher.launch("${currentProject.name}.zip") }) {
                                Text("Exportar ZIP", color = Accent, fontSize = 12.sp)
                            }
                            Button(
                                onClick = {
                                    repository.saveCode(currentProject, code)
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
                                    Text(currentProject.fileName, color = Muted, fontSize = 12.sp)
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
                            onClick = { repository.saveCode(currentProject, code); savedMessage = "Guardado correctamente"; selectedTab = "Consola" },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AppBg)
                        ) { Icon(Icons.Default.Terminal, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Guardar y ver consola", fontWeight = FontWeight.Bold) }
                        Text("Tus proyectos y archivos se guardan en el almacenamiento privado de la app. La ejecución y compilación EXE se añadirán después.", color = Muted, fontSize = 12.sp)
                    }
                    "Consola" -> {
                        Text("CONSOLA", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Card(colors = CardDefaults.cardColors(containerColor = Color.Black), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("Android Windows Studio · Terminal", color = Accent, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                Spacer(Modifier.height(12.dp))
                                Text("El archivo ${currentProject.fileName} está guardado en el proyecto.", color = Color(0xFFD8E4FF), fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                                Text("\n> La ejecución de código todavía no está conectada.", color = Muted, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                            }
                        }
                    }
                    else -> {
                        Text("COMPILACIÓN PARA WINDOWS", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Default.Computer, contentDescription = null, tint = Accent, modifier = Modifier.size(36.dp))
                                Text("Crear aplicaciones .EXE", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("La compilación para Windows se conectará a un entorno Windows remoto. Este módulo todavía está en desarrollo.", color = Muted, fontSize = 13.sp)
                                Text("Estado: planificación", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("VERSIÓN 0.4.0 · PROYECTOS IMPORTABLES Y EXPORTABLES", color = Muted, fontSize = 10.sp)
            }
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
                                    repository.saveCode(currentProject, code)
                                    currentProject = project
                                    code = repository.readCode(project)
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
                        repository.saveCode(currentProject, code)
                        currentProject = project
                        code = repository.readCode(project)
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
