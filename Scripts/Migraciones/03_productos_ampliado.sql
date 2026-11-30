ALTER TABLE mydb.Productos
  ADD COLUMN categoria VARCHAR(45) NULL,
  ADD COLUMN codigo_barras VARCHAR(45) NULL,
  ADD COLUMN stock_minimo INT NULL DEFAULT 5;
