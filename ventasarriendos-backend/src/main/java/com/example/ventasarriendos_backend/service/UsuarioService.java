package com.example.ventasarriendos_backend.service;

import com.example.ventasarriendos_backend.entity.Usuario;
import com.example.ventasarriendos_backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UsuarioService {
    @Autowired
    private UsuarioRepository usuarioRepository;

    public Optional<Usuario> login(String email, String password) {
        System.out.println("🔐 Login attempt: " + email + " / " + password);

        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);

        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            System.out.println("📋 User found: " + usuario.getEmail() + " / DB Password: " + usuario.getPassword());

            // Comparación simple - SIN encriptación
            if (usuario.getPassword().equals(password)) {
                System.out.println("✅ Login successful!");
                return Optional.of(usuario);
            } else {
                System.out.println("❌ Password mismatch!");
                System.out.println("   DB: " + usuario.getPassword());
                System.out.println("   Input: " + password);
            }
        } else {
            System.out.println("❌ User not found!");
        }

        return Optional.empty();
    }

    public Usuario register(Usuario usuario) {
        System.out.println("📝 Register: " + usuario.getEmail());

        if (usuarioRepository.findByEmail(usuario.getEmail()).isPresent()) {
            throw new RuntimeException("El email ya está registrado");
        }
        return usuarioRepository.save(usuario);
    }

    public Optional<Usuario> findByEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }
}