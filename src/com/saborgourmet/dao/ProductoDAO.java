package com.saborgourmet.dao;

import com.saborgourmet.conexion.ConexionBD;
import com.saborgourmet.modelo.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para la entidad Producto.
 * Alineado exactamente con el esquema de base de datos provisto.
 */
public class ProductoDAO {
    private final ConexionBD conexionBD;

    public ProductoDAO() {
        this.conexionBD = ConexionBD.getInstancia();
    }

    /**
     * Recupera todos los productos disponibles en el menú.
     * @return Lista de productos disponibles.
     */
    public List<Producto> listarProductos() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id_producto, nombre_producto, descripcion, precio, stock, stock_minimo, imagen, estado, id_categoria " +
                     "FROM productos WHERE estado = 'DISPONIBLE' " +
                     "ORDER BY nombre_producto ASC";
        
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Producto prod = new Producto();
                prod.setIdProducto(rs.getInt("id_producto"));
                prod.setNombreProducto(rs.getString("nombre_producto"));
                prod.setDescripcion(rs.getString("descripcion"));
                prod.setPrecio(rs.getDouble("precio"));
                prod.setStock(rs.getInt("stock"));
                prod.setStockMinimo(rs.getInt("stock_minimo"));
                prod.setImagen(rs.getString("imagen"));
                prod.setEstado(rs.getString("estado"));
                prod.setIdCategoria(rs.getInt("id_categoria"));
                lista.add(prod);
            }
        } catch (SQLException e) {
            System.err.println("Error en ProductoDAO.listarProductos: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Obtiene el stock disponible para un producto.
     * @param idProducto Identificador del producto.
     * @return Stock actual en la tabla productos.
     */
    public int obtenerStock(int idProducto) {
        String sql = "SELECT stock FROM productos WHERE id_producto = ?";
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en ProductoDAO.obtenerStock: " + e.getMessage());
        }
        return 0;
    }
}
