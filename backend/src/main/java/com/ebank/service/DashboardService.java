package com.ebank.service;

import com.ebank.dto.CompteResponse;
import com.ebank.dto.DashboardResponse;
import com.ebank.dto.OperationResponse;
import com.ebank.entity.Compte;
import com.ebank.entity.Operation;
import com.ebank.entity.User;
import com.ebank.exception.ResourceNotFoundException;
import com.ebank.repository.CompteRepository;
import com.ebank.repository.OperationRepository;
import com.ebank.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DashboardService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CompteRepository compteRepository;
    
    @Autowired
    private OperationRepository operationRepository;
    
    /**
     * UC-4: Consulter le tableau de bord Client
     * Affiche:
     * - Le numéro du RIB
     * - Le solde du compte
     * - Les dix dernières opérations bancaires
     * - Si plusieurs comptes: liste déroulante avec le compte récemment mouvementé par défaut
     */
    public DashboardResponse getDashboard(String login, String rib) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));
        
        if (user.getRole() != User.Role.CLIENT) {
            throw new ResourceNotFoundException("Cette fonctionnalité est réservée aux clients");
        }
        
        Long clientId = user.getClient().getId();
        
        // Récupérer tous les comptes du client
        List<Compte> comptes = compteRepository.findByClientIdOrderByLastOperationDateDesc(clientId);
        
        if (comptes.isEmpty()) {
            throw new ResourceNotFoundException("Aucun compte trouvé pour ce client");
        }
        
        // Déterminer le compte à afficher
        Compte compteAffiche;
        if (rib != null && !rib.isEmpty()) {
            compteAffiche = compteRepository.findByRib(rib)
                    .orElseThrow(() -> new ResourceNotFoundException("Compte non trouvé avec le RIB: " + rib));
            
            // Vérifier que le compte appartient au client
            if (!compteAffiche.getClient().getId().equals(clientId)) {
                throw new ResourceNotFoundException("Ce compte n'appartient pas à ce client");
            }
        } else {
            // Par défaut: le compte récemment mouvementé (premier de la liste triée)
            compteAffiche = comptes.get(0);
        }
        
        // Récupérer les 10 dernières opérations
        Pageable pageable = PageRequest.of(0, 10);
        Page<Operation> operationsPage = operationRepository.findByCompteIdOrderByDateOperationDesc(
                compteAffiche.getId(), pageable);
        
        List<OperationResponse> operations = operationsPage.getContent().stream()
                .map(this::mapToOperationResponse)
                .collect(Collectors.toList());
        
        // Mapper les comptes pour la liste déroulante
        List<CompteResponse> comptesResponse = comptes.stream()
                .map(this::mapToCompteResponse)
                .collect(Collectors.toList());
        
        DashboardResponse response = new DashboardResponse();
        response.setRib(compteAffiche.getRib());
        response.setSolde(compteAffiche.getSolde());
        response.setDernieresOperations(operations);
        response.setComptes(comptesResponse);
        response.setHasMultipleAccounts(comptes.size() > 1);
        
        return response;
    }
    
    /**
     * Récupérer les opérations avec pagination
     */
    public Page<OperationResponse> getOperations(String login, String rib, int page, int size) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));
        
        if (user.getRole() != User.Role.CLIENT) {
            throw new ResourceNotFoundException("Cette fonctionnalité est réservée aux clients");
        }
        
        Compte compte = compteRepository.findByRib(rib)
                .orElseThrow(() -> new ResourceNotFoundException("Compte non trouvé avec le RIB: " + rib));
        
        // Vérifier que le compte appartient au client
        if (!compte.getClient().getId().equals(user.getClient().getId())) {
            throw new ResourceNotFoundException("Ce compte n'appartient pas à ce client");
        }
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Operation> operationsPage = operationRepository.findByCompteIdOrderByDateOperationDesc(
                compte.getId(), pageable);
        
        return operationsPage.map(this::mapToOperationResponse);
    }
    
    private OperationResponse mapToOperationResponse(Operation operation) {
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
    
    private CompteResponse mapToCompteResponse(Compte compte) {
        CompteResponse response = new CompteResponse();
        response.setId(compte.getId());
        response.setRib(compte.getRib());
        response.setSolde(compte.getSolde());
        response.setStatut(compte.getStatut());
        response.setClientId(compte.getClient().getId());
        response.setClientNom(compte.getClient().getNom());
        response.setClientPrenom(compte.getClient().getPrenom());
        response.setCreatedAt(compte.getCreatedAt());
        return response;
    }
}



