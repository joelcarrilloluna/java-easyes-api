package com.easyes.easyes_api.comprobantes.controller;

import com.easyes.easyes_api.comprobantes.dto.ComprobanteResponseDTO;
import com.easyes.easyes_api.comprobantes.model.Comprobante;
import com.easyes.easyes_api.comprobantes.service.ComprobanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transacciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")

public class ComprobanteController {

    private final ComprobanteService comprobanteService;

    @PostMapping(value = "/{transaccionId}/comprobantes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ComprobanteResponseDTO> subirComprobante (
            @PathVariable Long transaccionId,
            @RequestPart("archivo")MultipartFile archivo) {
        ComprobanteResponseDTO response = comprobanteService.subirComprobante(transaccionId, archivo);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{transaccionId}/comprobantes")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<ComprobanteResponseDTO>> obtenerComprobantes(
            @PathVariable Long transaccionId) {
        List<ComprobanteResponseDTO> comprobantes = comprobanteService.obtenerPorTransaccion(transaccionId);
        return ResponseEntity.ok(comprobantes);
    }

    @DeleteMapping("/comprobantes/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Void> eliminarComprobante(@PathVariable Long id) {
        comprobanteService.eliminarComprobante(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/comprobantes/{id}/contenido")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<StreamingResponseBody> contenido(@PathVariable Long id) {
        Comprobante c = comprobanteService.obtenerParaLectura(id);

        StreamingResponseBody cuerpo = out -> {
            try(InputStream in = comprobanteService.abrir(c)) {
                in.transferTo(out);
            }
        };

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(c.getTipoContenido()))
                .contentLength(c.getTamanio())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .header("X-Content-Type-Options", "nosniff")
                .body(cuerpo);
    }
}
