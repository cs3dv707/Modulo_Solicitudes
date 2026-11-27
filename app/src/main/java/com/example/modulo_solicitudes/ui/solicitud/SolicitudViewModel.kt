package com.example.modulo_solicitudes.ui.solicitud

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.modulo_solicitudes.data.local.SolicitudEntity
import com.example.modulo_solicitudes.data.repository.SolicitudRepository
import com.example.modulo_solicitudes.util.LocalNotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SolicitudViewModel(private val repository: SolicitudRepository) : ViewModel() {

    val solicitudes: StateFlow<List<SolicitudEntity>> = repository.allSolicitudes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(SolicitudUiState())
    val uiState: StateFlow<SolicitudUiState> = _uiState.asStateFlow()

    private fun timeStamp(): String {
        return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
    }

    private fun agregarHistorial(historialActual: String?, nuevoEvento: String): String {
        val linea = "[${timeStamp()}] $nuevoEvento"
        return if (historialActual.isNullOrBlank()) {
            linea
        } else {
            "$historialActual\n$linea"
        }
    }

    fun onTituloChange(titulo: String) {
        _uiState.update { currentState ->
            currentState.copy(
                titulo = titulo,
                tituloError = SolicitudValidation.validate(
                    titulo, currentState.descripcion, currentState.categoria, currentState.servicio, currentState.telefono
                ).tituloError,
                guardadoError = null
            )
        }
    }

    fun onDescripcionChange(descripcion: String) {
        _uiState.update { currentState ->
            val error = SolicitudValidation.validate(
                currentState.titulo, descripcion, currentState.categoria, currentState.servicio, currentState.telefono
            ).descripcionError
            currentState.copy(
                descripcion = descripcion,
                descripcionError = error,
                guardadoError = null
            )
        }
    }

    fun onCategoriaChange(categoria: String) {
        _uiState.update { currentState ->
            currentState.copy(
                categoria = categoria,
                categoriaError = SolicitudValidation.validate(
                    currentState.titulo, currentState.descripcion, categoria, currentState.servicio, currentState.telefono
                ).categoriaError,
                guardadoError = null
            )
        }
    }

    fun onServicioChange(servicio: String) {
        _uiState.update { currentState ->
            currentState.copy(
                servicio = servicio,
                servicioError = SolicitudValidation.validate(
                    currentState.titulo, currentState.descripcion, currentState.categoria, servicio, currentState.telefono
                ).servicioError,
                guardadoError = null
            )
        }
    }
    fun onTelefonoChange(telefono: String) {
        _uiState.update { currentState ->
            currentState.copy(
                telefono = telefono,
                telefonoError = SolicitudValidation.validate(
                    currentState.titulo, currentState.descripcion, currentState.categoria, currentState.servicio, telefono
                ).telefonoError,
                guardadoError = null
            )
        }
    }
    fun onEvidenciaUriChange(uriString: String?) {
        _uiState.update { currentState ->
            currentState.copy(evidenciaUri = uriString)
        }
    }



    fun validarFormulario(): Boolean {
        val state = _uiState.value

        val result = SolicitudValidation.validate(
            state.titulo, state.descripcion, state.categoria, state.servicio, state.telefono
        )

        _uiState.update {
            it.copy(
                tituloError = result.tituloError,
                descripcionError = result.descripcionError,
                categoriaError = result.categoriaError,
                servicioError = result.servicioError,
                telefonoError = result.telefonoError
            )
        }

        return result.isValid
    }

    fun cargarSolicitudParaEdicion(solicitud: SolicitudEntity) {
        _uiState.update {
            it.copy(
                titulo = solicitud.titulo,
                descripcion = solicitud.descripcion,
                categoria = solicitud.categoria,
                servicio = solicitud.servicio,
                telefono = solicitud.telefono,
                evidenciaUri = solicitud.evidenciaUri,
                motivoCierre = solicitud.motivoCierre,
                isEditing = true,
                idSolicitudEditando = solicitud.id,
                solicitudSeleccionada = solicitud,
                tituloError = null,
                descripcionError = null,
                categoriaError = null,
                servicioError = null,
                telefonoError = null,
                guardadoError = null
            )
        }
    }

    fun actualizarEstadoSolicitud(
        solicitud: SolicitudEntity,
        nuevoEstado: String,
        motivoCierre: String? = null,
        context: Context? = null
    ) {
        viewModelScope.launch {
            val nuevoHistorial = agregarHistorial(solicitud.historialCambios, "Cambio de estado: ${solicitud.estado} -> $nuevoEstado")
            val solicitudActualizada = solicitud.copy(
                estado = nuevoEstado,
                motivoCierre = if (nuevoEstado.equals("Cerrado", ignoreCase = true) || nuevoEstado.equals("Cerrada", ignoreCase = true)) motivoCierre else solicitud.motivoCierre,
                historialCambios = nuevoHistorial
            )
            repository.updateSolicitud(solicitudActualizada)
            _uiState.update { it.copy(solicitudSeleccionada = solicitudActualizada) }

            context?.let { ctx ->
                LocalNotificationHelper.notifyActualizacionEstado(ctx, solicitud.codigo, nuevoEstado)
            }
        }
    }

    // Método Admin: Definir Prioridad y Asignar Técnico
    fun asignarTecnicoYPrioridad(
        solicitud: SolicitudEntity,
        tecnico: String,
        prioridad: String,
        context: Context? = null
    ) {
        viewModelScope.launch {
            val nuevoEstado = "Asignada"
            val nuevoHistorial = agregarHistorial(
                solicitud.historialCambios,
                "Asignada a $tecnico con prioridad $prioridad"
            )
            val solicitudActualizada = solicitud.copy(
                prioridad = prioridad,
                tecnicoAsignado = tecnico,
                estado = nuevoEstado,
                historialCambios = nuevoHistorial
            )
            repository.updateSolicitud(solicitudActualizada)
            _uiState.update { it.copy(solicitudSeleccionada = solicitudActualizada) }

            context?.let { ctx ->
                LocalNotificationHelper.notifySolicitudAsignada(ctx, solicitud.codigo, tecnico)
            }
        }
    }

    // Método Admin: Pedir Información Adicional al Cliente
    fun solicitarInformacionAdicional(
        solicitud: SolicitudEntity,
        mensaje: String,
        context: Context? = null
    ) {
        viewModelScope.launch {
            val nuevoEstado = "Pendiente de información"
            val nuevoHistorial = agregarHistorial(
                solicitud.historialCambios,
                "Admin solicita información adicional: \"$mensaje\""
            )
            val solicitudActualizada = solicitud.copy(
                estado = nuevoEstado,
                solicitudInfoAdicional = mensaje,
                historialCambios = nuevoHistorial
            )
            repository.updateSolicitud(solicitudActualizada)
            _uiState.update { it.copy(solicitudSeleccionada = solicitudActualizada) }

            context?.let { ctx ->
                LocalNotificationHelper.notifyActualizacionEstado(ctx, solicitud.codigo, nuevoEstado)
            }
        }
    }

    // Método Cliente: Responder información adicional
    fun responderInformacionAdicional(
        solicitud: SolicitudEntity,
        respuesta: String,
        context: Context? = null
    ) {
        viewModelScope.launch {
            val nuevoEstado = "En revisión"
            val nuevoHistorial = agregarHistorial(
                solicitud.historialCambios,
                "Cliente responde información adicional: \"$respuesta\""
            )
            val nuevaDescripcion = "${solicitud.descripcion}\n\n[Información Adicional Responida el ${timeStamp()}]: $respuesta"
            val solicitudActualizada = solicitud.copy(
                estado = nuevoEstado,
                descripcion = nuevaDescripcion,
                historialCambios = nuevoHistorial
            )
            repository.updateSolicitud(solicitudActualizada)
            _uiState.update { it.copy(solicitudSeleccionada = solicitudActualizada) }

            context?.let { ctx ->
                LocalNotificationHelper.notifyActualizacionEstado(ctx, solicitud.codigo, nuevoEstado)
            }
        }
    }

    // Método Técnico: Registrar Avances y Evidencias
    fun registrarAvanceYEvidencia(
        solicitud: SolicitudEntity,
        comentarioAvance: String,
        nuevaEvidenciaUri: String? = null,
        context: Context? = null
    ) {
        viewModelScope.launch {
            val nuevoEstado = if (solicitud.estado == "Asignada") "En proceso" else solicitud.estado
            val entradaComentario = "[${timeStamp()}] ${solicitud.tecnicoAsignado ?: "Técnico"}: $comentarioAvance"
            val nuevosComentarios = if (solicitud.comentariosAvances.isNullOrBlank()) {
                entradaComentario
            } else {
                "${solicitud.comentariosAvances}\n$entradaComentario"
            }
            val nuevoHistorial = agregarHistorial(
                solicitud.historialCambios,
                "Avance registrado por técnico: \"$comentarioAvance\""
            )

            val solicitudActualizada = solicitud.copy(
                estado = nuevoEstado,
                comentariosAvances = nuevosComentarios,
                evidenciaUri = nuevaEvidenciaUri ?: solicitud.evidenciaUri,
                historialCambios = nuevoHistorial
            )
            repository.updateSolicitud(solicitudActualizada)
            _uiState.update { it.copy(solicitudSeleccionada = solicitudActualizada) }

            context?.let { ctx ->
                LocalNotificationHelper.notifyActualizacionEstado(ctx, solicitud.codigo, nuevoEstado)
            }
        }
    }

    // Método Técnico: Proponer Resolución
    fun proponerResolucion(
        solicitud: SolicitudEntity,
        propuestaResolucion: String,
        context: Context? = null
    ) {
        viewModelScope.launch {
            val nuevoEstado = "Resuelta"
            val entradaComentario = "[RESOLUCIÓN PROPUESTA ${timeStamp()}]: $propuestaResolucion"
            val nuevosComentarios = if (solicitud.comentariosAvances.isNullOrBlank()) {
                entradaComentario
            } else {
                "${solicitud.comentariosAvances}\n$entradaComentario"
            }
            val nuevoHistorial = agregarHistorial(
                solicitud.historialCambios,
                "Técnico propuso resolución: \"$propuestaResolucion\""
            )

            val solicitudActualizada = solicitud.copy(
                estado = nuevoEstado,
                comentariosAvances = nuevosComentarios,
                historialCambios = nuevoHistorial
            )
            repository.updateSolicitud(solicitudActualizada)
            _uiState.update { it.copy(solicitudSeleccionada = solicitudActualizada) }

            context?.let { ctx ->
                LocalNotificationHelper.notifySolicitudResuelta(ctx, solicitud.codigo)
            }
        }
    }

    // Método Cliente: Confirmar Resolución
    fun confirmarResolucion(
        solicitud: SolicitudEntity,
        context: Context? = null
    ) {
        viewModelScope.launch {
            val nuevoEstado = "Cerrada"
            val nuevoHistorial = agregarHistorial(
                solicitud.historialCambios,
                "Cliente confirmó la resolución de la solicitud"
            )
            val solicitudActualizada = solicitud.copy(
                estado = nuevoEstado,
                motivoCierre = "Resolución confirmada por el cliente",
                historialCambios = nuevoHistorial
            )
            repository.updateSolicitud(solicitudActualizada)
            _uiState.update { it.copy(solicitudSeleccionada = solicitudActualizada) }

            context?.let { ctx ->
                LocalNotificationHelper.notifyActualizacionEstado(ctx, solicitud.codigo, nuevoEstado)
            }
        }
    }

    // Método Cliente: Pedir Reapertura
    fun pedirReapertura(
        solicitud: SolicitudEntity,
        motivoReapertura: String,
        context: Context? = null
    ) {
        viewModelScope.launch {
            val nuevoEstado = "En revisión"
            val nuevoHistorial = agregarHistorial(
                solicitud.historialCambios,
                "Cliente solicitó reapertura. Motivo: \"$motivoReapertura\""
            )
            val solicitudActualizada = solicitud.copy(
                estado = nuevoEstado,
                motivoCierre = null,
                historialCambios = nuevoHistorial
            )
            repository.updateSolicitud(solicitudActualizada)
            _uiState.update { it.copy(solicitudSeleccionada = solicitudActualizada) }

            context?.let { ctx ->
                LocalNotificationHelper.notifyActualizacionEstado(ctx, solicitud.codigo, nuevoEstado)
            }
        }
    }

    fun guardarSolicitud(context: Context? = null, onSuccess: () -> Unit) {
        if (!validarFormulario()) return

        val state = _uiState.value
        _uiState.update { it.copy(guardando = true, guardadoError = null) }

        viewModelScope.launch {
            if (state.isEditing && state.idSolicitudEditando != null) {
                val solicitudExistente = state.solicitudSeleccionada
                if (solicitudExistente != null) {
                    val nuevoHistorial = agregarHistorial(solicitudExistente.historialCambios, "Solicitud editada por el usuario")
                    val solicitudActualizada = solicitudExistente.copy(
                        titulo = state.titulo.trim(),
                        descripcion = state.descripcion.trim(),
                        categoria = state.categoria.trim(),
                        servicio = state.servicio.trim(),
                        evidenciaUri = state.evidenciaUri,
                        historialCambios = nuevoHistorial
                    )
                    runCatching {
                        repository.updateSolicitud(solicitudActualizada)
                    }.onSuccess {
                        _uiState.update {
                            it.copy(guardando = false, guardadoExitosamente = true)
                        }
                        onSuccess()
                    }.onFailure { error ->
                        _uiState.update {
                            it.copy(
                                guardando = false,
                                guardadoError = error.localizedMessage
                                    ?: "No se pudo actualizar la solicitud."
                            )
                        }
                    }
                }
            } else {
                val codigoGenerado = "SOL-${System.currentTimeMillis().toString().takeLast(5)}"
                val historialInicial = "[${timeStamp()}] Solicitud creada en estado Recibida"
                val nuevaSolicitud = SolicitudEntity(
                    codigo = codigoGenerado,
                    titulo = state.titulo.trim(),
                    descripcion = state.descripcion.trim(),
                    categoria = state.categoria.trim(),
                    servicio = state.servicio.trim(),
                    evidenciaUri = state.evidenciaUri,
                    estado = "Recibida",
                    fechaHora = System.currentTimeMillis(),
                    historialCambios = historialInicial
                )

                val result = repository.insertSolicitud(nuevaSolicitud)
                result.onSuccess {
                    _uiState.update {
                        it.copy(guardando = false, guardadoExitosamente = true)
                    }
                    context?.let { ctx ->
                        LocalNotificationHelper.notifyNuevaSolicitud(ctx, codigoGenerado, nuevaSolicitud.titulo)
                    }
                    onSuccess()
                }.onFailure { error ->
                    _uiState.update {
                        it.copy(
                            guardando = false,
                            guardadoError = error.localizedMessage
                                ?: "No se pudo guardar la solicitud. Intenta nuevamente."
                        )
                    }
                }
            }
        }
    }

    fun seleccionarSolicitud(solicitud: SolicitudEntity) {
        _uiState.update { it.copy(solicitudSeleccionada = solicitud) }
    }

    fun cargarSolicitudPorId(id: Long) {
        viewModelScope.launch {
            repository.getSolicitudById(id).collect { solicitud ->
                _uiState.update { it.copy(solicitudSeleccionada = solicitud) }
            }
        }
    }

    fun eliminarSolicitud(solicitud: SolicitudEntity) {
        viewModelScope.launch {
            repository.deleteSolicitud(solicitud)
        }
    }

    fun resetFormulario() {
        _uiState.update {
            SolicitudUiState()
        }
    }

    companion object {
        fun provideFactory(repository: SolicitudRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(SolicitudViewModel::class.java)) {
                        return SolicitudViewModel(repository) as T
                    }
                    throw IllegalArgumentException("ViewModel desconocida")
                }
            }
    }
}
