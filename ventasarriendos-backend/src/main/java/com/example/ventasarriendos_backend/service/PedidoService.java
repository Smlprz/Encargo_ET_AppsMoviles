package com.example.ventasarriendos_backend.service;

import com.example.ventasarriendos_backend.entity.Pedido;
import com.example.ventasarriendos_backend.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PedidoService {
    @Autowired
    private PedidoRepository pedidoRepository;

    public List<Pedido> getAllPedidos() {
        return pedidoRepository.findAll();
    }

    public List<Pedido> getPedidosPorUsuario(String usuarioEmail) {
        return pedidoRepository.findByUsuarioEmailOrderByFechaDesc(usuarioEmail);
    }

    public Optional<Pedido> getPedidoById(Integer id) {
        return pedidoRepository.findById(id);
    }

    public Pedido crearPedido(String usuarioEmail, Double total) {
        Pedido pedido = new Pedido();
        pedido.setUsuarioEmail(usuarioEmail);
        pedido.setTotal(total);
        pedido.setFecha(LocalDateTime.now());
        return pedidoRepository.save(pedido);
    }

    public void deletePedido(Integer id) {
        pedidoRepository.deleteById(id);
    }
}