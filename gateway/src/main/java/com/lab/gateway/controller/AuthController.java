package com.lab.gateway.controller;

import com.lab.gateway.dto.AuthRequest;
import com.lab.gateway.dto.AuthResponse;
import com.lab.gateway.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtService jwtService;

    public AuthController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @PostMapping("/token")
    public ResponseEntity<AuthResponse> generateToken(@Valid @RequestBody AuthRequest request) {
        String token = jwtService.generateToken(request.userId());
        return ResponseEntity.ok(new AuthResponse(token, request.userId()));
    }
}
