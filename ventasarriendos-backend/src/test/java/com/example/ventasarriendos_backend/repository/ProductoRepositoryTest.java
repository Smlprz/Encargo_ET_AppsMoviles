package com.example.ventasarriendos_backend.repository;

import com.example.ventasarriendos_backend.entity.Producto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Transactional
class ProductoRepositoryTest {

    @Autowired
    private ProductoRepository productoRepository;

    @Test
    void testFindByStockGreaterThan() {
        Producto p1 = new Producto();
        p1.setNombre("Laptop HP");
        p1.setPrecio(1500.0);
        p1.setStock(5);
        productoRepository.save(p1);

        Producto p2 = new Producto();
        p2.setNombre("Mouse Logitech");
        p2.setPrecio(25.99);
        p2.setStock(20);
        productoRepository.save(p2);

        Producto p3 = new Producto();
        p3.setNombre("Sin Stock");
        p3.setPrecio(10.0);
        p3.setStock(0);
        productoRepository.save(p3);

        List<Producto> productos = productoRepository.findByStockGreaterThan(0);

        assertThat(productos).hasSize(2);
        assertThat(productos)
                .extracting(Producto::getNombre)
                .contains("Laptop HP", "Mouse Logitech");
    }

    @Test
    void testSaveProducto() {
        Producto producto = new Producto();
        producto.setNombre("Nuevo Producto");
        producto.setPrecio(49.99);
        producto.setStock(100);
        producto.setDescripcion("Descripción prueba");

        Producto saved = productoRepository.save(producto);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getNombre()).isEqualTo("Nuevo Producto");
        assertThat(saved.getStock()).isEqualTo(100);
    }
}