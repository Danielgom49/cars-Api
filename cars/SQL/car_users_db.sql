-- Crear base de datos
CREATE DATABASE car_users_db;
GO

-- Usar la base de datos
USE car_users_db;
GO

-- Crear tabla de usuarios
CREATE TABLE users (
    id INT PRIMARY KEY IDENTITY(1,1),
    user_type INT DEFAULT 2, --
    username VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(MAX) NOT NULL,
    state INT DEFAULT 0 -- 0: activo, 1: borrado
);
GO

-- Crear tabla de carros
CREATE TABLE cars (
    id INT PRIMARY KEY IDENTITY(1,1),
    brand VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    plate VARCHAR(50) NOT NULL,
    year INT,
    color VARCHAR(50),
    user_id INT,
    state INT DEFAULT 0, -- 0: activo, 1: borrado
    FOREIGN KEY (user_id) REFERENCES users(id)
);
GO

-- Insertar usuarios
-- password = 123456789
INSERT INTO users (user_type, username, email, password) VALUES 
(1, 'danielg', 'danielg@example.com', '$2a$10$ybCFziPyjEvY3DV54H.L7u51CNL60Pel1hfrmUXb4Qm27CBMF09Xy');
GO

-- Insertar carros
INSERT INTO cars (brand, model, plate, year, color, user_id) VALUES
('Chevrolet', 'Spark', '000ABC', 2019, 'Negro', 1);
GO
