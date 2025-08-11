package com.example.taskboard.auth;

import com.example.taskboard.domain.user.User;
import com.example.taskboard.domain.user.UserRepository;
import com.example.taskboard.dto.request.LoginRequest;
import com.example.taskboard.dto.request.RegisterRequest;
import com.example.taskboard.dto.response.AuthResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 인증 관련 컨트롤러
 * - 회원가입, 로그인, 현재 사용자 정보 조회
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            if (userRepository.existsByEmail(request.getEmail())) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "이미 존재하는 이메일입니다"));
            }
            
            User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();
            
            user = userRepository.save(user);
            
            String token = jwtUtil.generateToken(user.getEmail(), user.getId());
            
            return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), user.getId()));
            
        } catch (Exception e) {
            log.error("Registration failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "회원가입에 실패했습니다"));
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);
            
            if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "이메일 또는 비밀번호가 올바르지 않습니다"));
            }
            
            String token = jwtUtil.generateToken(user.getEmail(), user.getId());
            
            return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), user.getId()));
            
        } catch (Exception e) {
            log.error("Login failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "로그인에 실패했습니다"));
        }
    }
    
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            String email = (String) request.getAttribute("userEmail");
            
            if (userId == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "인증 정보를 찾을 수 없습니다"));
            }
            
            User user = userRepository.findById(userId)
                .orElse(null);
            
            if (user == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "사용자를 찾을 수 없습니다"));
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("email", user.getEmail());
            response.put("createdAt", user.getCreatedAt());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Get current user failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "사용자 정보 조회에 실패했습니다"));
        }
    }
}