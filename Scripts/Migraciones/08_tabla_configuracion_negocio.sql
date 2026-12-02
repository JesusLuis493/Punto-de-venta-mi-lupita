CREATE TABLE mydb.ConfiguracionNegocio (
  id INT NOT NULL,
  nombreNegocio VARCHAR(100) NULL,
  impuestoPorcentaje FLOAT NULL DEFAULT 16,
  PRIMARY KEY (id)
) ENGINE=InnoDB;
