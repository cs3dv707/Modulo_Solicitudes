package com.example.modulo_solicitudes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.modulo_solicitudes.ui.login.LoginScreen
import com.example.modulo_solicitudes.ui.login.LoginViewModel
import com.example.modulo_solicitudes.ui.login.UserRole
import com.example.modulo_solicitudes.ui.menu.MenuScreen
import com.example.modulo_solicitudes.ui.theme.Modulo_SolicitudesTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppUiInstrumentedTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun test1_loginScreen_displaysTitleAndInputs() {
        composeTestRule.setContent {
            Modulo_SolicitudesTheme {
                LoginScreen(
                    viewModel = LoginViewModel(),
                    onLoginSuccess = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Iniciar Sesión").assertIsDisplayed()
        composeTestRule.onNodeWithText("Usuario / Perfil").assertIsDisplayed()
        composeTestRule.onNodeWithText("Contraseña").assertIsDisplayed()
    }

    @Test
    fun test2_loginScreen_emptySubmit_showsValidationErrors() {
        composeTestRule.setContent {
            Modulo_SolicitudesTheme {
                LoginScreen(
                    viewModel = LoginViewModel(),
                    onLoginSuccess = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Ingresar").performClick()
        composeTestRule.onNodeWithText("El usuario o correo es obligatorio").assertIsDisplayed()
    }

    @Test
    fun test3_loginScreen_invalidCredentials_showsError() {
        composeTestRule.setContent {
            Modulo_SolicitudesTheme {
                LoginScreen(
                    viewModel = LoginViewModel(),
                    onLoginSuccess = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Usuario / Perfil").performTextInput("usuarioInvalido")
        composeTestRule.onNodeWithText("Contraseña").performTextInput("claveInvalida")
        composeTestRule.onNodeWithText("Ingresar").performClick()

        composeTestRule.onNodeWithText("Credenciales incorrectas. Verifique el usuario o la contraseña.").assertIsDisplayed()
    }

    @Test
    fun test4_loginScreen_validAdminCredentials_triggersSuccessCallback() {
        var successTriggered = false
        composeTestRule.setContent {
            Modulo_SolicitudesTheme {
                LoginScreen(
                    viewModel = LoginViewModel(),
                    onLoginSuccess = { successTriggered = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Usuario / Perfil").performTextInput("admin")
        composeTestRule.onNodeWithText("Contraseña").performTextInput("admin")
        composeTestRule.onNodeWithText("Ingresar").performClick()
        composeTestRule.waitForIdle()

        assertTrue(successTriggered)
    }

    @Test
    fun test5_loginScreen_validUserCredentials_triggersSuccessCallback() {
        var successTriggered = false
        composeTestRule.setContent {
            Modulo_SolicitudesTheme {
                LoginScreen(
                    viewModel = LoginViewModel(),
                    onLoginSuccess = { successTriggered = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Usuario / Perfil").performTextInput("usuario")
        composeTestRule.onNodeWithText("Contraseña").performTextInput("usuario")
        composeTestRule.onNodeWithText("Ingresar").performClick()
        composeTestRule.waitForIdle()

        assertTrue(successTriggered)
    }

    @Test
    fun test6_menuScreen_adminRole_displaysAdminOptions() {
        composeTestRule.setContent {
            Modulo_SolicitudesTheme {
                MenuScreen(
                    userRole = UserRole.ADMIN,
                    onNavigateToLista = {},
                    onNavigateToQrScanner = {},
                    onNavigateToForm = {},
                    onNavigateToApiPosts = {},
                    onLogout = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Menú Administrador / Coordinador").assertIsDisplayed()
        composeTestRule.onNodeWithText("1. Lista y Gestión de Solicitudes").assertIsDisplayed()
        composeTestRule.onNodeWithText("3. Catálogo External REST & API").assertIsDisplayed()
    }

    @Test
    fun test7_menuScreen_userRole_displaysUserOptions() {
        composeTestRule.setContent {
            Modulo_SolicitudesTheme {
                MenuScreen(
                    userRole = UserRole.USER,
                    onNavigateToLista = {},
                    onNavigateToQrScanner = {},
                    onNavigateToForm = {},
                    onNavigateToApiPosts = {},
                    onLogout = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Menú Cliente / Usuario").assertIsDisplayed()
        composeTestRule.onNodeWithText("1. Crear Solicitud").assertIsDisplayed()
        composeTestRule.onNodeWithText("2. Mis Solicitudes / Seguimiento").assertIsDisplayed()
    }

    @Test
    fun test8_menuScreen_logoutClick_triggersCallback() {
        var logoutTriggered = false
        composeTestRule.setContent {
            Modulo_SolicitudesTheme {
                MenuScreen(
                    userRole = UserRole.ADMIN,
                    onNavigateToLista = {},
                    onNavigateToQrScanner = {},
                    onNavigateToForm = {},
                    onNavigateToApiPosts = {},
                    onLogout = { logoutTriggered = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Cerrar Sesión").performClick()
        composeTestRule.waitForIdle()

        assertTrue(logoutTriggered)
    }

    @Test
    fun test9_menuScreen_adminApiPostsClick_triggersCallback() {
        var apiPostsTriggered = false
        composeTestRule.setContent {
            Modulo_SolicitudesTheme {
                MenuScreen(
                    userRole = UserRole.ADMIN,
                    onNavigateToLista = {},
                    onNavigateToQrScanner = {},
                    onNavigateToForm = {},
                    onNavigateToApiPosts = { apiPostsTriggered = true },
                    onLogout = {}
                )
            }
        }

        composeTestRule.onNodeWithText("3. Catálogo External REST & API").performClick()
        composeTestRule.waitForIdle()

        assertTrue(apiPostsTriggered)
    }

    @Test
    fun test10_menuScreen_manageRequestsClick_triggersCallback() {
        var listTriggered = false
        composeTestRule.setContent {
            Modulo_SolicitudesTheme {
                MenuScreen(
                    userRole = UserRole.ADMIN,
                    onNavigateToLista = { listTriggered = true },
                    onNavigateToQrScanner = {},
                    onNavigateToForm = {},
                    onNavigateToApiPosts = {},
                    onLogout = {}
                )
            }
        }

        composeTestRule.onNodeWithText("1. Lista y Gestión de Solicitudes").performClick()
        composeTestRule.waitForIdle()

        assertTrue(listTriggered)
    }
}
