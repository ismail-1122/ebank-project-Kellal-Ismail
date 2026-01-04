package com.ebank.dto;

import com.ebank.entity.Compte;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompteResponse {
    private Long id;
    private String rib;
    private BigDecimal solde;
    private Compte.StatutCompte statut;
    private Long clientId;
    private String clientNom;
    private String clientPrenom;
    private LocalDateTime createdAt;
}



