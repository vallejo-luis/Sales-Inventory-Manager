SET NAMES 'UTF8MB4';
DROP DATABASE IF EXISTS ElZorro;
CREATE DATABASE IF NOT EXISTS ElZorro DEFAULT CHARACTER SET UTF8MB4;
USE ElZorro;

-- Tabla de Usuarios
CREATE TABLE user (
        UserID INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        Username VARCHAR(50) UNIQUE NOT NULL,
        Password_Hash VARCHAR(255) NOT NULL,
        Full_Name VARCHAR(100) NOT NULL,
        Email VARCHAR(100) UNIQUE NOT NULL,
        ENABLED BOOLEAN NOT NULL DEFAULT TRUE
) DEFAULT CHARACTER SET UTF8MB4;

-- Tabla de Roles
CREATE TABLE role (
        RoleID INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        Role_Name VARCHAR(50) UNIQUE NOT NULL
) DEFAULT CHARACTER SET UTF8MB4;

-- Tabla de union entre User y Role
CREATE TABLE user_role (
        UserID INT NOT NULL,
        RoleID INT NOT NULL,
        PRIMARY KEY (UserID, RoleID),
        FOREIGN KEY (UserID) REFERENCES user(UserID),
        FOREIGN KEY (RoleID) REFERENCES role(RoleID)
) DEFAULT CHARACTER SET UTF8MB4;

-- Tabla de Clientes
CREATE TABLE client (
        ClientID INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        First_Name VARCHAR(100) NOT NULL,
        Last_Name VARCHAR(100) NOT NULL,
        Email VARCHAR(100) UNIQUE NOT NULL,
        Phone_Number VARCHAR(20) NULL
) DEFAULT CHARACTER SET UTF8MB4;

-- Tabla de Productos
CREATE Table product (
        ProductID INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        Name VARCHAR(50) NOT NULL,
        SKU VARCHAR(20) NOT NULL,
        Stock INT NOT NULL,
        Sale_Price FLOAT NOT NULL,
        Cost_Price FLOAT NOT NULL
) DEFAULT CHARACTER SET UTF8MB4;

-- Tabla de Proveedores
CREATE TABLE supplier (
        SupplierID INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        Name VARCHAR(150) NOT NULL,
        Contact_Person VARCHAR(100) NOT NULL,
        Email VARCHAR(100) UNIQUE NOT NULL,
        Phone_Number VARCHAR(20) NULL
) DEFAULT CHARACTER SET UTF8MB4;

-- Tabla de union entre Productos y Productos
CREATE TABLE product_supplier (
        ProductID INT NOT NULL,
        SupplierID INT NOT NULL,
        FOREIGN KEY (ProductID) REFERENCES product(ProductID),
        FOREIGN KEY (SupplierID) REFERENCES supplier(SupplierID),
        PRIMARY KEY (ProductID, SupplierID)
) DEFAULT CHARACTER SET UTF8MB4;

-- Tabla de Metodo de Pago
CREATE TABLE payment_method (
        Payment_MethodID INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        Name VARCHAR(50) NOT NULL
) DEFAULT CHARACTER SET UTF8MB4;

-- Tabla de Ventas
CREATE TABLE purchase (
        PurchaseID INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        UserID INT NOT NULL,
        ClientID INT NOT NULL,
        Payment_MethodID INT NOT NULL,
        Total_Amount FLOAT NOT NULL,
        FOREIGN KEY (UserID) REFERENCES user(UserID),
        FOREIGN KEY (ClientID) REFERENCES client(ClientID),
        FOREIGN KEY (Payment_MethodID) REFERENCES payment_method(Payment_MethodID)
) DEFAULT CHARACTER SET UTF8MB4;

-- Tabla de union entre las Ventas y los Podructos
CREATE TABLE purchase_item (
        Purchase_ItemID INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        PurchaseID INT NOT NULL,
        ProductID INT NOT NULL,
        Quantity INT NOT NULL,
        FOREIGN KEY (PurchaseID) REFERENCES purchase(PurchaseID),
        FOREIGN KEY (ProductID) REFERENCES product(ProductID)
) DEFAULT CHARACTER SET UTF8MB4;


-- Insertar los Roles y Metodos de Pago
INSERT INTO role (Role_Name) VALUES ('ROLE_ADMIN');
INSERT INTO role (Role_Name) VALUES ('ROLE_CAJERO');

INSERT INTO payment_method (Name) VALUES ('Efectivo');
INSERT INTO payment_method (Name) VALUES ('Tarjeta');
