package com.easyes.easyes_api.tenants.controller;

import com.easyes.easyes_api.tenants.dto.TenantResponseDTO;
import com.easyes.easyes_api.tenants.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class TenantController {

    private final TenantService tenantService;

    @GetMapping("/{tenantId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity <TenantResponseDTO> obtenerTenants(@PathVariable Integer tenantId){
            TenantResponseDTO tenant = tenantService.obtenerTenantById(tenantId);
        return ResponseEntity.ok(tenant);
    }
}
