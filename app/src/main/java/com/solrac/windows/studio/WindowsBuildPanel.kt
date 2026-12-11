package com.solrac.windows.studio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BuildAccent = Color(0xFF62D6C7)
private val BuildMuted = Color(0xFF9AA8C2)
private val BuildPanel = Color(0xFF151D31)

/** UI for creating an offline snapshot of a Windows build request. */
@Composable
fun WindowsBuildPanel(
    repository: ProjectRepository,
    project: StudioProject,
    activeFileName: String,
    activeCode: String
) {
    val context = LocalContext.current
    val queue = remember(context, repository) { WindowsBuildQueue(context, repository) }
    var jobs by remember { mutableStateOf(queue.listJobs()) }
    var message by remember { mutableStateOf("Prepara una solicitud. El proyecto se conservará en el teléfono hasta conectar un compilador remoto.") }
    var preparing by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = BuildPanel),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("COMPILACIÓN PARA WINDOWS", color = BuildAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Preparar archivo ejecutable", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(
                "El teléfono prepara una copia ZIP segura del proyecto y la guarda en una cola local. La generación real del EXE necesita un trabajador Windows remoto; todavía no hay un servidor conectado.",
                color = BuildMuted,
                fontSize = 12.sp
            )
            Text("Proyecto: ${project.name} · ${project.language}", color = Color.White, fontSize = 12.sp)
            val output = if (project.language == "Java") "JAR (EXE empaquetado en una etapa posterior)" else "EXE de Windows x64"
            Text("Salida prevista: $output", color = BuildAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Button(
                onClick = {
                    preparing = true
                    repository.saveFile(project, activeFileName, activeCode)
                    val result = queue.enqueue(project, activeFileName, activeCode)
                    message = result.message
                    jobs = queue.listJobs()
                    preparing = false
                },
                enabled = !preparing,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = BuildAccent, contentColor = Color(0xFF0B1020))
            ) {
                Text(if (preparing) "Preparando..." else "Preparar compilación")
            }
            Text(message, color = BuildMuted, fontSize = 11.sp)
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = BuildPanel),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("COLA DE COMPILACIONES", color = BuildAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            if (jobs.isEmpty()) {
                Text("Todavía no hay solicitudes guardadas.", color = BuildMuted, fontSize = 12.sp)
            } else {
                jobs.take(10).forEachIndexed { index, job ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(job.projectName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${job.language} · ${job.outputName}", color = BuildMuted, fontSize = 11.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Pendiente de servicio Windows", color = Color(0xFFFFC857), fontSize = 10.sp, modifier = Modifier.weight(1f))
                            Text(SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(job.createdAt)), color = BuildMuted, fontSize = 10.sp)
                        }
                    }
                    if (index != jobs.take(10).lastIndex) HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                }
            }
            Text("Las solicitudes permanecen guardadas aunque cierres la app o no tengas Internet. Aún no se envían ni generan archivos ejecutables.", color = BuildMuted, fontSize = 10.sp)
        }
    }
}
