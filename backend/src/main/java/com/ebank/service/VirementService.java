package com.ebank.service;

import com.ebank.dto.OperationResponse;
import com.ebank.dto.VirementRequest;
import com.ebank.entity.Compte;
import com.ebank.entity.Operation;
import com.ebank.exception.BusinessException;
import com.ebank.repository.CompteRepository;
import com.ebank.repository.OperationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@Transactional
public class VirementService {
    
    @Autowired
    private CompteRepository compteRepository;
    
    @Autowired
    private OperationRepository operationRepository;
    
    /**
     * UC-5: Effectuer un nouveau virement
     * RG_11: Le compte bancaire ne doit pas être bloqué ou clôturé
     * RG_12: Le solde de compte doit être supérieur au montant du virement
     * RG_13: Le compte du client sera débité du montant du virement
     * RG_14: Le compte du client destinataire sera crédité du montant du virement
     * RG_15: L'application doit tracer les deux opérations avec leurs dates précises
     */
    public OperationResponse effectuerVirement(String ribEmetteur, VirementRequest request, Long clientId) {
        // Récupérer le compte émetteur
        Compte compteEmetteur = compteRepository.findByRib(ribEmetteur)
                .orElseThrow(() -> new BusinessException("Compte émetteur non trouvé"));
        
        // Vérifier que le compte appartient au client connecté
        if (!compteEmetteur.getClient().getId().equals(clientId)) {
            throw new BusinessException("Ce compte n'appartient pas à ce client");
        }
        
        // Récupérer le compte destinataire
        Compte compteDestinataire = compteRepository.findByRib(request.getRibDestinataire())
                .orElseThrow(() -> new BusinessException("Compte destinataire non trouvé"));
        
        // RG_11: Vérifier que le compte émetteur n'est pas bloqué ou clôturé
        if (compteEmetteur.getStatut() != Compte.StatutCompte.OUVERT) {
            throw new BusinessException("Le compte bancaire ne doit pas être bloqué ou clôturé");
        }
        
        // RG_11: Vérifier que le compte destinataire n'est pas bloqué ou clôturé
        if (compteDestinataire.getStatut() != Compte.StatutCompte.OUVERT) {
            throw new BusinessException("Le compte destinataire ne doit pas être bloqué ou clôturé");
        }
        
        // RG_12: Vérifier que le solde est supérieur au montant du virement
        if (compteEmetteur.getSolde().compareTo(request.getMontant()) < 0) {
            throw new BusinessException("Le solde de compte doit être supérieur au montant du virement");
        }
        
        // Vérifier qu'on ne fait pas un virement vers le même compte
        if (compteEmetteur.getRib().equals(compteDestinataire.getRib())) {
            throw new BusinessException("Impossible d'effectuer un virement vers le même compte");
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        // RG_13: Débiter le compte émetteur
        compteEmetteur.setSolde(compteEmetteur.getSolde().subtract(request.getMontant()));
        compteEmetteur.setLastOperationDate(now);
        compteEmetteur = compteRepository.save(compteEmetteur);
        
        // RG_14: Créditer le compte destinataire
        compteDestinataire.setSolde(compteDestinataire.getSolde().add(request.getMontant()));
        compteDestinataire.setLastOperationDate(now);
        compteDestinataire = compteRepository.save(compteDestinataire);
        
        // RG_15: Tracer l'opération de débit avec date précise
        Operation operationDebit = new Operation();
        operationDebit.setIntitule("Virement vers " + compteDestinataire.getClient().getPrenom() + " " + compteDestinataire.getClient().getNom());
        operationDebit.setTypeOperation(Operation.TypeOperation.DEBIT);
        operationDebit.setMontant(request.getMontant());
        operationDebit.setDateOperation(now); // Date précise
        operationDebit.setCompte(compteEmetteur);
        operationDebit.setRibDestinataire(request.getRibDestinataire());
        operationDebit.setMotif(request.getMotif());
        operationRepository.save(operationDebit);
        
        // RG_15: Tracer l'opération de crédit avec date précise
        Operation operationCredit = new Operation();
        operationCredit.setIntitule("Virement en votre faveur de " + compteEmetteur.getClient().getPrenom() + " " + compteEmetteur.getClient().getNom());
        operationCredit.setTypeOperation(Operation.TypeOperation.CREDIT);
        operationCredit.setMontant(request.getMontant());
        operationCredit.setDateOperation(now); // Date précise
        operationCredit.setCompte(compteDestinataire);
        operationCredit.setRibDestinataire(ribEmetteur);
        operationCredit.setMotif(request.getMotif());
        operationRepository.save(operationCredit);
        
        // Retourner l'opération de débit (celle du compte émetteur)
        return mapToResponse(operationDebit);
    }
    
    private OperationResponse mapToResponse(Operation operation) {
        OperationResponse response = new OperationResponse();
        response.setId(operation.getId());
        response.setIntitule(operation.getIntitule());
        response.setTypeOperation(operation.getTypeOperation());
        response.setMontant(operation.getMontant());
        response.setDateOperation(operation.getDateOperation());
        response.setRibDestinataire(operation.getRibDestinataire());
        response.setMotif(operation.getMotif());
        return response;
    }
}

