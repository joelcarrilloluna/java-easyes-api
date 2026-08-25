CREATE OR REPLACE FUNCTION obtener_balance_tenant(p_tenant_id INT, p_fecha_inicio DATE, p_fecha_final DATE)
RETURNS NUMERIC(12, 2) AS $$
DECLARE
    v_entradas NUMERIC(12, 2) := 0;
    v_salidas NUMERIC(12, 2) := 0;
BEGIN
    -- Sumar Ingresos
    SELECT COALESCE(SUM(monto), 0) INTO v_entradas
    FROM transacciones t
    JOIN categorias c ON t.categoria_id = c.id
    WHERE t.tenant_id = p_tenant_id 
      AND c.tipo = 'ENTRADA'
      AND t.fecha_transaccion BETWEEN p_fecha_inicio AND p_fecha_final;

    -- Sumar Egresos
    SELECT COALESCE(SUM(monto), 0) INTO v_salidas
    FROM transacciones t
    JOIN categorias c ON t.categoria_id = c.id
    WHERE t.tenant_id = p_tenant_id 
      AND c.tipo = 'SALIDA'
      AND t.fecha_transaccion BETWEEN p_fecha_inicio AND p_fecha_final;

    RETURN v_income - v_expense;
END;
$$ LANGUAGE plpgsql;