package com.example.ventasarriendos_backend.controller;

import com.example.ventasarriendos_backend.config.TestSecurityConfig;
import com.example.ventasarriendos_backend.entity.Producto;
import com.example.ventasarriendos_backend.service.ProductoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
@Import(TestSecurityConfig.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetAllProductos() throws Exception {
        Producto producto1 = new Producto();
        producto1.setId(1);
        producto1.setNombre("Laptop");
        producto1.setPrecio(1500.0);

        Producto producto2 = new Producto();
        producto2.setId(2);
        producto2.setNombre("Mouse");
        producto2.setPrecio(25.99);

        List<Producto> productos = Arrays.asList(producto1, producto2);

        when(productoService.getAllProductos()).thenReturn(productos);

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nombre", is("Laptop")))
                .andExpect(jsonPath("$[1].nombre", is("Mouse")));
    }

    @Test
    void testGetProductoById() throws Exception {
        Producto producto = new Producto();
        producto.setId(1);
        producto.setNombre("Laptop");
        producto.setPrecio(1500.0);
        producto.setStock(5);

        when(productoService.getProductoById(1)).thenReturn(Optional.of(producto));

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Laptop")))
                .andExpect(jsonPath("$.precio", is(1500.0)))
                .andExpect(jsonPath("$.stock", is(5)));
    }

    @Test
    void testGetProductoByIdNotFound() throws Exception {
        when(productoService.getProductoById(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/productos/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateProducto() throws Exception {
        Producto producto = new Producto();
        producto.setNombre("Nuevo Producto");
        producto.setPrecio(99.99);
        producto.setStock(10);

        Producto saved = new Producto();
        saved.setId(1);
        saved.setNombre("Nuevo Producto");
        saved.setPrecio(99.99);
        saved.setStock(10);

        when(productoService.saveProducto(any(Producto.class))).thenReturn(saved);

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(producto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nombre", is("Nuevo Producto")));
    }

    @Test
    void testDeleteProducto() throws Exception {
        doNothing().when(productoService).deleteProducto(1);

        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isOk());
    }
}