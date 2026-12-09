package com.example.modulo_solicitudes.ui.solicitud

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.modulo_solicitudes.data.local.SolicitudEntity
import com.example.modulo_solicitudes.ui.login.LoginValidation
import com.example.modulo_solicitudes.ui.login.UserRole
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolicitudDetailScreen(
    userRole: UserRole,
    solicitudId: Long,
    viewModel: SolicitudViewModel,
    onNavigateToEdit: (SolicitudEntity) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(solicitudId) {
        viewModel.cargarSolicitudPorId(solicitudId)
    }

    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val solicitud = uiState.solicitudSeleccionada

    val isAdmin = userRole == UserRole.ADMIN
    val isTecnico = userRole == UserRole.TECNICO
    val isCliente = userRole == UserRole.USER || userRole == UserRole.CLIENTE

    // Dialog states
    var showAsignarDialog by remember { mutableStateOf(false) }
    var showPedirInfoDialog by remember { mutableStateOf(false) }
    var showResponderInfoDialog by remember { mutableStateOf(false) }
    var showRegistrarAvanceDialog by remember { mutableStateOf(false) }
    var showProponerResolucionDialog by remember { mutableStateOf(false) }
    var showCerrarAdminDialog by remember { mutableStateOf(false) }
    var showReaperturaDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    // Dialog form values
    var selectedTecnico by remember { mutableStateOf(LoginValidation.TECNICOS_DISPONIBLES.first().displayName) }
    var selectedPrioridad by remember { mutableStateOf("Media") }
    var expandedTecnicoMenu by remember { mutableStateOf(false) }
    var mensajePedirInfo by remember { mutableStateOf("") }
    var respuestaClienteInfo by remember { mutableStateOf("") }
    var avanceComentarioTexto by remember { mutableStateOf("") }
    var propuestaResolucionTexto by remember { mutableStateOf("") }
    var motivoReaperturaTexto by remember { mutableStateOf("") }
    var motivoCierreAdminTexto by remember { mutableStateOf("Solución verificada y cerrada por administración.") }

    // Admin Dialog: Asignar Técnico y Prioridad
    if (showAsignarDialog && solicitud != null) {
        AlertDialog(
            onDismissRequest = { showAsignarDialog = false },
            title = { Text("Definir Prioridad y Asignar Técnico", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Seleccione la prioridad y el técnico responsable para la solicitud ${solicitud.codigo}:")

                    Text("Prioridad:", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Alta", "Media", "Baja").forEach { prio ->
                            FilterChip(
                                selected = selectedPrioridad == prio,
                                onClick = { selectedPrioridad = prio },
                                label = { Text(prio) }
                            )
                        }
                    }

                    Text("Técnico Asignado:", style = MaterialTheme.typography.labelLarge)
                    ExposedDropdownMenuBox(
                        expanded = expandedTecnicoMenu,
                        onExpandedChange = { expandedTecnicoMenu = !expandedTecnicoMenu }
                    ) {
                        OutlinedTextField(
                            value = selectedTecnico,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTecnicoMenu) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedTecnicoMenu,
                            onDismissRequest = { expandedTecnicoMenu = false }
                        ) {
                            LoginValidation.TECNICOS_DISPONIBLES.forEach { tec ->
                                DropdownMenuItem(
                                    text = { Text("${tec.displayName} (${tec.especialidad})") },
                                    onClick = {
                                        selectedTecnico = tec.displayName
                                        expandedTecnicoMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.asignarTecnicoYPrioridad(solicitud, selectedTecnico, selectedPrioridad, context)
                    showAsignarDialog = false
                }) {
                    Text("Guardar y Asignar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAsignarDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Admin Dialog: Solicitar Información Adicional
    if (showPedirInfoDialog && solicitud != null) {
        AlertDialog(
            onDismissRequest = { showPedirInfoDialog = false },
            title = { Text("Solicitar Información Adicional", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Escriba la información o documento que requiere del cliente:")
                    OutlinedTextField(
                        value = mensajePedirInfo,
                        onValueChange = { mensajePedirInfo = it },
                        label = { Text("Mensaje para el cliente") },
                        placeholder = { Text("ej. Adjunte fotografía del mensaje de error o indique piso/oficina") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mensajePedirInfo.isNotBlank()) {
                            viewModel.solicitarInformacionAdicional(solicitud, mensajePedirInfo.trim(), context)
                            showPedirInfoDialog = false
                            mensajePedirInfo = ""
                        }
                    }
                ) {
                    Text("Enviar Solicitud")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPedirInfoDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Cliente Dialog: Responder Información Adicional
    if (showResponderInfoDialog && solicitud != null) {
        AlertDialog(
            onDismissRequest = { showResponderInfoDialog = false },
            title = { Text("Responder Información Adicional", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Detalle la información solicitada por el administrador:")
                    OutlinedTextField(
                        value = respuestaClienteInfo,
                        onValueChange = { respuestaClienteInfo = it },
                        label = { Text("Tu Respuesta / Detalles") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (respuestaClienteInfo.isNotBlank()) {
                            viewModel.responderInformacionAdicional(solicitud, respuestaClienteInfo.trim(), context)
                            showResponderInfoDialog = false
                            respuestaClienteInfo = ""
                        }
                    }
                ) {
                    Text("Enviar Respuesta")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResponderInfoDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Técnico Dialog: Registrar Avances y Evidencias
    if (showRegistrarAvanceDialog && solicitud != null) {
        AlertDialog(
            onDismissRequest = { showRegistrarAvanceDialog = false },
            title = { Text("Registrar Avances y Evidencias", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Describa el avance técnico realizado:")
                    OutlinedTextField(
                        value = avanceComentarioTexto,
                        onValueChange = { avanceComentarioTexto = it },
                        label = { Text("Comentario / Nota de avance") },
                        placeholder = { Text("ej. Se reemplazó el cable de red y se probó conectividad") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (avanceComentarioTexto.isNotBlank()) {
                            viewModel.registrarAvanceYEvidencia(solicitud, avanceComentarioTexto.trim(), null, context)
                            showRegistrarAvanceDialog = false
                            avanceComentarioTexto = ""
                        }
                    }
                ) {
                    Text("Registrar Avance")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRegistrarAvanceDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Técnico Dialog: Proponer Resolución
    if (showProponerResolucionDialog && solicitud != null) {
        AlertDialog(
            onDismissRequest = { showProponerResolucionDialog = false },
            title = { Text("Proponer Resolución de Solicitud", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Describa la solución final entregada al cliente:")
                    OutlinedTextField(
                        value = propuestaResolucionTexto,
                        onValueChange = { propuestaResolucionTexto = it },
                        label = { Text("Detalle de la resolución") },
                        placeholder = { Text("ej. Configuración de Wi-Fi completada y verificado correcto funcionamiento") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (propuestaResolucionTexto.isNotBlank()) {
                            viewModel.proponerResolucion(solicitud, propuestaResolucionTexto.trim(), context)
                            showProponerResolucionDialog = false
                            propuestaResolucionTexto = ""
                        }
                    }
                ) {
                    Text("Dar Solución (Pasa a Resuelta)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProponerResolucionDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Admin Dialog: Cerrar Solicitud (Asignar como Cerrada)
    if (showCerrarAdminDialog && solicitud != null) {
        AlertDialog(
            onDismissRequest = { showCerrarAdminDialog = false },
            title = { Text("Asignar / Marcar Solicitud como Cerrada", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Indique la nota o motivo de cierre final para la solicitud ${solicitud.codigo}:")
                    OutlinedTextField(
                        value = motivoCierreAdminTexto,
                        onValueChange = { motivoCierreAdminTexto = it },
                        label = { Text("Motivo / Nota de Cierre") },
                        placeholder = { Text("ej. Solución técnica verificada con éxito") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (motivoCierreAdminTexto.isNotBlank()) {
                            viewModel.actualizarEstadoSolicitud(
                                solicitud = solicitud,
                                nuevoEstado = "Cerrada",
                                motivoCierre = motivoCierreAdminTexto.trim(),
                                context = context
                            )
                            showCerrarAdminDialog = false
                        }
                    }
                ) {
                    Text("Confirmar y Cerrar Solicitud")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCerrarAdminDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Cliente Dialog: Pedir Reapertura
    if (showReaperturaDialog && solicitud != null) {
        AlertDialog(
            onDismissRequest = { showReaperturaDialog = false },
            title = { Text("Solicitar Reapertura de Solicitud", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Indique la razón por la cual solicita reabrir la atención:")
                    OutlinedTextField(
                        value = motivoReaperturaTexto,
                        onValueChange = { motivoReaperturaTexto = it },
                        label = { Text("Motivo de reapertura") },
                        placeholder = { Text("ej. El problema persiste o no quedó completamente resuelto") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (motivoReaperturaTexto.isNotBlank()) {
                            viewModel.pedirReapertura(solicitud, motivoReaperturaTexto.trim(), context)
                            showReaperturaDialog = false
                            motivoReaperturaTexto = ""
                        }
                    }
                ) {
                    Text("Enviar Reapertura")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReaperturaDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Confirm Delete Dialog
    if (showDeleteConfirmDialog && solicitud != null && isCliente) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Eliminar Solicitud") },
            text = { Text("¿Deseas eliminar permanentemente esta solicitud? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminarSolicitud(solicitud)
                        showDeleteConfirmDialog = false
                        onBack()
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Solicitud", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        if (solicitud == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Cargando información...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
            val fechaFormateada = dateFormat.format(Date(solicitud.fechaHora))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Tarjeta 1: Encabezado, Código y WhatsApp Simulado
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "CÓDIGO: ${solicitud.codigo}",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                PrioridadChip(prioridad = solicitud.prioridad)
                                EstadoChip(estado = solicitud.estado)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = solicitud.titulo,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Fecha de registro: $fechaFormateada",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }

                        if (!solicitud.tecnicoAsignado.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Engineering,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Responsable: ${solicitud.tecnicoAsignado}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Botón: Compartir referencia por WhatsApp (simulado)
                        OutlinedButton(
                            onClick = {
                                val mensaje = "Hola, comparto la referencia de mi solicitud N° ${solicitud.codigo}:\n• Título: ${solicitud.titulo}\n• Estado actual: ${solicitud.estado}\n• Servicio: ${solicitud.servicio}"
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    data = Uri.parse("https://api.whatsapp.com/send?text=${Uri.encode(mensaje)}")
                                }
                                runCatching {
                                    context.startActivity(intent)
                                }.onFailure {
                                    Toast.makeText(context, "Simulado WhatsApp:\n$mensaje", Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Compartir referencia por WhatsApp (simulado)")
                        }
                    }
                }

                // Sección 2: ACCIONES POR PERFIL SEGÚN DIAGRAMA
                when {
                    // ACCIONES ADMINISTRADOR / COORDINADOR
                    isAdmin -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Acciones Administrador / Coordinador", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }

                                if (solicitud.estado.equals("Resuelta", ignoreCase = true)) {
                                    Button(
                                        onClick = { showCerrarAdminDialog = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Asignar / Marcar como Cerrada", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { showAsignarDialog = true },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Engineering, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Asignar Técnico & Prioridad", style = MaterialTheme.typography.labelSmall)
                                    }

                                    OutlinedButton(
                                        onClick = { showPedirInfoDialog = true },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(imageVector = Icons.AutoMirrored.Filled.Comment, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Pedir Info Adicional", style = MaterialTheme.typography.labelSmall)
                                    }
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (!solicitud.estado.equals("Resuelta", ignoreCase = true) && !solicitud.estado.equals("Cerrada", ignoreCase = true)) {
                                        Button(
                                            onClick = { showCerrarAdminDialog = true },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Cerrar Solicitud", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { viewModel.actualizarEstadoSolicitud(solicitud, "En revisión", null, context) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Cambiar a En Revisión", style = MaterialTheme.typography.labelSmall)
                                    }

                                    OutlinedButton(
                                        onClick = { viewModel.actualizarEstadoSolicitud(solicitud, "Cancelada", "Cancelada por Administrador", context) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Text("Cancelar Solicitud", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    // ACCIONES TÉCNICO
                    isTecnico -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Engineering, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Acciones Soporte Técnico", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                }

                                if (solicitud.estado == "Asignada") {
                                    Button(
                                        onClick = { viewModel.actualizarEstadoSolicitud(solicitud, "En proceso", null, context) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Build, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Iniciar Trabajo (Cambiar a En proceso)")
                                    }
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { showRegistrarAvanceDialog = true },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(imageVector = Icons.AutoMirrored.Filled.Comment, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Registrar Avances", style = MaterialTheme.typography.labelSmall)
                                    }

                                    Button(
                                        onClick = { showProponerResolucionDialog = true },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                                    ) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Dar Solución (Pasar a Resuelta)", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    // ACCIONES CLIENTE
                    else -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Acciones del Cliente", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                                if (solicitud.estado == "Pendiente de información") {
                                    Button(
                                        onClick = { showResponderInfoDialog = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Responder Información Solicitada")
                                    }
                                }

                                if (solicitud.estado == "Resuelta") {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { viewModel.confirmarResolucion(solicitud, context) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Confirmar Resolución", style = MaterialTheme.typography.labelSmall)
                                        }

                                        OutlinedButton(
                                            onClick = { showReaperturaDialog = true },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Pedir Reapertura", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.cargarSolicitudParaEdicion(solicitud)
                                            onNavigateToEdit(solicitud)
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Modificar Datos", style = MaterialTheme.typography.labelSmall)
                                    }

                                    OutlinedButton(
                                        onClick = { showDeleteConfirmDialog = true },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Eliminar", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                // Si hay solicitud de información adicional por parte del Admin
                if (!solicitud.solicitudInfoAdicional.isNullOrEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Solicitud de Información Adicional (Admin)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = solicitud.solicitudInfoAdicional, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                // Si la solicitud tiene motivo o nota de cierre final
                if (!solicitud.motivoCierre.isNullOrEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Detalle de Cierre Final", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = solicitud.motivoCierre, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }

                // Tarjeta 3: Requerimiento Completo y Antecedentes
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Antecedentes e Información del Requerimiento",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        DetailRow(icon = Icons.Default.Person, label = "Cliente / Solicitante", value = solicitud.clienteNombre)
                        Spacer(modifier = Modifier.height(10.dp))
                        DetailRow(icon = Icons.Default.Category, label = "Categoría", value = solicitud.categoria)
                        Spacer(modifier = Modifier.height(10.dp))
                        DetailRow(icon = Icons.Default.Build, label = "Servicio Relacionado", value = solicitud.servicio)

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.Top) {
                            Icon(imageVector = Icons.Default.Description, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Descripción del Problema", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = solicitud.descripcion, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                // Tarjeta 4: Avances y Evidencias Registradas por el Técnico
                if (!solicitud.comentariosAvances.isNullOrEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.Comment, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Avances y Resoluciones Registradas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = solicitud.comentariosAvances, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                // Tarjeta 5: Historial de Cambios de Estado
                if (!solicitud.historialCambios.isNullOrEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Historial de Cambios", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = solicitud.historialCambios, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // Tarjeta 6: Evidencia Fotográfica
                if (!solicitud.evidenciaUri.isNullOrEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Evidencia Adjunta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            AsyncImage(
                                model = solicitud.evidenciaUri,
                                contentDescription = "Fotografía evidencia",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                // Tarjeta 7: QR de la Solicitud
                GenerarQrCodeCard(codigo = solicitud.codigo)
            }
        }
    }
}

@Composable
fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun GenerarQrCodeCard(codigo: String) {
    val qrBitmap = remember(codigo) {
        generarQrBitmap(codigo)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.QrCode,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Código QR de Verificación",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Escanea este código con la app para acceder a los detalles",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (qrBitmap != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Código QR de la solicitud $codigo",
                        modifier = Modifier
                            .size(200.dp)
                            .padding(12.dp)
                    )
                }
            } else {
                Text(
                    text = "No se pudo generar el código QR",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val context = LocalContext.current
            val clipboardManager = LocalClipboardManager.current

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = codigo,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(codigo))
                        Toast.makeText(context, "Código $codigo copiado al portapapeles", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copiar Código",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Copiar", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

private fun generarQrBitmap(contenido: String, ancho: Int = 512, alto: Int = 512): Bitmap? {
    return try {
        val bitMatrix = MultiFormatWriter().encode(contenido, BarcodeFormat.QR_CODE, ancho, alto)
        val bmp = Bitmap.createBitmap(ancho, alto, Bitmap.Config.RGB_565)
        for (x in 0 until ancho) {
            for (y in 0 until alto) {
                bmp.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        bmp
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
