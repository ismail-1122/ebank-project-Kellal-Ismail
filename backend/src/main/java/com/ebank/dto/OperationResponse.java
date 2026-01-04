package com.ebank.dto;

import com.ebank.entity.Operation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OperationResponse {
    private Long id;
    private String intitule;
    private Operation.TypeOperation typeOperation;
    private BigDecimal montant;
    private LocalDateTime dateOperation;
    private String ribDestinataire;
    private String motif;
}



