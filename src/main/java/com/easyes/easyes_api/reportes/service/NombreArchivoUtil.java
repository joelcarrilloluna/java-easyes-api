package com.easyes.easyes_api.reportes.service;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;

public final class NombreArchivoUtil {

    private NombreArchivoUtil() {}

    /** "TONY'S Papelería" -> "TONYS_Papeleria" */
    public static String limpiar(String texto) {
        if (texto == null || texto.isBlank()) return "SIN_PROVEEDOR";

        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");               // quita acentos y diéresis

        String limpio = sinAcentos
                .replaceAll("[^A-Za-z0-9]+", "_")        // todo lo raro -> _
                .replaceAll("^_+|_+$", "");              // sin _ al inicio/fin

        if (limpio.isEmpty()) return "SIN_PROVEEDOR";
        return limpio.length() > 40 ? limpio.substring(0, 40) : limpio;
    }

    /** 2026-04-01_TONYS_139.50 (sin extensión ni sufijo) */
    public static String base(LocalDate fecha, String proveedor, BigDecimal monto) {
        return fecha + "_" + limpiar(proveedor) + "_" + monto.setScale(2).toPlainString();
    }

    /** Extensión segura a partir del nombre original: ".pdf", ".jpg"... */
    public static String extension(String nombreOriginal) {
        if (nombreOriginal == null || !nombreOriginal.contains(".")) return "";
        String ext = nombreOriginal.substring(nombreOriginal.lastIndexOf('.')).toLowerCase();
        return ext.matches("\\.[a-z0-9]{1,5}") ? ext : "";
    }
}