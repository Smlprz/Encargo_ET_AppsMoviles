package com.example.ventasarriendos_backend.controller;

import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> credenciales) {
        String email = credenciales.get("email");
        String password = credenciales.get("password");

        Map<String, Object> response = new HashMap<>();

        // Simulación de login
        if ("admin@tienda.com".equals(email) && "admin123".equals(password)) {
            response.put("success", true);
            response.put("message", "Login exitoso");
            response.put("usuario", Map.of(
                    "id", 1,
                    "nombre", "Administrador",
                    "email", email,
                    "rol", "ADMINISTRADOR"
            ));
        } else if ("cliente@tienda.com".equals(email) && "cliente123".equals(password)) {
            response.put("success", true);
            response.put("message", "Login exitoso");
            response.put("usuario", Map.of(
                    "id", 2,
                    "nombre", "Cliente",
                    "email", email,
                    "rol", "CLIENTE"
            ));
        } else {
            response.put("success", false);
            response.put("message", "Credenciales incorrectas");
        }

        return response;
    }

    @GetMapping("/list")
    public Map<String, Object> listarUsuarios() {
        Map<String, Object> response = new HashMap<>();
        response.put("usuarios", java.util.List.of(
                Map.of("id", 1, "nombre", "Admin", "email", "admin@tienda.com"),
                Map.of("id", 2, "nombre", "Cliente", "email", "cliente@tienda.com")
        ));
        return response;
    }
}