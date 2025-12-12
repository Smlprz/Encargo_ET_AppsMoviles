package com.example.ventasarriendos_backend.repository;

import com.example.ventasarriendos_backend.entity.Arriendo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Transactional
@ActiveProfiles("test")
class ArriendoRepositoryTest {
    @Autowired
    private ArriendoRepository arriendoRepository;

    @Test
    void testSaveAndFindArriendo() {
        Arriendo arriendo = new Arriendo();
        arriendo.setNombre("Casa Test");
        arriendo.setPrecioPorDia(50000.0);
        arriendo.setDescripcion("Casa para arriendo");
        arriendo.setDisponible(true);
        Arriendo saved = arriendoRepository.save(arriendo);
        Optional<Arriendo> found = arriendoRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getNombre()).isEqualTo("Casa Test");
        assertThat(found.get().getDisponible()).isTrue();
    }

    @Test
    void testFindByDisponibleTrue() {
        Arriendo a1 = new Arriendo();
        a1.setNombre("Casa Disponible");
        a1.setPrecioPorDia(50000.0);
        a1.setDisponible(true);
        arriendoRepository.save(a1);
        Arriendo a2 = new Arriendo();
        a2.setNombre("Casa No Disponible");
        a2.setPrecioPorDia(60000.0);
        a2.setDisponible(false);
        arriendoRepository.save(a2);
        List<Arriendo> disponibles = arriendoRepository.findByDisponibleTrue();
        assertThat(disponibles).hasSize(1);
        assertThat(disponibles.get(0).getNombre()).isEqualTo("Casa Disponible");
        assertThat(disponibles.get(0).getDisponible()).isTrue();
    }

    @Test
    void testUpdateArriendo() {
        Arriendo arriendo = new Arriendo();
        arriendo.setNombre("Casa Original");
        arriendo.setPrecioPorDia(40000.0);
        arriendo.setDisponible(true);
        Arriendo saved = arriendoRepository.save(arriendo);
        saved.setNombre("Casa Modificada");
        saved.setPrecioPorDia(45000.0);
        arriendoRepository.save(saved);
        Optional<Arriendo> updated = arriendoRepository.findById(saved.getId());
        assertThat(updated).isPresent();
        assertThat(updated.get().getNombre()).isEqualTo("Casa Modificada");
        assertThat(updated.get().getPrecioPorDia()).isEqualTo(45000.0);
    }

    @Test
    void testDeleteArriendo() {
        Arriendo arriendo = new Arriendo();
        arriendo.setNombre("Casa a Eliminar");
        arriendo.setPrecioPorDia(30000.0);
        arriendo.setDisponible(true);
        Arriendo saved = arriendoRepository.save(arriendo);
        arriendoRepository.deleteById(saved.getId());
        Optional<Arriendo> deleted = arriendoRepository.findById(saved.getId());
        assertThat(deleted).isEmpty();
    }
}