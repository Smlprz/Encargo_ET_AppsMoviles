package com.example.ventasarriendos_backend.service;

import com.example.ventasarriendos_backend.entity.Producto;
import com.example.ventasarriendos_backend.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void testGetAllProductos() {
        Producto p1 = new Producto();
        p1.setId(1);
        p1.setNombre("Producto 1");

        Producto p2 = new Producto();
        p2.setId(2);
        p2.setNombre("Producto 2");

        when(productoRepository.findAll()).thenReturn(Arrays.asList(p1, p2));

        List<Producto> productos = productoService.getAllProductos();

        assertThat(productos).hasSize(2);
        assertThat(productos.get(0).getNombre()).isEqualTo("Producto 1");
        assertThat(productos.get(1).getNombre()).isEqualTo("Producto 2");
    }

    @Test
    void testGetProductoByIdFound() {
        Producto producto = new Producto();
        producto.setId(1);
        producto.setNombre("Producto Test");

        when(productoRepository.findById(1)).thenReturn(Optional.of(producto));

        Optional<Producto> result = productoService.getProductoById(1);

        assertThat(result).isPresent();
        assertThat(result.get().getNombre()).isEqualTo("Producto Test");
    }

    @Test
    void testGetProductoByIdNotFound() {
        when(productoRepository.findById(999)).thenReturn(Optional.empty());

        Optional<Producto> result = productoService.getProductoById(999);

        assertThat(result).isEmpty();
    }

    @Test
    void testSaveProducto() {
        Producto producto = new Producto();
        producto.setNombre("Nuevo Producto");
        producto.setPrecio(100.0);

        when(productoRepository.save(any(Producto.class))).thenReturn(producto);

        Producto saved = productoService.saveProducto(producto);

        assertThat(saved.getNombre()).isEqualTo("Nuevo Producto");
        verify(productoRepository, times(1)).save(producto);
    }

    @Test
    void testDeleteProducto() {
        productoService.deleteProducto(1);

        verify(productoRepository, times(1)).deleteById(1);
    }

    @Test
    void testGetProductosConStock() {
        Producto p1 = new Producto();
        p1.setId(1);
        p1.setNombre("Con Stock");
        p1.setStock(5);

        Producto p2 = new Producto();
        p2.setId(2);
        p2.setNombre("Sin Stock");
        p2.setStock(0);

        when(productoRepository.findByStockGreaterThan(0)).thenReturn(List.of(p1));

        List<Producto> productos = productoService.getProductosConStock();

        assertThat(productos).hasSize(1);
        assertThat(productos.get(0).getNombre()).isEqualTo("Con Stock");
    }

    @Test
    void testReducirStockSuccess() {
        Producto producto = new Producto();
        producto.setId(1);
        producto.setNombre("Producto Test");
        producto.setStock(5);

        when(productoRepository.findById(1)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);

        boolean result = productoService.reducirStock(1);

        assertThat(result).isTrue();
        verify(productoRepository, times(1)).save(producto);
    }

    @Test
    void testReducirStockProductoNoEncontrado() {
        when(productoRepository.findById(999)).thenReturn(Optional.empty());

        boolean result = productoService.reducirStock(999);

        assertThat(result).isFalse();
    }

    @Test
    void testReducirStockSinStock() {
        Producto producto = new Producto();
        producto.setId(1);
        producto.setStock(0);

        when(productoRepository.findById(1)).thenReturn(Optional.of(producto));

        boolean result = productoService.reducirStock(1);

        assertThat(result).isFalse();
        verify(productoRepository, never()).save(any());
    }
}