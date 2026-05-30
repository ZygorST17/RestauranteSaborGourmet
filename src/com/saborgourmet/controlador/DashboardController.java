package com.saborgourmet.controlador;

import com.saborgourmet.dao.DashboardDAO;
import com.saborgourmet.dao.MesaDAO;
import com.saborgourmet.modelo.Mesa;
import com.saborgourmet.modelo.Usuario;
import com.saborgourmet.vista.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Controlador principal para la Ventana Matriz (Dashboard) y el Menú de Navegación.
 * Implementa el control de accesos basado en roles (RBAC).
 */
public class DashboardController {
    private final DashboardView view;
    private final Usuario usuario;
    
    // DAOs
    private final DashboardDAO dashboardDAO;
    private final MesaDAO mesaDAO;

    public DashboardController(DashboardView view, Usuario usuario) {
        this.view = view;
        this.usuario = usuario;
        this.dashboardDAO = new DashboardDAO();
        this.mesaDAO = new MesaDAO();
        
        configurarSesionUsuario();
        aplicarFiltrosRolRBAC();
        inicializarListeners();
        
        // Cargar vista por defecto: Dashboard
        mostrarPanelDashboard();
    }
    
    private void configurarSesionUsuario() {
        view.lblInfoUsuario.setText("Usuario: " + usuario.getNombre());
        if (view.lblRolHeader != null) {
            view.lblRolHeader.setText("[ Rol: " + usuario.getNombreRol().toUpperCase() + " ]");
        }
    }
    
    /**
     * Aplica el Control de Acceso basado en Roles (RBAC).
     * Deshabilita vistas o botones según los privilegios del rol.
     */
    private void aplicarFiltrosRolRBAC() {
        String rol = usuario.getNombreRol().toUpperCase();
        
        // Habilitar todos los botones por defecto
        view.btnDashboard.setEnabled(true);
        view.btnGestionMesas.setEnabled(true);
        view.btnPedidos.setEnabled(true);
        view.btnReservas.setEnabled(true);
        view.btnInventario.setEnabled(true);
        view.btnClientes.setEnabled(true);
        view.btnReportes.setEnabled(true);
        view.btnConfiguracion.setEnabled(true);
        
        switch (rol) {
            case "MOZO":
                // El Mozo no tiene acceso a Inventario, Reportes ni Configuración
                view.btnInventario.setEnabled(false);
                view.btnReportes.setEnabled(false);
                view.btnConfiguracion.setEnabled(false);
                break;
                
            case "COCINA":
                // El Cocinero ve pedidos e inventario, el resto se bloquea
                view.btnDashboard.setEnabled(false);
                view.btnGestionMesas.setEnabled(false);
                view.btnReservas.setEnabled(false);
                view.btnClientes.setEnabled(false);
                view.btnReportes.setEnabled(false);
                view.btnConfiguracion.setEnabled(false);
                break;
                
            case "ADMINISTRADOR":
            default:
                // Acceso total
                break;
        }
    }
    
    private void inicializarListeners() {
        view.btnDashboard.addActionListener(e -> mostrarPanelDashboard());
        view.btnGestionMesas.addActionListener(e -> mostrarPanelDashboard());
        view.btnPedidos.addActionListener(e -> mostrarPanelPedidos(-1));
        view.btnReservas.addActionListener(e -> intercambiarVistaPrincipal(new ReservasVista()));
        view.btnInventario.addActionListener(e -> intercambiarVistaPrincipal(new InventarioVista()));
        view.btnClientes.addActionListener(e -> intercambiarVistaPrincipal(new ClientesVista()));
        view.btnReportes.addActionListener(e -> intercambiarVistaPrincipal(new ReportesVista()));
        view.btnConfiguracion.addActionListener(e -> mostrarPanelConstruccion("Módulo de Configuración"));
        
        // Cerrar sesión
        view.btnCerrarSesion.addActionListener(e -> cerrarSesion());
    }
    
    /**
     * Carga y muestra el panel principal del Dashboard (KPIs + Mesas).
     */
    private void mostrarPanelDashboard() {
        DashboardPanel dbPanel = new DashboardPanel();
        
        // 1. Cargar KPIs reales de base de datos
        double ventas = dashboardDAO.obtenerVentasDelDia();
        int pedidos = dashboardDAO.obtenerPedidosActivos();
        int reservas = dashboardDAO.obtenerReservasDelDia();
        int alertas = dashboardDAO.obtenerAlertasStock();
        dbPanel.actualizarKPIs(ventas, pedidos, reservas, alertas);
        
        // 2. Cargar grilla de mesas reales
        final List<Mesa> mesas = mesaDAO.listarMesas();
        
        // Listener de clic para atender una mesa desde el Dashboard
        ActionListener mesaClick = evt -> {
            int idMesa = Integer.parseInt(evt.getActionCommand());
            mostrarPanelPedidos(idMesa);
        };
        
        dbPanel.cargarCuadriculaMesas(mesas, mesaClick);
        
        // 3. Listener del ComboBox de Filtrado en tiempo real
        dbPanel.getCmbFiltroMesas().addActionListener(e -> {
            String filtro = (String) dbPanel.getCmbFiltroMesas().getSelectedItem();
            List<Mesa> mesasFiltradas;
            if (filtro.equals("Todos")) {
                mesasFiltradas = mesas;
            } else {
                mesasFiltradas = new java.util.ArrayList<>();
                for (Mesa m : mesas) {
                    if (m.getEstado().equalsIgnoreCase(filtro)) {
                        mesasFiltradas.add(m);
                    }
                }
            }
            dbPanel.cargarCuadriculaMesas(mesasFiltradas, mesaClick);
        });
        
        // 4. Listeners para los botones de Acciones Rápidas
        dbPanel.getBtnNuevaReserva().addActionListener(e -> intercambiarVistaPrincipal(new ReservasVista()));
        dbPanel.getBtnRegistrarPedido().addActionListener(e -> mostrarPanelPedidos(-1));
        
        // Swap en el panel central de la ventana matriz
        intercambiarVistaPrincipal(dbPanel);
    }
    
    /**
     * Cargar y muestra el panel de Gestión de Pedidos por Mesa.
     * @param preSelectMesaId ID de la mesa a seleccionar automáticamente (o -1 para no pre-seleccionar).
     */
    private void mostrarPanelPedidos(int preSelectMesaId) {
        GestionPedidosVista pedidosVista = new GestionPedidosVista();
        GestionPedidosControlador controlador = new GestionPedidosControlador(pedidosVista, usuario);
        
        // Si se hizo clic desde una mesa del Dashboard, la seleccionamos automáticamente en la lista
        if (preSelectMesaId != -1) {
            JList<Mesa> list = pedidosVista.getLstMesas();
            ListModel<Mesa> model = list.getModel();
            for (int i = 0; i < model.getSize(); i++) {
                if (model.getElementAt(i).getIdMesa() == preSelectMesaId) {
                    list.setSelectedIndex(i);
                    break;
                }
            }
        }
        
        intercambiarVistaPrincipal(pedidosVista);
    }
    
    /**
     * Muestra un panel de construcción para módulos secundarios.
     */
    private void mostrarPanelConstruccion(String modulo) {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBackground(Color.WHITE);
        JLabel lbl = new JLabel("<html><center><b>" + modulo + "</b><br><br>Módulo en construcción para el ERP Sabor Gourmet.</center></html>");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lbl.setForeground(Color.GRAY);
        pnl.add(lbl);
        
        intercambiarVistaPrincipal(pnl);
    }
    
    private void intercambiarVistaPrincipal(JPanel panelNuevo) {
        view.panelPrincipal.removeAll();
        view.panelPrincipal.add(panelNuevo, BorderLayout.CENTER);
        view.panelPrincipal.revalidate();
        view.panelPrincipal.repaint();
    }
    
    private void cerrarSesion() {
        int confirm = JOptionPane.showConfirmDialog(
            view, 
            "¿Está seguro de cerrar sesión actual?", 
            "Cerrar Sesión", 
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            view.dispose(); // Cerrar la ventana principal
            
            // Relanzar el diálogo de Login para permitir otro acceso
            java.awt.EventQueue.invokeLater(() -> {
                LoginDialog login = new LoginDialog(null);
                login.setVisible(true);
                
                Usuario user = login.getUsuarioAutenticado();
                if (user != null) {
                    DashboardView dbView = new DashboardView();
                    new DashboardController(dbView, user);
                    dbView.setVisible(true);
                }
            });
        }
    }
}
