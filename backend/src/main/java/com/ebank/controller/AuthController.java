package com.ebank.controller;

import com.ebank.dto.ApiResponse;
import com.ebank.dto.ChangePasswordRequest;
import com.ebank.dto.LoginRequest;
import com.ebank.dto.LoginResponse;
import com.ebank.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    /**
     * UC-1: S'authentifier
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * Changer le mot de passe
     * POST /api/auth/change-password
     */
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Object>> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        String login = authentication.getName();
        authService.changePassword(login, request);
        return ResponseEntity.ok(ApiResponse.success("Mot de passe modifié avec succès"));
    }
}



