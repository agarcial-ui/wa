CREATE TABLE IF NOT EXISTS menu (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    precio REAL NOT NULL,
    categoria TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS pedidos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    mesa INTEGER NOT NULL,
    tipo_pedido TEXT NOT NULL,
    estado TEXT NOT NULL,
    total REAL NOT NULL
);

INSERT INTO menu (nombre, precio, categoria) VALUES ('Lomo Saltado', 25.50, 'Plato Fuerte');
INSERT INTO menu (nombre, precio, categoria) VALUES ('Ceviche', 30.00, 'Plato Fuerte');
INSERT INTO menu (nombre, precio, categoria) VALUES ('Chicha Morada', 5.00, 'Bebida');