package com.example.modulo_solicitudes

import com.example.modulo_solicitudes.ui.login.LoginValidation
import com.example.modulo_solicitudes.ui.login.LoginViewModel
import com.example.modulo_solicitudes.ui.login.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginValidationTest {

    @Test
    fun emptyFields_reportsErrors() {
        val result = LoginValidation.validateFields("", "")

        assertEquals("El usuario o correo es obligatorio", result.usuarioError)
        assertEquals("La contraseña es obligatoria", result.passwordError)
        assertFalse(result.isValid)
    }

    @Test
    fun shortUsuarioAndPassword_reportsMinLengthErrors() {
        val result = LoginValidation.validateFields("ad", "123")

        assertEquals("El usuario debe tener al menos 3 caracteres", result.usuarioError)
        assertEquals("La contraseña debe tener al menos 4 caracteres", result.passwordError)
        assertFalse(result.isValid)
    }

    @Test
    fun validFieldFormats_hasNoErrors() {
        val result = LoginValidation.validateFields("admin", "admin")

        assertNull(result.usuarioError)
        assertNull(result.passwordError)
        assertTrue(result.isValid)
    }

    @Test
    fun validAdminUsernameCredentials_accepted() {
        assertTrue(LoginValidation.validateCredentials("admin", "admin"))
        assertTrue(LoginValidation.validateCredentials("ADMIN", "admin123"))
        assertEquals(UserRole.ADMIN, LoginValidation.getRoleForCredentials("admin", "admin"))
    }

    @Test
    fun validAdminEmailCredentials_accepted() {
        assertTrue(LoginValidation.validateCredentials("admin@admin.com", "admin"))
        assertTrue(LoginValidation.validateCredentials("ADMIN@ADMIN.COM", "admin123"))
        assertEquals(UserRole.ADMIN, LoginValidation.getRoleForCredentials("admin@admin.com", "admin"))
    }

    @Test
    fun validUserCredentials_accepted() {
        assertTrue(LoginValidation.validateCredentials("usuario", "usuario"))
        assertTrue(LoginValidation.validateCredentials("user", "123456"))
        assertEquals(UserRole.USER, LoginValidation.getRoleForCredentials("usuario", "usuario"))
    }

    @Test
    fun validTechnicianCredentials_accepted() {
        assertTrue(LoginValidation.validateCredentials("tec1", "tec1"))
        assertTrue(LoginValidation.validateCredentials("tec2", "tec2"))
        assertTrue(LoginValidation.validateCredentials("tec3", "tec3"))
        assertEquals(UserRole.TECNICO, LoginValidation.getRoleForCredentials("tec1", "tec1"))
        assertEquals(UserRole.TECNICO, LoginValidation.getRoleForCredentials("tec2", "tec2"))
        assertEquals(UserRole.TECNICO, LoginValidation.getRoleForCredentials("tec3", "tec3"))
    }

    @Test
    fun invalidUserOrPassword_rejected() {
        assertFalse(LoginValidation.validateCredentials("user", "wrongpass"))
        assertFalse(LoginValidation.validateCredentials("admin", "wrongpass"))
        assertFalse(LoginValidation.validateCredentials("desconocido", "12345"))
    }

    @Test
    fun viewModel_loginSuccessWithAdmin() {
        val viewModel = LoginViewModel()
        viewModel.onUsuarioChanged("admin")
        viewModel.onPasswordChanged("admin")
        viewModel.onLoginClick()

        val state = viewModel.uiState.value
        assertTrue(state.isSuccess)
        assertEquals(UserRole.ADMIN, state.loggedRole)
        assertNull(state.generalError)
        assertNull(state.usuarioError)
        assertNull(state.passwordError)
    }

    @Test
    fun viewModel_loginSuccessWithUser() {
        val viewModel = LoginViewModel()
        viewModel.onUsuarioChanged("usuario")
        viewModel.onPasswordChanged("usuario")
        viewModel.onLoginClick()

        val state = viewModel.uiState.value
        assertTrue(state.isSuccess)
        assertEquals(UserRole.USER, state.loggedRole)
        assertNull(state.generalError)
        assertNull(state.usuarioError)
        assertNull(state.passwordError)
    }

    @Test
    fun viewModel_loginSuccessWithTechnician() {
        val viewModel = LoginViewModel()
        viewModel.onUsuarioChanged("tec1")
        viewModel.onPasswordChanged("tec1")
        viewModel.onLoginClick()

        val state = viewModel.uiState.value
        assertTrue(state.isSuccess)
        assertEquals(UserRole.TECNICO, state.loggedRole)
        assertEquals("Técnico 1: Juan Pérez", state.loggedDisplayName)
        assertNull(state.generalError)
        assertNull(state.usuarioError)
        assertNull(state.passwordError)
    }

    @Test
    fun viewModel_loginFailureWithInvalidCredentials() {
        val viewModel = LoginViewModel()
        viewModel.onUsuarioChanged("usuarioInvalido")
        viewModel.onPasswordChanged("claveInvalida")
        viewModel.onLoginClick()

        val state = viewModel.uiState.value
        assertFalse(state.isSuccess)
        assertEquals("Credenciales incorrectas. Verifique el usuario o la contraseña.", state.generalError)
    }
}
