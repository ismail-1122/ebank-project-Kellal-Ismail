package com.ebank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String login;
    
    @Column(nullable = false)
    private String password; // Sera crypté avec BCrypt
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role; // CLIENT ou AGENT_GUICHET
    
    @OneToOne
    @JoinColumn(name = "client_id")
    private Client client; // Null pour AGENT_GUICHET
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    public enum Role {
        CLIENT,
        AGENT_GUICHET
    }
}



