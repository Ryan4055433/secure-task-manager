package com.taskmanager.service;

import com.taskmanager.dto.LoginRequest;
import com.taskmanager.dto.RegisterRequest;
import com.taskmanager.entity.Role;
import com.taskmanager.entity.User;
import com.taskmanager.exception.UnauthorizedAccessException;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserDetailsService userDetailsService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerSuccess() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("jane");
        request.setEmail("jane@example.com");
        request.setPassword("Password@123");

        when(userRepository.existsByUsername("jane")).thenReturn(false);
        when(userRepository.existsByEmail("jane@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password@123")).thenReturn("hashed");

        authService.register(request);

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void registerDuplicateUsernameThrows() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("jane");
        request.setEmail("jane@example.com");
        request.setPassword("Password@123");

        when(userRepository.existsByUsername("jane")).thenReturn(true);

        assertThrows(UnauthorizedAccessException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginSuccessReturnsToken() {
        LoginRequest request = new LoginRequest();
        request.setUsername("jane");
        request.setPassword("Password@123");

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername("jane")
                .password("hashed")
                .authorities("ROLE_" + Role.USER.name())
                .build();

        when(userDetailsService.loadUserByUsername("jane")).thenReturn(userDetails);
        when(jwtService.generateToken(userDetails)).thenReturn("jwt-token");

        String token = authService.login(request).getToken();

        verify(authenticationManager).authenticate(
                new UsernamePasswordAuthenticationToken("jane", "Password@123")
        );
        verify(jwtService).generateToken(userDetails);
        assertEquals("jwt-token", token);
    }

    @Test
    void loginInvalidCredentialsThrows() {
        LoginRequest request = new LoginRequest();
        request.setUsername("jane");
        request.setPassword("wrong");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(UnauthorizedAccessException.class, () -> authService.login(request));
    }
}
