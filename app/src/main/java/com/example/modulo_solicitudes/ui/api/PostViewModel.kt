package com.example.modulo_solicitudes.ui.api

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.modulo_solicitudes.data.local.SolicitudEntity
import com.example.modulo_solicitudes.data.repository.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PostViewModel(private val repository: PostRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(PostUiState())
    val uiState: StateFlow<PostUiState> = _uiState.asStateFlow()

    init {
        observeLocalSolicitudes()
        fetchAndSyncPosts()
    }

    private fun observeLocalSolicitudes() {
        viewModelScope.launch {
            repository.localSolicitudes.collect { list ->
                _uiState.update { it.copy(solicitudes = list) }
            }
        }
    }

    fun selectTab(tab: ApiMethodTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    // GET: Obtener publicaciones desde API REST y sincronizar con Base de Datos Room local
    fun fetchAndSyncPosts() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.fetchAndSyncPosts()
                .onSuccess { remoteList ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            lastMethodExecuted = "GET /posts",
                            lastHttpResponseCode = "200 OK",
                            lastResponsePayload = "Se sincronizaron los datos de la API REST en la Base de Datos Room local (${remoteList.size} items)."
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error al sincronizar datos de la API: ${error.localizedMessage}",
                            lastMethodExecuted = "GET /posts",
                            lastHttpResponseCode = "ERROR / Network Failure",
                            lastResponsePayload = error.localizedMessage
                        )
                    }
                }
        }
    }

    // POST: Crear una nueva publicación en API REST y guardar en Base de Datos Room local
    fun createPost(title: String, body: String) {
        if (title.isBlank() || body.isBlank()) {
            _uiState.update { it.copy(errorMessage = "El título y el contenido no pueden estar vacíos") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null, isCreateDialogOpen = false) }
        viewModelScope.launch {
            repository.createPost(title, body)
                .onSuccess { newSolicitud ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            successMessage = "POST HTTP exitoso. Registrado en Base de Datos Room (Código: ${newSolicitud.codigo})",
                            lastMethodExecuted = "POST /posts",
                            lastHttpResponseCode = "201 Created",
                            lastResponsePayload = "{\n  \"codigo\": \"${newSolicitud.codigo}\",\n  \"titulo\": \"${newSolicitud.titulo}\",\n  \"guardadoEnRoom\": true\n}"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error al crear registro (POST): ${error.localizedMessage}",
                            lastMethodExecuted = "POST /posts",
                            lastHttpResponseCode = "ERROR",
                            lastResponsePayload = error.localizedMessage
                        )
                    }
                }
        }
    }

    // PUT: Actualizar en la API REST y guardar cambios en Base de Datos Room local
    fun updatePost(solicitud: SolicitudEntity, title: String, body: String) {
        if (title.isBlank() || body.isBlank()) {
            _uiState.update { it.copy(errorMessage = "El título y el contenido no pueden estar vacíos") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null, solicitudToEdit = null) }
        viewModelScope.launch {
            repository.updatePost(solicitud, title, body)
                .onSuccess { updatedSolicitud ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            successMessage = "PUT HTTP exitoso. Registro '${updatedSolicitud.codigo}' actualizado en Room",
                            lastMethodExecuted = "PUT /posts/${updatedSolicitud.id}",
                            lastHttpResponseCode = "200 OK",
                            lastResponsePayload = "{\n  \"id\": ${updatedSolicitud.id},\n  \"titulo\": \"${updatedSolicitud.titulo}\",\n  \"actualizadoEnRoom\": true\n}"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error al actualizar (PUT): ${error.localizedMessage}",
                            lastMethodExecuted = "PUT /posts/${solicitud.id}",
                            lastHttpResponseCode = "ERROR",
                            lastResponsePayload = error.localizedMessage
                        )
                    }
                }
        }
    }

    // DELETE: Eliminar de API REST y remover de Base de Datos Room local
    fun deletePost(solicitud: SolicitudEntity) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null, solicitudToDelete = null) }
        viewModelScope.launch {
            repository.deletePost(solicitud)
                .onSuccess {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            successMessage = "DELETE HTTP exitoso. Registro '${solicitud.codigo}' eliminado de Room DB",
                            lastMethodExecuted = "DELETE /posts/${solicitud.id}",
                            lastHttpResponseCode = "200 OK / 204 No Content",
                            lastResponsePayload = "Registro '${solicitud.codigo}' eliminado permanentemente de la Base de Datos Room."
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error al eliminar (DELETE): ${error.localizedMessage}",
                            lastMethodExecuted = "DELETE /posts/${solicitud.id}",
                            lastHttpResponseCode = "ERROR",
                            lastResponsePayload = error.localizedMessage
                        )
                    }
                }
        }
    }

    fun onFilterQueryChange(query: String) {
        _uiState.update { it.copy(filterQuery = query) }
    }

    fun openCreateDialog() {
        _uiState.update { it.copy(isCreateDialogOpen = true) }
    }

    fun closeCreateDialog() {
        _uiState.update { it.copy(isCreateDialogOpen = false) }
    }

    fun openEditDialog(solicitud: SolicitudEntity) {
        _uiState.update { it.copy(solicitudToEdit = solicitud) }
    }

    fun closeEditDialog() {
        _uiState.update { it.copy(solicitudToEdit = null) }
    }

    fun openDeleteDialog(solicitud: SolicitudEntity) {
        _uiState.update { it.copy(solicitudToDelete = solicitud) }
    }

    fun closeDeleteDialog() {
        _uiState.update { it.copy(solicitudToDelete = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    companion object {
        fun provideFactory(repository: PostRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(PostViewModel::class.java)) {
                        return PostViewModel(repository) as T
                    }
                    throw IllegalArgumentException("ViewModel desconocida")
                }
            }
    }
}
