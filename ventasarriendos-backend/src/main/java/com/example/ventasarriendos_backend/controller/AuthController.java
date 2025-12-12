package com.example.ventasarriendos_backend.controller;

import com.example.ventasarriendos_backend.dto.LoginRequest;
import com.example.ventasarriendos_backend.dto.RegisterRequest;
import com.example.ventasarriendos_backend.entity.Usuario;
import com.example.ventasarriendos_backend.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    @Autowired
    private UsuarioService usuarioService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        System.out.println("=== LOGIN REQUEST ===");
        System.out.println("Email: " + loginRequest.getEmail());
        System.out.println("Password: " + loginRequest.getPassword());

        Optional<Usuario> usuario = usuarioService.login(loginRequest.getEmail(), loginRequest.getPassword());

        if (usuario.isPresent()) {
            System.out.println("Login EXITOSO para: " + usuario.get().getEmail());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("usuario", usuario.get());
            return ResponseEntity.ok(response);
        } else {
            System.out.println("Login FALLIDO para: " + loginRequest.getEmail());

            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Credenciales inválidas");
            return ResponseEntity.status(401).body(response);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        try {
            Usuario usuario = new Usuario();
            usuario.setEmail(registerRequest.getEmail());
            usuario.setPassword(registerRequest.getPassword());
            usuario.setNombre(registerRequest.getNombre());
            usuario.setRol(registerRequest.getRol());

            Usuario usuarioRegistrado = usuarioService.register(usuario);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("usuario", usuarioRegistrado);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}