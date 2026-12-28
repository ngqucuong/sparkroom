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
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {

        //Chuẩn hóa username
        String normalizedUsername = req.username().trim().toLowerCase(Locale.ROOT);

        //Tìm user trong DB -> không thấy thì báo lỗi 401
        User user = userRepository.findByUsername(normalizedUsername)
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "Sai tên đăng nhập hoặc mật khẩu"));

        //So sánh mk gốc với mk băm -> sai thì báo 401
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Sai tên đăng nhập hoặc mật khẩu");
        }

        //Tạo JWT token & trả về AuthResponse
        String token = jwtService.generateToken(user);
        return new AuthResponse(token,UserResponse.from(user));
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

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng"));
        return UserResponse.from(user);
    }
}