package com.easyes.easyes_api.reportes.service;

import com.easyes.easyes_api.reportes.dto.ReporteDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportePdfService {

    private static final Locale ES = Locale.forLanguageTag("es-MX");

    private final ReporteService reporteService;
    private final PdfService pdfService;

    public byte[] generarPdf(ReporteDTO reporte){
        YearMonth desde = reporte.desde();
        YearMonth hasta = reporte.hasta();

        String nombreDesde = desde.getMonth().getDisplayName(TextStyle.FULL, ES);
        String nombreHasta = hasta.getMonth().getDisplayName(TextStyle.FULL, ES);

        String periodo = desde.equals(hasta)
                ? nombreDesde + " " + desde.getYear()
                : nombreDesde + " - " + nombreHasta + " " + hasta.getYear();

        String fecha = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy", ES))
                .replace(".", "");

        Map<String, Object> datos = Map.of(
                "reporte", reporte,
                "titulo", "REPORTE DE TESORERÍA " + periodo,
                "fechaEmision",  fecha,
                "periodo", periodo
        );

        return pdfService.generar("reporte-trimestral", datos);
    }
}
