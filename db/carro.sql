-- Tabla carro con datos de prueba (base datos_prueba, MySQL 8)
CREATE TABLE carro (
  id int NOT NULL AUTO_INCREMENT,
  marca varchar(50) NOT NULL,
  modelo varchar(50) NOT NULL,
  anio int NOT NULL,
  color varchar(30) NOT NULL,
  placa varchar(10) NOT NULL,
  precio decimal(12,2) NOT NULL,
  kilometraje int NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY placa (placa)
);

INSERT INTO carro (marca, modelo, anio, color, placa, precio, kilometraje) VALUES
  ('Toyota', 'Corolla', 2022, 'Blanco', 'ABC123', 95000000.00, 25000),
  ('Mazda', 'CX-5', 2023, 'Rojo', 'DEF456', 135000000.00, 12000),
  ('Chevrolet', 'Onix', 2021, 'Gris', 'GHI789', 62000000.00, 48000),
  ('Renault', 'Duster', 2020, 'Negro', 'JKL012', 58000000.00, 67000),
  ('Kia', 'Sportage', 2024, 'Azul', 'MNO345', 148000000.00, 3500);
