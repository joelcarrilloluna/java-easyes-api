CREATE OR REPLACE VIEW vista_detalle_transacciones AS
SELECT 
    t.id AS transaction_id,
    t.tenant_id,
    tn.nombre AS nombre_tenant,
    c.nombre AS nombre_categoria,
    c.tipo AS tipo_transaccion,
    pm.nombre AS metodo_pago,
    t.monto,
    t.created_at,
    t.descripcion
FROM transacciones t
JOIN tenants tn ON t.tenant_id = tn.id
JOIN categorias c ON t.categoria_id = c.id
JOIN metodos_pago pm ON t.metodo_pago_id = pm.id;