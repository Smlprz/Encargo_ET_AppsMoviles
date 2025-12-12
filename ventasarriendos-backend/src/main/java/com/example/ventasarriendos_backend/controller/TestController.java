package com.example.ventasarriendos_backend.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "*")
public class TestController {

    @GetMapping("/hola")
    public String holaMundo() {
        return "¡Spring Boot funciona!";
    }

    @GetMapping("/status")
    public String status() {
        return "Backend VentasArriendos - Activo";
    }
}