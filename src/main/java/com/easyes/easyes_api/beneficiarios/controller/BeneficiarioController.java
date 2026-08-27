package com.easyes.easyes_api.beneficiarios.controller;

import com.easyes.easyes_api.beneficiarios.dto.BeneficiarioCreateDTO;
import com.easyes.easyes_api.beneficiarios.dto.BeneficiarioResponseDTO;
import com.easyes.easyes_api.beneficiarios.dto.BeneficiarioUpdateDTO;
import com.easyes.easyes_api.beneficiarios.service.BeneficiarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/beneficiarios")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class BeneficiarioController {

    private final BeneficiarioService beneficiarioService;

    //LISTAR BENEFICIARIOS
    @GetMapping("tenant/{tenantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<BeneficiarioResponseDTO>> obtenerBeneficiarios (@PathVariable Integer tenantId) {
        List<BeneficiarioResponseDTO> beneficiarios = beneficiarioService.obtenerBeneficiariosActivosByTenantId(tenantId);
        return ResponseEntity.ok(beneficiarios);
    }

    //OBTENER BENEFICIARIO POR ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<BeneficiarioResponseDTO> obtenerPorId(@PathVariable Integer id) {
        BeneficiarioResponseDTO beneficiario = beneficiarioService.obtenerPorId(id);
        return ResponseEntity.ok(beneficiario);
    }

    //CREAR BENEFICIARIO
    @PostMapping
    public ResponseEntity<BeneficiarioResponseDTO> createBeneficiario(@Valid @RequestBody BeneficiarioCreateDTO dto) {
        BeneficiarioResponseDTO response = beneficiarioService.createBeneficiario(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    //ACTUALIZAR BENEFICIARIO
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<BeneficiarioResponseDTO> actualizar (@PathVariable Integer id, @Valid @RequestBody BeneficiarioUpdateDTO dto) {
        BeneficiarioResponseDTO actualizado = beneficiarioService.actualizar(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    //ELIMINAR BENEFICIARIO
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        beneficiarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
