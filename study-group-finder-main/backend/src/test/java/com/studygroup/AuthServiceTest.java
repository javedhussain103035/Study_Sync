package com.studygroup;

import com.studygroup.dto.Dto;
import com.studygroup.entity.User;
import com.studygroup.exception.BadRequestException;
import com.studygroup.repository.UserRepository;
import com.studygroup.security.JwtUtil;
import com.studygroup.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock AuthenticationManager authManager;
    @Mock JwtUtil jwtUtil;
    @Mock UserDetailsService userDetailsService;
    @InjectMocks AuthService authService;

    @Test
    void register_newUser_returnsToken() {
        Dto.Register req = new Dto.Register();
        req.setName("Alice"); req.setEmail("alice@test.com"); req.setPassword("pass123");

        when(userRepository.existsByEmail("alice@test.com")).thenReturn(false);
        when(passwordEncoder.encode("pass123")).thenReturn("hashed");
        User saved = User.builder().id(1L).name("Alice").email("alice@test.com")
                .password("hashed").role(User.Role.STUDENT).build();
        when(userRepository.save(any())).thenReturn(saved);
        var ud = mock(org.springframework.security.core.userdetails.UserDetails.class);
        when(ud.getUsername()).thenReturn("alice@test.com");
        when(userDetailsService.loadUserByUsername("alice@test.com")).thenReturn(ud);
        when(jwtUtil.generateToken(ud)).thenReturn("jwt-token");

        var result = authService.register(req);

        assertThat(result.getToken()).isEqualTo("jwt-token");
        assertThat(result.getEmail()).isEqualTo("alice@test.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_duplicateEmail_throwsBadRequest() {
        Dto.Register req = new Dto.Register();
        req.setEmail("existing@test.com"); req.setPassword("pass");
        when(userRepository.existsByEmail("existing@test.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already registered");
    }
}
