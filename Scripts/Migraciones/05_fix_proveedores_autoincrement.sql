CREATE TABLE IF NOT EXISTS mydb.Proveedores (
  Id_proveedor INT NOT NULL AUTO_INCREMENT,
  Nombre VARCHAR(45) NULL,
  Direccion VARCHAR(45) NULL,
  Telefono VARCHAR(45) NULL,
  PRIMARY KEY (Id_proveedor)
) ENGINE=InnoDB;

ALTER TABLE mydb.Proveedores
  MODIFY Id_proveedor INT NOT NULL AUTO_INCREMENT;