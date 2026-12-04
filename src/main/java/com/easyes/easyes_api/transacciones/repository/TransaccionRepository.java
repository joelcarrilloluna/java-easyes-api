package com.easyes.easyes_api.transacciones.repository;

import com.easyes.easyes_api.categorias.model.TipoTransaccion;
import com.easyes.easyes_api.reportes.dto.MovimientoReporteProjection;
import com.easyes.easyes_api.transacciones.dto.ResumenFinancieroProjection;
import com.easyes.easyes_api.transacciones.dto.TransaccionProjection;
import com.easyes.easyes_api.transacciones.model.Transaccion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransaccionRepository extends JpaRepository <Transaccion, Long>{

    // Spring Data JPA genera automáticamente los métodos básicos (save, findById, delete, etc.)

    //Buscar transacciones por id de empresa
    List<Transaccion> findByTenantId(Integer tenantId);

    Page<Transaccion> findByTenantId(Integer tenantId, Pageable pageable);

    boolean existsByCategoriaId(Integer categoriaId);

    Optional<Transaccion> findByIdAndTenantId(Long id, Integer tenantId);

    boolean existsByBeneficiarioId(Long beneficiarioId);


    @Query(value = """
           SELECT
                t.id AS id,
                t.tenantId AS tenantId,
                t.categoriaId AS categoriaId,
                c.nombre AS categoriaNombre,
                c.tipoTransaccion AS categoriaTipo,
                t.metodoPagoId AS metodoPagoId,
                mp.nombre AS metodoPagoNombre,
                t.monto AS monto,
                t.fechaTransaccion AS fechaTransaccion,
                t.descripcion AS descripcion,
                b.id AS beneficiarioId,
                b.nombre AS nombreBeneficiario
           FROM Transaccion t
           JOIN Categoria c ON c.id = t.categoriaId
           JOIN MetodoPago mp ON mp.id = t.metodoPagoId
           LEFT JOIN Beneficiario b ON b.id = t.beneficiarioId
           WHERE t.tenantId = :tenantId
                   AND (cast(:desde as date) IS NULL OR t.fechaTransaccion >= :desde)
                   AND (cast(:hasta as date) IS NULL OR t.fechaTransaccion <= :hasta)
        """,
        countQuery = """
        SELECT COUNT(t)
        FROM Transaccion t
        WHERE t.tenantId =:tenantId
            AND (cast(:desde as date) IS NULL OR t.fechaTransaccion >= :desde)
            AND (cast(:desde as date) IS NULL OR t.fechaTransaccion <= :hasta)
                """)
    Page<TransaccionProjection> findByTenantIdWithDetails(@Param("tenantId") Integer tenantId,
                                                          @Param("desde") LocalDate desde,
                                                          @Param("hasta") LocalDate hasta,
                                                          Pageable pageable);


    @Query("""
            SELECT
                t.id AS id,
                t.tenantId AS tenantId,
                t.categoriaId AS categoriaId,
                c.nombre AS categoriaNombre,
                c.tipoTransaccion AS categoriaTipo,
                t.metodoPagoId AS metodoPagoId,
                mp.nombre AS metodoPagoNombre,
                t.monto AS monto,
                t.fechaTransaccion AS fechaTransaccion,
                t.descripcion AS descripcion,
                b.nombre AS nombreBeneficiario,
                b.id AS beneficiarioId
            FROM Transaccion t
            LEFT JOIN Categoria c ON c.id = t.categoriaId
            LEFT JOIN MetodoPago mp ON mp.id = t.metodoPagoId
            LEFT JOIN Beneficiario b ON b.id = t.beneficiarioId
            WHERE t.id = :id
            """)
    Optional<TransaccionProjection> findByIdwithDetails(@Param("id") Long id);

    @Query(value = "SELECT obtener_balance_tenant(:tenantId, :fechaInicial, :fechaFinal)", nativeQuery = true)
    BigDecimal obtenerBalanceTenant(
            @Param("tenantId") Integer tenantId,
            @Param("fechaInicial") LocalDate fechaInicial,
            @Param("fechaFinal") LocalDate fechaFinal
    );

    @Query(value = """
            SELECT 
            (obtener_resumen_financiero(:tenantId, :fechaInicial, :fechaFinal)).total_ingresos AS totalIngresos,
            (obtener_resumen_financiero(:tenantId, :fechaInicial, :fechaFinal)).total_egresos AS totalEgresos,
            (obtener_resumen_financiero(:tenantId, :fechaInicial, :fechaFinal)).balance AS balance
""", nativeQuery = true)
    ResumenFinancieroProjection obtenerResumenFinanciero(
            @Param("tenantId") Integer tenantId,
            @Param("fechaInicial") LocalDate fechaInicial,
            @Param("fechaFinal") LocalDate fechaFinal
    );

    @Query("""
            SELECT COALESCE(SUM(t.monto), 0)
            From Transaccion t
            JOIN Categoria c ON c.id = t.categoriaId
            WHERE t.tenantId = :tenantId
            AND c.tipoTransaccion = :tipo
            AND t.fechaTransaccion BETWEEN :desde AND :hasta
            """)
    BigDecimal sumarPorTipo(
            @Param("tenantId") Integer tenantId,
            @Param("tipo")TipoTransaccion tipo,
            @Param("desde") LocalDate desde,
            @Param("hasta") LocalDate hasta
            );

    @Query("""
            SELECT
            t.id AS id,
            t.fechaTransaccion AS fecha,
            t.descripcion AS descripcion,
            t.monto AS monto,
            c.nombre AS categoriaNombre,
            c.tipoTransaccion AS tipo,
            c.grupoReporte AS grupoReporte,
            b.nombre AS beneficiarioNombre
            FROM Transaccion t
            JOIN Categoria c ON c.id = t.categoriaId
            LEFT JOIN Beneficiario b ON b.id = t.beneficiarioId
            WHERE t.tenantId =:tenantId
            AND t.fechaTransaccion BETWEEN :desde AND :hasta
            ORDER BY t.fechaTransaccion ASC, t.id ASC
            """)
    List<MovimientoReporteProjection> findMovimientosParaReporte(
            @Param("tenantId") Integer tenantId,
            @Param("desde") LocalDate desde,
            @Param("hasta") LocalDate hasta);

}
