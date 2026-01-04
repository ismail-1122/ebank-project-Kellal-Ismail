package com.ebank.config;

import com.ebank.entity.User;
import com.ebank.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        // Créer un utilisateur AGENT_GUICHET par défaut si il n'existe pas
        if (!userRepository.existsByLogin("agent")) {
            User agent = new User();
            agent.setLogin("agent");
            agent.setPassword(passwordEncoder.encode("agent123")); // Mot de passe par défaut
            agent.setRole(User.Role.AGENT_GUICHET);
            userRepository.save(agent);
            System.out.println("Utilisateur AGENT_GUICHET créé: login=agent, password=agent123");
        }
    }
}



