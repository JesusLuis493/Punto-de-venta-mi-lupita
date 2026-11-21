-- Crea tabla Usuarios para el módulo de Seguridad (MVP)
CREATE TABLE mydb.Usuarios (
  id INT NOT NULL AUTO_INCREMENT,
  username VARCHAR(45) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  rol VARCHAR(20) NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB;
