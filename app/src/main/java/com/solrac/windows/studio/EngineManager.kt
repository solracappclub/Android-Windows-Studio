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
        EngineStatus("Java", "Candidato BeanShell Android; falta validar ejecución real", "Pruebas pendientes", false),
        EngineStatus("C++", "Compilador y entorno local compatibles con Android", "En preparación", false),
        EngineStatus("C#", "Runtime y compilador local; requiere evaluación", "En evaluación", false),
        EngineStatus("Windows EXE", "Compilación en servidor Windows cuando haya Internet", "Remoto pendiente", false)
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
            Text("El instalador seguro ya prepara descargas HTTPS, verifica SHA-256 y extrae paquetes en el almacenamiento privado. Los paquetes de motores todavía no están habilitados. Java tiene un candidato Android en evaluación, pero aún no se ofrece como ejecutor.", color = Color(0xFF9AA8C2), fontSize = 12.sp)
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
                "Nota: la infraestructura de instalación está preparada, pero aún no hay paquetes habilitados. Java: se está evaluando BeanShell-Android (Apache 2.0). Antes de habilitarlo faltan pruebas de ejecución en dispositivo, compatibilidad con Android 8.0 (API 26), captura de salida y límites de recursos. No es un compilador Java completo ni un entorno aislado.",
                color = Color(0xFF9AA8C2),
                fontSize = 11.sp
            )
        }
    }
}
