CREATE DATABASE IF NOT EXISTS calculadora_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE calculadora_db;

-- 1. Usuarios (1:1 con Registros_Usuarios y Recuperacion_Contraseña; 1:N con Operaciones)
CREATE TABLE IF NOT EXISTS Usuarios (
    Id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    Nombre VARCHAR(100) NOT NULL,
    Email VARCHAR(150) UNIQUE NOT NULL,
    Contraseña VARCHAR(255) NOT NULL
);

-- 2. Registros_Usuarios (Relación 1:1 con Usuarios)
CREATE TABLE IF NOT EXISTS Registros_Usuarios (
    id_registro INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT UNIQUE NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado_cuenta VARCHAR(50) NOT NULL DEFAULT 'Activo',
    token_activado VARCHAR(255) UNIQUE NOT NULL,
    CONSTRAINT fk_registro_usuario FOREIGN KEY (id_usuario)
        REFERENCES Usuarios(Id_usuario) ON DELETE CASCADE ON UPDATE CASCADE
);

-- 3. Recuperacion_Contraseña (Relación 1:1 con Usuarios)
CREATE TABLE IF NOT EXISTS Recuperacion_Contraseña (
    Id_recuperacion INT AUTO_INCREMENT PRIMARY KEY,
    Usuario_id INT UNIQUE NOT NULL,
    Token VARCHAR(255) UNIQUE NOT NULL,
    Expiracion TIMESTAMP NOT NULL,
    usado BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_recuperacion_usuario FOREIGN KEY (Usuario_id)
        REFERENCES Usuarios(Id_usuario) ON DELETE CASCADE ON UPDATE CASCADE
);

-- 4. Catalogo_funciones (Relación 1:N con Operaciones)
CREATE TABLE IF NOT EXISTS Catalogo_funciones (
    id_funcion INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    sintaxis VARCHAR(150) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    Tipo_operacion VARCHAR(50) NOT NULL
);

-- 5. Operaciones (Relación 1:N con Usuarios y Catalogo_funciones; 1:1 con Graficos_generados)
CREATE TABLE IF NOT EXISTS Operaciones (
    id_operaciones INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_funcion INT NOT NULL,
    operando_a DOUBLE NULL,
    operando_b DOUBLE NULL,
    resultado DOUBLE NULL,
    estado_error VARCHAR(100) NULL,
    fecha_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_operacion_usuario FOREIGN KEY (id_usuario)
        REFERENCES Usuarios(Id_usuario) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_operacion_funcion FOREIGN KEY (id_funcion)
        REFERENCES Catalogo_funciones(id_funcion) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_estado_error_division CHECK (
        estado_error IS NULL OR estado_error IN (
            'OK',
            'ERROR_DIV_0',
            'ERROR_DOMINIO',
            'ERROR_JAVA',
            'ERROR_FORMATO',
            'ERROR_PYTHON',
            'Operacion Fallida'
        )
    )
);

-- 6. Graficos_generados (Relación 1:1 con Operaciones)
CREATE TABLE IF NOT EXISTS Graficos_generados (
    id_graficos INT AUTO_INCREMENT PRIMARY KEY,
    id_operacion INT UNIQUE NOT NULL,
    ruta_archivo VARCHAR(255) UNIQUE NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_grafico_operacion FOREIGN KEY (id_operacion)
        REFERENCES Operaciones(id_operaciones) ON DELETE CASCADE ON UPDATE CASCADE
);

-- Datos iniciales del catálogo de funciones
INSERT INTO Catalogo_funciones (nombre, sintaxis, descripcion, Tipo_operacion) VALUES
('suma', 'sumar(a, b)', 'Suma dos números reales (a + b)', 'Basica'),
('resta', 'restar(a, b)', 'Resta el segundo número al primero (a - b)', 'Basica'),
('multiplicacion', 'multiplicar(a, b)', 'Multiplica dos números reales (a * b)', 'Basica'),
('division', 'dividir(a, b)', 'Divide a entre b (valida divisor distinto de cero)', 'Basica'),
('seno', 'seno(a)', 'Calcula el seno de un ángulo en radianes usando Python math.sin', 'Trigonometrica'),
('coseno', 'coseno(a)', 'Calcula el coseno de un ángulo en radianes usando Python math.cos', 'Trigonometrica'),
('tangente', 'tangente(a)', 'Calcula la tangente en radianes usando Python math.tan y valida asíntotas', 'Trigonometrica'),
('graficar', 'graficar(exp, min, max)', 'Grafica una expresión matemática en [min, max] con matplotlib', 'Trigonometrica'),
('graficar_puntos', 'graficar_puntos(json_o_pares)', 'Grafica una serie de al menos 2 puntos (X, Y) con matplotlib', 'Grafico')
ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion);
