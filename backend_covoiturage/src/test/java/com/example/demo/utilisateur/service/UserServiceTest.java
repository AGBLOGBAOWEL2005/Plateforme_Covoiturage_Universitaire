package com.example.demo.utilisateur.service;

import com.example.demo.utilisateur.dto.UserRequest;
import com.example.demo.utilisateur.dto.UserResponse;
import com.example.demo.utilisateur.model.Utilisateur;
import com.example.demo.utilisateur.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldCreateUserAndEncodePassword() {
        UserRequest request = UserRequest.builder()
                .nom("Durand")
                .prenom("Alice")
                .email("alice@example.com")
                .password("plain-password")
                .telephone("0600000000")
                .build();

        when(passwordEncoder.encode("plain-password")).thenReturn("encoded-password");
        when(userRepository.save(any(Utilisateur.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.createUser(request);

        assertThat(response.getEmail()).isEqualTo("alice@example.com");
        assertThat(response.getPassword()).isNull();
    }
}
