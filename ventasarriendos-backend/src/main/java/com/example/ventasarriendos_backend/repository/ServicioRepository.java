package com.example.ventasarriendos_backend.repository;

import com.example.ventasarriendos_backend.entity.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicioRepository extends JpaRepository<Servicio, Integer> {
}