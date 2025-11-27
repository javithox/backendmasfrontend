package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private org.springframework.security.authentication.AuthenticationManager authenticationManager;

    @Autowired
    private com.example.demo.config.JwtUtils jwtUtils;

    @PostMapping("/create")
    public ResponseEntity<User> crearUsuario(@RequestBody User user,
            @RequestParam(required = false) String codigoAdmin) {
        User nuevoUsuario = userService.crearUsuario(user, codigoAdmin);
        return ResponseEntity.ok(nuevoUsuario);
    }

    @PutMapping("/update")
    public ResponseEntity<User> modificarUsuario(@RequestBody User user) {
        User usuarioActualizado = userService.modificarUsuario(user);
        return ResponseEntity.ok(usuarioActualizado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> consultarUsuario(@PathVariable Long id) {
        User usuario = userService.consultarUsuario(id);
        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        org.springframework.security.core.Authentication authentication = authenticationManager.authenticate(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        loginRequest.getNombreUsuario(), loginRequest.getContrasena()));

        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        org.springframework.security.core.userdetails.UserDetails userDetails = (org.springframework.security.core.userdetails.UserDetails) authentication
                .getPrincipal();

        // We need to fetch the full user entity to get the ID and other details if
        // needed,
        // or we can just return what we have in UserDetails + Token.
        // For now, let's assume we can get the role from authorities.
        String role = userDetails.getAuthorities().stream().findFirst().get().getAuthority();
        // Remove ROLE_ prefix if present or handle it in frontend. Spring Security adds
        // ROLE_ by default if using .roles()
        // But in UserDetailsServiceImpl we used .roles(user.getRol()), so it might be
        // ROLE_ADMIN or just ADMIN depending on implementation.
        // Let's check UserDetailsServiceImpl: .roles(user.getRol()) -> adds ROLE_
        // prefix automatically.

        // We need the ID. UserDetails doesn't have it by default.
        // We can fetch the user again or cast if we used a custom UserDetails
        // implementation.
        // Since we used standard User, we don't have the ID. Let's fetch the user by
        // username.
        User user = userService.consultarUsuarioByUsername(loginRequest.getNombreUsuario());

        return ResponseEntity.ok(new com.example.demo.model.JwtResponse(jwt,
                user.getUserid(),
                user.getNombreUsuario(),
                user.getCorreo(),
                role,
                user.getNombreCompleto(),
                user.getRut()));
    }
}
