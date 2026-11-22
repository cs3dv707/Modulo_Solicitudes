package com.example.modulo_solicitudes.ui.api

import com.example.modulo_solicitudes.data.local.SolicitudEntity

enum class ApiMethodTab {
    ALL, GET, POST, PUT, DELETE
}

data class PostUiState(
    val solicitudes: List<SolicitudEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isCreateDialogOpen: Boolean = false,
    val solicitudToEdit: SolicitudEntity? = null,
    val solicitudToDelete: SolicitudEntity? = null,
    val filterQuery: String = "",
    val selectedTab: ApiMethodTab = ApiMethodTab.ALL,
    val lastMethodExecuted: String? = null,
    val lastHttpResponseCode: String? = null,
    val lastResponsePayload: String? = null
)
