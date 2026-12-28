package com.sparkroom.auth;

import com.sparkroom.common.AppException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_shouldNormalizeFieldsAndSaveHashedUser() {
        // Arrange: viết kịch bản cho các "diễn viên đóng thế"
        RegisterRequest req = new RegisterRequest("  Cuong27 ", "  Cuong27@Gmail.com ", "secret123", "  Cuong  ");
        when(userRepository.existsByUsername("cuong27")).thenReturn(false);
        when(userRepository.existsByEmail("cuong27@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("$2a$10$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        UserResponse response = authService.register(req);

        // Assert
        assertEquals("cuong27", response.username());
        assertEquals("cuong27@gmail.com", response.email());
        assertEquals("Cuong", response.displayName());
        verify(passwordEncoder).encode("secret123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_shouldThrowConflictWhenUsernameExists() {
        // Arrange
        RegisterRequest req = new RegisterRequest("cuong27", "new@gmail.com", "secret123", "Cuong");
        when(userRepository.existsByUsername("cuong27")).thenReturn(true);

        // Act & Assert
        AppException ex = assertThrows(AppException.class, () -> authService.register(req));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());

        // Đảm bảo KHÔNG bao giờ gọi save() khi username đã trùng!
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_shouldReturnTokenWhenCredentialsValid() {
        // Arrange
        User existing = new User("cuong27", "cuong27@gmail.com", "$2a$10$hashed", "Cuong");
        when(userRepository.findByUsername("cuong27")).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("secret123", "$2a$10$hashed")).thenReturn(true);
        when(jwtService.generateToken(existing)).thenReturn("fake-jwt-token");

        // Act
        AuthResponse response = authService.login(new LoginRequest("  Cuong27 ", "secret123"));

        // Assert
        assertEquals("fake-jwt-token", response.token());
        assertEquals("cuong27", response.user().username());
    }

    @Test
    void login_shouldThrowUnauthorizedWhenPasswordWrong() {
        // Arrange
        User existing = new User("cuong27", "cuong27@gmail.com", "$2a$10$hashed", "Cuong");
        when(userRepository.findByUsername("cuong27")).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("wrongpass", "$2a$10$hashed")).thenReturn(false);

        // Act & Assert
        AppException ex = assertThrows(AppException.class,
                () -> authService.login(new LoginRequest("cuong27", "wrongpass")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());

        // Đảm bảo KHÔNG cấp token khi sai mật khẩu!
        verify(jwtService, never()).generateToken(any(User.class));
    }
}