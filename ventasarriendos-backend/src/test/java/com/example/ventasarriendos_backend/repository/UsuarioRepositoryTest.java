package com.example.ventasarriendos_backend.repository;

import com.example.ventasarriendos_backend.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Transactional
class UsuarioRepositoryTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void testSaveAndFindUsuario() {
        Usuario usuario = new Usuario();
        usuario.setEmail("test@example.com");
        usuario.setPassword("password123");
        usuario.setNombre("Test User");
        usuario.setRol("USER");

        Usuario saved = usuarioRepository.save(usuario);

        Optional<Usuario> found = usuarioRepository.findByEmail("test@example.com");
        assertThat(found).isPresent();
        assertThat(found.get().getNombre()).isEqualTo("Test User");
        assertThat(found.get().getEmail()).isEqualTo("test@example.com");
        assertThat(found.get().getRol()).isEqualTo("USER");
    }

    @Test
    void testFindByEmailAndPassword() {
        Usuario usuario = new Usuario();
        usuario.setEmail("login@test.com");
        usuario.setPassword("mypassword");
        usuario.setNombre("Login Test");
        usuario.setRol("USER");

        usuarioRepository.save(usuario);

        Optional<Usuario> found = usuarioRepository.findByEmailAndPassword("login@test.com", "mypassword");
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("login@test.com");
        assertThat(found.get().getNombre()).isEqualTo("Login Test");
    }

    @Test
    void testExistsByEmail() {
        Usuario usuario = new Usuario();
        usuario.setEmail("exist@test.com");
        usuario.setPassword("pass");
        usuario.setNombre("Exist Test");
        usuario.setRol("USER");

        usuarioRepository.save(usuario);

        boolean exists = usuarioRepository.existsByEmail("exist@test.com");
        assertThat(exists).isTrue();

        boolean notExists = usuarioRepository.existsByEmail("nonexist@test.com");
        assertThat(notExists).isFalse();
    }

    @Test
    void testFindByEmailNotFound() {
        Optional<Usuario> found = usuarioRepository.findByEmail("nonexistent@test.com");
        assertThat(found).isEmpty();
    }

    @Test
    void testFindByEmailAndPasswordNotFound() {
        Optional<Usuario> found = usuarioRepository.findByEmailAndPassword("wrong@test.com", "wrong");
        assertThat(found).isEmpty();
    }
}