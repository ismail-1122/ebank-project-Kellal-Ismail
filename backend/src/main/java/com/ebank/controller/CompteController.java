package com.ebank.controller;

import com.ebank.dto.ApiResponse;
import com.ebank.dto.CompteRequest;
import com.ebank.dto.CompteResponse;
import com.ebank.service.CompteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comptes")
public class CompteController {
    
    @Autowired
    private CompteService compteService;
    
    /**
     * UC-3: Nouveau compte bancaire
     * POST /api/comptes
     * Accessible uniquement par AGENT_GUICHET
     */
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_AGENT_GUICHET')")
    public ResponseEntity<ApiResponse<CompteResponse>> createCompte(@Valid @RequestBody CompteRequest request) {
        CompteResponse response = compteService.createCompte(request);
        return ResponseEntity.ok(ApiResponse.success("Compte créé avec succès", response));
    }
    
    /**
     * GET /api/comptes/rib/{rib}
     */
    @GetMapping("/rib/{rib}")
    public ResponseEntity<ApiResponse<CompteResponse>> getCompteByRib(@PathVariable String rib) {
        CompteResponse compte = compteService.getCompteByRib(rib);
        return ResponseEntity.ok(ApiResponse.success(compte));
    }
    
    /**
     * GET /api/comptes/client/{clientId}
     */
    @GetMapping("/client/{clientId}")
    public ResponseEntity<ApiResponse<List<CompteResponse>>> getComptesByClientId(@PathVariable Long clientId) {
        List<CompteResponse> comptes = compteService.getComptesByClientId(clientId);
        return ResponseEntity.ok(ApiResponse.success(comptes));
    }
    
    /**
     * GET /api/comptes
     * Accessible uniquement par AGENT_GUICHET
     */
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_AGENT_GUICHET')")
    public ResponseEntity<ApiResponse<List<CompteResponse>>> getAllComptes() {
        List<CompteResponse> comptes = compteService.getAllComptes();
        return ResponseEntity.ok(ApiResponse.success(comptes));
    }
}



