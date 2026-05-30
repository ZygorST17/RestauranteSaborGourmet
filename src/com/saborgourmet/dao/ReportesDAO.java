package com.saborgourmet.dao;

import com.saborgourmet.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para reportes y estadísticas financieras.
 */
public class ReportesDAO {
    private final ConexionBD conexionBD;

    public ReportesDAO() {
        this.conexionBD = ConexionBD.getInstancia();
    }

    /**
     * Obtiene el Top 5 de productos más vendidos en pedidos cobrados ('PAGADO').
     */
    public List<Object[]> obtenerTopProductos() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT p.nombre_producto, SUM(dp.cantidad) AS total_cantidad, SUM(dp.subtotal) AS total_monto " +
                     "FROM detalle_pedidos dp " +
                     "JOIN productos p ON dp.id_producto = p.id_producto " +
                     "JOIN pedidos ped ON dp.id_pedido = ped.id_pedido " +
                     "WHERE ped.estado = 'PAGADO' " +
                     "GROUP BY p.id_producto, p.nombre_producto " +
                     "ORDER BY total_cantidad DESC LIMIT 5";
                     
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
             
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getString("nombre_producto"),
                    rs.getInt("total_cantidad"),
                    rs.getDouble("total_monto")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error en ReportesDAO.obtenerTopProductos: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Obtiene el listado de las últimas 10 ventas registradas con montos y método de pago.
     */
    public List<Object[]> obtenerUltimasVentas() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT ped.id_pedido, COALESCE(CONCAT(c.nombre, ' ', c.apellido), 'Cliente General') AS cliente_nombre, " +
                     "m.numero_mesa, pag.metodo_pago, pag.monto, pag.fecha_pago " +
                     "FROM pagos pag " +
                     "JOIN pedidos ped ON pag.id_pedido = ped.id_pedido " +
                     "JOIN mesas m ON ped.id_mesa = m.id_mesa " +
                     "LEFT JOIN clientes c ON ped.id_cliente = c.id_cliente " +
                     "ORDER BY pag.fecha_pago DESC LIMIT 10";
                     
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
             
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getInt("id_pedido"),
                    rs.getString("cliente_nombre"),
                    "Mesa " + rs.getString("numero_mesa"),
                    rs.getString("metodo_pago").trim(),
                    rs.getDouble("monto"),
                    rs.getTimestamp("fecha_pago")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error en ReportesDAO.obtenerUltimasVentas: " + e.getMessage());
        }
        return lista;
    }
}
