package com.saborgourmet.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase Singleton para gestionar la conexión a la base de datos MySQL de "Sabor Gourmet".
 */
public class ConexionBD {
    private static ConexionBD instancia;
    private Connection conexion;
    
    // Configuración de la base de datos
    private final String url = "jdbc:mysql://localhost:3307/restaurante_sabor_gourmet?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private final String usuario = "root";
    private final String password = ""; // Contraseña vacía por defecto
    
    private ConexionBD() {
        try {
            // Cargar el driver JDBC de MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: No se encontró el driver JDBC de MySQL. " + e.getMessage());
        }
    }
    
    /**
     * Obtiene la instancia única de ConexionBD (Singleton).
     * @return Instancia única de ConexionBD.
     */
    public static synchronized ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }
    
    /**
     * Obtiene la conexión activa a la base de datos.
     * Si la conexión está cerrada o es nula, la inicializa.
     * @return Objeto Connection de JDBC.
     * @throws SQLException Si ocurre un error al conectar.
     */
    public Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            conexion = DriverManager.getConnection(url, usuario, password);
        }
        return conexion;
    }
    
    /**
     * Cierra la conexión activa si existe y está abierta.
     */
    public void cerrarConexion() {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
