package com.example.ventasarriendos_backend.controller;

import com.example.ventasarriendos_backend.entity.Arriendo;
import com.example.ventasarriendos_backend.service.ArriendoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/arriendos")
@CrossOrigin(origins = "*")
public class ArriendoController {
    @Autowired
    private ArriendoService arriendoService;

    @GetMapping
    public List<Arriendo> getAllArriendos() {
        return arriendoService.getAllArriendos();
    }

    @GetMapping("/disponibles")
    public List<Arriendo> getArriendosDisponibles() {
        return arriendoService.getArriendosDisponibles();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Arriendo> getArriendoById(@PathVariable Integer id) {
        Optional<Arriendo> arriendo = arriendoService.getArriendoById(id);
        return arriendo.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Arriendo createArriendo(@RequestBody Arriendo arriendo) {
        return arriendoService.saveArriendo(arriendo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Arriendo> updateArriendo(@PathVariable Integer id, @RequestBody Arriendo arriendo) {
        if (!arriendoService.getArriendoById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        arriendo.setId(id);
        return ResponseEntity.ok(arriendoService.saveArriendo(arriendo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArriendo(@PathVariable Integer id) {
        if (!arriendoService.getArriendoById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        arriendoService.deleteArriendo(id);
        return ResponseEntity.ok().build();
    }
}