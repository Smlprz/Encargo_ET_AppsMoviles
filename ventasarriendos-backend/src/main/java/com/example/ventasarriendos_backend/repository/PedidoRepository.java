package com.example.ventasarriendos_backend.repository;

import com.example.ventasarriendos_backend.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    List<Pedido> findByUsuarioEmailOrderByFechaDesc(String usuarioEmail);
}