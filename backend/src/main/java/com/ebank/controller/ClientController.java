package com.ebank.controller;

import com.ebank.dto.ApiResponse;
import com.ebank.dto.ClientRequest;
import com.ebank.dto.ClientResponse;
import com.ebank.entity.User;
import com.ebank.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
    
    @Autowired
    private ClientService clientService;
    
    /**
     * UC-2: Ajouter un nouveau client
     * POST /api/clients
     * Accessible uniquement par AGENT_GUICHET
     */
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_AGENT_GUICHET')")
    public ResponseEntity<ApiResponse<ClientResponse>> createClient(@Valid @RequestBody ClientRequest request) {
        ClientResponse response = clientService.createClient(request);
        return ResponseEntity.ok(ApiResponse.success("Client créé avec succès", response));
    }
    
    /**
     * GET /api/clients
     * Accessible uniquement par AGENT_GUICHET
     */
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_AGENT_GUICHET')")
    public ResponseEntity<ApiResponse<List<ClientResponse>>> getAllClients() {
        List<ClientResponse> clients = clientService.getAllClients();
        return ResponseEntity.ok(ApiResponse.success(clients));
    }
    
    /**
     * GET /api/clients/{id}
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_AGENT_GUICHET')")
    public ResponseEntity<ApiResponse<ClientResponse>> getClientById(@PathVariable Long id) {
        ClientResponse client = clientService.getClientById(id);
        return ResponseEntity.ok(ApiResponse.success(client));
    }
    
    /**
     * GET /api/clients/numero-identite/{numeroIdentite}
     */
    @GetMapping("/numero-identite/{numeroIdentite}")
    @PreAuthorize("hasAuthority('ROLE_AGENT_GUICHET')")
    public ResponseEntity<ApiResponse<ClientResponse>> getClientByNumeroIdentite(@PathVariable String numeroIdentite) {
        ClientResponse client = clientService.getClientByNumeroIdentite(numeroIdentite);
        return ResponseEntity.ok(ApiResponse.success(client));
    }
}



