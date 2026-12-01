CREATE TABLE mydb.Compras (
  id INT NOT NULL AUTO_INCREMENT,
  id_proveedor INT NOT NULL,
  fecha DATETIME NULL,
  total FLOAT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_Compras_Proveedores FOREIGN KEY (id_proveedor)
    REFERENCES mydb.Proveedores(Id_proveedor)
) ENGINE=InnoDB;
