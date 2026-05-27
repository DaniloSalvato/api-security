package com.api.security.controller;

import com.api.security.config.JWTUserData;
import com.api.security.config.TokenConfig;
import com.api.security.dto.request.LoginRequest;
import com.api.security.dto.request.RegisterUserRequest;
import com.api.security.dto.response.LoginResponse;
import com.api.security.dto.response.RegisterUserResponse;
import com.api.security.model.User;
import com.api.security.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenConfig tokenConfig;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, TokenConfig tokenConfig) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenConfig = tokenConfig;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request){
        UsernamePasswordAuthenticationToken userSecret = new UsernamePasswordAuthenticationToken(request.email(), request.password());
        Authentication authentication = authenticationManager.authenticate(userSecret);

        User user = (User) authentication.getPrincipal();
        String token = tokenConfig.generateToken(user);
        return ResponseEntity.ok(new LoginResponse(token));
    };

    @PostMapping("/register")
    public ResponseEntity<RegisterUserResponse> register(@Valid @RequestBody RegisterUserRequest request){
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setCreatedAt(OffsetDateTime.now());

        userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(new RegisterUserResponse(user.getName(),user.getEmail()));
    };

    @GetMapping("/validate")
    public ResponseEntity<JWTUserData> validate(
            @RequestHeader("Authorization") String header) {

        String token = header.replace("Bearer ", "");

        return tokenConfig.validateToken(token)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(401).build());
    }

}
