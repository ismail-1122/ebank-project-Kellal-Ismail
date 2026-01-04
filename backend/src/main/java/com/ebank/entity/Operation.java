package com.ebank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "operations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Operation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "intitule", nullable = false)
    private String intitule; // Ex: "Virement en votre faveur de ..."
    
    @Enumerated(EnumType.STRING)
    @Column(name = "type_operation", nullable = false)
    private TypeOperation typeOperation; // DEBIT ou CREDIT
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal montant;
    
    @Column(name = "date_operation", nullable = false)
    private LocalDateTime dateOperation;
    
    @ManyToOne
    @JoinColumn(name = "compte_id", nullable = false)
    private Compte compte;
    
    @Column(name = "rib_destinataire")
    private String ribDestinataire; // Pour les virements
    
    @Column(name = "motif")
    private String motif; // Motif du virement
    
    @PrePersist
    protected void onCreate() {
        if (dateOperation == null) {
            dateOperation = LocalDateTime.now();
        }
    }
    
    public enum TypeOperation {
        DEBIT,
        CREDIT
    }
}



