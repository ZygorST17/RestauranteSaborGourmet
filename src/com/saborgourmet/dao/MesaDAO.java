package com.saborgourmet.dao;

import com.saborgourmet.conexion.ConexionBD;
import com.saborgourmet.modelo.Mesa;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para la entidad Mesa.
 * Alineado exactamente con el esquema de base de datos provisto.
 */
public class MesaDAO {
    private final ConexionBD conexionBD;

    public MesaDAO() {
        this.conexionBD = ConexionBD.getInstancia();
    }

    /**
     * Recupera todas las mesas registradas.
     * @return Lista de objetos Mesa.
     */
    public List<Mesa> listarMesas() {
        List<Mesa> lista = new ArrayList<>();
        String sql = "SELECT id_mesa, numero_mesa, capacity AS capacidad, estado FROM mesas ORDER BY numero_mesa ASC";
        
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Mesa mesa = new Mesa();
                mesa.setIdMesa(rs.getInt("id_mesa"));
                mesa.setNumeroMesa(rs.getString("numero_mesa"));
                mesa.setCapacidad(rs.getInt("capacidad"));
                mesa.setEstado(rs.getString("estado")); // 'DISPONIBLE', 'OCUPADA', 'RESERVADA'
                lista.add(mesa);
            }
        } catch (SQLException e) {
            System.err.println("Error en MesaDAO.listarMesas: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Actualiza el estado de una mesa ('DISPONIBLE', 'OCUPADA', 'RESERVADA').
     * @param idMesa Identificador de la mesa.
     * @param estado Nuevo estado.
     * @return true si la actualización fue exitosa, false en caso contrario.
     */
    public boolean actualizarEstadoMesa(int idMesa, String estado) {
        String sql = "UPDATE mesas SET estado = ? WHERE id_mesa = ?";
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, estado.toUpperCase());
            ps.setInt(2, idMesa);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error en MesaDAO.actualizarEstadoMesa: " + e.getMessage());
            return false;
        }
    }
}
