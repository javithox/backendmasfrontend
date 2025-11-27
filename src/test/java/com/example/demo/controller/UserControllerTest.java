package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @Mock
    private org.springframework.security.authentication.AuthenticationManager authenticationManager;

    @Mock
    private com.example.demo.config.JwtUtils jwtUtils;

    @InjectMocks
    private UserController userController;

    private User user;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        objectMapper = new ObjectMapper();

        user = new User();
        user.setUserid(1L);
        user.setNombreUsuario("testUser");
        user.setContrasena("password");
        user.setRol("USER");
        user.setNombreCompleto("Test User");
        user.setRut("12345678-9");
        user.setCorreo("test@example.com");
    }

    @Test
    void crearUsuario_ShouldReturnCreatedUser() throws Exception {
        when(userService.crearUsuario(any(User.class), any())).thenReturn(user);

        mockMvc.perform(post("/api/users/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre_usuario").value("testUser"));
    }

    @Test
    void modificarUsuario_ShouldReturnUpdatedUser() throws Exception {
        when(userService.modificarUsuario(any(User.class))).thenReturn(user);

        mockMvc.perform(put("/api/users/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre_usuario").value("testUser"));
    }

    @Test
    void consultarUsuario_ShouldReturnUser_WhenUserExists() throws Exception {
        when(userService.consultarUsuario(1L)).thenReturn(user);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre_usuario").value("testUser"));
    }

    @Test
    void login_ShouldReturnUser_WhenLoginSuccessful() throws Exception {
        org.springframework.security.core.Authentication authentication = org.mockito.Mockito
                .mock(org.springframework.security.core.Authentication.class);
        org.springframework.security.core.userdetails.UserDetails userDetails = org.mockito.Mockito
                .mock(org.springframework.security.core.userdetails.UserDetails.class);

        // Mock authorities
        java.util.Collection<org.springframework.security.core.GrantedAuthority> authorities = java.util.Collections
                .singletonList(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"));
        when(userDetails.getAuthorities()).thenReturn((java.util.Collection) authorities);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(jwtUtils.generateJwtToken(any())).thenReturn("mocked-token");
        when(userService.consultarUsuarioByUsername("testUser")).thenReturn(user);

        mockMvc.perform(post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testUser"))
                .andExpect(jsonPath("$.token").value("mocked-token"));
    }
}
