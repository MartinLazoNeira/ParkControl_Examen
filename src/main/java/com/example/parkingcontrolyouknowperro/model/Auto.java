package com.example.parkingcontrolyouknowperro.model;

public class Auto extends Vehiculo{

    private int nroPuertas;
    private String combustible;
    private boolean esAutomatico;
    private boolean esElectrico;

    public Auto(String idVehiculo, String patente, Cliente cliente, int nroPuertas, String combustible, boolean esAutomatico, boolean esElectrico) {
        super(idVehiculo, patente, cliente);
        this.nroPuertas = nroPuertas;
        this.combustible = combustible;
        this.esAutomatico = esAutomatico;
        this.esElectrico = esElectrico;
    }

    @Override
    public double calcularCosto(int horas) {
        double tarifaBase = 2000;
        return tarifaBase * horas;
    }

    public int getNroPuertas() {
        return nroPuertas;
    }

    public void setNroPuertas(int nroPuertas) {
        this.nroPuertas = nroPuertas;
    }

    public String getCombustible() {
        return combustible;
    }

    public void setCombustible(String combustible) {
        this.combustible = combustible;
    }

    public boolean isEsAutomatico() {
        return esAutomatico;
    }

    public void setEsAutomatico(boolean esAutomatico) {
        this.esAutomatico = esAutomatico;
    }

    public boolean isEsElectrico() {
        return esElectrico;
    }

    public void setEsElectrico(boolean esElectrico) {
        this.esElectrico = esElectrico;
    }
}
