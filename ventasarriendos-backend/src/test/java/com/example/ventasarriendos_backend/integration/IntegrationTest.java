package com.example.ventasarriendos_backend.integration;

import com.example.ventasarriendos_backend.entity.Arriendo;
import com.example.ventasarriendos_backend.entity.Servicio;
import com.example.ventasarriendos_backend.entity.Usuario;
import com.example.ventasarriendos_backend.repository.ArriendoRepository;
import com.example.ventasarriendos_backend.repository.ServicioRepository;
import com.example.ventasarriendos_backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class IntegrationTest {

    @Autowired
    private ArriendoRepository arriendoRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void testArriendoIntegration() {

        Arriendo arriendo = new Arriendo();
        arriendo.setNombre("Casa de Playa");
        arriendo.setPrecioPorDia(120000.0);
        arriendo.setDescripcion("Hermosa casa frente al mar");
        arriendo.setDisponible(true);


        Arriendo savedArriendo = arriendoRepository.save(arriendo);


        assertThat(savedArriendo.getId()).isNotNull();
        assertThat(savedArriendo.getDisponible()).isTrue();

        Optional<Arriendo> foundArriendo = arriendoRepository.findById(savedArriendo.getId());
        assertThat(foundArriendo).isPresent();
        assertThat(foundArriendo.get().getNombre()).isEqualTo("Casa de Playa");
    }

    @Test
    void testServicioIntegration() {

        Servicio servicio = new Servicio();
        servicio.setNombre("Limpieza Premium");
        servicio.setPrecio(50000.0);
        servicio.setDescripcion("Servicio de limpieza premium");
        servicio.setDuracion("5 horas");


        Servicio savedServicio = servicioRepository.save(servicio);


        assertThat(savedServicio.getId()).isNotNull();
        assertThat(savedServicio.getDuracion()).isEqualTo("5 horas");

        Optional<Servicio> foundServicio = servicioRepository.findById(savedServicio.getId());
        assertThat(foundServicio).isPresent();
        assertThat(foundServicio.get().getPrecio()).isEqualTo(50000.0);
    }

    @Test
    void testUsuarioIntegration() {

        Usuario usuario = new Usuario();
        usuario.setEmail("test@integration.com");
        usuario.setPassword("integration123");
        usuario.setNombre("Integration User");
        usuario.setRol("ADMIN");

        Usuario savedUsuario = usuarioRepository.save(usuario);

        assertThat(savedUsuario.getId()).isNotNull();
        assertThat(savedUsuario.getRol()).isEqualTo("ADMIN");

        Optional<Usuario> foundUsuario = usuarioRepository.findByEmail("test@integration.com");
        assertThat(foundUsuario).isPresent();
        assertThat(foundUsuario.get().getNombre()).isEqualTo("Integration User");
    }

    @Test
    void testArriendoDisponible() {

        Arriendo arriendo1 = new Arriendo();
        arriendo1.setNombre("Disponible 1");
        arriendo1.setPrecioPorDia(100000.0);
        arriendo1.setDisponible(true);

        Arriendo arriendo2 = new Arriendo();
        arriendo2.setNombre("No Disponible");
        arriendo2.setPrecioPorDia(80000.0);
        arriendo2.setDisponible(false);

        arriendoRepository.save(arriendo1);
        arriendoRepository.save(arriendo2);

        var disponibles = arriendoRepository.findByDisponibleTrue();

        assertThat(disponibles).hasSize(1);
        assertThat(disponibles.get(0).getNombre()).isEqualTo("Disponible 1");
    }
}