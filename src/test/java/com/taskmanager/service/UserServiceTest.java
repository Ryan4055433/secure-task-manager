package com.taskmanager.service;

import com.taskmanager.entity.User;
import com.taskmanager.exception.UserNotFoundException;
import com.taskmanager.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentUserSuccess() {
        User user = new User();
        user.setId(1L);
        user.setUsername("jane");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("jane", "pass")
        );

        when(userRepository.findByUsername("jane")).thenReturn(Optional.of(user));

        User result = userService.getCurrentUser();
        assertEquals(1L, result.getId());
    }

    @Test
    void getCurrentUserNotFoundThrows() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("jane", "pass")
        );

        when(userRepository.findByUsername("jane")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getCurrentUser());
    }
}
