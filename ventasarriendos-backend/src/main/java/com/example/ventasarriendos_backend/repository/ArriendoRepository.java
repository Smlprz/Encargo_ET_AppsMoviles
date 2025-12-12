package com.example.ventasarriendos_backend.repository;

import com.example.ventasarriendos_backend.entity.Arriendo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ArriendoRepository extends JpaRepository<Arriendo, Integer> {
    List<Arriendo> findByDisponibleTrue();
}