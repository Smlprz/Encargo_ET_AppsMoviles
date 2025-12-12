package com.example.ventasarriendos_backend.service;

import com.example.ventasarriendos_backend.entity.Usuario;
import com.example.ventasarriendos_backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void testLoginSuccess() {
        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setEmail("test@example.com");
        usuario.setPassword("password123");
        usuario.setNombre("Test User");
        usuario.setRol("USER");

        when(usuarioRepository.findByEmail("test@example.com")).thenReturn(Optional.of(usuario));

        Optional<Usuario> result = usuarioService.login("test@example.com", "password123");

        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("test@example.com");
        assertThat(result.get().getNombre()).isEqualTo("Test User");
    }

    @Test
    void testLoginWrongPassword() {
        Usuario usuario = new Usuario();
        usuario.setEmail("test@example.com");
        usuario.setPassword("correctpassword");

        when(usuarioRepository.findByEmail("test@example.com")).thenReturn(Optional.of(usuario));

        Optional<Usuario> result = usuarioService.login("test@example.com", "wrongpassword");

        assertThat(result).isEmpty();
    }

    @Test
    void testLoginUserNotFound() {
        when(usuarioRepository.findByEmail("nonexistent@test.com")).thenReturn(Optional.empty());

        Optional<Usuario> result = usuarioService.login("nonexistent@test.com", "password");

        assertThat(result).isEmpty();
    }

    @Test
    void testRegisterSuccess() {
        Usuario usuario = new Usuario();
        usuario.setEmail("new@test.com");
        usuario.setPassword("pass123");
        usuario.setNombre("New User");
        usuario.setRol("USER");

        when(usuarioRepository.findByEmail("new@test.com")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

        Usuario result = usuarioService.register(usuario);

        assertThat(result.getEmail()).isEqualTo("new@test.com");
        assertThat(result.getNombre()).isEqualTo("New User");
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    void testRegisterEmailAlreadyExists() {
        Usuario existingUser = new Usuario();
        existingUser.setEmail("existing@test.com");

        Usuario newUser = new Usuario();
        newUser.setEmail("existing@test.com");
        newUser.setPassword("pass");
        newUser.setNombre("New User");

        when(usuarioRepository.findByEmail("existing@test.com")).thenReturn(Optional.of(existingUser));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            usuarioService.register(newUser);
        });

        assertThat(exception.getMessage()).isEqualTo("El email ya está registrado");
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void testFindByEmail() {
        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setEmail("find@test.com");

        when(usuarioRepository.findByEmail("find@test.com")).thenReturn(Optional.of(usuario));

        Optional<Usuario> result = usuarioService.findByEmail("find@test.com");

        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("find@test.com");
    }

    @Test
    void testFindByEmailNotFound() {
        when(usuarioRepository.findByEmail("notfound@test.com")).thenReturn(Optional.empty());

        Optional<Usuario> result = usuarioService.findByEmail("notfound@test.com");

        assertThat(result).isEmpty();
    }
}