package com.saborgourmet.vista;

import com.saborgourmet.modelo.Mesa;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * JPanel que contiene la sub-vista del Dashboard Principal:
 * - Tarjetas de KPIs (Ventas, Pedidos Activos, Reservas).
 * - Cuadrícula de mesas interactivas en tiempo real.
 */
public class DashboardPanel extends JPanel {
    
    // Etiquetas de KPIs
    private JLabel lblVentasDia;
    private JLabel lblPedidosActivos;
    private JLabel lblReservasDia;
    private JLabel lblAlertasStock;
    
    // Panel contenedor de la grilla de mesas y controles
    private JPanel pnlGridMesas;
    private JComboBox<String> cmbFiltroMesas;
    
    // Botones de acciones rápidas
    private JButton btnNuevaReserva;
    private JButton btnRegistrarPedido;

    public DashboardPanel() {
        initComponents();
    }
    
    private void initComponents() {
        this.setLayout(new BorderLayout(15, 15));
        this.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        this.setBackground(Color.WHITE);
        
        // --- 1. PANEL SUPERIOR: TARJETAS KPI (Layout Horizontal con 4 Columnas) ---
        JPanel pnlKPIs = new JPanel(new GridLayout(1, 4, 15, 0));
        pnlKPIs.setOpaque(false);
        
        // Tarjeta 1: Ventas del Día
        pnlKPIs.add(crearKPICard("VENTAS DEL DÍA", "S/. 0.00", new Color(33, 150, 243))); // Azul
        // Tarjeta 2: Pedidos Activos
        pnlKPIs.add(crearPedidosCard("PEDIDOS ACTIVOS", "0", new Color(244, 67, 54))); // Rojo
        // Tarjeta 3: Reservas de Hoy
        pnlKPIs.add(crearReservasCard("RESERVAS DE HOY", "0", new Color(76, 175, 80))); // Verde
        // Tarjeta 4: Alertas de Stock
        pnlKPIs.add(crearAlertasCard("ALERTAS", "0 INSUMOS", new Color(230, 81, 0))); // Naranja Oscuro
        
        this.add(pnlKPIs, BorderLayout.NORTH);
        
        // --- 2. PANEL CENTRAL: CUADRÍCULA DE MESAS CON FILTRO ---
        JPanel pnlMesaContainer = new JPanel(new BorderLayout(10, 10));
        pnlMesaContainer.setBackground(Color.WHITE);
        pnlMesaContainer.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // Sub-panel superior del contenedor de mesas (Título + Filtro)
        JPanel pnlMesaHeader = new JPanel(new BorderLayout());
        pnlMesaHeader.setBackground(Color.WHITE);
        pnlMesaHeader.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        
        JLabel lblMesaTitle = new JLabel("📌 MAPA DE MESAS EN TIEMPO REAL");
        lblMesaTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMesaTitle.setForeground(new Color(38, 50, 56));
        pnlMesaHeader.add(lblMesaTitle, BorderLayout.WEST);
        
        JPanel pnlFiltro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        pnlFiltro.setOpaque(false);
        
        JLabel lblFiltro = new JLabel("Filtro: ");
        lblFiltro.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblFiltro.setForeground(new Color(55, 71, 79));
        pnlFiltro.add(lblFiltro);
        
        cmbFiltroMesas = new JComboBox<>(new String[]{"Todos", "DISPONIBLE", "OCUPADA", "RESERVADA"});
        cmbFiltroMesas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbFiltroMesas.setPreferredSize(new Dimension(130, 25));
        pnlFiltro.add(cmbFiltroMesas);
        
        pnlMesaHeader.add(pnlFiltro, BorderLayout.EAST);
        pnlMesaContainer.add(pnlMesaHeader, BorderLayout.NORTH);
        
        // Cuadrícula de mesas
        pnlGridMesas = new JPanel(new GridLayout(2, 4, 15, 15));
        pnlGridMesas.setBackground(Color.WHITE);
        pnlGridMesas.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        pnlMesaContainer.add(pnlGridMesas, BorderLayout.CENTER);
        this.add(pnlMesaContainer, BorderLayout.CENTER);
        
        // --- 3. PANEL INFERIOR: ACCIONES RÁPIDAS ---
        JPanel pnlAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        pnlAcciones.setBackground(new Color(245, 247, 250)); // Gris claro premium
        pnlAcciones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 224, 230)));
        
        JLabel lblAcciones = new JLabel("⚡ ACCIONES RÁPIDAS:");
        lblAcciones.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAcciones.setForeground(new Color(55, 71, 79));
        pnlAcciones.add(lblAcciones);
        
        btnNuevaReserva = new JButton(" + Nueva Reserva ");
        btnNuevaReserva.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnNuevaReserva.putClientProperty("FlatLaf.style", "background: #009688; foreground: #ffffff;");
        btnNuevaReserva.setFocusPainted(false);
        pnlAcciones.add(btnNuevaReserva);
        
        btnRegistrarPedido = new JButton(" 🛒 Registrar Pedido ");
        btnRegistrarPedido.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRegistrarPedido.putClientProperty("FlatLaf.style", "background: #2196f3; foreground: #ffffff;");
        btnRegistrarPedido.setFocusPainted(false);
        pnlAcciones.add(btnRegistrarPedido);
        
        this.add(pnlAcciones, BorderLayout.SOUTH);
    }
    
    private JPanel crearKPICard(String titulo, String valorInicial, Color colorFondo) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(colorFondo);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitulo.setForeground(new Color(240, 240, 240));
        card.add(lblTitulo, BorderLayout.NORTH);
        
        lblVentasDia = new JLabel(valorInicial);
        lblVentasDia.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblVentasDia.setForeground(Color.WHITE);
        card.add(lblVentasDia, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel crearPedidosCard(String titulo, String valorInicial, Color colorFondo) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(colorFondo);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitulo.setForeground(new Color(240, 240, 240));
        card.add(lblTitulo, BorderLayout.NORTH);
        
        lblPedidosActivos = new JLabel(valorInicial);
        lblPedidosActivos.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblPedidosActivos.setForeground(Color.WHITE);
        card.add(lblPedidosActivos, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel crearReservasCard(String titulo, String valorInicial, Color colorFondo) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(colorFondo);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitulo.setForeground(new Color(240, 240, 240));
        card.add(lblTitulo, BorderLayout.NORTH);
        
        lblReservasDia = new JLabel(valorInicial);
        lblReservasDia.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblReservasDia.setForeground(Color.WHITE);
        card.add(lblReservasDia, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel crearAlertasCard(String titulo, String valorInicial, Color colorFondo) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(colorFondo);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitulo.setForeground(new Color(240, 240, 240));
        card.add(lblTitulo, BorderLayout.NORTH);
        
        lblAlertasStock = new JLabel(valorInicial);
        lblAlertasStock.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblAlertasStock.setForeground(Color.WHITE);
        card.add(lblAlertasStock, BorderLayout.CENTER);
        
        return card;
    }
    
    /**
     * Actualiza los valores de los KPIs en pantalla.
     */
    public void actualizarKPIs(double ventas, int pedidos, int reservas, int alertas) {
        lblVentasDia.setText(String.format("S/. %.2f", ventas));
        lblPedidosActivos.setText(String.valueOf(pedidos));
        lblReservasDia.setText(String.valueOf(reservas));
        lblAlertasStock.setText(alertas + " INSUMOS");
    }
    
    /**
     * Dibuja y configura los botones dinámicos en la cuadrícula de mesas de acuerdo
     * al estado actual recuperado de la base de datos.
     */
    public void cargarCuadriculaMesas(List<Mesa> mesas, ActionListener mesaClickListener) {
        pnlGridMesas.removeAll();
        
        int numMesas = mesas.size();
        int columnas = 4;
        int filas = (int) Math.ceil((double) numMesas / columnas);
        if (filas < 2) filas = 2; // mantener al menos 2 filas
        pnlGridMesas.setLayout(new GridLayout(filas, columnas, 15, 15));
        
        for (Mesa mesa : mesas) {
            // Crear panel interactivo de Mesa
            JPanel pnlMesa = new JPanel();
            pnlMesa.setLayout(new BorderLayout(5, 5));
            pnlMesa.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            
            // Texto principal de la mesa
            JLabel lblNum = new JLabel("MESA " + mesa.getNumeroMesa(), SwingConstants.CENTER);
            lblNum.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblNum.setForeground(Color.WHITE);
            
            // Capacidad
            JLabel lblCap = new JLabel("Capacidad: " + mesa.getCapacidad(), SwingConstants.CENTER);
            lblCap.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblCap.setForeground(new Color(235, 235, 235));
            
            // Estado
            JLabel lblEst = new JLabel("[" + mesa.getEstado() + "]", SwingConstants.CENTER);
            lblEst.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lblEst.setForeground(Color.WHITE);
            
            pnlMesa.add(lblNum, BorderLayout.NORTH);
            pnlMesa.add(lblEst, BorderLayout.CENTER);
            pnlMesa.add(lblCap, BorderLayout.SOUTH);
            
            // Establecer color de acuerdo al estado
            Color colorFondo;
            if (mesa.getEstado().equalsIgnoreCase("DISPONIBLE")) {
                colorFondo = new Color(46, 125, 50); // Verde
            } else if (mesa.getEstado().equalsIgnoreCase("OCUPADA")) {
                colorFondo = new Color(198, 40, 40); // Rojo
            } else {
                colorFondo = new Color(245, 124, 0); // Naranja (RESERVADA)
            }
            pnlMesa.setBackground(colorFondo);
            pnlMesa.setOpaque(true);
            
            // Efectos de Cursor y Clics (Simulando un botón)
            pnlMesa.setCursor(new Cursor(Cursor.HAND_CURSOR));
            pnlMesa.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    mesaClickListener.actionPerformed(new java.awt.event.ActionEvent(
                        pnlMesa, 
                        java.awt.event.ActionEvent.ACTION_PERFORMED, 
                        String.valueOf(mesa.getIdMesa())
                    ));
                }
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    pnlMesa.setBackground(colorFondo.brighter());
                }
                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    pnlMesa.setBackground(colorFondo);
                }
            });
            
            pnlGridMesas.add(pnlMesa);
        }
        
        pnlGridMesas.revalidate();
        pnlGridMesas.repaint();
    }
    
    // Getters para acceso desde el controlador
    public JComboBox<String> getCmbFiltroMesas() {
        return cmbFiltroMesas;
    }
    
    public JButton getBtnNuevaReserva() {
        return btnNuevaReserva;
    }
    
    public JButton getBtnRegistrarPedido() {
        return btnRegistrarPedido;
    }
}
