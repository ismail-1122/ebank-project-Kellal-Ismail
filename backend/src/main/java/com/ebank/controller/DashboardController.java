package com.ebank.controller;

import com.ebank.dto.ApiResponse;
import com.ebank.dto.DashboardResponse;
import com.ebank.dto.OperationResponse;
import com.ebank.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;
    
    /**
     * UC-4: Consulter le tableau de bord Client
     * GET /api/dashboard?rib=RIB123
     * Accessible uniquement par CLIENT
     */
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_CLIENT')")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard(
            Authentication authentication,
            @RequestParam(required = false) String rib) {
        String login = authentication.getName();
        DashboardResponse response = dashboardService.getDashboard(login, rib);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * GET /api/dashboard/operations?rib=RIB123&page=0&size=10
     * Pagination pour consulter les autres opérations
     */
    @GetMapping("/operations")
    @PreAuthorize("hasAuthority('ROLE_CLIENT')")
    public ResponseEntity<ApiResponse<Page<OperationResponse>>> getOperations(
            Authentication authentication,
            @RequestParam String rib,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        String login = authentication.getName();
        Page<OperationResponse> operations = dashboardService.getOperations(login, rib, page, size);
        return ResponseEntity.ok(ApiResponse.success(operations));
    }
}



