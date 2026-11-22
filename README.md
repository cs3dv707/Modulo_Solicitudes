# 📱 Módulo de Solicitudes

Aplicación Android nativa desarrollada en **Kotlin** y **Jetpack Compose** diseñada para el registro, consulta, escaneo, asignación de técnicos y gestión integral de solicitudes de soporte, reclamos y requerimientos técnicos.

---

## 🌟 Funcionalidades Principales

### 1. 🔐 Autenticación y Control de Roles (Login)
- **Múltiples Roles de Usuario:** Soporte para Administrador, Técnicos y Usuarios/Clientes con credenciales predefinidas y validación en tiempo real.
- **Perfiles de Técnicos Asignables:** Selección de técnicos especializados (ej. Redes, Hardware, Infraestructura) para la atención de solicitudes.
- **Navegación Dinámica por Rol:** Acceso restringido o personalizado según el perfil autenticado en el sistema.

### 2. 📋 Gestión Avanzada de Solicitudes (CRUD Completo)
- **Dashboard Estadístico y Métricas:** Visualización del total de solicitudes registradas y desglose por estado y prioridad.
- **Búsqueda y Filtros en Tiempo Real:** Filtro rápido por título, código único (`SOL-XXXXX`), categoría, prioridad y servicio.
- **Filtro por Estado:** Clasificación ágil mediante chips (*Todas*, *Recibida*, *En Proceso*, *Resuelta*, *Cerrada*).
- **Detalle Integral:** Visualización de historial de cambios, comentarios de avances, información adicional, técnico asignado y cliente.
- **Eliminación y Cierre Seguro:** Confirmación modal mediante `AlertDialog` e ingreso de motivo de cierre.

### 3. ✍️ Formulario Inteligente y Validación
- **Secciones Estructuradas:** Formulario organizado en bloques visuales (*Información de la Solicitud*, *Detalle del Servicio*, *Prioridad y Asignación*, *Evidencia Adjunta*).
- **Validación en Tiempo Real:** Evaluación campo por campo (Título, Categoría, Servicio, Descripción).
- **Feedback Visual Inmediato:** Íconos de validación y mensajes de error con animaciones suaves (`AnimatedVisibility`).
- **Control de Longitud:** Restricción obligatoria de caracteres en la descripción.

### 4. 📸 Recursos Nativos y Notificaciones
- **Cámara Fotográfica (CameraX):** Captura directa de fotografías como evidencia adjunta al requerimiento.
- **Galería del Dispositivo:** Selección alternativa de imágenes mediante contratos de actividad.
- **Lector de Código QR (CameraX + ML Kit):** Escáner integrado para la búsqueda automática de solicitudes por su código único.
- **Generación de Código QR:** Generación dinámica de QR en el detalle de cada solicitud.
- **Notificaciones Locales (`LocalNotificationHelper`):** Alertas push locales para informar sobre la creación o actualización de solicitudes.

### 5. 🗄️ Persistencia de Datos con Room (Versión 4)
- **Base de Datos Local:** Implementación de `RoomDatabase` y `SolicitudDao` para asegurar persistencia offline.
- **Estrategias de Migración Explicitas:** Migraciones estructuradas desde la versión 1 hasta la versión 4 (`MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_3_4`) para incorporar columnas de prioridad, técnico asignado, cliente, historial de cambios, comentarios de avances y evidencia sin pérdida de datos.
- **Patrón Repository:** Desacoplamiento de la fuente de datos mediante `SolicitudRepository`.

### 6. 🌐 Integración de API REST y Firebase
- **Cliente HTTP Retrofit 2 + Gson:** Configuración de servicios API para consumo y sincronización remota de publicaciones (`/posts`).
- **Operaciones CRUD Remotas:** Soporte completo para métodos HTTP (GET, POST, PUT, DELETE).
- **Gestión de Estados de Red:** Indicadores de carga visuales y notificaciones mediante `SnackbarHost`.

### 7. 🎨 Diseño Moderno Material 3 y Animaciones
- **Tema Personalizado:** Paleta corporativa con soporte para modo claro y modo oscuro.
- **Micro-interacciones y Animaciones:** Transiciones fluidas, animaciones de entrada y redimensionamiento dinámico.

---

## 🏗️ Arquitectura del Proyecto

El proyecto sigue el patrón de arquitectura recomendado por Google **MVVM (Model-View-ViewModel)** estructurado en capas limpias:

```text
com.example.modulo_solicitudes/
├── data/
│   ├── local/          # Room Database (v4), Entity y DAO (SolicitudDao)
│   ├── remote/         # RetrofitInstance, FirebaseApi, PostDto, ServicioCatalogoDto
│   └── repository/     # SolicitudRepository, PostRepository
├── ui/
│   ├── api/            # PostScreen, PostViewModel, PostUiState (API REST)
│   ├── login/          # LoginScreen, LoginViewModel, LoginValidation, UserRole
│   ├── menu/           # MenuScreen
│   ├── navigation/     # AppNavigation (NavHost y rutas)
│   ├── solicitud/      # Pantallas, ViewModel, UiState y Validaciones
│   │   ├── CameraXView.kt
│   │   ├── ListaSolicitudesScreen.kt
│   │   ├── QrScanner.kt / QrScannerScreen.kt
│   │   ├── SolicitudDetailScreen.kt
│   │   ├── SolicitudFormScreen.kt
│   │   ├── SolicitudUiState.kt
│   │   ├── SolicitudValidation.kt
│   │   └── SolicitudViewModel.kt
│   └── theme/          # Color, Theme y Type (Material 3)
├── util/
│   └── LocalNotificationHelper.kt
└── MainActivity.kt
```

---

## 🧪 Pruebas Automatizadas (Unitarias e Instrumentadas)

El proyecto incluye una suite completa de **pruebas automatizadas** que abarcan validaciones de negocio, estados de entidades, serialización de DTOs, autenticación de roles, y pruebas de interfaz de usuario (Jetpack Compose).

### 1. Pruebas Unitarias (`app/src/test/`)
- Verificación de estados por defecto y personalizados de `SolicitudEntity`.
- Serialización y mapeo de DTOs de red.
- Validación de campos en formularios de solicitud y credenciales de acceso (Admin, Técnicos y Usuarios).

**Ejecución local (Unitarias):**
```powershell
.\gradlew.bat testDebugUnitTest
```

### 2. Pruebas Instrumentadas / UI (`app/src/androidTest/`)
- Renderizado de componentes en pantallas de inicio de sesión (`LoginScreen`).
- Verificación de opciones del menú por rol (`MenuScreen`).
- Comprobación de eventos de navegación y flujos de usuario.

**Ejecución en dispositivo / emulador:**
```powershell
.\gradlew.bat connectedAndroidTest
```

---

## ⚙️ Requisitos del Sistema y Ejecución

- **Android SDK:** Min SDK 24 (Android 7.0) / Target SDK 35 (Android 15)
- **Lenguaje:** Kotlin 2.0+
- **Herramienta de Construcción:** Gradle 8.x
- **Permisos Requeridos:** Cámara, notificaciones y almacenamiento local.

> 💡 **Nota:** Para probar las funcionalidades de Cámara y Escáner QR en el Emulador de Android Studio, se recomienda verificar que la cámara trasera esté configurada como `Webcam0` o `VirtualScene` en la configuración del dispositivo virtual (AVD).

---

## 🤝 Colaboración y Control de Versiones

- La planificación y distribución de tareas se encuentra documentada en el tablero correspondiente de **Trello**.
- El historial de commits e integración continua se gestiona mediante **Git y GitHub**.
