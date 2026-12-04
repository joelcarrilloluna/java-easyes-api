package com.easyes.easyes_api.transacciones.controller;

import com.easyes.easyes_api.transacciones.dto.ResumenFinancieroDTO;
import com.easyes.easyes_api.transacciones.dto.TransaccionCreateDTO;
import com.easyes.easyes_api.transacciones.dto.TransaccionResponseDTO;
import com.easyes.easyes_api.transacciones.dto.TransaccionUpdateDTO;
import com.easyes.easyes_api.transacciones.service.TransaccionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transacciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")

public class TransaccionController {

    private final TransaccionService transaccionService;

    //Crear transacción:
    @PostMapping
    public ResponseEntity<TransaccionResponseDTO> createTransaccion(@Valid @RequestBody TransaccionCreateDTO dto){
        TransaccionResponseDTO response = transaccionService.createTransaccion(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    //Listar transacciones:
    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<TransaccionResponseDTO>> obtenerTransaccionesByTenant(@PathVariable Integer tenantId){
        List<TransaccionResponseDTO> transacciones = transaccionService.obtenerTransaccionByTenant(tenantId);
        return ResponseEntity.ok(transacciones);
    }

    @GetMapping("/tenant/{tenantId}/paginado")
    public ResponseEntity<Page<TransaccionResponseDTO>> obtenerTransaccionesPaginadas(
            @PathVariable Integer tenantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir){

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<TransaccionResponseDTO> transacciones =
                transaccionService.obtenerTransaccionByTenantPaginado(tenantId, desde, hasta, pageable);
        return ResponseEntity.ok(transacciones);
    }

    //Obtener balance neto de SP
    @GetMapping("/tenant/{tenantId}/balance")
    public ResponseEntity<BigDecimal>obtenerBalance(
            @PathVariable Integer tenantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate fechaInicial,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate fechaFinal){
        BigDecimal balance = transaccionService.obtenerBalance(tenantId, fechaInicial, fechaFinal);
        return ResponseEntity.ok(balance);
    }

    @GetMapping("/tenant/{tenantId}/resumen")
    public ResponseEntity<ResumenFinancieroDTO> obtenerResumen(
            @PathVariable Integer tenantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFinal,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicial) {
        ResumenFinancieroDTO resumen = transaccionService
                .obtenerResumenFinanciero(tenantId, fechaInicial, fechaFinal);
        return ResponseEntity.ok(resumen);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<TransaccionResponseDTO> obtenerPorId(@PathVariable Long id){
        TransaccionResponseDTO transaccion = transaccionService.obtenerPorId(id);
        return ResponseEntity.ok(transaccion);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<TransaccionResponseDTO> actualizar(@PathVariable Long id, @Valid @RequestBody TransaccionUpdateDTO dto){
        TransaccionResponseDTO actualizada = transaccionService.actualizar(id, dto);
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id){
        transaccionService.eliminar(id);
        return  ResponseEntity.noContent().build();
    }
}