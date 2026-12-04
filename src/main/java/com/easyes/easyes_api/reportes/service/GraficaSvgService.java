package com.easyes.easyes_api.reportes.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.List;

@Service
public class GraficaSvgService {

    private static final int ANCHO = 640;
    private static final int ALTO = 260;
    private static final int MARGEN_IZQ = 60;
    private static final int MARGEN_INF = 30;
    private static final int MARGEN_SUP = 30;
    private static final DecimalFormat DINERO = new DecimalFormat("$#,##0");

    public record Serie(String nombre, String color, List<BigDecimal> valores) {}

    /** Barras verticales: una o varias series por etiqueta. */
    public String barras(String titulo, List<String> etiquetas, List<Serie> series) {

        double max = series.stream()
                .flatMap(s -> s.valores().stream())
                .mapToDouble(BigDecimal::doubleValue)
                .max().orElse(0);
        if (max <= 0) max = 1;
        max = techo(max);

        int areaAlto = ALTO - MARGEN_SUP - MARGEN_INF;
        int areaAncho = ANCHO - MARGEN_IZQ - 10;
        double anchoGrupo = (double) areaAncho / etiquetas.size();
        double anchoBarra = anchoGrupo * 0.7 / series.size();

        StringBuilder sb = new StringBuilder();
        sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(ANCHO)
                .append("\" height=\"").append(ALTO).append("\" viewBox=\"0 0 ")
                .append(ANCHO).append(' ').append(ALTO).append("\">");

        sb.append("<text x=\"").append(ANCHO / 2).append("\" y=\"18\" text-anchor=\"middle\" ")
                .append("font-family=\"sans-serif\" font-size=\"13\" font-weight=\"bold\">")
                .append(escapar(titulo)).append("</text>");

        // Líneas guía y eje Y (4 divisiones)
        for (int i = 0; i <= 4; i++) {
            double valor = max * i / 4;
            double y = MARGEN_SUP + areaAlto - (areaAlto * i / 4.0);
            sb.append("<line x1=\"").append(MARGEN_IZQ).append("\" y1=\"").append(y)
                    .append("\" x2=\"").append(ANCHO - 10).append("\" y2=\"").append(y)
                    .append("\" stroke=\"#e6e6e6\"/>");
            sb.append("<text x=\"").append(MARGEN_IZQ - 6).append("\" y=\"").append(y + 3)
                    .append("\" text-anchor=\"end\" font-family=\"sans-serif\" font-size=\"9\">")
                    .append(DINERO.format(valor)).append("</text>");
        }

        // Barras
        for (int g = 0; g < etiquetas.size(); g++) {
            double xGrupo = MARGEN_IZQ + g * anchoGrupo + anchoGrupo * 0.15;
            for (int s = 0; s < series.size(); s++) {
                double valor = series.get(s).valores().get(g).doubleValue();
                double alto = areaAlto * valor / max;
                double x = xGrupo + s * anchoBarra;
                double y = MARGEN_SUP + areaAlto - alto;
                sb.append("<rect x=\"").append(x).append("\" y=\"").append(y)
                        .append("\" width=\"").append(anchoBarra).append("\" height=\"").append(alto)
                        .append("\" fill=\"").append(series.get(s).color()).append("\"/>");
                sb.append("<text x=\"").append(x + anchoBarra / 2).append("\" y=\"").append(y - 3)
                        .append("\" text-anchor=\"middle\" font-family=\"sans-serif\" font-size=\"8\">")
                        .append(DINERO.format(valor)).append("</text>");
            }
            sb.append("<text x=\"").append(xGrupo + anchoBarra * series.size() / 2)
                    .append("\" y=\"").append(ALTO - 10)
                    .append("\" text-anchor=\"middle\" font-family=\"sans-serif\" font-size=\"10\">")
                    .append(escapar(etiquetas.get(g))).append("</text>");
        }

        // Leyenda solo si hay más de una serie
        if (series.size() > 1) {
            for (int s = 0; s < series.size(); s++) {
                int x = ANCHO - 130;
                int y = 34 + s * 14;
                sb.append("<rect x=\"").append(x).append("\" y=\"").append(y - 8)
                        .append("\" width=\"10\" height=\"10\" fill=\"").append(series.get(s).color()).append("\"/>");
                sb.append("<text x=\"").append(x + 15).append("\" y=\"").append(y)
                        .append("\" font-family=\"sans-serif\" font-size=\"10\">")
                        .append(escapar(series.get(s).nombre())).append("</text>");
            }
        }

        // Eje X
        sb.append("<line x1=\"").append(MARGEN_IZQ).append("\" y1=\"").append(MARGEN_SUP + areaAlto)
                .append("\" x2=\"").append(ANCHO - 10).append("\" y2=\"").append(MARGEN_SUP + areaAlto)
                .append("\" stroke=\"#333\"/>");

        return sb.append("</svg>").toString();
    }

    /** Barras horizontales: una barra por categoría, ordenadas como vienen. */
    public String barrasHorizontales(String titulo, List<String> etiquetas, List<BigDecimal> valores, String color) {

        int ancho = 640;
        int altoFila = 22;
        int margenSup = 30;
        int margenInf = 28;
        int margenDer = 60;                       // espacio para el valor al final de la barra

        // El margen izquierdo depende de la etiqueta más larga (aprox. 5.2 px por carácter a 9pt)
        int caracteres = etiquetas.stream().mapToInt(String::length).max().orElse(10);
        int margenIzq = Math.min(230, caracteres * 5 + 20);

        int alto = margenSup + margenInf + etiquetas.size() * altoFila;
        int areaAncho = ancho - margenIzq - margenDer;

        double max = valores.stream().mapToDouble(BigDecimal::doubleValue).max().orElse(0);
        if (max <= 0) max = 1;
        max = techo(max);

        StringBuilder sb = new StringBuilder();
        sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(ancho)
                .append("\" height=\"").append(alto).append("\" viewBox=\"0 0 ")
                .append(ancho).append(' ').append(alto).append("\">");

        sb.append("<text x=\"").append(ancho / 2).append("\" y=\"18\" text-anchor=\"middle\" ")
                .append("font-family=\"sans-serif\" font-size=\"13\" font-weight=\"bold\">")
                .append(escapar(titulo)).append("</text>");

        // Líneas guía verticales y eje X (4 divisiones)
        int yFin = margenSup + etiquetas.size() * altoFila;
        for (int i = 0; i <= 4; i++) {
            double x = margenIzq + areaAncho * i / 4.0;
            sb.append("<line x1=\"").append(x).append("\" y1=\"").append(margenSup)
                    .append("\" x2=\"").append(x).append("\" y2=\"").append(yFin)
                    .append("\" stroke=\"#e6e6e6\"/>");
            sb.append("<text x=\"").append(x).append("\" y=\"").append(yFin + 14)
                    .append("\" text-anchor=\"middle\" font-family=\"sans-serif\" font-size=\"9\">")
                    .append(DINERO.format(max * i / 4)).append("</text>");
        }

        // Barras
        for (int i = 0; i < etiquetas.size(); i++) {
            double valor = valores.get(i).doubleValue();
            double largo = areaAncho * valor / max;
            double y = margenSup + i * altoFila + 3;
            double altoBarra = altoFila - 6;

            sb.append("<text x=\"").append(margenIzq - 6).append("\" y=\"").append(y + altoBarra / 2 + 3)
                    .append("\" text-anchor=\"end\" font-family=\"sans-serif\" font-size=\"9\">")
                    .append(escapar(etiquetas.get(i))).append("</text>");

            sb.append("<rect x=\"").append(margenIzq).append("\" y=\"").append(y)
                    .append("\" width=\"").append(largo).append("\" height=\"").append(altoBarra)
                    .append("\" fill=\"").append(color).append("\"/>");

            sb.append("<text x=\"").append(margenIzq + largo + 4).append("\" y=\"").append(y + altoBarra / 2 + 3)
                    .append("\" font-family=\"sans-serif\" font-size=\"9\">")
                    .append(DINERO.format(valor)).append("</text>");
        }

        // Eje Y
        sb.append("<line x1=\"").append(margenIzq).append("\" y1=\"").append(margenSup)
                .append("\" x2=\"").append(margenIzq).append("\" y2=\"").append(yFin)
                .append("\" stroke=\"#333\"/>");

        return sb.append("</svg>").toString();
    }

    /** Redondea el máximo a un valor "bonito" para el eje (1, 2, 2.5, 5 x 10^n). */
    private double techo(double max) {
        double potencia = Math.pow(10, Math.floor(Math.log10(max)));
        double[] pasos = {1, 2, 2.5, 5, 10};
        for (double p : pasos) {
            if (max <= p * potencia) return p * potencia;
        }
        return 10 * potencia;
    }

    private String escapar(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }


}