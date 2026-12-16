/* ============================================================
   Sistema de Ventas POO - ISIL
   Script de base de datos para Microsoft SQL Server (SSMS)
   Ejecutar completo en SQL Server Management Studio.
   ATENCION: borra y vuelve a crear las tablas (reinicia los datos).
   ============================================================ */
IF DB_ID('VentasISIL') IS NULL
    CREATE DATABASE VentasISIL;
GO

USE VentasISIL;
GO

IF OBJECT_ID('DetalleVenta') IS NOT NULL DROP TABLE DetalleVenta;
IF OBJECT_ID('Venta')        IS NOT NULL DROP TABLE Venta;
IF OBJECT_ID('Producto')     IS NOT NULL DROP TABLE Producto;
IF OBJECT_ID('Cliente')      IS NOT NULL DROP TABLE Cliente;
GO

CREATE TABLE Cliente (
    id       INT IDENTITY(1,1) PRIMARY KEY,
    dni      CHAR(8)       NOT NULL UNIQUE,
    nombre   NVARCHAR(100)  NOT NULL,
    email    NVARCHAR(100)  NOT NULL
);

CREATE TABLE Producto (
    id               INT IDENTITY(1,1) PRIMARY KEY,
    nombre           NVARCHAR(100)  NOT NULL,
    precio           DECIMAL(10,2) NOT NULL CHECK (precio > 0),
    stock            INT           NOT NULL CHECK (stock >= 0),
    tipo             VARCHAR(10)   NOT NULL CHECK (tipo IN ('NORMAL','PERECIBLE')),
    fechaVencimiento DATE          NULL,
    CONSTRAINT CK_Producto_Vencimiento
        CHECK (tipo = 'NORMAL' OR fechaVencimiento IS NOT NULL)
);

CREATE TABLE Venta (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    idCliente  INT           NOT NULL REFERENCES Cliente(id),
    fecha      DATE          NOT NULL,
    subtotal   DECIMAL(10,2) NOT NULL,
    igv        DECIMAL(10,2) NOT NULL,
    total      DECIMAL(10,2) NOT NULL
);

CREATE TABLE DetalleVenta (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    idVenta     INT           NOT NULL REFERENCES Venta(id),
    idProducto  INT           NOT NULL REFERENCES Producto(id),
    cantidad    INT           NOT NULL CHECK (cantidad > 0),
    precioUnit  DECIMAL(10,2) NOT NULL,
    subtotal    DECIMAL(10,2) NOT NULL
);
GO

/* Datos de ejemplo */
INSERT INTO Cliente (dni, nombre, email) VALUES
 ('12345678', 'Ana Torres',  'ana.torres@correo.com'),
 ('87654321', 'Luis Rojas',  'luis.rojas@correo.com');

INSERT INTO Producto (nombre, precio, stock, tipo, fechaVencimiento) VALUES
 ('Arroz integral 1kg', 6.50, 50, 'NORMAL',    NULL),
 ('Aceite de oliva 500ml', 28.90, 20, 'NORMAL', NULL),
 ('Leche deslactosada 1L', 5.20, 40, 'PERECIBLE', DATEADD(DAY, 5,  CAST(GETDATE() AS DATE))),
 ('Yogurt natural 1L',     7.80, 30, 'PERECIBLE', DATEADD(DAY, 20, CAST(GETDATE() AS DATE)));
GO
