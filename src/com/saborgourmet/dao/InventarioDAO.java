package com.saborgourmet.dao;

import com.saborgourmet.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para gestionar el Kárdex / Movimientos de Inventario.
 */
public class InventarioDAO {
    private final ConexionBD conexionBD;

    public InventarioDAO() {
        this.conexionBD = ConexionBD.getInstancia();
    }

    /**
     * Obtiene el listado completo de movimientos del Kárdex.
     */
    public List<Object[]> obtenerMovimientosKardex() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT i.id_inventario, p.nombre_producto, i.tipo_movimiento, i.cantidad, i.fecha_movimiento, i.observacion " +
                     "FROM inventario i " +
                     "JOIN productos p ON i.id_producto = p.id_producto " +
                     "ORDER BY i.fecha_movimiento DESC";
                     
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
             
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getInt("id_inventario"),
                    rs.getString("nombre_producto"),
                    rs.getString("tipo_movimiento").trim(),
                    rs.getInt("cantidad"),
                    rs.getTimestamp("fecha_movimiento"),
                    rs.getString("observacion")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error en InventarioDAO.obtenerMovimientosKardex: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Registra un movimiento en el Kárdex y actualiza el stock correspondiente en la tabla de productos.
     */
    public boolean registrarMovimiento(int idProducto, String tipo, int cantidad, String obs) {
        String sqlInsert = "INSERT INTO inventario (id_producto, tipo_movimiento, cantidad, fecha_movimiento, observacion) " +
                           "VALUES (?, ?, ?, ?, ?)";
        String sqlUpdate = "UPDATE productos SET stock = stock " + (tipo.equalsIgnoreCase("ENTRADA") ? "+" : "-") + " ? WHERE id_producto = ?";
        
        Connection con = null;
        try {
            con = conexionBD.getConexion();
            con.setAutoCommit(false);
            
            try (PreparedStatement psIns = con.prepareStatement(sqlInsert);
                 PreparedStatement psUp = con.prepareStatement(sqlUpdate)) {
                 
                psIns.setInt(1, idProducto);
                psIns.setString(2, tipo.toUpperCase());
                psIns.setInt(3, cantidad);
                psIns.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
                psIns.setString(5, obs);
                psIns.executeUpdate();
                
                psUp.setInt(1, cantidad);
                psUp.setInt(2, idProducto);
                psUp.executeUpdate();
                
                con.commit();
                return true;
            } catch (SQLException e) {
                if (con != null) con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error en InventarioDAO.registrarMovimiento: " + e.getMessage());
            return false;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ex) {
                    System.err.println("Error al cerrar conexión en InventarioDAO: " + ex.getMessage());
                }
            }
        }
    }
}
