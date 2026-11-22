package com.example.modulo_solicitudes.ui.login

data class LoginValidationResult(
    val usuarioError: String? = null,
    val passwordError: String? = null
) {
    val isValid: Boolean
        get() = usuarioError == null && passwordError == null
}

data class TechnicianProfile(
    val username: String,
    val displayName: String,
    val especialidad: String
)

object LoginValidation {
    const val ADMIN_USERNAME = "admin"
    const val ADMIN_EMAIL = "admin@admin.com"
    const val ADMIN_PASSWORD = "admin"
    const val ADMIN_PASSWORD_ALT = "admin123"

    const val USER_USERNAME = "usuario"
    const val USER_USERNAME_ALT = "cliente"
    const val USER_EMAIL = "usuario@correo.com"
    const val USER_PASSWORD = "usuario"
    const val USER_PASSWORD_ALT = "usuario123"

    val TECNICOS_DISPONIBLES = listOf(
        TechnicianProfile("tec1", "Técnico 1: Juan Pérez", "Soporte Redes"),
        TechnicianProfile("tec2", "Técnico 2: María López", "Hardware y Sistemas"),
        TechnicianProfile("tec3", "Técnico 3: Carlos Ruiz", "Infraestructura")
    )

    fun validateFields(usuario: String, password: String): LoginValidationResult {
        val trimmedUsuario = usuario.trim()

        return LoginValidationResult(
            usuarioError = when {
                trimmedUsuario.isEmpty() -> "El usuario o correo es obligatorio"
                trimmedUsuario.length < 3 -> "El usuario debe tener al menos 3 caracteres"
                else -> null
            },
            passwordError = when {
                password.isEmpty() -> "La contraseña es obligatoria"
                password.length < 4 -> "La contraseña debe tener al menos 4 caracteres"
                else -> null
            }
        )
    }

    fun getRoleForCredentials(usuario: String, password: String): UserRole? {
        val trimmedUsuario = usuario.trim()
        val isAdminUser = trimmedUsuario.equals(ADMIN_USERNAME, ignoreCase = true) ||
                trimmedUsuario.equals(ADMIN_EMAIL, ignoreCase = true)
        val isAdminPass = password == ADMIN_PASSWORD || password == ADMIN_PASSWORD_ALT

        if (isAdminUser && isAdminPass) {
            return UserRole.ADMIN
        }

        // Check if technician profile
        val isTecnico = TECNICOS_DISPONIBLES.any {
            trimmedUsuario.equals(it.username, ignoreCase = true) ||
            trimmedUsuario.equals("tecnico${it.username.takeLast(1)}", ignoreCase = true)
        }
        val isTecnicoPass = password == "tec" || password == "tecnico" || password == "123456" ||
                TECNICOS_DISPONIBLES.any { password.equals(it.username, ignoreCase = true) }

        if (isTecnico && isTecnicoPass) {
            return UserRole.TECNICO
        }

        val isStandardUser = trimmedUsuario.equals(USER_USERNAME, ignoreCase = true) ||
                trimmedUsuario.equals(USER_USERNAME_ALT, ignoreCase = true) ||
                trimmedUsuario.equals(USER_EMAIL, ignoreCase = true) ||
                trimmedUsuario.startsWith("user", ignoreCase = true) ||
                trimmedUsuario.startsWith("usuario", ignoreCase = true) ||
                trimmedUsuario.startsWith("cliente", ignoreCase = true)
        val isUserPass = password == USER_PASSWORD || password == USER_PASSWORD_ALT ||
                password == "user" || password == "cliente" || password == "123456"

        if (isStandardUser && isUserPass) {
            return UserRole.USER
        }

        return null
    }

    fun getDisplayNameForUser(usuario: String): String {
        val trimmedUsuario = usuario.trim()
        if (trimmedUsuario.equals(ADMIN_USERNAME, ignoreCase = true)) return "Administrador / Coordinador"

        val tec = TECNICOS_DISPONIBLES.find {
            trimmedUsuario.equals(it.username, ignoreCase = true) ||
            trimmedUsuario.equals("tecnico${it.username.takeLast(1)}", ignoreCase = true)
        }
        if (tec != null) return tec.displayName

        return "Cliente / Usuario"
    }

    fun validateCredentials(usuario: String, password: String): Boolean {
        return getRoleForCredentials(usuario, password) != null
    }
}
