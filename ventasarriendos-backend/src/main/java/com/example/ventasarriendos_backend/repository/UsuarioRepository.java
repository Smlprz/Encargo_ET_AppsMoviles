package com.example.ventasarriendos_backend.repository;

import com.example.ventasarriendos_backend.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Método simple - busca solo por email
    Optional<Usuario> findByEmail(String email);

    // Método alternativo - busca por email y password (texto plano)
    @Query("SELECT u FROM Usuario u WHERE u.email = :email AND u.password = :password")
    Optional<Usuario> findByEmailAndPassword(@Param("email") String email,
                                             @Param("password") String password);

    // Verifica si existe el email
    boolean existsByEmail(String email);
}