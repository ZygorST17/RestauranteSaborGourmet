package com.saborgourmet.dao;

import com.saborgourmet.conexion.ConexionBD;
import com.saborgourmet.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Data Access Object (DAO) para la entidad Usuario.
 * Proporciona métodos para validación de inicios de sesión y roles, 
 * con inserción automática de datos de prueba.
 */
public class UsuarioDAO {
    private final ConexionBD conexionBD;

    public UsuarioDAO() {
        this.conexionBD = ConexionBD.getInstancia();
        verificarYPopularDatosDePrueba(); // Cargar automáticamente los usuarios si las tablas están vacías
    }

    /**
     * Valida el inicio de sesión de un usuario y propaga la excepción SQLException
     * para que la vista pueda mostrar errores específicos de base de datos.
     * 
     * @param username Nombre de usuario.
     * @param password Contraseña.
     * @return El objeto Usuario o null si no se encuentra.
     * @throws SQLException Si ocurre un fallo en la conexión o consulta a la base de datos.
     */
    public Usuario login(String username, String password) throws SQLException {
        String sql = "SELECT u.id_usuario, u.nombre, u.apellido, u.usuario, u.contraseña, u.telefono, u.correo, u.estado, " +
                     "u.id_rol, r.nombre_rol " +
                     "FROM usuarios u " +
                     "JOIN roles r ON u.id_rol = r.id_rol " +
                     "WHERE u.usuario = ? AND u.contraseña = ? AND u.estado = 'ACTIVO'";
        
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, username);
            ps.setString(2, password);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario user = new Usuario();
                    user.setIdUsuario(rs.getInt("id_usuario"));
                    user.setNombre(rs.getString("nombre"));
                    user.setApellido(rs.getString("apellido"));
                    user.setUsuario(rs.getString("usuario"));
                    user.setContraseña(rs.getString("contraseña"));
                    user.setTelefono(rs.getString("telefono"));
                    user.setCorreo(rs.getString("correo"));
                    user.setEstado(rs.getString("estado"));
                    user.setIdRol(rs.getInt("id_rol"));
                    user.setNombreRol(rs.getString("nombre_rol"));
                    return user;
                }
            }
        }
        return null;
    }

    /**
     * Verifica si la tabla de usuarios y roles está vacía.
     * De ser así, inserta automáticamente los roles y usuarios de prueba.
     */
    public final void verificarYPopularDatosDePrueba() {
        String sqlCheckRoles = "SELECT COUNT(*) FROM roles";
        String sqlCheckUsuarios = "SELECT COUNT(*) FROM usuarios";
        
        try (Connection con = conexionBD.getConexion()) {
            boolean rolesVacios = false;
            boolean usuariosVacios = false;
            
            try (PreparedStatement ps = con.prepareStatement(sqlCheckRoles);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    rolesVacios = true;
                }
            } catch (SQLException e) {
                System.err.println("La tabla 'roles' no está disponible para auto-población: " + e.getMessage());
                return;
            }
            
            try (PreparedStatement ps = con.prepareStatement(sqlCheckUsuarios);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    usuariosVacios = true;
                }
            } catch (SQLException e) {
                System.err.println("La tabla 'usuarios' no está disponible para auto-población: " + e.getMessage());
                return;
            }
            
            // Si la tabla roles está vacía, insertar roles por defecto
            if (rolesVacios) {
                try (Statement st = con.createStatement()) {
                    st.executeUpdate("INSERT INTO roles (id_rol, nombre_rol) VALUES (1, 'Administrador')");
                    st.executeUpdate("INSERT INTO roles (id_rol, nombre_rol) VALUES (2, 'MOZO')");
                    st.executeUpdate("INSERT INTO roles (id_rol, nombre_rol) VALUES (3, 'COCINA')");
                    System.out.println("Roles de prueba insertados automáticamente.");
                }
            }
            
            // Si la tabla usuarios está vacía, insertar usuarios de prueba
            if (usuariosVacios) {
                try (Statement st = con.createStatement()) {
                    st.executeUpdate("INSERT INTO usuarios (nombre, apellido, usuario, contraseña, telefono, correo, estado, id_rol) " +
                                     "VALUES ('Sergio', 'Administrador', 'admin', 'admin123', '987654321', 'admin@saborgourmet.com', 'ACTIVO', 1)");
                    st.executeUpdate("INSERT INTO usuarios (nombre, apellido, usuario, contraseña, telefono, correo, estado, id_rol) " +
                                     "VALUES ('Carlos', 'Mozo', 'mozo', 'mozo123', '987654322', 'mozo@saborgourmet.com', 'ACTIVO', 2)");
                    System.out.println("Usuarios de prueba (admin/admin123 y mozo/mozo123) insertados automáticamente.");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error al verificar/popular datos de prueba en la base de datos: " + e.getMessage());
        }
    }
}
