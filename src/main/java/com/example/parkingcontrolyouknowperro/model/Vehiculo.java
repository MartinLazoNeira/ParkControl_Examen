package com.example.parkingcontrolyouknowperro.model;

public abstract class Vehiculo {
    private String idVehiculo;
    private String patente;
    private String estado;
    private Cliente cliente;

    public Vehiculo(String idVehiculo, String patente, Cliente cliente) {
        this.idVehiculo = idVehiculo;
        this.patente = patente;
        this.cliente = cliente;
        this.estado = "Estacionado";
    }

    public abstract double calcularCosto(int horas);

    public String getIdVehiculo() {
        return idVehiculo;
    }

    public void setIdVehiculo(String idVehiculo) {
        this.idVehiculo = idVehiculo;
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        this.patente = patente;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
}