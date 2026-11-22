package com.example.modulo_solicitudes.ui.menu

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.modulo_solicitudes.ui.login.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    userRole: UserRole,
    loggedDisplayName: String = "",
    onNavigateToLista: () -> Unit,
    onNavigateToQrScanner: () -> Unit,
    onNavigateToForm: () -> Unit,
    onNavigateToApiPosts: () -> Unit,
    onLogout: () -> Unit
) {
    val titleRole = when (userRole) {
        UserRole.ADMIN -> "Menú Administrador / Coordinador"
        UserRole.TECNICO -> "Menú Técnico"
        else -> "Menú Cliente / Usuario"
    }

    val iconHeader = when (userRole) {
        UserRole.ADMIN -> Icons.Default.AdminPanelSettings
        UserRole.TECNICO -> Icons.Default.Engineering
        else -> Icons.Default.Person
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
                                    imageVector = iconHeader,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = titleRole,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (loggedDisplayName.isNotBlank()) loggedDisplayName else "Gestión de Solicitudes Digitales",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Welcome Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = when (userRole) {
                        UserRole.ADMIN -> MaterialTheme.colorScheme.primaryContainer
                        UserRole.TECNICO -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.tertiaryContainer
                    }
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = when (userRole) {
                            UserRole.ADMIN -> MaterialTheme.colorScheme.primary
                            UserRole.TECNICO -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.tertiary
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = iconHeader,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = when (userRole) {
                                UserRole.ADMIN -> "¡Perfil Administrador!"
                                UserRole.TECNICO -> "¡Perfil Técnico!"
                                else -> "¡Perfil Cliente!"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (userRole) {
                                UserRole.ADMIN -> "Revisar, clasificar, definir prioridad, asignar técnicos y supervisar el panel resumen."
                                UserRole.TECNICO -> "Revisar solicitudes asignadas, antecedentes, registrar avances y proponer resolución."
                                else -> "Registrar requerimientos, realizar seguimiento, confirmar resolución o solicitar reapertura."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "Funcionalidades del perfil",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            when (userRole) {
                UserRole.ADMIN -> {
                    // Admin Option 1: Revisar y Clasificar Solicitudes
                    MenuItemCard(
                        title = "1. Lista y Gestión de Solicitudes",
                        subtitle = "Filtrar por Cliente, Estado, Prioridad y Responsable. Revisar y clasificar.",
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = onNavigateToLista
                    )

                    // Admin Option 2: Escanear QR
                    MenuItemCard(
                        title = "2. Escanear Código QR",
                        subtitle = "Consultar antecedentes de solicitudes escaneando código QR de rápida verificación.",
                        icon = Icons.Default.QrCodeScanner,
                        iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                        onClick = onNavigateToQrScanner
                    )

                    // Admin Option 3: API REST Catálogo y Pruebas
                    MenuItemCard(
                        title = "3. Catálogo External REST & API",
                        subtitle = "Catálogo externo de servicios (HTTP GET, POST, PUT, DELETE) e integración Retrofit",
                        icon = Icons.Default.CloudSync,
                        iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = onNavigateToApiPosts
                    )
                }

                UserRole.TECNICO -> {
                    // Técnico Option 1: Mis Solicitudes Asignadas
                    MenuItemCard(
                        title = "1. Mis Solicitudes Asignadas",
                        subtitle = "Ver requerimientos asignados a tu perfil de soporte técnico.",
                        icon = Icons.Default.Task,
                        iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = onNavigateToLista
                    )

                    // Técnico Option 2: Ver Antecedentes & Evidencias
                    MenuItemCard(
                        title = "2. Antecedentes & Registrar Avances",
                        subtitle = "Ingresar a solicitudes asignadas para ver historial, agregar fotos y proponer resolución.",
                        icon = Icons.Default.Build,
                        iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = onNavigateToLista
                    )

                    // Técnico Option 3: Escanear QR
                    MenuItemCard(
                        title = "3. Escanear Código QR",
                        subtitle = "Buscar solicitud asignada mediante lectura rápida de cámara",
                        icon = Icons.Default.QrCodeScanner,
                        iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                        onClick = onNavigateToQrScanner
                    )
                }

                else -> { // CLIENTE / USER
                    // Cliente Option 1: Crear Solicitud
                    MenuItemCard(
                        title = "1. Crear Solicitud",
                        subtitle = "Registrar nuevo requerimiento con título, servicio, foto/doc e integrar catálogo API REST.",
                        icon = Icons.Default.AddCard,
                        iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = onNavigateToForm
                    )

                    // Cliente Option 2: Mis solicitudes / seguimiento
                    MenuItemCard(
                        title = "2. Mis Solicitudes / Seguimiento",
                        subtitle = "Ver código único, estado, historial, confirmar resolución o pedir reapertura por WhatsApp.",
                        icon = Icons.Default.History,
                        iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = onNavigateToLista
                    )

                    // Cliente Option 3: Escanear QR
                    MenuItemCard(
                        title = "3. Escanear Código QR",
                        subtitle = "Consultar el estado de tu solicitud escaneando el código QR impreso o digital",
                        icon = Icons.Default.QrCodeScanner,
                        iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                        onClick = onNavigateToQrScanner
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Option: Cerrar Sesión
            MenuItemCard(
                title = "Cerrar Sesión",
                subtitle = "Regresar a la pantalla de login de perfiles",
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                iconContainerColor = MaterialTheme.colorScheme.errorContainer,
                iconTint = MaterialTheme.colorScheme.onErrorContainer,
                onClick = onLogout,
                isDangerous = true
            )
        }
    }
}

@Composable
private fun MenuItemCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconContainerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    isDangerous: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = iconContainerColor,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDangerous) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
