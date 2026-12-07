package com.easyes.easyes_api.transacciones.service;

import com.easyes.easyes_api.categorias.model.TipoTransaccion;
import com.easyes.easyes_api.exception.BadRequestException;
import com.easyes.easyes_api.exception.BusinessExcepction;
import com.easyes.easyes_api.saldoinicial.model.SaldoInicial;
import com.easyes.easyes_api.saldoinicial.repository.SaldoInicialRepository;
import com.easyes.easyes_api.transacciones.dto.ResumenMensualDTO;
import com.easyes.easyes_api.transacciones.repository.TransaccionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor

public class ResumenMensualService {

    private static final int MAX_MESES = 12;

    private final TransaccionRepository transaccionRepository;
    private final SaldoInicialRepository saldoInicialRepository;

    @Transactional(readOnly = true)
    public List<ResumenMensualDTO> calcular(Integer tenantId, YearMonth desde, YearMonth hasta) {

        if(hasta.isBefore(desde)) {
            throw new BadRequestException("El mes final no puede ser anterior al mes inicial");
        }

        if(desde.until(hasta, ChronoUnit.MONTHS) + 1 > MAX_MESES) {
            throw new BadRequestException("El rango máximo es de " + MAX_MESES + " meses");
        }

        //El saldo anterior solo se calcula con la fórmula completa para el primer mes
        BigDecimal saldoAnterior = calcularSaldoAnterior(tenantId, desde.atDay(1));

        List<ResumenMensualDTO> resultado = new ArrayList<>();

        for(YearMonth mes = desde; !mes.isAfter(hasta); mes = mes.plusMonths(1)) {
            LocalDate inicio = mes.atDay(1);
            LocalDate fin = mes.atEndOfMonth();

            BigDecimal ingresos = transaccionRepository
                    .sumarPorTipo(tenantId, TipoTransaccion.INGRESO, inicio, fin);
            BigDecimal egresos = transaccionRepository
                    .sumarPorTipo(tenantId, TipoTransaccion.EGRESO, inicio, fin);

            BigDecimal enCaja = saldoAnterior.add(ingresos).subtract(egresos);

            resultado.add(new ResumenMensualDTO(
                    mes.getYear(), mes.getMonthValue(),
                    saldoAnterior, ingresos, egresos, enCaja));

            //Encadenado: el total en caja de este mes más el saldo anterior del siguiente mes
            saldoAnterior = enCaja;
        }

        return resultado;
    }

    private BigDecimal calcularSaldoAnterior(Integer tenantId, LocalDate inicioMes) {
        SaldoInicial base = saldoInicialRepository
                .findFirstByTenantIdAndFechaCorteLessThanEqualOrderByFechaCorteDesc(tenantId, inicioMes)
                .orElseThrow(() -> new BusinessExcepction("No hay un saldo inicial registrado en o antes de: " + inicioMes + ". No se puede calcular el reporte."));

        LocalDate diaAnterior = inicioMes.minusDays(1);

        //Si el mes pedido es justo el de la fecha de corte, no hay movimientos previos
        if (diaAnterior.isBefore(base.getFechaCorte())) {
            return base.getMonto();
        }

        BigDecimal ingresos = transaccionRepository
                .sumarPorTipo(tenantId, TipoTransaccion.INGRESO, base.getFechaCorte(), diaAnterior);
        BigDecimal egresos = transaccionRepository
                .sumarPorTipo(tenantId, TipoTransaccion.EGRESO, base.getFechaCorte(), diaAnterior);

        return base.getMonto().add(ingresos).subtract(egresos);
    }

}
