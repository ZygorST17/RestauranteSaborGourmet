package com.saborgourmet.vista;

import com.saborgourmet.dao.InventarioDAO;
import com.saborgourmet.dao.ProductoDAO;
import com.saborgourmet.modelo.Producto;
import com.saborgourmet.utilidades.Validador;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * JPanel autónomo para la gestión del Kárdex de Inventario.
 * Carga movimientos, muestra stock y permite entradas/salidas manuales.
 */
public class InventarioVista extends JPanel {
    
    private JTable tblKardex;
    private DefaultTableModel modeloTabla;
    
    private JComboBox<Producto> cmbProductos;
    private JComboBox<String> cmbTipoMovimiento;
    private JTextField txtCantidad;
    private JTextField txtObservacion;
    private JButton btnRegistrar;
    
    private final InventarioDAO inventarioDAO;
    private final ProductoDAO productoDAO;

    public InventarioVista() {
        this.inventarioDAO = new InventarioDAO();
        this.productoDAO = new ProductoDAO();
        initComponents();
        cargarComboProductos();
        cargarKardex();
    }

    private void initComponents() {
        this.setLayout(new BorderLayout(15, 15));
        this.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        this.setBackground(Color.WHITE);
        
        // --- TÍTULO ---
        JLabel lblTitulo = new JLabel("📦 KÁRDEX E INVENTARIO EN TIEMPO REAL");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(new Color(38, 50, 56));
        this.add(lblTitulo, BorderLayout.NORTH);
        
        // --- 1. TABLA (CENTRO) ---
        modeloTabla = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID Mov.", "Producto", "Tipo", "Cantidad", "Fecha Movimiento", "Observación"}
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        
        tblKardex = new JTable(modeloTabla);
        tblKardex.setRowHeight(25);
        tblKardex.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblKardex.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // Renderizador para dar color a ENTRADA (Verde) y SALIDA (Rojo)
        tblKardex.getColumnModel().getColumn(2).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    String tipo = value.toString().trim();
                    if (tipo.equalsIgnoreCase("ENTRADA")) {
                        cell.setForeground(new Color(46, 125, 50));
                        cell.setFont(cell.getFont().deriveFont(Font.BOLD));
                    } else if (tipo.equalsIgnoreCase("SALIDA")) {
                        cell.setForeground(new Color(198, 40, 40));
                        cell.setFont(cell.getFont().deriveFont(Font.BOLD));
                    }
                }
                return cell;
            }
        });
        
        JScrollPane scrollTable = new JScrollPane(tblKardex);
        this.add(scrollTable, BorderLayout.CENTER);
        
        // --- 2. FORMULARIO REGISTRO MANUAL (ESTE) ---
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Registrar Ajuste Manual"));
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setPreferredSize(new Dimension(320, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Producto
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Producto:"), gbc);
        cmbProductos = new JComboBox<>();
        cmbProductos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(cmbProductos, gbc);
        
        // Tipo Movimiento
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Movimiento:"), gbc);
        cmbTipoMovimiento = new JComboBox<>(new String[]{"ENTRADA", "SALIDA"});
        cmbTipoMovimiento.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(cmbTipoMovimiento, gbc);
        
        // Cantidad
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Cantidad:"), gbc);
        txtCantidad = new JTextField();
        txtCantidad.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtCantidad, gbc);
        
        // Observación
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Obs:"), gbc);
        txtObservacion = new JTextField();
        txtObservacion.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtObservacion, gbc);
        
        // Botón
        btnRegistrar = new JButton(" Guardar Movimiento ");
        btnRegistrar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRegistrar.putClientProperty("FlatLaf.style", "background: #009688; foreground: #ffffff;");
        btnRegistrar.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 8, 8, 8);
        pnlForm.add(btnRegistrar, gbc);
        
        // Espaciador vertical
        gbc.gridy = 5; gbc.weighty = 1.0;
        pnlForm.add(Box.createGlue(), gbc);
        
        this.add(pnlForm, BorderLayout.EAST);
        
        // Evento botón guardar
        btnRegistrar.addActionListener(e -> guardarMovimientoManual());
    }

    private void cargarComboProductos() {
        cmbProductos.removeAllItems();
        List<Producto> lista = productoDAO.listarProductos();
        for (Producto prod : lista) {
            cmbProductos.addItem(prod);
        }
    }

    private void cargarKardex() {
        modeloTabla.setRowCount(0);
        List<Object[]> movimientos = inventarioDAO.obtenerMovimientosKardex();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (Object[] mov : movimientos) {
            Timestamp ts = (Timestamp) mov[4];
            modeloTabla.addRow(new Object[]{
                mov[0], // ID
                mov[1], // Nombre
                mov[2], // Tipo
                mov[3], // Cantidad
                ts != null ? sdf.format(ts) : "", // Fecha
                mov[5]  // Observación
            });
        }
    }

    private void guardarMovimientoManual() {
        Producto prod = (Producto) cmbProductos.getSelectedItem();
        if (prod == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String tipo = (String) cmbTipoMovimiento.getSelectedItem();
        String cantStr = txtCantidad.getText().trim();
        String obs = txtObservacion.getText().trim();
        
        if (!Validador.esNumeroEntero(cantStr)) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero positivo.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int cantidad = Integer.parseInt(cantStr);
        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a cero.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (Validador.esVacio(obs)) {
            JOptionPane.showMessageDialog(this, "Ingrese una observación detallada.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validar stock disponible para salidas
        if (tipo.equalsIgnoreCase("SALIDA")) {
            int stockDisponible = productoDAO.obtenerStock(prod.getIdProducto());
            if (stockDisponible < cantidad) {
                JOptionPane.showMessageDialog(this, 
                    "Stock insuficiente para registrar salida.\nStock disponible: " + stockDisponible, 
                    "Error de Ajuste", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        boolean exito = inventarioDAO.registrarMovimiento(prod.getIdProducto(), tipo, cantidad, obs);
        if (exito) {
            JOptionPane.showMessageDialog(this, "Ajuste de inventario guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            txtCantidad.setText("");
            txtObservacion.setText("");
            cargarKardex();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo registrar el movimiento.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
