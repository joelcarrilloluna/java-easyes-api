package com.easyes.easyes_api.saldoinicial.controller;

import com.easyes.easyes_api.saldoinicial.dto.SaldoInicialCreateDTO;
import com.easyes.easyes_api.saldoinicial.dto.SaldoInicialResponseDTO;
import com.easyes.easyes_api.saldoinicial.service.SaldoInicialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/saldos-iniciales")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")

public class SaldoInicialController {

    private final SaldoInicialService service;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SaldoInicialResponseDTO> crear(
            @Valid @RequestBody SaldoInicialCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    @GetMapping("tenant/{tenantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<SaldoInicialResponseDTO>> listar (@PathVariable Integer tenantId) {
        return ResponseEntity.ok(service.listar(tenantId));
    }

}
