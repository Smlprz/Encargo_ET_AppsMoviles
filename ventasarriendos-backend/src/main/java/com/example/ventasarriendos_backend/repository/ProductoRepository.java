package com.example.ventasarriendos_backend.repository;

import com.example.ventasarriendos_backend.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    List<Producto> findByStockGreaterThan(Integer stock);
}