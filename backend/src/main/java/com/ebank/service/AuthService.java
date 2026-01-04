package com.ebank.service;

import com.ebank.dto.ChangePasswordRequest;
import com.ebank.dto.LoginRequest;
import com.ebank.dto.LoginResponse;
import com.ebank.entity.User;
import com.ebank.exception.BusinessException;
import com.ebank.exception.UnauthorizedException;
import com.ebank.repository.UserRepository;
import com.ebank.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtService jwtService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * UC-1: S'authentifier
     * RG_1: Le mot de passe doit être crypté (vérifié au niveau de la base de données)
     * RG_2: Si le login n'existe pas ou le mot de passe est erroné, afficher "Login ou mot de passe erronés"
     * RG_3: Le délai de validité du Token (JWT) est une heure (01h)
     */
    public LoginResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getLogin(),
                    request.getPassword()
                )
            );
            
            User user = userRepository.findByLogin(request.getLogin())
                    .orElseThrow(() -> new UnauthorizedException("Login ou mot de passe erronés"));
            
            String token = jwtService.generateToken(user.getLogin(), user.getRole().name());
            
            LoginResponse response = new LoginResponse();
            response.setToken(token);
            response.setType("Bearer");
            response.setRole(user.getRole());
            response.setUserId(user.getId());
            
            return response;
        } catch (BadCredentialsException e) {
            throw new UnauthorizedException("Login ou mot de passe erronés");
        }
    }
    
    /**
     * Changer le mot de passe
     */
    public void changePassword(String login, ChangePasswordRequest request) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new UnauthorizedException("Utilisateur non trouvé"));
        
        // Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("L'ancien mot de passe est incorrect");
        }
        
        // Mettre à jour avec le nouveau mot de passe crypté (RG_1)
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}



