package com.easyes.easyes_api.reportes.service;

import com.easyes.easyes_api.categorias.model.GrupoReporte;
import com.easyes.easyes_api.categorias.model.TipoTransaccion;
import com.easyes.easyes_api.comprobantes.dto.ComprobanteReporteDTO;
import com.easyes.easyes_api.comprobantes.model.Comprobante;
import com.easyes.easyes_api.comprobantes.repository.ComprobanteRepository;
import com.easyes.easyes_api.reportes.dto.*;
import com.easyes.easyes_api.transacciones.dto.ResumenMensualDTO;
import com.easyes.easyes_api.transacciones.model.Transaccion;
import com.easyes.easyes_api.transacciones.repository.TransaccionRepository;
import com.easyes.easyes_api.transacciones.service.ResumenMensualService;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final TransaccionRepository transaccionRepository;
    private final ResumenMensualService resumenMensualService;
    private final GraficaSvgService graficaSvgService;
    private final ComprobanteRepository comprobanteRepository;

    private static final Locale ES = Locale.forLanguageTag("es-MX");

    @Transactional(readOnly = true)
    public ReporteDTO generar(Integer tenantId, YearMonth desde, YearMonth hasta) {

        //Totales y saldos encadenados
        List<ResumenMensualDTO> resumenes = resumenMensualService.calcular(tenantId, desde, hasta);

        //Una cosa consulta con todos los movimientos del rango seleccionado
        List<MovimientoReporteProjection> movimientos = transaccionRepository
                .findMovimientosParaReporte(tenantId, desde.atDay(1), hasta.atEndOfMonth());

        Set<Long> idsEgresos= movimientos.stream()
                .filter(m->m.getTipo() == TipoTransaccion.EGRESO)
                .map(MovimientoReporteProjection::getId)
                .collect(Collectors.toSet());

        Map<Long, List<Comprobante>> comprobantesPorTransaccion = idsEgresos.isEmpty()
                ? Map.of()
                : comprobanteRepository.findByTransaccionIdIn(idsEgresos).stream()
                .collect(Collectors.groupingBy(Comprobante::getTransaccionId));

        //Agrupar por mes
        Map<YearMonth, List<MovimientoReporteProjection>> porMes = movimientos.stream()
                .collect(Collectors.groupingBy(m->YearMonth.from(m.getFecha())));

        List<ReporteMesDTO> meses = resumenes.stream()
                .map(r->armarMes(r, porMes.getOrDefault(
                        YearMonth.of(r.anio(), r.mes()), List.of()), comprobantesPorTransaccion))
                .toList();


        //Totales del periodo
        ResumenMensualDTO primero = resumenes.get(0);
        ResumenMensualDTO ultimo = resumenes.get(resumenes.size() - 1);
        BigDecimal ingresos = suma(resumenes.stream().map(ResumenMensualDTO::totalIngresos));
        BigDecimal egresos = suma(resumenes.stream().map(ResumenMensualDTO::totalEgresos));

        List<LineaDirectivaDTO> directivasPeriodo = movimientos.stream()
                .filter(m -> m.getTipo() == TipoTransaccion.INGRESO
                        && m.getGrupoReporte() == GrupoReporte.OFRENDA_DIRECTIVA)
                .collect(Collectors.groupingBy(MovimientoReporteProjection::getCategoriaNombre,
                        Collectors.reducing(BigDecimal.ZERO,
                                MovimientoReporteProjection::getMonto, BigDecimal::add)))
                .entrySet().stream()
                .map(e -> new LineaDirectivaDTO(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(LineaDirectivaDTO::monto).reversed())
                .toList();

        List<String> etiquetas = meses.stream()
                .map(m -> capitalizar(m.nombreMes())).toList();

        Map<String, String> graficas = new LinkedHashMap<>();

        graficas.put("ingresosGastos", graficaSvgService.barras(
                "Ingresos y gastos por mes", etiquetas, List.of(
                        new GraficaSvgService.Serie("Entradas", "#4472c4",
                                meses.stream().map(ReporteMesDTO::totalIngresos).toList()),
                        new GraficaSvgService.Serie("Salidas", "#ed7d31",
                                meses.stream().map(ReporteMesDTO::totalEgresos).toList()))));

        graficas.put("ofrendasGenerales", graficaSvgService.barras(
                "Ingresos por ofrendas generales", etiquetas, List.of(
                        new GraficaSvgService.Serie("Ofrendas", "#4472c4",
                                meses.stream().map(ReporteMesDTO::totalOfrendasGenerales).toList()))));

        graficas.put("gastosMes", graficaSvgService.barras(
                "Comportamiento de gastos", etiquetas, List.of(
                        new GraficaSvgService.Serie("Gastos", "#ed7d31",
                                meses.stream().map(ReporteMesDTO::totalEgresos).toList()))));

        graficas.put("directivas", graficaSvgService.barras(
                "Ingresos por directivas",
                directivasPeriodo.stream().map(d -> limpiar(d.concepto())).toList(),
                List.of(new GraficaSvgService.Serie("Directivas", "#4472c4",
                        directivasPeriodo.stream().map(LineaDirectivaDTO::monto).toList()))));

        List<GastoCategoriaDTO> gastos = gastosPorCategoria(movimientos, egresos);

        graficas.put("gastosCategoria", graficaSvgService.barrasHorizontales(
                "Gastos por categoria",
                gastos.stream().map(GastoCategoriaDTO::categoria).toList(),
                gastos.stream().map(GastoCategoriaDTO::monto).toList(),
                "#4472c4"));


        return new ReporteDTO(tenantId, desde, hasta, meses,
                primero.saldoAnterior(), ingresos, egresos, ultimo.totalEnCaja(),
                gastosPorCategoria(movimientos, egresos),  directivasPeriodo, graficas);
    }
    private String capitalizar(String s) {
        return s.charAt(0) + s.substring(1).toLowerCase(ES);
    }

    // "OFRENDA DAMAS" -> "Damas"
    private String limpiar(String s) {
        return capitalizar(s.replace("OFRENDA ", "").trim());
    }

    private ReporteMesDTO armarMes(ResumenMensualDTO r, List<MovimientoReporteProjection> movs, Map<Long, List<Comprobante>> comprobantesPorTransaccion) {

        List<LineaIngresoDTO> generales = lineasIngreso(movs, GrupoReporte.OFRENDA_GENERAL);
        List<LineaIngresoDTO> misc = lineasIngreso(movs, GrupoReporte.MISCELANEA);

        //Directivas: se suman por categoria dentro del mes (sin fecha por ahora)
        Map<String, BigDecimal> directivasMap = movs.stream()
                .filter(m->m.getTipo() == TipoTransaccion.INGRESO
                && m.getGrupoReporte() == GrupoReporte.OFRENDA_DIRECTIVA)
                .collect(Collectors.groupingBy(MovimientoReporteProjection::getCategoriaNombre,
                        LinkedHashMap::new,
                        Collectors.reducing(BigDecimal.ZERO,
                                MovimientoReporteProjection::getMonto, BigDecimal::add)));
        List<LineaDirectivaDTO> directivas = directivasMap.entrySet().stream()
                .map(e-> new LineaDirectivaDTO(e.getKey(), e.getValue()))
                .toList();
        List<LineaEgresoDTO> salidas = movs.stream()
                .filter(m-> m.getTipo() == TipoTransaccion.EGRESO)
                .map(m-> new LineaEgresoDTO(m.getFecha(), m.getDescripcion(),
                        m.getMonto(), m.getBeneficiarioNombre(), nombrarComprobantes(m, comprobantesPorTransaccion.getOrDefault(m.getId(), List.of()))))
                .toList();

        String nombreMes = YearMonth.of(r.anio(), r.mes())
                .getMonth().getDisplayName(TextStyle.FULL, ES).toUpperCase(ES);

        return new ReporteMesDTO(r.anio(), r.mes(), nombreMes, r.saldoAnterior(),
                generales, totalLineas(generales),
                directivas, suma(directivas.stream().map(LineaDirectivaDTO::monto)),
                misc, totalLineas(misc),
                salidas, r.totalIngresos(), r.totalEgresos(), r.totalEnCaja());
    }

    private List<ComprobanteReporteDTO> nombrarComprobantes(MovimientoReporteProjection m,
                                                            List<Comprobante> comprobantes) {
        String base = NombreArchivoUtil.base(m.getFecha(), m.getBeneficiarioNombre(), m.getMonto());
        boolean varios = comprobantes.size() > 1;

        List<ComprobanteReporteDTO> resultado = new ArrayList<>();
        for (int i = 0; i < comprobantes.size(); i++){
            Comprobante c  = comprobantes.get(i);
            String sufijo = varios ? "_" + (i + 1) : "";
            String nombre = base + sufijo + NombreArchivoUtil.extension(c.getNombreOriginal());
            resultado.add(new ComprobanteReporteDTO(c.getId(), nombre, c.getUrl(), "comprobantes/" + nombre));
        }
        return resultado;
    }

    private List<LineaIngresoDTO> lineasIngreso(List<MovimientoReporteProjection> movs, GrupoReporte grupo) {
        return movs.stream()
                .filter(m->m.getTipo() == TipoTransaccion.INGRESO && m.getGrupoReporte() == grupo)
                .map(m -> new LineaIngresoDTO(m.getFecha(), m.getDescripcion(), m.getMonto()))
                .toList();
    }

    private List<GastoCategoriaDTO> gastosPorCategoria(List<MovimientoReporteProjection> movs, BigDecimal totalEgresos) {
        return movs.stream()
                .filter(m->m.getTipo() == TipoTransaccion.EGRESO)
                .collect(Collectors.groupingBy(MovimientoReporteProjection::getCategoriaNombre,
                        Collectors.reducing(BigDecimal.ZERO,
                                MovimientoReporteProjection::getMonto, BigDecimal::add)))
                .entrySet().stream()
                .map(e-> new GastoCategoriaDTO(e.getKey(), e.getValue(),
                        porcentaje(e.getValue(), totalEgresos)))
                .sorted(Comparator.comparing(GastoCategoriaDTO::monto).reversed())
                .toList();
    }

    private BigDecimal porcentaje(BigDecimal parte,BigDecimal total) {
        if (total.signum() == 0) return BigDecimal.ZERO;
        return parte.multiply(BigDecimal.valueOf(100))
                .divide(total, 1, RoundingMode.HALF_UP);
    }

    private BigDecimal totalLineas(List<LineaIngresoDTO> l) {
        return suma(l.stream().map(LineaIngresoDTO::monto));
    }

    private BigDecimal suma(Stream<BigDecimal> valores) {
        return valores.reduce(BigDecimal.ZERO, BigDecimal::add);
    }


}
