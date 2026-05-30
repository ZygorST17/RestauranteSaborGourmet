package com.saborgourmet.vista;

import javax.swing.*;
import java.awt.*;

/**
 * Ventana Matriz (Shell) principal de la aplicación.
 * Contiene la barra lateral de navegación y el contenedor dinámico de sub-vistas.
 */
public class DashboardView extends JFrame {
    
    // Contenedor principal de vistas dinámicas
    public JPanel panelPrincipal;
    
    // Botones de navegación de la barra lateral
    public JButton btnDashboard;
    public JButton btnGestionMesas;
    public JButton btnPedidos;
    public JButton btnReservas;
    public JButton btnInventario;
    public JButton btnClientes;
    public JButton btnReportes;
    public JButton btnConfiguracion;
    public JButton btnCerrarSesion;
    
    // Información del usuario logueado
    public JLabel lblInfoUsuario;
    public JLabel lblRolHeader;

    public DashboardView() {
        initComponents();
        configureWindow();
    }
    
    private void initComponents() {
        this.setLayout(new BorderLayout(0, 0));
        
        // --- 0. PANEL DE ENCABEZADO (HEADER PANEL) - NORTE ---
        JPanel pnlHeader = new JPanel(new BorderLayout(10, 0));
        pnlHeader.setBackground(new Color(21, 27, 38)); // Azul oscuro muy elegante
        pnlHeader.setPreferredSize(new Dimension(0, 50));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel lblHeaderTitle = new JLabel("SABOR GOURMET - SISTEMA POS/ERP");
        lblHeaderTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblHeaderTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblHeaderTitle, BorderLayout.WEST);
        
        JPanel pnlHeaderRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlHeaderRight.setOpaque(false);
        
        JButton btnOpciones = new JButton("Opciones");
        btnOpciones.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnOpciones.setForeground(Color.WHITE);
        btnOpciones.setContentAreaFilled(false);
        btnOpciones.setBorderPainted(false);
        btnOpciones.setFocusPainted(false);
        pnlHeaderRight.add(btnOpciones);
        
        lblRolHeader = new JLabel("[ Rol: ... ]");
        lblRolHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRolHeader.setForeground(new Color(255, 193, 7)); // Dorado elegante
        pnlHeaderRight.add(lblRolHeader);
        
        pnlHeader.add(pnlHeaderRight, BorderLayout.EAST);
        this.add(pnlHeader, BorderLayout.NORTH);
        
        // --- 1. BARRA LATERAL (SIDEBAR MENU) - OESTE ---
        JPanel pnlSidebar = new JPanel();
        pnlSidebar.setBackground(new Color(38, 50, 56)); // Gris azulado oscuro
        pnlSidebar.setPreferredSize(new Dimension(240, 0));
        pnlSidebar.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 15, 5, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Logo / Título del restaurante
        JLabel lblLogo = new JLabel("SABOR GOURMET", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLogo.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(15, 15, 20, 15);
        pnlSidebar.add(lblLogo, gbc);
        
        // Botones de Navegación
        gbc.insets = new Insets(4, 15, 4, 15);
        
        btnDashboard = crearSidebarButton(" [🏠] DASHBOARD");
        gbc.gridy = 1;
        pnlSidebar.add(btnDashboard, gbc);
        
        btnGestionMesas = crearSidebarButton(" [🪑] GESTIÓN DE MESAS");
        gbc.gridy = 2;
        pnlSidebar.add(btnGestionMesas, gbc);
        
        btnPedidos = crearSidebarButton(" [📝] TOMAR PEDIDO");
        gbc.gridy = 3;
        pnlSidebar.add(btnPedidos, gbc);
        
        btnReservas = crearSidebarButton(" [📅] RESERVAS");
        gbc.gridy = 4;
        pnlSidebar.add(btnReservas, gbc);
        
        btnInventario = crearSidebarButton(" [📦] INVENTARIO (KÁRDEX)");
        gbc.gridy = 5;
        pnlSidebar.add(btnInventario, gbc);
        
        btnClientes = crearSidebarButton(" [👥] CLIENTES");
        gbc.gridy = 6;
        pnlSidebar.add(btnClientes, gbc);
        
        btnReportes = crearSidebarButton(" [📊] REPORTES");
        gbc.gridy = 7;
        pnlSidebar.add(btnReportes, gbc);
        
        btnConfiguracion = crearSidebarButton(" [⚙️] CONFIGURACIÓN");
        gbc.gridy = 8;
        pnlSidebar.add(btnConfiguracion, gbc);
        
        // Separador visual
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(69, 90, 100)); // Gris un poco más claro
        gbc.gridy = 9;
        gbc.insets = new Insets(10, 15, 10, 15);
        pnlSidebar.add(separator, gbc);
        
        // Botón Cerrar Sesión
        btnCerrarSesion = crearSidebarButton(" [🚪] CERRAR SESIÓN");
        btnCerrarSesion.setForeground(new Color(255, 82, 82)); // Rojo brillante
        gbc.gridy = 10;
        gbc.insets = new Insets(5, 15, 10, 15);
        pnlSidebar.add(btnCerrarSesion, gbc);
        
        // Espaciador vertical en la parte inferior para empujar todo hacia arriba si es necesario
        gbc.weighty = 1.0;
        gbc.gridy = 11;
        pnlSidebar.add(Box.createGlue(), gbc);
        
        // Nombre del cajero/usuario logueado en la parte inferior del sidebar
        gbc.weighty = 0.0;
        gbc.insets = new Insets(10, 15, 5, 15);
        lblInfoUsuario = new JLabel("Usuario: Conectando...", SwingConstants.CENTER);
        lblInfoUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblInfoUsuario.setForeground(new Color(176, 190, 197));
        gbc.gridy = 12;
        pnlSidebar.add(lblInfoUsuario, gbc);
        
        // Créditos del desarrollador
        JLabel lblCreditos = new JLabel("Hecho por Sergio Soto Torres", SwingConstants.CENTER);
        lblCreditos.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        lblCreditos.setForeground(new Color(144, 164, 174));
        gbc.gridy = 13;
        gbc.insets = new Insets(0, 15, 15, 15);
        pnlSidebar.add(lblCreditos, gbc);
        
        this.add(pnlSidebar, BorderLayout.WEST);
        
        // --- 2. CONTENEDOR PRINCIPAL - CENTRO ---
        panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(Color.WHITE);
        this.add(panelPrincipal, BorderLayout.CENTER);
    }
    
    private void configureWindow() {
        this.setTitle("Sabor Gourmet POS & ERP - Sistema de Control y Ventas");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(1200, 750);
        this.setLocationRelativeTo(null);
    }
    
    /**
     * Helper para crear botones de la barra lateral transparentes con texto blanco.
     */
    private JButton crearSidebarButton(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        // Hacerlo transparente para que herede el fondo oscuro del sidebar
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        
        // Efecto hover manual para cambiar fondo
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setContentAreaFilled(true);
                    btn.setBackground(new Color(69, 90, 100)); // Gris azulado intermedio
                }
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setContentAreaFilled(false);
            }
        });
        return btn;
    }
}
