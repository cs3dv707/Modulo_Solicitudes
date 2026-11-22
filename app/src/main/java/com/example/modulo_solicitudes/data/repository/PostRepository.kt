package com.example.modulo_solicitudes.data.repository

import com.example.modulo_solicitudes.data.local.SolicitudDao
import com.example.modulo_solicitudes.data.local.SolicitudEntity
import com.example.modulo_solicitudes.data.remote.FirebaseApi
import com.example.modulo_solicitudes.data.remote.PostDto
import com.example.modulo_solicitudes.data.remote.RetrofitInstance
import com.example.modulo_solicitudes.data.remote.ServicioCatalogoDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class PostRepository(
    private val solicitudDao: SolicitudDao,
    private val api: FirebaseApi = RetrofitInstance.api
) {
    val localSolicitudes: Flow<List<SolicitudEntity>> = solicitudDao.getAllSolicitudes()

    private val defaultServicios = listOf(
        ServicioCatalogoDto(1, "Mantenimiento web", "Web", "Actualización y soporte de sitios web en Firebase"),
        ServicioCatalogoDto(2, "Soporte de correo", "Soporte", "Configuración y solución de problemas de correo corporativo"),
        ServicioCatalogoDto(3, "Hosting", "Infraestructura", "Alojamiento y gestión de servidores web"),
        ServicioCatalogoDto(4, "Redes y VPN", "Conectividad", "Diagnóstico de redes, switches y acceso remoto VPN"),
        ServicioCatalogoDto(5, "Soporte de Hardware", "Hardware", "Mantenimiento físico y cambio de componentes")
    )

    // Catálogo externo de servicios informáticos (Sincronizado con Firebase Realtime Database)
    suspend fun getCatalogoServicios(): List<ServicioCatalogoDto> {
        return runCatching {
            val response = api.getServiciosMap()
            val remoteServicios = if (response.isSuccessful) response.body()?.values?.toList() else null

            if (!remoteServicios.isNullOrEmpty()) {
                remoteServicios
            } else {
                // Si Firebase está vacío en 'servicios.json', inicializar con el catálogo predeterminado
                defaultServicios.forEach { servicio ->
                    runCatching { api.createServicio(servicio) }
                }
                defaultServicios
            }
        }.getOrDefault(defaultServicios)
    }

    // GET: Consulta Firebase Realtime Database y sincroniza publicaciones/solicitudes en Base de Datos Room local
    suspend fun fetchAndSyncPosts(): Result<List<SolicitudEntity>> {
        return runCatching {
            // Intentar obtener solicitudes reales de Firebase primero
            val responseSolicitudes = api.getSolicitudesFirebase()
            val remoteSolicitudes = if (responseSolicitudes.isSuccessful) responseSolicitudes.body()?.values?.toList() else null

            if (!remoteSolicitudes.isNullOrEmpty()) {
                // Sincronizar en Room DB local con protección completa contra nulos
                val solicitudesLimpias = remoteSolicitudes.map { solicitud ->
                    val safeCodigo = if (!solicitud.codigo.isNullOrBlank()) solicitud.codigo else "SOL-FIREBASE-${solicitud.id}"
                    val safeTitulo = if (!solicitud.titulo.isNullOrBlank()) solicitud.titulo else "Solicitud sin título"
                    val safeDescripcion = if (!solicitud.descripcion.isNullOrBlank()) solicitud.descripcion else "Sin descripción"
                    val safeCategoria = if (!solicitud.categoria.isNullOrBlank()) solicitud.categoria else "Soporte Técnico"
                    val safeServicio = if (!solicitud.servicio.isNullOrBlank()) solicitud.servicio else "Servicio Digital"
                    val safeEstado = if (!solicitud.estado.isNullOrBlank()) solicitud.estado else "Recibida"

                    solicitud.copy(
                        codigo = safeCodigo,
                        titulo = safeTitulo,
                        descripcion = safeDescripcion,
                        categoria = safeCategoria,
                        servicio = safeServicio,
                        estado = safeEstado
                    )
                }

                solicitudesLimpias.forEach { solicitud ->
                    val existing = solicitudDao.getSolicitudByCodigo(solicitud.codigo).firstOrNull()
                    if (existing == null) {
                        solicitudDao.insertSolicitud(solicitud)
                    } else {
                        solicitudDao.updateSolicitud(solicitud.copy(id = existing.id))
                    }
                }
                solicitudesLimpias
            } else {
                // Si no hay solicitudes en el nodo principal, consultar posts en Firebase
                val responsePosts = api.getPostsMap()
                val remotePosts = if (responsePosts.isSuccessful) responsePosts.body()?.values?.toList() else null

                val postsList = if (remotePosts.isNullOrEmpty()) {
                    val seedPosts = listOf(
                        PostDto(1, "Solicitud de prueba Firebase 1", "Mantenimiento de servidor web configurado en Firebase", 1),
                        PostDto(2, "Solicitud de prueba Firebase 2", "Soporte técnico de conectividad VPN y redes", 1),
                        PostDto(3, "Solicitud de prueba Firebase 3", "Revisión de hardware y equipos informáticos", 1)
                    )
                    seedPosts.forEach { post ->
                        runCatching { api.createPost(post) }
                    }
                    seedPosts
                } else {
                    remotePosts
                }

                postsList.take(10).forEach { post ->
                    val safeTitle = post.title?.take(50) ?: "Solicitud sin título"
                    val safeBody = post.body ?: "Sin descripción registrada"
                    val codigoGenerado = "SOL-FIREBASE-${post.id ?: System.currentTimeMillis().toString().takeLast(4)}"
                    val existing = solicitudDao.getSolicitudByCodigo(codigoGenerado).firstOrNull()
                    if (existing == null) {
                        val entity = SolicitudEntity(
                            codigo = codigoGenerado,
                            titulo = safeTitle,
                            descripcion = safeBody,
                            categoria = "Firebase Realtime DB",
                            servicio = "Servicio Remoto Firebase",
                            estado = "Recibida"
                        )
                        solicitudDao.insertSolicitud(entity)
                    }
                }

                postsList.map { post ->
                    SolicitudEntity(
                        id = (post.id ?: 0).toLong(),
                        codigo = "SOL-FIREBASE-${post.id ?: 1}",
                        titulo = post.title?.take(50) ?: "Solicitud sin título",
                        descripcion = post.body ?: "Sin descripción registrada",
                        categoria = "Firebase Realtime DB",
                        servicio = "Servicio Remoto Firebase",
                        estado = "Recibida"
                    )
                }
            }
        }
    }

    // POST: Envía HTTP POST a Firebase Realtime Database e inserta en la Base de Datos Room local
    suspend fun createPost(title: String, body: String, userId: Int = 1): Result<SolicitudEntity> {
        return runCatching {
            val dto = PostDto(title = title, body = body, userId = userId)
            val response = api.createPost(dto)

            if (!response.isSuccessful) {
                throw Exception("Error HTTP ${response.code()} en Firebase")
            }

            val codigoGenerado = "SOL-FIREBASE-${System.currentTimeMillis().toString().takeLast(5)}"
            val nuevaSolicitud = SolicitudEntity(
                codigo = codigoGenerado,
                titulo = title.trim(),
                descripcion = body.trim(),
                categoria = "Firebase Realtime DB",
                servicio = "Servicio Remoto Firebase",
                estado = "Recibida",
                fechaHora = System.currentTimeMillis()
            )

            val generatedId = solicitudDao.insertSolicitud(nuevaSolicitud)
            nuevaSolicitud.copy(id = generatedId)
        }
    }

    // PUT: Envía HTTP PUT a Firebase Realtime Database y actualiza en la Base de Datos Room local
    suspend fun updatePost(solicitud: SolicitudEntity, title: String, body: String): Result<SolicitudEntity> {
        return runCatching {
            val postId = if (solicitud.id > 0) solicitud.id.toInt() else 1
            val dto = PostDto(id = postId, title = title, body = body)
            val response = api.updatePost(postId, dto)

            if (!response.isSuccessful) {
                throw Exception("Error HTTP ${response.code()} al actualizar en Firebase")
            }

            val solicitudActualizada = solicitud.copy(
                titulo = title.trim(),
                descripcion = body.trim()
            )

            solicitudDao.updateSolicitud(solicitudActualizada)
            solicitudActualizada
        }
    }

    // DELETE: Envía HTTP DELETE a Firebase Realtime Database y elimina de la Base de Datos Room local
    suspend fun deletePost(solicitud: SolicitudEntity): Result<Unit> {
        return runCatching {
            val postId = if (solicitud.id > 0) solicitud.id.toInt() else 1
            val response = api.deletePost(postId)

            if (response.isSuccessful || response.code() == 200 || response.code() == 204) {
                solicitudDao.deleteSolicitud(solicitud)
            } else {
                throw Exception("Error HTTP ${response.code()} al eliminar en Firebase Realtime Database")
            }
        }
    }
}
