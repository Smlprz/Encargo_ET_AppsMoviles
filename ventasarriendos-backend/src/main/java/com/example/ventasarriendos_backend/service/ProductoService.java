package com.example.ventasarriendos_backend.service;

import com.example.ventasarriendos_backend.entity.Producto;
import com.example.ventasarriendos_backend.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {
    @Autowired
    private ProductoRepository productoRepository;

    public List<Producto> getAllProductos() {
        return productoRepository.findAll();
    }

    public Optional<Producto> getProductoById(Integer id) {
        return productoRepository.findById(id);
    }

    public Producto saveProducto(Producto producto) {
        return productoRepository.save(producto);
    }

    public void deleteProducto(Integer id) {
        productoRepository.deleteById(id);
    }

    public List<Producto> getProductosConStock() {
        return productoRepository.findByStockGreaterThan(0);
    }

    public boolean reducirStock(Integer productoId) {
        Optional<Producto> productoOpt = productoRepository.findById(productoId);
        if (productoOpt.isPresent()) {
            Producto producto = productoOpt.get();
            if (producto.getStock() > 0) {
                producto.setStock(producto.getStock() - 1);
                productoRepository.save(producto);
                return true;
            }
        }
        return false;
    }
}