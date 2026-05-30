package com.saborgourmet.dao;

import com.saborgourmet.conexion.ConexionBD;
import com.saborgourmet.modelo.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

/**
 * Data Access Object (DAO) para la entidad Cliente.
 * Alineado exactamente con el esquema de base de datos provisto.
 */
public class ClienteDAO {
    private final ConexionBD conexionBD;

    public ClienteDAO() {
        this.conexionBD = ConexionBD.getInstancia();
    }

    /**
     * Busca un cliente en la base de datos a partir de su número de DNI.
     * @param dni Número de DNI (8 dígitos).
     * @return Objeto Cliente o null si no se encuentra.
     */
    public Cliente buscarPorDni(String dni) {
        String sql = "SELECT id_cliente, nombre, apellido, dni, telefono, correo, direccion, fecha_registro " +
                     "FROM clientes WHERE dni = ?";
        
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cliente cliente = new Cliente();
                    cliente.setIdCliente(rs.getInt("id_cliente"));
                    cliente.setNombre(rs.getString("nombre"));
                    cliente.setApellido(rs.getString("apellido"));
                    cliente.setDni(rs.getString("dni"));
                    cliente.setTelefono(rs.getString("telefono"));
                    cliente.setCorreo(rs.getString("correo"));
                    cliente.setDireccion(rs.getString("direccion"));
                    cliente.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                    return cliente;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en ClienteDAO.buscarPorDni: " + e.getMessage());
        }
        return null;
    }

    /**
     * Inserta un nuevo cliente en la base de datos y retorna su ID auto-generado.
     * @param cliente Datos del cliente a registrar.
     * @return El ID generado para el cliente, o -1 en caso de error.
     */
    public int insertarCliente(Cliente cliente) {
        String sql = "INSERT INTO clientes (nombre, apellido, dni, telefono, correo, direccion, fecha_registro) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getApellido());
            ps.setString(3, cliente.getDni());
            ps.setString(4, cliente.getTelefono());
            ps.setString(5, cliente.getCorreo());
            ps.setString(6, cliente.getDireccion());
            
            Timestamp fecha = cliente.getFechaRegistro() != null ? cliente.getFechaRegistro() : new Timestamp(System.currentTimeMillis());
            ps.setTimestamp(7, fecha);
            
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                try (ResultSet rsKeys = ps.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        return rsKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en ClienteDAO.insertarCliente: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Obtiene el listado completo de clientes ordenados por apellido.
     * @return Lista de todos los clientes.
     */
    public java.util.List<Cliente> listarClientes() {
        java.util.List<Cliente> lista = new java.util.ArrayList<>();
        String sql = "SELECT id_cliente, nombre, apellido, dni, telefono, correo, direccion, fecha_registro " +
                     "FROM clientes ORDER BY apellido ASC, nombre ASC";
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente c = new Cliente();
                c.setIdCliente(rs.getInt("id_cliente"));
                c.setNombre(rs.getString("nombre"));
                c.setApellido(rs.getString("apellido"));
                c.setDni(rs.getString("dni"));
                c.setTelefono(rs.getString("telefono"));
                c.setCorreo(rs.getString("correo"));
                c.setDireccion(rs.getString("direccion"));
                c.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                lista.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Error en ClienteDAO.listarClientes: " + e.getMessage());
        }
        return lista;
    }
}
