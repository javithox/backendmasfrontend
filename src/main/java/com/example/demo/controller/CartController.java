package com.example.demo.controller;

import com.example.demo.model.Cart;
import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @PostMapping("/add")
    public ResponseEntity<String> agregarProducto(@RequestParam Long productId, @RequestParam Integer quantity) {
        User user = getAuthenticatedUser();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        cartService.agregarProducto(user, product, quantity);
        return ResponseEntity.ok("Producto agregado al carrito");
    }

    @PostMapping("/decrement")
    public ResponseEntity<String> desagregarProducto(@RequestParam Long productId) {
        User user = getAuthenticatedUser();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        cartService.desagregarProducto(user, product);
        return ResponseEntity.ok("Cantidad decrementada o producto eliminado");
    }

    @DeleteMapping("/clear")
    public ResponseEntity<String> eliminarCarrito() {
        User user = getAuthenticatedUser();
        cartService.eliminarCarrito(user);
        return ResponseEntity.ok("Carrito vaciado");
    }

    @GetMapping("/total")
    public ResponseEntity<BigDecimal> totalPrecio() {
        User user = getAuthenticatedUser();
        BigDecimal total = cartService.totalPrecio(user);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/items")
    public ResponseEntity<List<Cart>> getCartItems() {
        User user = getAuthenticatedUser();
        List<Cart> items = cartService.getCartItems(user);
        return ResponseEntity.ok(items);
    }

    private User getAuthenticatedUser() {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();
        org.springframework.security.core.userdetails.UserDetails userDetails = (org.springframework.security.core.userdetails.UserDetails) authentication
                .getPrincipal();
        return userRepository.findByNombreUsuario(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}
