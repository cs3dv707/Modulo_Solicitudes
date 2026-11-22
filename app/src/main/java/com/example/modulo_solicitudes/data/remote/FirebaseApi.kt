package com.example.modulo_solicitudes.data.remote

import com.example.modulo_solicitudes.data.local.SolicitudEntity
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface FirebaseApi {

    // GET: Obtener solicitudes registradas en Firebase Realtime Database (Map de Objeto JSON)
    @GET("solicitudes.json")
    suspend fun getSolicitudesFirebase(): Response<Map<String, SolicitudEntity>?>

    // GET: Obtener publicaciones desde Firebase Realtime Database
    @GET("posts.json")
    suspend fun getPostsMap(): Response<Map<String, PostDto>?>

    // GET: Obtener publicación por ID desde Firebase Realtime Database
    @GET("posts/{id}.json")
    suspend fun getPostById(@Path("id") id: Int): Response<PostDto?>

    // POST: Crear una nueva publicación en Firebase Realtime Database
    @POST("posts.json")
    suspend fun createPost(@Body post: PostDto): Response<Map<String, String>?>

    // PUT: Actualizar una publicación existente en Firebase Realtime Database
    @PUT("posts/{id}.json")
    suspend fun updatePost(@Path("id") id: Int, @Body post: PostDto): Response<PostDto?>

    // DELETE: Eliminar una publicación de Firebase Realtime Database
    @DELETE("posts/{id}.json")
    suspend fun deletePost(@Path("id") id: Int): Response<Unit>

    // GET: Obtener catálogo de servicios informáticos desde Firebase
    @GET("servicios.json")
    suspend fun getServiciosMap(): Response<Map<String, ServicioCatalogoDto>?>

    // POST: Agregar un nuevo servicio al catálogo en Firebase Realtime Database
    @POST("servicios.json")
    suspend fun createServicio(@Body servicio: ServicioCatalogoDto): Response<Map<String, String>?>
}
