package com.sparkroom.auth;

import com.sparkroom.common.AppException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest req) {
        String normalizedUsername = req.username().trim().toLowerCase(Locale.ROOT);
        String normalizedEmail = req.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new AppException(HttpStatus.CONFLICT, "Username đã được sử dụng");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new AppException(HttpStatus.CONFLICT, "Email đã được sử dụng");
        }

        String passwordHash = passwordEncoder.encode(req.password());
        User user = new User(normalizedUsername, normalizedEmail, passwordHash, req.displayName().trim());
        User saved = userRepository.save(user);

        return UserResponse.from(saved);
    }
}