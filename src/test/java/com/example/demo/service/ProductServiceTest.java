package com.example.demo.service;

import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private User adminUser;
    private User normalUser;
    private Product product;

    @BeforeEach
    void setUp() {
        adminUser = new User();
        adminUser.setUserid(1L);
        adminUser.setRol("ADMIN");

        normalUser = new User();
        normalUser.setUserid(2L);
        normalUser.setRol("USER");

        product = new Product();
        product.setIdproducto(1L);
        product.setNombreproducto("Test Product");
        product.setPrecioproducto(new java.math.BigDecimal("100.00"));
    }

    @Test
    void crearProducto_ShouldCreateProduct_WhenUserIsAdmin() {
        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product createdProduct = productService.crearProducto(adminUser, product);

        assertNotNull(createdProduct);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    void crearProducto_ShouldThrowException_WhenUserIsNotAdmin() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            productService.crearProducto(normalUser, product);
        });

        assertEquals("No tienes permisos para crear productos", exception.getMessage());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void eliminarProducto_ShouldDeleteProduct_WhenUserIsAdminAndProductExists() {
        when(productRepository.existsById(1L)).thenReturn(true);

        productService.eliminarProducto(adminUser, 1L);

        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    void eliminarProducto_ShouldThrowException_WhenUserIsNotAdmin() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            productService.eliminarProducto(normalUser, 1L);
        });

        assertEquals("No tienes permisos para eliminar productos", exception.getMessage());
        verify(productRepository, never()).deleteById(anyLong());
    }

    @Test
    void eliminarProducto_ShouldThrowException_WhenProductDoesNotExist() {
        when(productRepository.existsById(1L)).thenReturn(false);

        Exception exception = assertThrows(RuntimeException.class, () -> {
            productService.eliminarProducto(adminUser, 1L);
        });

        assertEquals("Producto no encontrado", exception.getMessage());
    }

    @Test
    void actualizarProducto_ShouldUpdateProduct_WhenUserIsAdminAndProductExists() {
        when(productRepository.existsById(1L)).thenReturn(true);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product updatedProduct = productService.actualizarProducto(adminUser, product);

        assertNotNull(updatedProduct);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    void actualizarProducto_ShouldThrowException_WhenUserIsNotAdmin() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            productService.actualizarProducto(normalUser, product);
        });

        assertEquals("No tienes permisos para actualizar productos", exception.getMessage());
    }

    @Test
    void listarProductos_ShouldReturnListOfProducts() {
        when(productRepository.findAll()).thenReturn(Arrays.asList(product));

        List<Product> products = productService.listarProductos();

        assertFalse(products.isEmpty());
        assertEquals(1, products.size());
    }

    @Test
    void buscarPorNombre_ShouldReturnMatchingProducts() {
        when(productRepository.findByNombreproductoContainingIgnoreCase("Test")).thenReturn(Arrays.asList(product));

        List<Product> products = productService.buscarPorNombre("Test");

        assertFalse(products.isEmpty());
        assertEquals("Test Product", products.get(0).getNombreproducto());
    }
}
