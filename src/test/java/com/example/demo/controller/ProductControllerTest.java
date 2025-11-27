package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class ProductControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ProductService productService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProductController productController;

    private Product product;
    private User user;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(productController).build();
        objectMapper = new ObjectMapper();

        user = new User();
        user.setUserid(1L);
        user.setRol("ADMIN");

        product = new Product();
        product.setIdproducto(1L);
        product.setNombreproducto("Test Product");
        product.setPrecioproducto(new java.math.BigDecimal("100.00"));
    }

    @Test
    void crearProducto_ShouldReturnCreatedProduct() throws Exception {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productService.crearProducto(any(User.class), any(Product.class))).thenReturn(product);

        mockMvc.perform(post("/api/products/create")
                .param("userId", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreproducto").value("Test Product"));
    }

    @Test
    void actualizarProducto_ShouldReturnUpdatedProduct() throws Exception {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productService.actualizarProducto(any(User.class), any(Product.class))).thenReturn(product);

        mockMvc.perform(put("/api/products/update")
                .param("userId", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreproducto").value("Test Product"));
    }

    @Test
    void eliminarProducto_ShouldReturnSuccessMessage() throws Exception {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        mockMvc.perform(delete("/api/products/delete/1")
                .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Producto eliminado correctamente"));
    }

    @Test
    void listarProductos_ShouldReturnListOfProducts() throws Exception {
        when(productService.listarProductos()).thenReturn(Arrays.asList(product));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombreproducto").value("Test Product"));
    }

    @Test
    void buscarPorNombre_ShouldReturnMatchingProducts() throws Exception {
        when(productService.buscarPorNombre("Test")).thenReturn(Arrays.asList(product));

        mockMvc.perform(get("/api/products/search")
                .param("nombre", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombreproducto").value("Test Product"));
    }
}
