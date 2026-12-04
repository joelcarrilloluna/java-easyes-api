package com.easyes.easyes_api.reportes.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.output.ByteArrayOutputStream;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.util.Base64;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PdfService {

    private final SpringTemplateEngine templateEngine;

    public byte[] generar(String plantilla, Map<String, Object> datos) {
        Context ctx = new Context();
        ctx.setVariables(datos);
        ctx.setVariable("banner", imagenBase64("reportes/banner.png"));
        ctx.setVariable("marcaAgua", imagenBase64("reportes/marca_agua.png"));

        String html = templateEngine.process(plantilla, ctx);

        try(ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.useSVGDrawer(new com.openhtmltopdf.svgsupport.BatikSVGDrawer());
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error al generar el pdf: "+e.getMessage(), e);
        }
    }

    private String imagenBase64(String ruta) {
        try {
            byte[] bytes = new ClassPathResource(ruta).getInputStream().readAllBytes();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo cargar la imagen "+ ruta, e);
        }
    }

}
