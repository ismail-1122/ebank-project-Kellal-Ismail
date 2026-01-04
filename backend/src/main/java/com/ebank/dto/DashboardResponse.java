package com.ebank.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private String rib;
    private BigDecimal solde;
    private List<OperationResponse> dernieresOperations;
    private List<CompteResponse> comptes; // Pour la liste déroulante si plusieurs comptes
    private boolean hasMultipleAccounts;
}



