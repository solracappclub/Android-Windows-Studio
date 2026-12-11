package com.solrac.windows.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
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
        setContent { AndroidWindowsStudioApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AndroidWindowsStudioApp() {
    var selectedTab by remember { mutableStateOf("Editor") }
    var code by remember {
        mutableStateOf("""print("Hola desde Android Windows Studio")

# Tu código para Windows comienza aquí""")
    }
    var projectName by remember { mutableStateOf("Mi primer proyecto") }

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
                        Text("ESPACIO DE TRABAJO", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = projectName,
                            onValueChange = { projectName = it },
                            label = { Text("Nombre del proyecto") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = Accent.copy(alpha = .14f), shape = RoundedCornerShape(8.dp)) {
                                Text("PYTHON", color = Accent, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text("Proyecto de ejemplo · .py", color = Muted, fontSize = 12.sp)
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
                                    Text("main.py", color = Muted, fontSize = 12.sp)
                                }
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = code,
                                    onValueChange = { code = it },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 190.dp),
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
                            onClick = { selectedTab = "Consola" },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AppBg)
                        ) { Icon(Icons.Default.Terminal, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Ver consola", fontWeight = FontWeight.Bold) }
                        Text("El editor inicial ya está listo. La ejecución real de código y la compilación de EXE se incorporarán en próximas etapas.", color = Muted, fontSize = 12.sp)
                    }
                    "Consola" -> {
                        Text("CONSOLA", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Card(colors = CardDefaults.cardColors(containerColor = Color.Black), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("Android Windows Studio · Terminal", color = Accent, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                Spacer(Modifier.height(12.dp))
                                Text("La consola de ejecución estará disponible cuando integremos el motor de código.", color = Color(0xFFD8E4FF), fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                                Text("\n> En espera...", color = Muted, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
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
                Text("VERSIÓN 0.1.0 · BASE NATIVA ANDROID", color = Muted, fontSize = 10.sp)
            }
        }
    }
}
