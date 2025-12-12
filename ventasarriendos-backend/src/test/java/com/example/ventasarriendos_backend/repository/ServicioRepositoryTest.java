package com.example.ventasarriendos_backend.repository;

import com.example.ventasarriendos_backend.entity.Servicio;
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
class ServicioRepositoryTest {
    @Autowired
    private ServicioRepository servicioRepository;

    @Test
    void testSaveAndFindServicio() {
        Servicio servicio = new Servicio();
        servicio.setNombre("Limpieza");
        servicio.setPrecio(20000.0);
        servicio.setDescripcion("Servicio de limpieza completo");
        servicio.setDuracion("2 horas");
        Servicio saved = servicioRepository.save(servicio);
        Optional<Servicio> found = servicioRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getNombre()).isEqualTo("Limpieza");
        assertThat(found.get().getPrecio()).isEqualTo(20000.0);
        assertThat(found.get().getDuracion()).isEqualTo("2 horas");
    }

    @Test
    void testFindAllServicios() {
        Servicio s1 = new Servicio();
        s1.setNombre("Limpieza");
        s1.setPrecio(20000.0);
        s1.setDuracion("2 horas");
        servicioRepository.save(s1);
        Servicio s2 = new Servicio();
        s2.setNombre("Mantenimiento");
        s2.setPrecio(30000.0);
        s2.setDuracion("3 horas");
        servicioRepository.save(s2);
        List<Servicio> servicios = servicioRepository.findAll();
        assertThat(servicios).hasSize(2);
        assertThat(servicios).extracting(Servicio::getNombre)
                .containsExactlyInAnyOrder("Limpieza", "Mantenimiento");
    }

    @Test
    void testUpdateServicio() {
        Servicio servicio = new Servicio();
        servicio.setNombre("Servicio Original");
        servicio.setPrecio(15000.0);
        servicio.setDuracion("1 hora");
        Servicio saved = servicioRepository.save(servicio);
        saved.setNombre("Servicio Actualizado");
        saved.setPrecio(18000.0);
        servicioRepository.save(saved);
        Optional<Servicio> updated = servicioRepository.findById(saved.getId());
        assertThat(updated).isPresent();
        assertThat(updated.get().getNombre()).isEqualTo("Servicio Actualizado");
        assertThat(updated.get().getPrecio()).isEqualTo(18000.0);
    }

    @Test
    void testDeleteServicio() {
        Servicio servicio = new Servicio();
        servicio.setNombre("Servicio a Eliminar");
        servicio.setPrecio(10000.0);
        servicio.setDuracion("1 hora");
        Servicio saved = servicioRepository.save(servicio);
        servicioRepository.deleteById(saved.getId());
        Optional<Servicio> deleted = servicioRepository.findById(saved.getId());
        assertThat(deleted).isEmpty();
    }
}