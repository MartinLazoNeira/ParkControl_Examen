package com.example.parkingcontrolyouknowperro.model;

public class Camioneta extends Vehiculo{

    private double capacidad;
    private boolean es4x4;

    public Camioneta(String idVehiculo, String patente, Cliente cliente, double capacidad, boolean es4x4) {
        super(idVehiculo, patente, cliente);
        this.capacidad = capacidad;
        this.es4x4 = es4x4;
    }

    @Override
    public double calcularCosto(int horas) {
        double tarifaBase = 3000;
        return tarifaBase * horas;
    }

    public double getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(double capacidad) {
        this.capacidad = capacidad;
    }

    public boolean isEs4x4() {
        return es4x4;
    }

    public void setEs4x4(boolean es4x4) {
        this.es4x4 = es4x4;
    }
}
