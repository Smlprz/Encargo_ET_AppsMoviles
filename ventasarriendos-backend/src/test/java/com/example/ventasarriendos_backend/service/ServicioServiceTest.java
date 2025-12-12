package com.example.ventasarriendos_backend.service;

import com.example.ventasarriendos_backend.entity.Servicio;
import com.example.ventasarriendos_backend.repository.ServicioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioServiceTest {

    @Mock
    private ServicioRepository servicioRepository;

    @InjectMocks
    private ServicioService servicioService;

    @Test
    void testGetAllServicios() {
        Servicio s1 = new Servicio();
        s1.setId(1);
        s1.setNombre("Limpieza");

        Servicio s2 = new Servicio();
        s2.setId(2);
        s2.setNombre("Mantenimiento");

        when(servicioRepository.findAll()).thenReturn(Arrays.asList(s1, s2));

        List<Servicio> servicios = servicioService.getAllServicios();

        assertThat(servicios).hasSize(2);
        assertThat(servicios.get(0).getNombre()).isEqualTo("Limpieza");
        assertThat(servicios.get(1).getNombre()).isEqualTo("Mantenimiento");
    }

    @Test
    void testGetServicioByIdFound() {
        Servicio servicio = new Servicio();
        servicio.setId(1);
        servicio.setNombre("Limpieza Profesional");

        when(servicioRepository.findById(1)).thenReturn(Optional.of(servicio));

        Optional<Servicio> result = servicioService.getServicioById(1);

        assertThat(result).isPresent();
        assertThat(result.get().getNombre()).isEqualTo("Limpieza Profesional");
    }

    @Test
    void testGetServicioByIdNotFound() {
        when(servicioRepository.findById(999)).thenReturn(Optional.empty());

        Optional<Servicio> result = servicioService.getServicioById(999);

        assertThat(result).isEmpty();
    }

    @Test
    void testSaveServicio() {
        Servicio servicio = new Servicio();
        servicio.setNombre("Nuevo Servicio");
        servicio.setPrecio(25000.0);

        when(servicioRepository.save(any(Servicio.class))).thenReturn(servicio);

        Servicio saved = servicioService.saveServicio(servicio);

        assertThat(saved.getNombre()).isEqualTo("Nuevo Servicio");
        verify(servicioRepository, times(1)).save(servicio);
    }

    @Test
    void testDeleteServicio() {
        servicioService.deleteServicio(1);

        verify(servicioRepository, times(1)).deleteById(1);
    }
}