package com.saborgourmet.vista;

import com.saborgourmet.modelo.Mesa;
import com.saborgourmet.modelo.Producto;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * JFrame principal para la Gestión de Pedidos por Mesa.
 * Mapeado exactamente con el esquema de base de datos provisto.
 */
public class GestionPedidosVista extends JPanel {
    
    // Componentes del Panel Izquierdo (Mesas)
    private JList<Mesa> lstMesas;
    private JButton btnRefrescarMesas;
    
    // Componentes del Panel Derecho (Pedido)
    private JLabel lblMesaSeleccionada;
    private JLabel lblEstadoMesa;
    private JTextField txtBuscarProducto;
    private JComboBox<Producto> cmbProductos;
    private JTextField txtCantidad;
    private JButton btnAgregarProducto;
    private JButton btnSeleccionarVarios;
    
    // Tabla de Detalle de Pedido
    private JTable tblDetallePedido;
    private DefaultTableModel modeloDetalle;
    private JButton btnEliminarItem;
    
    // Totales
    private JTextField txtSubtotal;
    private JTextField txtIgv;
    private JTextField txtTotal;
    
    // Acciones de Pedido
    private JButton btnGuardarPedido;
    private JButton btnPagarCuenta;
    
    public GestionPedidosVista() {
        initComponents();
    }
    
    private void initComponents() {
        // Inicializar contenedor principal con BorderLayout
        this.setLayout(new BorderLayout(10, 10));
        
        // --- 1. PANEL IZQUIERDO: MESAS ---
        JPanel pnlMesas = new JPanel(new BorderLayout(5, 5));
        pnlMesas.setBorder(BorderFactory.createTitledBorder("Mesas de Atención"));
        pnlMesas.setPreferredSize(new Dimension(280, 0));
        
        lstMesas = new JList<>();
        lstMesas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstMesas.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Renderizador personalizado para dar color al estado de la mesa (DISPONIBLE, OCUPADA, RESERVADA)
        lstMesas.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Mesa) {
                    Mesa mesa = (Mesa) value;
                    label.setText("  Mesa " + mesa.getNumeroMesa() + "  [" + mesa.getEstado() + "]  ");
                    
                    // Colores según el estado en mayúscula
                    if (mesa.getEstado().equalsIgnoreCase("DISPONIBLE")) {
                        label.setForeground(new Color(46, 125, 50)); // Verde
                    } else if (mesa.getEstado().equalsIgnoreCase("OCUPADA")) {
                        label.setForeground(new Color(198, 40, 40)); // Rojo
                    } else {
                        label.setForeground(new Color(230, 124, 115)); // Naranja/Amarillo
                    }
                    
                    if (isSelected) {
                        label.setBackground(list.getSelectionBackground());
                        label.setForeground(list.getSelectionForeground());
                    } else {
                        label.setBackground(list.getBackground());
                    }
                }
                return label;
            }
        });
        
        JScrollPane scrollMesas = new JScrollPane(lstMesas);
        pnlMesas.add(scrollMesas, BorderLayout.CENTER);
        
        btnRefrescarMesas = new JButton("Actualizar Mesas");
        btnRefrescarMesas.setIcon(UIManager.getIcon("FileView.directoryIcon"));
        pnlMesas.add(btnRefrescarMesas, BorderLayout.SOUTH);
        
        this.add(pnlMesas, BorderLayout.WEST);
        
        // --- 2. PANEL DERECHO: DETALLE DEL PEDIDO ---
        JPanel pnlPedido = new JPanel(new BorderLayout(8, 8));
        pnlPedido.setBorder(BorderFactory.createTitledBorder("Gestión de Pedido"));
        
        // Sub-panel superior (Encabezado y Agregar Producto)
        JPanel pnlPedidoNorte = new JPanel(new GridLayout(2, 1, 5, 5));
        
        // Info de la Mesa seleccionada
        JPanel pnlMesaInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        lblMesaSeleccionada = new JLabel("Seleccione una mesa para comenzar");
        lblMesaSeleccionada.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblEstadoMesa = new JLabel("");
        lblEstadoMesa.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlMesaInfo.add(lblMesaSeleccionada);
        pnlMesaInfo.add(lblEstadoMesa);
        pnlPedidoNorte.add(pnlMesaInfo);
        
        // Panel de Agregar Producto (Fila de Búsqueda y Combobox)
        JPanel pnlAgregarProd = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new java.awt.Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Buscar producto
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.2;
        pnlAgregarProd.add(new JLabel("Filtrar:"), gbc);
        txtBuscarProducto = new JTextField(8);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.4;
        pnlAgregarProd.add(txtBuscarProducto, gbc);
        
        // Combo de productos
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.1;
        pnlAgregarProd.add(new JLabel("Producto:"), gbc);
        cmbProductos = new JComboBox<>();
        gbc.gridx = 3; gbc.gridy = 0; gbc.weightx = 0.8;
        pnlAgregarProd.add(cmbProductos, gbc);
        
        // Cantidad
        gbc.gridx = 4; gbc.gridy = 0; gbc.weightx = 0.1;
        pnlAgregarProd.add(new JLabel("Cant:"), gbc);
        txtCantidad = new JTextField("1", 3);
        txtCantidad.setHorizontalAlignment(JTextField.CENTER);
        gbc.gridx = 5; gbc.gridy = 0; gbc.weightx = 0.15;
        pnlAgregarProd.add(txtCantidad, gbc);
        
        // Botón agregar
        btnAgregarProducto = new JButton("Añadir");
        btnAgregarProducto.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 6; gbc.gridy = 0; gbc.weightx = 0.2;
        pnlAgregarProd.add(btnAgregarProducto, gbc);
        
        // Botón seleccionar varios
        btnSeleccionarVarios = new JButton("Varios...");
        btnSeleccionarVarios.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 7; gbc.gridy = 0; gbc.weightx = 0.2;
        pnlAgregarProd.add(btnSeleccionarVarios, gbc);
        
        pnlPedidoNorte.add(pnlAgregarProd);
        pnlPedido.add(pnlPedidoNorte, BorderLayout.NORTH);
        
        // Sub-panel central: Tabla de Detalle
        JPanel pnlTabla = new JPanel(new BorderLayout(5, 5));
        modeloDetalle = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID Detalle", "Producto", "Cantidad", "P. Unitario", "Subtotal"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Deshabilitar edición directa de celda
            }
        };
        
        tblDetallePedido = new JTable(modeloDetalle);
        tblDetallePedido.setRowHeight(24);
        tblDetallePedido.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane scrollTabla = new JScrollPane(tblDetallePedido);
        pnlTabla.add(scrollTabla, BorderLayout.CENTER);
        
        // Botón Eliminar Item
        JPanel pnlAccionesTabla = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnEliminarItem = new JButton("Quitar Item");
        pnlAccionesTabla.add(btnEliminarItem);
        pnlTabla.add(pnlAccionesTabla, BorderLayout.SOUTH);
        
        pnlPedido.add(pnlTabla, BorderLayout.CENTER);
        
        // Sub-panel inferior: Totales y Acciones Principales
        JPanel pnlPedidoSur = new JPanel(new GridBagLayout());
        pnlPedidoSur.setBorder(BorderFactory.createTitledBorder("Resumen e Importes"));
        GridBagConstraints gbcSur = new GridBagConstraints();
        gbcSur.insets = new java.awt.Insets(6, 6, 6, 6);
        gbcSur.fill = GridBagConstraints.HORIZONTAL;
        
        // Totales a la derecha
        gbcSur.gridy = 0;
        
        gbcSur.gridx = 0; gbcSur.weightx = 0.1;
        pnlPedidoSur.add(new JLabel("Subtotal: S/"), gbcSur);
        txtSubtotal = new JTextField("0.00", 7);
        txtSubtotal.setEditable(false);
        txtSubtotal.setHorizontalAlignment(JTextField.RIGHT);
        txtSubtotal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbcSur.gridx = 1; gbcSur.weightx = 0.2;
        pnlPedidoSur.add(txtSubtotal, gbcSur);
        
        gbcSur.gridx = 2; gbcSur.weightx = 0.1;
        pnlPedidoSur.add(new JLabel("IGV (18%): S/"), gbcSur);
        txtIgv = new JTextField("0.00", 7);
        txtIgv.setEditable(false);
        txtIgv.setHorizontalAlignment(JTextField.RIGHT);
        txtIgv.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbcSur.gridx = 3; gbcSur.weightx = 0.2;
        pnlPedidoSur.add(txtIgv, gbcSur);
        
        gbcSur.gridx = 4; gbcSur.weightx = 0.1;
        pnlPedidoSur.add(new JLabel("TOTAL: S/"), gbcSur);
        txtTotal = new JTextField("0.00", 9);
        txtTotal.setEditable(false);
        txtTotal.setHorizontalAlignment(JTextField.RIGHT);
        txtTotal.setFont(new Font("Segoe UI", Font.BOLD, 15));
        txtTotal.setForeground(new Color(198, 40, 40));
        gbcSur.gridx = 5; gbcSur.weightx = 0.3;
        pnlPedidoSur.add(txtTotal, gbcSur);
        
        // Fila de botones de acción
        gbcSur.gridy = 1;
        gbcSur.gridx = 0; gbcSur.gridwidth = 3;
        btnGuardarPedido = new JButton("Guardar Pedido");
        btnGuardarPedido.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlPedidoSur.add(btnGuardarPedido, gbcSur);
        
        gbcSur.gridx = 3; gbcSur.gridwidth = 3;
        btnPagarCuenta = new JButton("Cobrar / Facturar Cuenta");
        btnPagarCuenta.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPagarCuenta.setBackground(new Color(33, 150, 243));
        btnPagarCuenta.setForeground(Color.WHITE);
        btnPagarCuenta.putClientProperty("JButton.buttonType", "flat");
        pnlPedidoSur.add(btnPagarCuenta, gbcSur);
        
        pnlPedido.add(pnlPedidoSur, BorderLayout.SOUTH);
        
        this.add(pnlPedido, BorderLayout.CENTER);
    }
    
    // --- GETTERS Y SETTERS ---
    
    public JList<Mesa> getLstMesas() {
        return lstMesas;
    }

    public JButton getBtnRefrescarMesas() {
        return btnRefrescarMesas;
    }

    public JLabel getLblMesaSeleccionada() {
        return lblMesaSeleccionada;
    }

    public JLabel getLblEstadoMesa() {
        return lblEstadoMesa;
    }

    public JTextField getTxtBuscarProducto() {
        return txtBuscarProducto;
    }

    public JComboBox<Producto> getCmbProductos() {
        return cmbProductos;
    }

    public JTextField getTxtCantidad() {
        return txtCantidad;
    }

    public JButton getBtnAgregarProducto() {
        return btnAgregarProducto;
    }

    public JButton getBtnSeleccionarVarios() {
        return btnSeleccionarVarios;
    }

    public JTable getTblDetallePedido() {
        return tblDetallePedido;
    }

    public DefaultTableModel getModeloDetalle() {
        return modeloDetalle;
    }

    public JButton getBtnEliminarItem() {
        return btnEliminarItem;
    }

    public JTextField getTxtSubtotal() {
        return txtSubtotal;
    }

    public JTextField getTxtIgv() {
        return txtIgv;
    }

    public JTextField getTxtTotal() {
        return txtTotal;
    }

    public JButton getBtnGuardarPedido() {
        return btnGuardarPedido;
    }

    public JButton getBtnPagarCuenta() {
        return btnPagarCuenta;
    }
}
