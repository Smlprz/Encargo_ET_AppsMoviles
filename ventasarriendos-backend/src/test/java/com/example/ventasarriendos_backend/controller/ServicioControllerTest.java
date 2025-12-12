package com.example.ventasarriendos_backend.controller;

import com.example.ventasarriendos_backend.entity.Servicio;
import com.example.ventasarriendos_backend.service.ServicioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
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

@WebMvcTest(ServicioController.class)
class ServicioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ServicioService servicioService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetAllServicios() throws Exception {
        Servicio s1 = new Servicio();
        s1.setId(1);
        s1.setNombre("Limpieza");
        s1.setPrecio(20000.0);

        Servicio s2 = new Servicio();
        s2.setId(2);
        s2.setNombre("Mantenimiento");
        s2.setPrecio(30000.0);

        List<Servicio> servicios = Arrays.asList(s1, s2);

        when(servicioService.getAllServicios()).thenReturn(servicios);

        mockMvc.perform(get("/api/servicios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nombre", is("Limpieza")))
                .andExpect(jsonPath("$[0].precio", is(20000.0)))
                .andExpect(jsonPath("$[1].nombre", is("Mantenimiento")))
                .andExpect(jsonPath("$[1].precio", is(30000.0)));
    }

    @Test
    void testGetServicioByIdFound() throws Exception {
        Servicio servicio = new Servicio();
        servicio.setId(1);
        servicio.setNombre("Limpieza Profesional");
        servicio.setPrecio(25000.0);
        servicio.setDuracion("3 horas");

        when(servicioService.getServicioById(1)).thenReturn(Optional.of(servicio));

        mockMvc.perform(get("/api/servicios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nombre", is("Limpieza Profesional")))
                .andExpect(jsonPath("$.precio", is(25000.0)));
    }

    @Test
    void testGetServicioByIdNotFound() throws Exception {
        when(servicioService.getServicioById(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/servicios/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateServicio() throws Exception {
        Servicio servicio = new Servicio();
        servicio.setId(1);
        servicio.setNombre("Nuevo Servicio");
        servicio.setPrecio(35000.0);
        servicio.setDuracion("4 horas");

        when(servicioService.saveServicio(any(Servicio.class))).thenReturn(servicio);

        mockMvc.perform(post("/api/servicios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(servicio)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Nuevo Servicio")))
                .andExpect(jsonPath("$.precio", is(35000.0)));
    }

    @Test
    void testUpdateServicio() throws Exception {
        Servicio existing = new Servicio();
        existing.setId(1);
        existing.setNombre("Servicio Original");

        Servicio updated = new Servicio();
        updated.setId(1);
        updated.setNombre("Servicio Actualizado");
        updated.setPrecio(40000.0);

        when(servicioService.getServicioById(1)).thenReturn(Optional.of(existing));
        when(servicioService.saveServicio(any(Servicio.class))).thenReturn(updated);

        mockMvc.perform(put("/api/servicios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Servicio Actualizado")));
    }

    @Test
    void testUpdateServicioNotFound() throws Exception {
        Servicio servicio = new Servicio();
        servicio.setNombre("Servicio Test");

        when(servicioService.getServicioById(999)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/servicios/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(servicio)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteServicio() throws Exception {
        Servicio servicio = new Servicio();
        servicio.setId(1);

        when(servicioService.getServicioById(1)).thenReturn(Optional.of(servicio));
        doNothing().when(servicioService).deleteServicio(1);

        mockMvc.perform(delete("/api/servicios/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteServicioNotFound() throws Exception {
        when(servicioService.getServicioById(999)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/servicios/999"))
                .andExpect(status().isNotFound());
    }
}