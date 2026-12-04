package com.example.parkingcontrolyouknowperro.dao;

import com.example.parkingcontrolyouknowperro.model.Vehiculo;

import java.util.List;

public class VehiculoRepository {
    private VehiculoDAO dao = new VehiculoDAOImpl();

    public void guardarVehiculo(Vehiculo v) { dao.guardar(v); }
    public List<Vehiculo> obtenerTodos() { return dao.listarTodos(); }
    public void actualizarVehiculo(Vehiculo v) { dao.actualizar(v); }
    public void eliminarVehiculo(String id) { dao.eliminar(id); }
}