package com.example.modulo_solicitudes

import com.example.modulo_solicitudes.data.local.SolicitudEntity
import com.example.modulo_solicitudes.data.remote.PostDto
import com.example.modulo_solicitudes.ui.api.ApiMethodTab
import com.example.modulo_solicitudes.ui.api.PostUiState
import com.example.modulo_solicitudes.ui.login.LoginUiState
import com.example.modulo_solicitudes.ui.login.LoginValidation
import com.example.modulo_solicitudes.ui.login.UserRole
import com.example.modulo_solicitudes.ui.solicitud.SolicitudUiState
import com.example.modulo_solicitudes.ui.solicitud.SolicitudValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiRestAndEntityUnitTest {

    @Test
    fun test1_solicitudEntityDefaultState() {
        val entity = SolicitudEntity(
            codigo = "SOL-100",
            titulo = "Soporte Técnico",
            descripcion = "Problema con la conexión de red",
            categoria = "Soporte",
            servicio = "Red"
        )
        assertEquals(0L, entity.id)
        assertEquals("Recibida", entity.estado)
        assertNull(entity.evidenciaUri)
        assertNull(entity.motivoCierre)
    }

    @Test
    fun test2_solicitudEntityCustomValues() {
        val entity = SolicitudEntity(
            id = 5L,
            codigo = "SOL-200",
            titulo = "Cierre de cuenta",
            descripcion = "Cierre definitivo por término de contrato",
            categoria = "Cuentas",
            servicio = "Usuario",
            evidenciaUri = "file://evidencia.jpg",
            estado = "Cerrada",
            motivoCierre = "Atendido por administración"
        )
        assertEquals(5L, entity.id)
        assertEquals("Cerrada", entity.estado)
        assertEquals("file://evidencia.jpg", entity.evidenciaUri)
        assertEquals("Atendido por administración", entity.motivoCierre)
    }

    @Test
    fun test3_postDtoSerialization() {
        val dto = PostDto(id = 10, title = "Título API", body = "Cuerpo API", userId = 2)
        assertEquals(10, dto.id)
        assertEquals("Título API", dto.title)
        assertEquals("Cuerpo API", dto.body)
        assertEquals(2, dto.userId)
    }

    @Test
    fun test4_postUiStateDefaults() {
        val state = PostUiState()
        assertTrue(state.solicitudes.isEmpty())
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertNull(state.successMessage)
        assertEquals(ApiMethodTab.ALL, state.selectedTab)
    }

    @Test
    fun test5_postUiStateTabSelection() {
        val state = PostUiState(selectedTab = ApiMethodTab.POST, lastHttpResponseCode = "201 Created")
        assertEquals(ApiMethodTab.POST, state.selectedTab)
        assertEquals("201 Created", state.lastHttpResponseCode)
    }

    @Test
    fun test6_loginUiStateDefaults() {
        val state = LoginUiState()
        assertEquals("", state.usuario)
        assertEquals("", state.password)
        assertFalse(state.isSuccess)
        assertFalse(state.isLoading)
    }

    @Test
    fun test7_solicitudUiStateDefaults() {
        val state = SolicitudUiState()
        assertEquals("", state.titulo)
        assertEquals("", state.descripcion)
        assertFalse(state.isEditing)
        assertFalse(state.guardando)
    }

    @Test
    fun test8_solicitudValidationEmptyTitle() {
        val result = SolicitudValidation.validate("", "Descripción de prueba para la solicitud.", "Soporte", "Red", "912345678")
        assertEquals("El título es obligatorio", result.tituloError)
        assertFalse(result.isValid)
    }

    @Test
    fun test9_loginValidationAdminRole() {
        val role = LoginValidation.getRoleForCredentials("admin", "admin")
        assertEquals(UserRole.ADMIN, role)
    }

    @Test
    fun test10_loginValidationUserRole() {
        val role = LoginValidation.getRoleForCredentials("usuario", "usuario")
        assertEquals(UserRole.USER, role)
    }
}
