CREATE DATABASE parkcontrol_db;
USE parkcontrol_db;

CREATE TABLE cliente (
    rut VARCHAR(12) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL
);

CREATE TABLE vehiculo (
    id_vehiculo VARCHAR(10) PRIMARY KEY,
    patente VARCHAR(10) NOT NULL UNIQUE,
    estado VARCHAR(20) NOT NULL,
    rut_cliente VARCHAR(12) NOT NULL,
    num_puertas INT,
    combustible VARCHAR(20),
    es_automatico BOOLEAN,
    es_electrico BOOLEAN,
    capacidad_carga DOUBLE,
    es_4x4 BOOLEAN,
    FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
);