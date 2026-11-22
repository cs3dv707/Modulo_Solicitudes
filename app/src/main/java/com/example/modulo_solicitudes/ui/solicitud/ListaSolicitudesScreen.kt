package com.example.modulo_solicitudes.ui.solicitud

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.modulo_solicitudes.data.local.SolicitudEntity
import com.example.modulo_solicitudes.ui.login.UserRole
import com.example.modulo_solicitudes.ui.theme.StatusEnProcesoBg
import com.example.modulo_solicitudes.ui.theme.StatusEnProcesoFg
import com.example.modulo_solicitudes.ui.theme.StatusRecibidaBg
import com.example.modulo_solicitudes.ui.theme.StatusRecibidaFg
import com.example.modulo_solicitudes.ui.theme.StatusResueltaBg
import com.example.modulo_solicitudes.ui.theme.StatusResueltaFg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaSolicitudesScreen(
    userRole: UserRole,
    loggedDisplayName: String = "",
    viewModel: SolicitudViewModel,
    onNavigateToForm: () -> Unit,
    onSolicitudClick: (Long) -> Unit,
    onBack: () -> Unit
) {
    val solicitudes by viewModel.solicitudes.collectAsState()
    val isAdmin = userRole == UserRole.ADMIN
    val isTecnico = userRole == UserRole.TECNICO
    val isCliente = userRole == UserRole.USER || userRole == UserRole.CLIENTE

    var solicitudPendienteDeEliminar by remember { mutableStateOf<SolicitudEntity?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFiltroEstado by remember { mutableStateOf("Todas") }
    var selectedFiltroPrioridad by remember { mutableStateOf("Todas") }
    var soloAsignadasAMi by remember { mutableStateOf(isTecnico) }

    val solicitudesFiltradas = remember(solicitudes, searchQuery, selectedFiltroEstado, selectedFiltroPrioridad, soloAsignadasAMi, loggedDisplayName) {
        solicitudes.filter { solicitud ->
            val coincideBusqueda = searchQuery.isBlank() ||
                    solicitud.titulo.contains(searchQuery, ignoreCase = true) ||
                    solicitud.codigo.contains(searchQuery, ignoreCase = true) ||
                    solicitud.categoria.contains(searchQuery, ignoreCase = true) ||
                    solicitud.servicio.contains(searchQuery, ignoreCase = true) ||
                    (solicitud.tecnicoAsignado != null && solicitud.tecnicoAsignado.contains(searchQuery, ignoreCase = true))

            val coincideEstado = selectedFiltroEstado == "Todas" ||
                    solicitud.estado.equals(selectedFiltroEstado, ignoreCase = true)

            val coincidePrioridad = selectedFiltroPrioridad == "Todas" ||
                    solicitud.prioridad.equals(selectedFiltroPrioridad, ignoreCase = true)

            val coincideTecnico = !soloAsignadasAMi || (solicitud.tecnicoAsignado != null &&
                    (loggedDisplayName.isBlank() || solicitud.tecnicoAsignado.contains(loggedDisplayName, ignoreCase = true) ||
                     loggedDisplayName.contains(solicitud.tecnicoAsignado, ignoreCase = true)))

            coincideBusqueda && coincideEstado && coincidePrioridad && coincideTecnico
        }
    }

    if (solicitudPendienteDeEliminar != null && isCliente) {
        AlertDialog(
            onDismissRequest = { solicitudPendienteDeEliminar = null },
            title = { Text("Eliminar solicitud") },
            text = { Text("¿Seguro que deseas eliminar la solicitud \"${solicitudPendienteDeEliminar!!.titulo}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarSolicitud(solicitudPendienteDeEliminar!!)
                    solicitudPendienteDeEliminar = null
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { solicitudPendienteDeEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isTecnico) Icons.Default.Engineering
                                    else if (isAdmin) Icons.Default.Person
                                    else Icons.AutoMirrored.Filled.Assignment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = when {
                                    isAdmin -> "Panel de Control / Solicitudes"
                                    isTecnico -> "Mis Solicitudes Asignadas"
                                    else -> "Mis Solicitudes / Seguimiento"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAdmin) "Filtrar por Cliente, Estado, Prioridad y Responsable"
                                else if (isTecnico) "Ver antecedentes, avances y resolver"
                                else "Revisa el estado de tus requerimientos",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver al menú principal"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            if (isCliente) {
                FloatingActionButton(
                    onClick = onNavigateToForm,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Nueva Solicitud")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Panel Resumen de Solicitudes",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${solicitudes.size} solicitudes totales",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (isTecnico) {
                            FilterChip(
                                selected = soloAsignadasAMi,
                                onClick = { soloAsignadasAMi = !soloAsignadasAMi },
                                label = { Text("Solo mis asignadas") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item { StatBadge(label = "Recibidas", count = solicitudes.count { it.estado.equals("Recibida", ignoreCase = true) }) }
                        item { StatBadge(label = "En revisión", count = solicitudes.count { it.estado.equals("En revisión", ignoreCase = true) }) }
                        item { StatBadge(label = "Asignadas", count = solicitudes.count { it.estado.equals("Asignada", ignoreCase = true) }) }
                        item { StatBadge(label = "En proceso", count = solicitudes.count { it.estado.equals("En proceso", ignoreCase = true) }) }
                        item { StatBadge(label = "Resueltas", count = solicitudes.count { it.estado.equals("Resuelta", ignoreCase = true) }) }
                        item { StatBadge(label = "Cerradas", count = solicitudes.count { it.estado.equals("Cerrada", ignoreCase = true) || it.estado.equals("Cerrado", ignoreCase = true) }) }
                    }
                }
            }

            // Campo de Búsqueda
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                placeholder = { Text("Buscar por título, código, categoría, servicio o técnico...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Limpiar")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Fila de Chips de Filtro por Estado
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val opcionesEstado = listOf("Todas", "Recibida", "En revisión", "Pendiente de información", "Asignada", "En proceso", "Resuelta", "Cerrada", "Cancelada")
                items(opcionesEstado) { filtro ->
                    FilterChip(
                        selected = selectedFiltroEstado == filtro,
                        onClick = { selectedFiltroEstado = filtro },
                        label = { Text(filtro, style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = if (selectedFiltroEstado == filtro) {
                            {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = null,
                                )
                            }
                        } else null
                    )
                }
            }

            // Fila de Chips de Filtro por Prioridad
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val opcionesPrioridad = listOf("Todas", "Alta", "Media", "Baja")
                items(opcionesPrioridad) { prio ->
                    FilterChip(
                        selected = selectedFiltroPrioridad == prio,
                        onClick = { selectedFiltroPrioridad = prio },
                        label = { Text("Prioridad: $prio", style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (solicitudesFiltradas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Assignment,
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp),
                                    tint = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (solicitudes.isEmpty()) "No hay solicitudes registradas" else "No se encontraron resultados",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (solicitudes.isEmpty()) {
                                if (isCliente) "Crea tu primera solicitud presionando el botón +."
                                else "Aún no se han registrado solicitudes en el sistema."
                            } else "Prueba ajustando el término de búsqueda o desactivando filtros.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        if (solicitudes.isEmpty() && isCliente) {
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(onClick = onNavigateToForm) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Registrar Nueva Solicitud")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    items(solicitudesFiltradas, key = { it.id }) { solicitud ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 3 }
                        ) {
                            SolicitudCardItem(
                                solicitud = solicitud,
                                canDelete = isCliente,
                                onClick = { onSolicitudClick(solicitud.id) },
                                onDelete = { solicitudPendienteDeEliminar = solicitud }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatBadge(label: String, count: Int) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label: ",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun SolicitudCardItem(
    solicitud: SolicitudEntity,
    canDelete: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val fechaFormateada = dateFormat.format(Date(solicitud.fechaHora))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .animateContentSize()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Imagen de evidencia o placeholder
            if (!solicitud.evidenciaUri.isNullOrEmpty()) {
                AsyncImage(
                    model = solicitud.evidenciaUri,
                    contentDescription = "Evidencia fotografía",
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
            } else {
                Surface(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Sin evidencia",
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            // Información principal
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Código Badge
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = solicitud.codigo,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    // Priority & Estado Chips
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        PrioridadChip(prioridad = solicitud.prioridad)
                        EstadoChip(estado = solicitud.estado)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = solicitud.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Category,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${solicitud.categoria} | ${solicitud.servicio}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                if (!solicitud.tecnicoAsignado.isNullOrEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Engineering,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Técnico: ${solicitud.tecnicoAsignado}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = fechaFormateada,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                if (!solicitud.motivoCierre.isNullOrEmpty()) {
                    Text(
                        text = "Motivo cierre: ${solicitud.motivoCierre}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            if (canDelete) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun PrioridadChip(prioridad: String) {
    val (bgColor, fgColor) = when (prioridad.lowercase()) {
        "alta" -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        "media" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (prioridad.equals("Alta", ignoreCase = true)) {
                Icon(
                    imageVector = Icons.Default.PriorityHigh,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = prioridad,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = fgColor
            )
        }
    }
}

@Composable
fun EstadoChip(estado: String) {
    val (bgColor, fgColor) = when (estado.lowercase()) {
        "recibida" -> StatusRecibidaBg to StatusRecibidaFg
        "en revisión" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        "pendiente de información" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        "asignada" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        "en proceso" -> StatusEnProcesoBg to StatusEnProcesoFg
        "resuelta" -> StatusResueltaBg to StatusResueltaFg
        "cerrado", "cerrada" -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        "cancelada" -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = estado,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fgColor
        )
    }
}
