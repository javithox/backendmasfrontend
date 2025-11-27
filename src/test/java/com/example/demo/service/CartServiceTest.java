package com.example.demo.service;

import com.example.demo.model.Cart;
import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.repository.CartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private CartService cartService;

    private User user;
    private Product product;
    private Cart cart;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUserid(1L);
        user.setCorreo("test@example.com");

        product = new Product();
        product.setIdproducto(1L);
        product.setPrecioproducto(new BigDecimal("100.00"));

        cart = new Cart(user, product, 1);
    }

    @Test
    void agregarProducto_ShouldIncreaseQuantity_WhenItemExists() {
        when(cartRepository.findByUsuarioAndProducto(user, product)).thenReturn(Optional.of(cart));

        cartService.agregarProducto(user, product, 2);

        assertEquals(3, cart.getCantidad());
        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    void agregarProducto_ShouldCreateNewItem_WhenItemDoesNotExist() {
        when(cartRepository.findByUsuarioAndProducto(user, product)).thenReturn(Optional.empty());

        cartService.agregarProducto(user, product, 2);

        verify(cartRepository, times(1)).save(any(Cart.class));
    }

    @Test
    void desagregarProducto_ShouldDecreaseQuantity_WhenQuantityIsGreaterThanOne() {
        cart.setCantidad(2);
        when(cartRepository.findByUsuarioAndProducto(user, product)).thenReturn(Optional.of(cart));

        cartService.desagregarProducto(user, product);

        assertEquals(1, cart.getCantidad());
        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    void desagregarProducto_ShouldRemoveItem_WhenQuantityIsOne() {
        cart.setCantidad(1);
        when(cartRepository.findByUsuarioAndProducto(user, product)).thenReturn(Optional.of(cart));

        cartService.desagregarProducto(user, product);

        verify(cartRepository, times(1)).delete(cart);
    }

    @Test
    void eliminarCarrito_ShouldDeleteAllItemsForUser() {
        cartService.eliminarCarrito(user);
        verify(cartRepository, times(1)).deleteByUsuario(user);
    }

    @Test
    void totalPrecio_ShouldCalculateTotalCorrectly_NoDiscount() {
        when(cartRepository.findByUsuario(user)).thenReturn(Arrays.asList(cart));

        BigDecimal total = cartService.totalPrecio(user);

        assertEquals(new BigDecimal("100.00"), total);
    }

    @Test
    void totalPrecio_ShouldApplyDiscount_WhenEmailIsDuoc() {
        user.setCorreo("student@duoc.cl");
        when(cartRepository.findByUsuario(user)).thenReturn(Arrays.asList(cart));

        BigDecimal total = cartService.totalPrecio(user);

        // 100 - 20% = 80
        assertEquals(0, new BigDecimal("80.000").compareTo(total));
    }

    @Test
    void getCartItems_ShouldReturnListOfItems_WhenUserHasItems() {
        when(cartRepository.findByUsuario(user)).thenReturn(Arrays.asList(cart));

        var items = cartService.getCartItems(user);

        assertFalse(items.isEmpty());
        assertEquals(1, items.size());
        assertEquals(product.getIdproducto(), items.get(0).getProducto().getIdproducto());
    }
}
