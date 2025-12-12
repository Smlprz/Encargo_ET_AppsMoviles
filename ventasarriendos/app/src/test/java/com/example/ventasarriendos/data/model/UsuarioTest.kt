package com.example.ventasarriendos.data.model

import org.junit.Test
import org.junit.Assert.*

class UsuarioTest {

    @Test
    fun usuario_creation() {
        val usuario = Usuario(
            id = 1,
            email = "test@test.com",
            password = "pass123",
            nombre = "Test User",
            rol = RolUsuario.CLIENTE
        )

        assertEquals(1, usuario.id)
        assertEquals("test@test.com", usuario.email)
        assertEquals("pass123", usuario.password)
        assertEquals("Test User", usuario.nombre)
        assertEquals(RolUsuario.CLIENTE, usuario.rol)
    }

    @Test
    fun rolUsuario_values() {
        assertEquals("ADMINISTRADOR", RolUsuario.ADMINISTRADOR.name)
        assertEquals("CLIENTE", RolUsuario.CLIENTE.name)
    }
}