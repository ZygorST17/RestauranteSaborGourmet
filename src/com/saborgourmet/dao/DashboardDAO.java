package com.saborgourmet.dao;

import com.saborgourmet.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object (DAO) para recolectar información estadística y de KPIs
 * para el panel del Dashboard de "Sabor Gourmet".
 */
public class DashboardDAO {
    private final ConexionBD conexionBD;

    public DashboardDAO() {
        this.conexionBD = ConexionBD.getInstancia();
    }

    /**
     * Obtiene el monto total de ventas realizadas hoy.
     * @return Sumatoria de los montos de pagos de hoy.
     */
    public double obtenerVentasDelDia() {
        String sql = "SELECT COALESCE(SUM(monto), 0) AS total_ventas FROM pagos WHERE DATE(fecha_pago) = CURDATE()";
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                return rs.getDouble("total_ventas");
            }
        } catch (SQLException e) {
            System.err.println("Error en DashboardDAO.obtenerVentasDelDia: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Obtiene el número total de pedidos activos (con estado PENDIENTE o PREPARACION).
     * @return Conteo de pedidos activos.
     */
    public int obtenerPedidosActivos() {
        String sql = "SELECT COUNT(*) AS total_pedidos FROM pedidos WHERE estado IN ('PENDIENTE', 'PREPARACION')";
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt("total_pedidos");
            }
        } catch (SQLException e) {
            System.err.println("Error en DashboardDAO.obtenerPedidosActivos: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Obtiene la cantidad de reservas registradas para hoy que no hayan sido canceladas.
     * @return Conteo de reservas de hoy.
     */
    public int obtenerReservasDelDia() {
        String sql = "SELECT COUNT(*) AS total_reservas FROM reservas WHERE DATE(fecha_reserva) = CURDATE() AND estado != 'CANCELADO'";
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt("total_reservas");
            }
        } catch (SQLException e) {
            System.err.println("Error en DashboardDAO.obtenerReservasDelDia: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Obtiene la cantidad de productos cuyo stock es menor o igual al stock mínimo.
     * Sirve para alimentar la tarjeta de Alertas del Dashboard.
     * @return Conteo de productos con stock crítico.
     */
    public int obtenerAlertasStock() {
        String sql = "SELECT COUNT(*) AS total_alertas FROM productos WHERE stock <= stock_minimo AND estado = 'DISPONIBLE'";
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt("total_alertas");
            }
        } catch (SQLException e) {
            System.err.println("Error en DashboardDAO.obtenerAlertasStock: " + e.getMessage());
        }
        return 0;
    }
}
