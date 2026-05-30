package com.saborgourmet;

import com.saborgourmet.controlador.GestionPedidosControlador;
import com.saborgourmet.vista.GestionPedidosVista;
import javax.swing.UIManager;

/**
 * Clase principal de entrada (Entry Point) para la aplicación Restaurante Sabor Gourmet.
 * Inicializa el Look & Feel de FlatLaf y lanza el módulo de gestión de pedidos.
 */
public class MainApp {

    public static void main(String[] args) {
        // Configurar el Look & Feel de FlatLaf con fallback al del sistema
        try {
            // Intentar cargar la clase FlatLightLaf mediante reflexión para evitar errores de compilación
            // si la biblioteca aún no ha sido agregada formalmente a las dependencias.
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception ex) {
            System.out.println("FlatLaf no está disponible. Usando Look & Feel del sistema.");
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("No se pudo inicializar ningún Look & Feel: " + e.getMessage());
            }
        }

        // Ejecutar la interfaz gráfica en el hilo de despacho de eventos de Swing (EDT)
        java.awt.EventQueue.invokeLater(() -> {
            try {
                // 1. Mostrar diálogo de Login modal
                com.saborgourmet.vista.LoginDialog login = new com.saborgourmet.vista.LoginDialog(null);
                login.setVisible(true);
                
                // 2. Obtener el usuario autenticado
                com.saborgourmet.modelo.Usuario usuario = login.getUsuarioAutenticado();
                
                if (usuario != null) {
                    // 3. Lanzar la ventana matriz (Dashboard) pasándole el usuario
                    com.saborgourmet.vista.DashboardView dbView = new com.saborgourmet.vista.DashboardView();
                    new com.saborgourmet.controlador.DashboardController(dbView, usuario);
                    dbView.setVisible(true);
                } else {
                    System.exit(0); // Cerrar si se cancela el Login
                }
            } catch (Exception e) {
                System.err.println("Error al iniciar la aplicación: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}
