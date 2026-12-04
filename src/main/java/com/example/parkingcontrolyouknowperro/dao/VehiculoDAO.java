package com.example.parkingcontrolyouknowperro.dao;

import com.example.parkingcontrolyouknowperro.model.Vehiculo;
import java.util.List;

public interface VehiculoDAO {
    void guardar(Vehiculo vehiculo);

    List<Vehiculo> listarTodos();

    void actualizar(Vehiculo vehiculo);

    void eliminar(String idVehiculo);
}