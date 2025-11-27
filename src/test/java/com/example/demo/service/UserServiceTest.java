package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUserid(1L);
        user.setNombreUsuario("testUser");
        user.setContrasena("password");
        user.setRol("USER");
    }

    @Test
    void crearUsuario_ShouldCreateUser_WhenAdminCodeIsInvalid() {
        when(userRepository.save(any(User.class))).thenReturn(user);

        User createdUser = userService.crearUsuario(user, "INVALID_CODE");

        assertNotNull(createdUser);
        assertEquals("USER", createdUser.getRol());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void crearUsuario_ShouldCreateAdmin_WhenAdminCodeIsValid() {
        when(userRepository.save(any(User.class))).thenReturn(user);

        User createdUser = userService.crearUsuario(user, "ABC123");

        assertNotNull(createdUser);
        assertEquals("ADMIN", createdUser.getRol());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void modificarUsuario_ShouldUpdateUser_WhenUserExists() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(userRepository.save(any(User.class))).thenReturn(user);

        User updatedUser = userService.modificarUsuario(user);

        assertNotNull(updatedUser);
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void modificarUsuario_ShouldThrowException_WhenUserDoesNotExist() {
        when(userRepository.existsById(1L)).thenReturn(false);

        Exception exception = assertThrows(RuntimeException.class, () -> {
            userService.modificarUsuario(user);
        });

        assertEquals("Usuario no encontrado", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void consultarUsuario_ShouldReturnUser_WhenUserExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        User foundUser = userService.consultarUsuario(1L);

        assertNotNull(foundUser);
        assertEquals(user.getNombreUsuario(), foundUser.getNombreUsuario());
    }

    @Test
    void consultarUsuario_ShouldThrowException_WhenUserDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            userService.consultarUsuario(1L);
        });

        assertEquals("Usuario no encontrado", exception.getMessage());
    }

}
