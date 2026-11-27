package com.example.modulo_solicitudes.ui.solicitud

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.modulo_solicitudes.data.remote.ServicioCatalogoDto
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolicitudFormScreen(
    viewModel: SolicitudViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showCameraX by remember { mutableStateOf(false) }
    var showSavedConfirmation by remember { mutableStateOf(false) }
    var expandedCategoria by remember { mutableStateOf(false) }
    var expandedServicio by remember { mutableStateOf(false) }

    val catalogoRestApi = remember {
        listOf(
            ServicioCatalogoDto(1, "Mantenimiento web", "Web", "Actualización y soporte de sitios web"),
            ServicioCatalogoDto(2, "Soporte de correo", "Soporte", "Configuración y solución de problemas"),
            ServicioCatalogoDto(3, "Hosting", "Infraestructura", "Alojamiento y gestión de sitios"),
            ServicioCatalogoDto(4, "Redes y VPN", "Conectividad", "Diagnóstico de routers, Wi-Fi y acceso remoto VPN"),
            ServicioCatalogoDto(5, "Reparación Hardware", "Hardware", "Mantenimiento preventivo y cambio de piezas PC/Laptop")
        )
    }

    val categoriasPredeterminadas = remember {
        listOf(
            "Web",
            "Soporte",
            "Infraestructura",
            "Conectividad",
            "Hardware",
            "Incidencia Crítica"
        )
    }

    val serviciosPredeterminados = remember {
        listOf(
            "Mantenimiento web",
            "Soporte de correo",
            "Hosting",
            "Redes y VPN",
            "Reparación Hardware"
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(showSavedConfirmation) {
        if (showSavedConfirmation) {
            val mensaje = if (uiState.isEditing) "Solicitud modificada correctamente" else "Solicitud registrada correctamente"
            snackbarHostState.showSnackbar(mensaje)
            delay(700)
            onBack()
        }
    }

    LaunchedEffect(uiState.guardadoError) {
        uiState.guardadoError?.let { snackbarHostState.showSnackbar(it) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showCameraX = true
        } else {
            Toast.makeText(context, "Se requiere permiso de cámara para tomar la fotografía", Toast.LENGTH_LONG).show()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onEvidenciaUriChange(uri.toString())
        }
    }

    if (showCameraX) {
        CameraXView(
            onPhotoCaptured = { uri ->
                viewModel.onEvidenciaUriChange(uri.toString())
                showCameraX = false
            },
            onClose = {
                showCameraX = false
            }
        )
    } else {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = if (uiState.isEditing) "Modificar Solicitud" else "Registrar Solicitud",
                            fontWeight = FontWeight.Bold
                        )
                    },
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AnimatedVisibility(
                    visible = showSavedConfirmation,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = if (uiState.isEditing) "¡Solicitud actualizada exitosamente!" else "¡Solicitud guardada exitosamente!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // TARJETA DE INTEGRACIÓN: Catálogo externo de servicios (API REST + Retrofit)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CloudDownload,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Catálogo de Servicios Informáticos (API REST Externa)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "Toque un servicio de la tabla externa para autocompletar la categoría y el servicio:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            catalogoRestApi.forEach { item ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.onCategoriaChange(item.categoria)
                                            viewModel.onServicioChange(item.servicio)
                                            Toast
                                                .makeText(
                                                    context,
                                                    "Seleccionado: ${item.servicio} (${item.categoria})",
                                                    Toast.LENGTH_SHORT
                                                )
                                                .show()
                                        },
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(10.dp),
                                    tonalElevation = 1.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "ID ${item.id}",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${item.servicio} (${item.categoria})",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = item.descripcion,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Sección 1: Información Básica
                FormSectionCard(
                    title = "1. Información de la Solicitud",
                    icon = Icons.AutoMirrored.Filled.Assignment
                ) {
                    // Título
                    OutlinedTextField(
                        value = uiState.titulo,
                        onValueChange = { viewModel.onTituloChange(it) },
                        label = { Text("Título de la Solicitud * (mínimo 5 caracteres)") },
                        placeholder = { Text("ej. Requerimiento de mantenimiento web") },
                        isError = uiState.tituloError != null,
                        supportingText = {
                            AnimatedVisibility(
                                visible = uiState.tituloError != null,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                uiState.tituloError?.let {
                                    Text(text = it, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        },
                        trailingIcon = {
                            if (uiState.tituloError != null || uiState.titulo.isNotBlank()) {
                                Icon(
                                    imageVector = if (uiState.tituloError == null) Icons.Default.CheckCircle
                                    else Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (uiState.tituloError == null) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Dropdown de Categoría
                    ExposedDropdownMenuBox(
                        expanded = expandedCategoria,
                        onExpandedChange = { expandedCategoria = !expandedCategoria }
                    ) {
                        OutlinedTextField(
                            value = uiState.categoria,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Categoría *") },
                            placeholder = { Text("Selecciona una categoría o tócala del catálogo API") },
                            isError = uiState.categoriaError != null,
                            supportingText = {
                                AnimatedVisibility(
                                    visible = uiState.categoriaError != null,
                                    enter = fadeIn() + expandVertically(),
                                    exit = fadeOut() + shrinkVertically()
                                ) {
                                    uiState.categoriaError?.let {
                                        Text(text = it, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategoria)
                            },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable, true),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = expandedCategoria,
                            onDismissRequest = { expandedCategoria = false }
                        ) {
                            categoriasPredeterminadas.forEach { opcion ->
                                DropdownMenuItem(
                                    text = { Text(opcion) },
                                    onClick = {
                                        viewModel.onCategoriaChange(opcion)
                                        expandedCategoria = false
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Categorías frecuentes:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(items = categoriasPredeterminadas) { opcion ->
                            FilterChip(
                                selected = uiState.categoria == opcion,
                                onClick = { viewModel.onCategoriaChange(opcion) },
                                label = { Text(opcion, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                // Sección 2: Servicio y Descripción
                FormSectionCard(
                    title = "2. Detalle del Servicio",
                    icon = Icons.Default.Build
                ) {
                    // Dropdown de Servicio Relacionado
                    ExposedDropdownMenuBox(
                        expanded = expandedServicio,
                        onExpandedChange = { expandedServicio = !expandedServicio }
                    ) {
                        OutlinedTextField(
                            value = uiState.servicio,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Servicio Relacionado *") },
                            placeholder = { Text("Selecciona un servicio") },
                            isError = uiState.servicioError != null,
                            supportingText = {
                                AnimatedVisibility(
                                    visible = uiState.servicioError != null,
                                    enter = fadeIn() + expandVertically(),
                                    exit = fadeOut() + shrinkVertically()
                                ) {
                                    uiState.servicioError?.let {
                                        Text(text = it, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedServicio)
                            },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable, true),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = expandedServicio,
                            onDismissRequest = { expandedServicio = false }
                        ) {
                            serviciosPredeterminados.forEach { opcion ->
                                DropdownMenuItem(
                                    text = { Text(opcion) },
                                    onClick = {
                                        viewModel.onServicioChange(opcion)
                                        expandedServicio = false
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Servicios frecuentes:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(serviciosPredeterminados) { opcion ->
                            FilterChip(
                                selected = uiState.servicio == opcion,
                                onClick = { viewModel.onServicioChange(opcion) },
                                label = { Text(opcion, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Descripción
                    OutlinedTextField(
                        value = uiState.descripcion,
                        onValueChange = { viewModel.onDescripcionChange(it) },
                        label = { Text("Descripción * (10 a 500 caracteres)") },
                        placeholder = { Text("Describe detalladamente el requerimiento o incidencia") },
                        isError = uiState.descripcionError != null,
                        supportingText = {
                            AnimatedVisibility(
                                visible = uiState.descripcionError != null,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                uiState.descripcionError?.let {
                                    Text(text = it, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        },
                        trailingIcon = {
                            if (uiState.descripcionError != null || uiState.descripcion.isNotBlank()) {
                                Icon(
                                    imageVector = if (uiState.descripcionError == null) Icons.Default.CheckCircle
                                    else Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (uiState.descripcionError == null) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        maxLines = 5,
                        shape = RoundedCornerShape(12.dp)


                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = uiState.telefono,
                        onValueChange = { viewModel.onTelefonoChange(it) },
                        label = { Text("Teléfono * (obligatorio)") },
                        placeholder = { Text("Agrega tu número de teléfono") },
                        isError = uiState.telefonoError != null,
                        supportingText = {
                            AnimatedVisibility(
                                visible = uiState.telefonoError != null,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                uiState.telefonoError?.let {
                                    Text(text = it, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        },
                        trailingIcon = {
                            if (uiState.telefonoError != null || uiState.telefono.isNotBlank()) {
                                Icon(
                                    imageVector = if (uiState.telefonoError == null) Icons.Default.CheckCircle
                                    else Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (uiState.telefonoError == null) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        maxLines = 5,
                        shape = RoundedCornerShape(12.dp)


                    )
                }

                // Sección 3: Evidencia Fotográfica
                FormSectionCard(
                    title = "3. Evidencia Adjunta (Opcional)",
                    icon = Icons.Default.PhotoCamera
                ) {
                    if (!uiState.evidenciaUri.isNullOrEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = uiState.evidenciaUri,
                                    contentDescription = "Evidencia capturada",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )

                                IconButton(
                                    onClick = { viewModel.onEvidenciaUriChange(null) },
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Quitar foto",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val hasPermission = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED

                                if (hasPermission) {
                                    showCameraX = true
                                } else {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.evidenciaUri.isNullOrEmpty()) "Tomar Foto" else "Cambiar"
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        OutlinedButton(
                            onClick = {
                                galleryLauncher.launch("image/*")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Galería")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Botón Guardar / Actualizar
                Button(
                    onClick = {
                        viewModel.guardarSolicitud(context) { showSavedConfirmation = true }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = !uiState.guardando,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (uiState.guardando) "Guardando..."
                        else if (uiState.isEditing) "Guardar Cambios"
                        else "Guardar Solicitud",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FormSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}
