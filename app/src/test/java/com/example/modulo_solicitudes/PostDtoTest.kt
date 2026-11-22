package com.example.modulo_solicitudes

import com.example.modulo_solicitudes.data.remote.PostDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class PostDtoTest {

    @Test
    fun postDto_creation_correctValuesAssigned() {
        val post = PostDto(
            id = 1,
            title = "Prueba Título",
            body = "Prueba Contenido",
            userId = 1
        )

        assertEquals(1, post.id)
        assertEquals("Prueba Título", post.title)
        assertEquals("Prueba Contenido", post.body)
        assertEquals(1, post.userId)
    }

    @Test
    fun postDto_optionalId_isNullByDefault() {
        val post = PostDto(
            title = "Título Nuevo",
            body = "Cuerpo Nuevo"
        )

        assertEquals(null, post.id)
        assertNotNull(post.userId)
    }
}
