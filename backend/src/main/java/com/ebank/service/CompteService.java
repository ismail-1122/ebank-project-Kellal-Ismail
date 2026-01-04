package com.ebank.service;

import com.ebank.dto.CompteRequest;
import com.ebank.dto.CompteResponse;
import com.ebank.entity.Client;
import com.ebank.entity.Compte;
import com.ebank.exception.BusinessException;
import com.ebank.exception.ResourceNotFoundException;
import com.ebank.repository.ClientRepository;
import com.ebank.repository.CompteRepository;
import com.ebank.util.RibValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CompteService {
    
    @Autowired
    private CompteRepository compteRepository;
    
    @Autowired
    private ClientRepository clientRepository;
    
    /**
     * UC-3: Nouveau compte bancaire
     * RG_8: Le numéro d'identité doit exister au niveau de la base de données
     * RG_9: Le RIB doit être un RIB valide
     * RG_10: Le compte bancaire sera créé avec le statut « Ouvert »
     */
    public CompteResponse createCompte(CompteRequest request) {
        // RG_8: Vérifier que le numéro d'identité existe
        Client client = clientRepository.findByNumeroIdentite(request.getNumeroIdentite())
                .orElseThrow(() -> new BusinessException("Le numéro d'identité n'existe pas dans la base de données"));
        
        // RG_9: Vérifier que le RIB est valide
        if (!RibValidator.isValidRib(request.getRib())) {
            throw new BusinessException("Le RIB n'est pas valide");
        }
        
        // Vérifier que le RIB n'existe pas déjà
        if (compteRepository.existsByRib(request.getRib())) {
            throw new BusinessException("Un compte avec ce RIB existe déjà");
        }
        
        // Créer le compte avec le statut OUVERT (RG_10)
        Compte compte = new Compte();
        compte.setRib(request.getRib().toUpperCase());
        compte.setSolde(java.math.BigDecimal.ZERO);
        compte.setStatut(Compte.StatutCompte.OUVERT); // RG_10
        compte.setClient(client);
        
        compte = compteRepository.save(compte);
        
        return mapToResponse(compte);
    }
    
    public CompteResponse getCompteByRib(String rib) {
        Compte compte = compteRepository.findByRib(rib)
                .orElseThrow(() -> new ResourceNotFoundException("Compte non trouvé avec le RIB: " + rib));
        return mapToResponse(compte);
    }
    
    public List<CompteResponse> getComptesByClientId(Long clientId) {
        return compteRepository.findByClientId(clientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<CompteResponse> getAllComptes() {
        return compteRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public Compte getCompteEntityByRib(String rib) {
        return compteRepository.findByRib(rib)
                .orElseThrow(() -> new ResourceNotFoundException("Compte non trouvé avec le RIB: " + rib));
    }
    
    private CompteResponse mapToResponse(Compte compte) {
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



