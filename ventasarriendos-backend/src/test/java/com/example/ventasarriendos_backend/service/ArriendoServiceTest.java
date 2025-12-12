package com.example.ventasarriendos_backend.service;

import com.example.ventasarriendos_backend.entity.Arriendo;
import com.example.ventasarriendos_backend.repository.ArriendoRepository;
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
class ArriendoServiceTest {

    @Mock
    private ArriendoRepository arriendoRepository;

    @InjectMocks
    private ArriendoService arriendoService;

    @Test
    void testGetAllArriendos() {
        Arriendo a1 = new Arriendo();
        a1.setId(1);
        a1.setNombre("Casa 1");

        Arriendo a2 = new Arriendo();
        a2.setId(2);
        a2.setNombre("Casa 2");

        when(arriendoRepository.findAll()).thenReturn(Arrays.asList(a1, a2));

        List<Arriendo> arriendos = arriendoService.getAllArriendos();

        assertThat(arriendos).hasSize(2);
        assertThat(arriendos.get(0).getNombre()).isEqualTo("Casa 1");
        assertThat(arriendos.get(1).getNombre()).isEqualTo("Casa 2");
    }

    @Test
    void testGetArriendosDisponibles() {
        Arriendo a1 = new Arriendo();
        a1.setId(1);
        a1.setNombre("Casa Disponible");
        a1.setDisponible(true);

        Arriendo a2 = new Arriendo();
        a2.setId(2);
        a2.setNombre("Casa No Disponible");
        a2.setDisponible(false);

        when(arriendoRepository.findByDisponibleTrue()).thenReturn(List.of(a1));

        List<Arriendo> disponibles = arriendoService.getArriendosDisponibles();

        assertThat(disponibles).hasSize(1);
        assertThat(disponibles.get(0).getNombre()).isEqualTo("Casa Disponible");
        assertThat(disponibles.get(0).getDisponible()).isTrue();
    }

    @Test
    void testGetArriendoByIdFound() {
        Arriendo arriendo = new Arriendo();
        arriendo.setId(1);
        arriendo.setNombre("Casa Test");

        when(arriendoRepository.findById(1)).thenReturn(Optional.of(arriendo));

        Optional<Arriendo> result = arriendoService.getArriendoById(1);

        assertThat(result).isPresent();
        assertThat(result.get().getNombre()).isEqualTo("Casa Test");
    }

    @Test
    void testGetArriendoByIdNotFound() {
        when(arriendoRepository.findById(999)).thenReturn(Optional.empty());

        Optional<Arriendo> result = arriendoService.getArriendoById(999);

        assertThat(result).isEmpty();
    }

    @Test
    void testSaveArriendo() {
        Arriendo arriendo = new Arriendo();
        arriendo.setNombre("Nueva Casa");
        arriendo.setPrecioPorDia(50000.0);

        when(arriendoRepository.save(any(Arriendo.class))).thenReturn(arriendo);

        Arriendo saved = arriendoService.saveArriendo(arriendo);

        assertThat(saved.getNombre()).isEqualTo("Nueva Casa");
        verify(arriendoRepository, times(1)).save(arriendo);
    }

    @Test
    void testDeleteArriendo() {
        arriendoService.deleteArriendo(1);

        verify(arriendoRepository, times(1)).deleteById(1);
    }
}