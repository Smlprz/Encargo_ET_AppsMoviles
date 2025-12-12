package com.example.ventasarriendos_backend.controller;

import com.example.ventasarriendos_backend.dto.PedidoRequest;
import com.example.ventasarriendos_backend.entity.Pedido;
import com.example.ventasarriendos_backend.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
public class PedidoController {
    @Autowired
    private PedidoService pedidoService;

    @GetMapping
    public List<Pedido> getAllPedidos() {
        return pedidoService.getAllPedidos();
    }

    @GetMapping("/usuario/{email}")
    public List<Pedido> getPedidosPorUsuario(@PathVariable String email) {
        return pedidoService.getPedidosPorUsuario(email);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> getPedidoById(@PathVariable Integer id) {
        Optional<Pedido> pedido = pedidoService.getPedidoById(id);
        return pedido.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Pedido crearPedido(@RequestBody PedidoRequest pedidoRequest) {
        return pedidoService.crearPedido(pedidoRequest.getUsuarioEmail(), pedidoRequest.getTotal());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePedido(@PathVariable Integer id) {
        if (!pedidoService.getPedidoById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        pedidoService.deletePedido(id);
        return ResponseEntity.ok().build();
    }
}