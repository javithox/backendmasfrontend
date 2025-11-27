package com.example.demo.controller;

import com.example.demo.model.Cart;
import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class CartControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CartService cartService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartController cartController;

    private User user;
    private Product product;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(cartController).build();

        user = new User();
        user.setUserid(1L);

        product = new Product();
        product.setIdproducto(1L);
    }

    @Test
    void agregarProducto_ShouldReturnSuccessMessage() throws Exception {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        mockMvc.perform(post("/api/cart/add")
                .param("userId", "1")
                .param("productId", "1")
                .param("quantity", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Producto agregado al carrito"));

        verify(cartService).agregarProducto(user, product, 1);
    }

    @Test
    void desagregarProducto_ShouldReturnSuccessMessage() throws Exception {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        mockMvc.perform(post("/api/cart/decrement")
                .param("userId", "1")
                .param("productId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Cantidad decrementada o producto eliminado"));

        verify(cartService).desagregarProducto(user, product);
    }

    @Test
    void eliminarCarrito_ShouldReturnSuccessMessage() throws Exception {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        mockMvc.perform(delete("/api/cart/clear/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Carrito vaciado"));

        verify(cartService).eliminarCarrito(user);
    }

    @Test
    void totalPrecio_ShouldReturnTotal() throws Exception {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartService.totalPrecio(user)).thenReturn(new BigDecimal("100.00"));

        mockMvc.perform(get("/api/cart/total/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("100.00"));
    }

    @Test
    void getCartItems_ShouldReturnList() throws Exception {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartService.getCartItems(user)).thenReturn(Arrays.asList(new Cart()));

        mockMvc.perform(get("/api/cart/items/1"))
                .andExpect(status().isOk());
    }
}
