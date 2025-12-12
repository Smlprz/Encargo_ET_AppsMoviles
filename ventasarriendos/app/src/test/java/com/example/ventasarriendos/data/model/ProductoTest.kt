package com.example.ventasarriendos.data.model

import org.junit.Test
import org.junit.Assert.*

class ProductoTest {

    @Test
    fun producto_creation() {
        val producto = Producto(
            id = 1,
            nombre = "Laptop",
            precio = 1200.0,
            descripcion = "Laptop gaming",
            stock = 5
        )

        assertEquals(1, producto.id)
        assertEquals("Laptop", producto.nombre)
        assertEquals(1200.0, producto.precio, 0.0)
        assertEquals("Laptop gaming", producto.descripcion)
        assertEquals(5, producto.stock)
    }

    @Test
    fun producto_defaultValues() {

        val producto = Producto(
            id = 1,
            nombre = "Test",
            precio = 100.0,
            descripcion = "" 
        )

        assertEquals("", producto.descripcion)
        assertEquals(10, producto.stock)
    }
}