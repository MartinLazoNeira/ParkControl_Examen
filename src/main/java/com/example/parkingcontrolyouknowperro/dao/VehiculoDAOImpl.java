package com.example.parkingcontrolyouknowperro.dao;

import com.example.parkingcontrolyouknowperro.conexion.ConexionDB;
import com.example.parkingcontrolyouknowperro.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAOImpl implements VehiculoDAO {

    @Override
    public void guardar(Vehiculo v) {
        String sqlCliente = "INSERT IGNORE INTO cliente (rut, nombre) VALUES (?, ?)";
        String sqlVehiculo = "INSERT INTO vehiculo (id_vehiculo, patente, estado, rut_cliente, num_puertas, combustible, es_automatico, es_electrico, capacidad_carga, es_4x4) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.getConexion()) {
            try (PreparedStatement pstmtC = conn.prepareStatement(sqlCliente)) {
                pstmtC.setString(1, v.getCliente().getRut());
                pstmtC.setString(2, v.getCliente().getNombre());
                pstmtC.executeUpdate();
            }

            try (PreparedStatement pstmtV = conn.prepareStatement(sqlVehiculo)) {
                pstmtV.setString(1, v.getIdVehiculo());
                pstmtV.setString(2, v.getPatente());
                pstmtV.setString(3, v.getEstado());
                pstmtV.setString(4, v.getCliente().getRut());

                if (v instanceof Auto) {
                    Auto auto = (Auto) v;
                    pstmtV.setInt(5, auto.getNroPuertas());
                    pstmtV.setString(6, auto.getCombustible());
                    pstmtV.setBoolean(7, auto.isEsAutomatico());
                    pstmtV.setBoolean(8, auto.isEsElectrico());
                    pstmtV.setNull(9, Types.DOUBLE);
                    pstmtV.setNull(10, Types.BOOLEAN);
                } else if (v instanceof Camioneta) {
                    Camioneta cam = (Camioneta) v;
                    pstmtV.setNull(5, Types.INTEGER);
                    pstmtV.setNull(6, Types.VARCHAR);
                    pstmtV.setNull(7, Types.BOOLEAN);
                    pstmtV.setNull(8, Types.BOOLEAN);
                    pstmtV.setDouble(9, cam.getCapacidad());
                    pstmtV.setBoolean(10, cam.isEs4x4());
                }
                pstmtV.executeUpdate();
            }
        } catch (SQLException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    @Override
    public List<Vehiculo> listarTodos() {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT v.*, c.nombre as nombre_cliente FROM vehiculo v INNER JOIN cliente c ON v.rut_cliente = c.rut";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("rut_cliente"), rs.getString("nombre_cliente"));
                String tipo = (rs.getObject("num_puertas") != null) ? "AUTO" : "CAMIONETA";

                if (tipo.equals("AUTO")) {
                    Auto auto = new Auto(rs.getString("id_vehiculo"), rs.getString("patente"), cliente,
                            rs.getInt("num_puertas"), rs.getString("combustible"),
                            rs.getBoolean("es_automatico"), rs.getBoolean("es_electrico"));
                    auto.setEstado(rs.getString("estado"));
                    lista.add(auto);
                } else {
                    Camioneta cam = new Camioneta(rs.getString("id_vehiculo"), rs.getString("patente"), cliente,
                            rs.getDouble("capacidad_carga"), rs.getBoolean("es_4x4"));
                    cam.setEstado(rs.getString("estado"));
                    lista.add(cam);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public void actualizar(Vehiculo v) {
        String sql = "UPDATE vehiculo SET patente=?, estado=?, num_puertas=?, combustible=?, es_automatico=?, es_electrico=?, capacidad_carga=?, es_4x4=? WHERE id_vehiculo=?";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, v.getPatente());
            pstmt.setString(2, v.getEstado());

            if (v instanceof Auto) {
                Auto auto = (Auto) v;
                pstmt.setInt(3, auto.getNroPuertas());
                pstmt.setString(4, auto.getCombustible());
                pstmt.setBoolean(5, auto.isEsAutomatico());
                pstmt.setBoolean(6, auto.isEsElectrico());
                pstmt.setNull(7, Types.DOUBLE);
                pstmt.setNull(8, Types.BOOLEAN);
            } else if (v instanceof Camioneta) {
                Camioneta cam = (Camioneta) v;
                pstmt.setNull(3, Types.INTEGER);
                pstmt.setNull(4, Types.VARCHAR);
                pstmt.setNull(5, Types.BOOLEAN);
                pstmt.setNull(6, Types.BOOLEAN);
                pstmt.setDouble(7, cam.getCapacidad());
                pstmt.setBoolean(8, cam.isEs4x4());
            }

            pstmt.setString(9, v.getIdVehiculo());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.getMessage());
        }
    }

    @Override
    public void eliminar(String idVehiculo) {
        String sql = "DELETE FROM vehiculo WHERE id_vehiculo = ?";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, idVehiculo);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error al eliminar: " + e.getMessage());
        }
    }
}