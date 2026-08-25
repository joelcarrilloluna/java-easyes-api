package com.easyes.easyes_api.metodospago.controller;

import com.easyes.easyes_api.metodospago.dto.MetodoPagoResponseDTO;
import com.easyes.easyes_api.metodospago.service.MetodoPagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/metodospagos/")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200/")
public class MetodoPagoController {

    private final MetodoPagoService metodoPagoService;

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<MetodoPagoResponseDTO>> obtenerMetodoPagos(@PathVariable Integer tenantId){
        List<MetodoPagoResponseDTO> metodospago = metodoPagoService.obtenerMetodosPagoByTenantId(tenantId);
                return ResponseEntity.ok(metodospago);
    }
}
