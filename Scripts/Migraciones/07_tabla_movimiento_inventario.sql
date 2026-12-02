CREATE TABLE mydb.MovimientoInventario (
  id INT NOT NULL AUTO_INCREMENT,
  id_Productos INT NOT NULL,
  tipo VARCHAR(10) NOT NULL,
  cantidad INT NOT NULL,
  fecha DATETIME NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_Movimiento_Productos FOREIGN KEY (id_Productos)
    REFERENCES mydb.Productos(id_Productos)
) ENGINE=InnoDB;
