package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private com.example.demo.service.UserService userService;

    @PostMapping("/create")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Product> crearProducto(@RequestBody Product product) {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();
        org.springframework.security.core.userdetails.UserDetails userDetails = (org.springframework.security.core.userdetails.UserDetails) authentication
                .getPrincipal();
        User user = ((com.example.demo.service.UserService) userService)
                .consultarUsuarioByUsername(userDetails.getUsername());

        // ProductService checks for role, so we need to pass the user.
        // Since we are already PreAuthorized as ADMIN, the check in service should
        // pass.
        Product nuevoProducto = productService.crearProducto(user, product);
        return ResponseEntity.ok(nuevoProducto);
    }

    @PutMapping("/update")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Product> actualizarProducto(@RequestBody Product product) {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();
        org.springframework.security.core.userdetails.UserDetails userDetails = (org.springframework.security.core.userdetails.UserDetails) authentication
                .getPrincipal();
        User user = ((com.example.demo.service.UserService) userService)
                .consultarUsuarioByUsername(userDetails.getUsername());

        Product productoActualizado = productService.actualizarProducto(user, product);
        return ResponseEntity.ok(productoActualizado);
    }

    @DeleteMapping("/delete/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> eliminarProducto(@PathVariable Long id) {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();
        org.springframework.security.core.userdetails.UserDetails userDetails = (org.springframework.security.core.userdetails.UserDetails) authentication
                .getPrincipal();
        User user = ((com.example.demo.service.UserService) userService)
                .consultarUsuarioByUsername(userDetails.getUsername());

        productService.eliminarProducto(user, id);
        return ResponseEntity.ok("Producto eliminado correctamente");
    }

    @GetMapping
    public ResponseEntity<List<Product>> listarProductos() {
        List<Product> productos = productService.listarProductos();
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> buscarPorNombre(@RequestParam String nombre) {
        List<Product> productos = productService.buscarPorNombre(nombre);
        return ResponseEntity.ok(productos);
    }
}
