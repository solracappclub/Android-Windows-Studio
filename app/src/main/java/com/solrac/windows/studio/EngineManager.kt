package com.solrac.windows.studio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class EngineStatus(
    val name: String,
    val detail: String,
    val state: String,
    val ready: Boolean
)

/**
 * First offline-first engine catalog.
 * This screen reports real project capabilities; it does not pretend that
 * toolchains are downloadable until verified packages and licenses are selected.
 */
@Composable
fun EngineManagerPanel() {
    val engines = listOf(
        EngineStatus("Python", "Motor local Chaquopy · funciona sin Internet", "Disponible", true),
        EngineStatus("Java", "BeanShell 2.1.1 · intérprete de scripts Java offline", "Pendiente de prueba", false),
        EngineStatus("C++", "Compilador y entorno local compatibles con Android", "En preparación", false),
        EngineStatus("C#", "Runtime y compilador local; requiere evaluación", "En evaluación", false),
        EngineStatus("Windows EXE", "Cola local de proyectos lista; falta conectar el trabajador Windows", "Preparación disponible", false)
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF151D31)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("ADMINISTRADOR DE MOTORES", color = Color(0xFF62D6C7), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("La cola de compilación ya guarda una copia ZIP de cada proyecto en el teléfono para enviarla después. La generación del ejecutable aún requiere conectar un trabajador Windows remoto. Java usa un intérprete de scripts, no un compilador Java completo.", color = Color(0xFF9AA8C2), fontSize = 12.sp)
            engines.forEachIndexed { index, engine ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(engine.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(engine.detail, color = Color(0xFF9AA8C2), fontSize = 11.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        engine.state,
                        color = if (engine.ready) Color(0xFF62D6C7) else Color(0xFFFFC857),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (index != engines.lastIndex) {
                    androidx.compose.material3.HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                }
            }
            Text(
                "Perfiles previstos: Python con PyInstaller, C++ con MinGW, C# con .NET y Java con JAR inicialmente. La conversión de Java a EXE y los instaladores quedan para etapas posteriores. Java usa BeanShell 2.1.1 (Apache 2.0): ejecuta scripts compatibles, pero no genera .class ni .exe. No es un entorno aislado; ejecuta solo código de confianza. La compatibilidad final debe verificarse compilando e instalando en dispositivos API 26+",
                color = Color(0xFF9AA8C2),
                fontSize = 11.sp
            )
        }
    }
}
