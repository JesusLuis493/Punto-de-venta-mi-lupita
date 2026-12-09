-- Scripts/Migraciones/09_procedimientos_trigger.sql

-- 1. Ventas agrupadas por día en un rango de fechas
DELIMITER $$
CREATE PROCEDURE sp_ventas_por_rango(IN fecha_inicio DATETIME, IN fecha_fin DATETIME)
BEGIN
    SELECT DATE(Fecha)      AS dia,
           COUNT(*)         AS num_ventas,
           SUM(Total)       AS total_dia
    FROM Ventas
    WHERE Fecha BETWEEN fecha_inicio AND fecha_fin
    GROUP BY DATE(Fecha)
    ORDER BY dia;
END$$
DELIMITER ;

-- 2. Top N productos más vendidos
-- (usa SQL dinámico porque LIMIT no acepta de forma confiable
--  un parámetro de procedimiento directo en MySQL)
DELIMITER $$
CREATE PROCEDURE sp_top_productos_vendidos(IN limite INT)
BEGIN
    SET @limite = limite;
    SET @sql = CONCAT(
        'SELECT p.id_Productos, p.Nombre, SUM(dv.Cantidad) AS cantidad_vendida ',
        'FROM Detalles_venta dv ',
        'INNER JOIN Productos p ON p.id_Productos = dv.id_Productos ',
        'GROUP BY p.id_Productos, p.Nombre ',
        'ORDER BY cantidad_vendida DESC ',
        'LIMIT ', @limite
    );
    PREPARE stmt FROM @sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
END$$
DELIMITER ;

-- 3. Productos con stock igual o por debajo de su mínimo
DELIMITER $$
CREATE PROCEDURE sp_productos_stock_bajo()
BEGIN
    SELECT id_Productos, Nombre, Stock, stock_minimo
    FROM Productos
    WHERE stock_minimo IS NOT NULL
      AND Stock <= stock_minimo;
END$$
DELIMITER ;

-- 4. Trigger de integridad: ningún UPDATE puede dejar Stock negativo
DELIMITER $$
CREATE TRIGGER trg_valida_stock_no_negativo
BEFORE UPDATE ON Productos
FOR EACH ROW
BEGIN
    IF NEW.Stock < 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Stock no puede quedar negativo';
    END IF;
END$$
DELIMITER ;