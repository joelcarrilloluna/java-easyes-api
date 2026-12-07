package com.easyes.easyes_api.transacciones.controller;
import com.easyes.easyes_api.comprobantes.model.Comprobante;
import com.easyes.easyes_api.comprobantes.repository.ComprobanteRepository;
import com.easyes.easyes_api.reportes.service.PdfService;
import com.easyes.easyes_api.reportes.service.ReporteService;
import com.easyes.easyes_api.reportes.dto.ReporteDTO;
import com.easyes.easyes_api.reportes.service.ReporteZipService;
import com.easyes.easyes_api.storage.StorageService;
import com.easyes.easyes_api.transacciones.dto.ResumenMensualDTO;
import com.easyes.easyes_api.transacciones.service.ResumenMensualService;
import lombok.RequiredArgsConstructor;
import okhttp3.Response;
import org.springframework.cglib.core.Local;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reportes")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")

public class ReporteController {

    private final ResumenMensualService resumenMensualService;
    private final ReporteService reporteService;
    private  final PdfService pdfService;
    private final ReporteZipService reporteZipService;
    //private final ComprobanteRepository comprobanteRepository;
    //private final StorageService storageService;

    @GetMapping("/tenant/{tenantId}/resumen-mensual")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<ResumenMensualDTO>> resumenMensual(
            @PathVariable Integer tenantId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM")YearMonth desde,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM")YearMonth hasta) {
        return ResponseEntity.ok(resumenMensualService.calcular(tenantId, desde, hasta));
    }

    @GetMapping("tenant/{tenantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ReporteDTO> reporte(
            @PathVariable Integer tenantId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth desde,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM")YearMonth hasta) {
        return ResponseEntity.ok(reporteService.generar(tenantId, desde, hasta));
    }

    @GetMapping("/prueba-pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<byte[]> pruebaPdf() {
        byte[] pdf = pdfService.generar("reporte-prueba", Map.of("nombre", "Rosa de Sarón"));
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=prueba.pdf")
                .body(pdf);
    }

    @GetMapping("/tenant/{tenantId}/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<byte[]> reportePdf(
            @PathVariable Integer tenantId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth desde,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM")YearMonth hasta) {

        ReporteDTO reporte = reporteService.generar(tenantId, desde, hasta);

        Locale es = Locale.forLanguageTag("es-MX");
        String nombreDesde = desde.getMonth().getDisplayName(TextStyle.FULL, es).toUpperCase(es);
        String nombreHasta = hasta.getMonth().getDisplayName(TextStyle.FULL, es).toUpperCase(es);

        Map<String, Object> datos = Map.of(
                "reporte", reporte,
                "titulo", "Reporte de tesoreria " + desde + " " + hasta,
                "fechaEmision", LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MMMM-yy", es)),
                "periodo", nombreDesde + " - " + nombreHasta
        );

        byte[] pdf = pdfService.generar("reporte-trimestral", datos);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=reporte-tesoreria-" + desde + "_" + hasta + ".pdf")
                .body(pdf);
    }

    @GetMapping("/prototipo-enlaces")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<byte[]> prototipo() {
        byte[] pdf = pdfService.generar("reporte-prototipo", Map.of());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte.pdf")
                .body(pdf);
    }

    @GetMapping("/tenant/{tenantId}/zip")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<byte[]> reporteZip(
            @PathVariable Integer tenantId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth desde,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM")YearMonth hasta) {

        byte[] zip = reporteZipService.generarZip(tenantId, desde, hasta);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/zip"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=reporte-tesoreria-" + desde + "_" + hasta + ".zip")
                .body(zip);
    }

    /*@GetMapping("/prueba-lectura/{comprobanteId}")
    @PreAuthorize(("hasRole('ADMIN')"))
    public ResponseEntity<byte[]> pruebaLectura(@PathVariable Long comprobanteId) throws IOException {
        Comprobante c = comprobanteRepository.findById(comprobanteId).orElseThrow();
        try(InputStream in = storageService.obtenerArchivo(c.getUrl())) {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(c.getTipoContenido()))
                    .body(in.readAllBytes());
        }
    }*/
}
