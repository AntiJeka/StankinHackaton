package ru.kofa.stankinhackaton.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ru.kofa.stankinhackaton.repository.UserRepository;
import ru.kofa.stankinhackaton.request.LoginRequest;
import ru.kofa.stankinhackaton.request.RegistrationRequest;
import ru.kofa.stankinhackaton.response.ApiResponse;
import ru.kofa.stankinhackaton.security.jwt.JwtUtils;
import ru.kofa.stankinhackaton.service.user.IUserService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;
    private final IUserService service;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody @Valid LoginRequest login,
                                             HttpServletResponse response) {
        try {
            Authentication authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken
                            (login.getEmail(), login.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateTokenForUser(authentication);

            // Создаем cookie с JWT токеном
            jakarta.servlet.http.Cookie jwtCookie = new jakarta.servlet.http.Cookie("jwt", jwt);
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(false);
            jwtCookie.setPath("/");
            jwtCookie.setMaxAge(24 * 60 * 60); // 24 часа
            response.addCookie(jwtCookie);

            // Возвращаем успешный ответ с токеном
            Map<String, Object> data = new HashMap<>();
            data.put("token", jwt);
            data.put("message", "Login successful");

            return ResponseEntity.ok(new ApiResponse("Success", data));

        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("Invalid email or password", null));
        }
    }

    @PostMapping("/registration")
    public ResponseEntity<ApiResponse> registration(@RequestBody @Valid RegistrationRequest registration,
                                                    HttpServletResponse response) {
        // Валидация паролей
        if (!registration.getPassword().equals(registration.getConfirmPassword())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse("Passwords don't match", null));
        }

        // Проверка уникальности username
        if (userRepository.existsByUsername(registration.getUsername())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse("Choose different username", null));
        }

        // Проверка уникальности email
        if (userRepository.existsByEmail(registration.getEmail())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse("Choose different email", null));
        }

        // Создание пользователя
        service.createUser(registration);

        try {
            // Автоматическая аутентификация после регистрации
            Authentication authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken
                            (registration.getEmail(), registration.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateTokenForUser(authentication);

            // Создаем cookie с JWT токеном
            jakarta.servlet.http.Cookie jwtCookie = new jakarta.servlet.http.Cookie("jwt", jwt);
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(false);
            jwtCookie.setPath("/");
            jwtCookie.setMaxAge(24 * 60 * 60); // 24 часа
            response.addCookie(jwtCookie);

            // Возвращаем успешный ответ
            Map<String, Object> data = new HashMap<>();
            data.put("token", jwt);
            data.put("message", "Registration successful");

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse("Success", data));

        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Authentication failed after registration", null));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(HttpServletResponse response) {
        // Очищаем JWT cookie
        jakarta.servlet.http.Cookie jwtCookie = new jakarta.servlet.http.Cookie("jwt", null);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(false);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(0);
        response.addCookie(jwtCookie);

        // Очищаем контекст безопасности
        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(new ApiResponse("Logout successful", null));
    }
}