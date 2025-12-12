package com.example.ventasarriendos_backend.data;

import com.example.ventasarriendos_backend.entity.Usuario;
import com.example.ventasarriendos_backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== INICIALIZANDO DATOS EN MYSQL ===");

        // Verificar si admin existe
        if (!usuarioRepository.findByEmail("admin@tienda.com").isPresent()) {
            Usuario admin = new Usuario();
            admin.setEmail("admin@tienda.com");
            admin.setPassword("admin123");
            admin.setNombre("Administrador");
            admin.setRol("ADMINISTRADOR");
            usuarioRepository.save(admin);
            System.out.println("✅ Usuario admin creado");
        } else {
            System.out.println("ℹ️ Usuario admin ya existe");
        }

        // Verificar si cliente existe
        if (!usuarioRepository.findByEmail("cliente@tienda.com").isPresent()) {
            Usuario cliente = new Usuario();
            cliente.setEmail("cliente@tienda.com");
            cliente.setPassword("cliente123");
            cliente.setNombre("Cliente");
            cliente.setRol("CLIENTE");
            usuarioRepository.save(cliente);
            System.out.println("✅ Usuario cliente creado");
        } else {
            System.out.println("ℹ️ Usuario cliente ya existe");
        }

        System.out.println("=== FIN INICIALIZACIÓN ===");
    }
}