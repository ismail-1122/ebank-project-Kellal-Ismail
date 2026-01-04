package com.ebank.controller;

import com.ebank.dto.ApiResponse;
import com.ebank.dto.OperationResponse;
import com.ebank.dto.VirementRequest;
import com.ebank.entity.User;
import com.ebank.repository.UserRepository;
import com.ebank.service.VirementService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/virements")
public class VirementController {
    
    @Autowired
    private VirementService virementService;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * UC-5: Effectuer un nouveau virement
     * POST /api/virements?rib=RIB123
     * Accessible uniquement par CLIENT
     * Le RIB peut être spécifié dans le paramètre ou dans le body (priorité au paramètre)
     */
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_CLIENT')")
    public ResponseEntity<ApiResponse<OperationResponse>> effectuerVirement(
            Authentication authentication,
            @RequestParam(required = false) String rib,
            @Valid @RequestBody VirementRequest request) {
        
        String login = authentication.getName();
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        // Utiliser le RIB du paramètre ou celui du body
        String ribEmetteur = (rib != null && !rib.isEmpty()) ? rib : request.getRib();
        
        if (ribEmetteur == null || ribEmetteur.isEmpty()) {
            throw new RuntimeException("Le RIB émetteur est obligatoire");
        }
        
        OperationResponse response = virementService.effectuerVirement(
                ribEmetteur, 
                request, 
                user.getClient().getId()
        );
        return ResponseEntity.ok(ApiResponse.success("Virement effectué avec succès", response));
    }
}

