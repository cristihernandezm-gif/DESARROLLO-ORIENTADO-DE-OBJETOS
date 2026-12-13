CREATE DATABASE IF NOT EXISTS distribuidorapansurbd;
USE distribuidorapansurbd;

CREATE TABLE IF NOT EXISTS clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre_comercial VARCHAR(100) NOT NULL,
    tipo_local ENUM('ALMACEN', 'RESTAURANTE', 'CAFETERIA') NOT NULL,
    telefono CHAR(9) NOT NULL
);

CREATE TABLE IF NOT EXISTS pedidos (
    id_pedido INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(8) NOT NULL UNIQUE,
    cantidad INT NOT NULL,
    prioridad ENUM('NORMAL', 'URGENTE') NOT NULL,
    estado ENUM('REGISTRADO', 'EN_PREPARACION', 'EN_REPARTO', 'ENTREGADO') NOT NULL DEFAULT 'REGISTRADO',
    tipo_pedido ENUM('HARINA', 'PAN', 'REPOSTERIA') NOT NULL,
    tipo_harina ENUM('BLANCA', 'INTEGRAL', 'FUERZA') NULL,
    peso_saco INT NULL,
    variedad_pan ENUM('MARRAQUETA', 'HALLULLA', 'MOLDE') NULL,
    formato_pan ENUM('FRESCO', 'PRECOCIDO') NULL,
    categoria_reposteria ENUM('TORTAS', 'PASTELES', 'FACTURAS') NULL,
    requiere_cadena_frio BOOLEAN NULL,
    id_cliente INT NOT NULL,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);


INSERT INTO clientes (rut, nombre_comercial, tipo_local, telefono) VALUES
('76123456-7', 'Almacén Don Pedro', 'ALMACEN', '987654321'),
('77987654-3', 'Café del Puerto', 'CAFETERIA', '912345678');

INSERT INTO pedidos (
    codigo, cantidad, prioridad, estado, tipo_pedido,
    tipo_harina, peso_saco, variedad_pan, formato_pan, categoria_reposteria, requiere_cadena_frio, id_cliente
) VALUES
('PED-0105', 5, 'URGENTE', 'REGISTRADO', 'HARINA', 'FUERZA', 25, NULL, NULL, NULL, NULL, 1),
('PED-4820', 20, 'NORMAL', 'EN_PREPARACION', 'PAN', NULL, NULL, 'MARRAQUETA', 'FRESCO', NULL, NULL, 1),
('PED-5100', 4, 'URGENTE', 'EN_REPARTO', 'REPOSTERIA', NULL, NULL, NULL, NULL, 'TORTAS', TRUE, 2);

SELECT * FROM pedidos;
SELECT * FROM clientes;
