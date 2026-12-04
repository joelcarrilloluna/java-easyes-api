package com.easyes.easyes_api.reportes.service;

import com.easyes.easyes_api.comprobantes.dto.ComprobanteReporteDTO;
import com.easyes.easyes_api.reportes.dto.LineaEgresoDTO;
import com.easyes.easyes_api.reportes.dto.ReporteDTO;
import com.easyes.easyes_api.reportes.dto.ReporteMesDTO;
import com.easyes.easyes_api.storage.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReporteZipService {

    private final ReporteService reporteService;
    private final ReportePdfService reportePdfService;
    private final StorageService storageService;

    public byte[] generarZip(Integer tenantId, YearMonth desde, YearMonth hasta) {
        ReporteDTO reporte = reporteService.generar(tenantId, desde, hasta);
        byte[] pdf = reportePdfService.generarPdf(reporte);

        String carpeta = "reporte-tesoreria-" + desde + "_" + hasta + "/";

        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ZipOutputStream zip = new ZipOutputStream(bos)) {
            agregar(zip, carpeta + "reporte.pdf", new ByteArrayInputStream(pdf));

            Set<String> usados = new HashSet<>();
            for(ReporteMesDTO mes : reporte.meses()) {
                for(LineaEgresoDTO salida : mes.salidas()){
                    for(ComprobanteReporteDTO c: salida.comprobantes()) {
                        if(!usados.add(c.rutaRelativa())){
                            log.warn("Nombre duplicado en ZIP se omite: {}", c.rutaRelativa());
                            continue;
                        }
                        try(InputStream in = storageService.obtenerArchivo(c.url())){
                            agregar(zip, carpeta + c.rutaRelativa(), in);
                        } catch (Exception e) {
                            // Un archivo faltante no debe dañar el reporte
                            log.warn("No se pudo incluir {}: {}", c.rutaRelativa(), e.getMessage());
                        }
                    }
                }
            }
            zip.finish();
            return bos.toByteArray();
        }catch (IOException e) {
            throw new RuntimeException("Error al generar el ZIP: "+e.getMessage(), e);
        }
    }

    private void agregar(ZipOutputStream zip, String ruta, InputStream in) throws IOException {
        zip.putNextEntry(new ZipEntry(ruta));
        in.transferTo(zip);
        zip.closeEntry();
    }
}
