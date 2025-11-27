package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public User crearUsuario(User user, String codigoAdmin) {
        if ("ABC123".equals(codigoAdmin)) {
            user.setRol("ADMIN");
        } else {
            user.setRol("USER");
        }
        user.setContrasena(passwordEncoder.encode(user.getContrasena()));
        return userRepository.save(user);
    }

    public User modificarUsuario(User user) {
        if (user.getUserid() == null || !userRepository.existsById(user.getUserid())) {
            throw new RuntimeException("Usuario no encontrado");
        }
        return userRepository.save(user);
    }

    public User consultarUsuario(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    public User consultarUsuarioByUsername(String username) {
        return userRepository.findByNombreUsuario(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}
