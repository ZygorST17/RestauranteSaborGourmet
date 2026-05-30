package com.saborgourmet.vista;

import com.saborgourmet.modelo.Producto;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Diálogo modal para la selección múltiple de productos del catálogo.
 * Permite marcar casillas de verificación, definir cantidades de forma individual
 * y filtrar la lista en tiempo real por nombre del producto.
 */
public class CatalogoProductosDialog extends JDialog {
    
    private JTextField txtBuscar;
    private JTable tblProductos;
    private DefaultTableModel modeloTabla;
    private JButton btnAgregar;
    private JButton btnCancelar;
    
    private final List<Producto> productos;
    private final List<SeleccionProducto> seleccionados;
    private boolean confirmado = false;

    public static class SeleccionProducto {
        private final Producto producto;
        private final int cantidad;

        public SeleccionProducto(Producto producto, int cantidad) {
            this.producto = producto;
            this.cantidad = cantidad;
        }

        public Producto getProducto() { return producto; }
        public int getCantidad() { return cantidad; }
    }

    public CatalogoProductosDialog(Frame parent, List<Producto> productos) {
        super(parent, "Catálogo de Productos - Selección Múltiple", true);
        this.productos = productos;
        this.seleccionados = new ArrayList<>();
        
        initComponents();
        cargarProductos();
        configureDialog();
    }

    private void initComponents() {
        this.setLayout(new BorderLayout(10, 10));
        
        // --- 1. PANEL SUPERIOR: BÚSQUEDA ---
        JPanel pnlHeader = new JPanel(new BorderLayout(10, 10));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        pnlHeader.setBackground(new Color(245, 247, 250));
        
        JLabel lblTitulo = new JLabel("Seleccione los productos y defina las cantidades:");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitulo.setForeground(new Color(55, 71, 79));
        pnlHeader.add(lblTitulo, BorderLayout.NORTH);
        
        JPanel pnlFiltro = new JPanel(new BorderLayout(5, 0));
        pnlFiltro.setOpaque(false);
        pnlFiltro.add(new JLabel("Filtrar Producto: "), BorderLayout.WEST);
        
        txtBuscar = new JTextField();
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pnlFiltro.add(txtBuscar, BorderLayout.CENTER);
        
        pnlHeader.add(pnlFiltro, BorderLayout.SOUTH);
        this.add(pnlHeader, BorderLayout.NORTH);
        
        // --- 2. PANEL CENTRAL: TABLA DE PRODUCTOS ---
        modeloTabla = new DefaultTableModel(
            new Object[][]{},
            new String[]{"✔", "ID", "Producto", "Precio", "Cantidad"}
        ) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class;
                if (columnIndex == 4) return Integer.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return columnIndex == 0 || columnIndex == 4; // Solo check y cantidad editables
            }
        };
        
        tblProductos = new JTable(modeloTabla);
        tblProductos.setRowHeight(28);
        tblProductos.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblProductos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // Ancho de columnas
        tblProductos.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblProductos.getColumnModel().getColumn(1).setPreferredWidth(40);
        tblProductos.getColumnModel().getColumn(2).setPreferredWidth(220);
        tblProductos.getColumnModel().getColumn(3).setPreferredWidth(80);
        tblProductos.getColumnModel().getColumn(4).setPreferredWidth(80);
        
        JScrollPane scrollTable = new JScrollPane(tblProductos);
        scrollTable.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        this.add(scrollTable, BorderLayout.CENTER);
        
        // Filtrado reactivo en la tabla
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modeloTabla);
        tblProductos.setRowSorter(sorter);
        txtBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            
            private void filtrar() {
                String text = txtBuscar.getText().trim();
                if (text.length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 2));
                }
            }
        });
        
        // --- 3. PANEL INFERIOR: ACCIONES ---
        JPanel pnlAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        pnlAcciones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 224, 230)));
        pnlAcciones.setBackground(Color.WHITE);
        
        btnAgregar = new JButton(" Añadir Seleccionados ");
        btnAgregar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAgregar.putClientProperty("FlatLaf.style", "background: #2196f3; foreground: #ffffff;");
        btnAgregar.setFocusPainted(false);
        pnlAcciones.add(btnAgregar);
        
        btnCancelar = new JButton("Cancelar");
        pnlAcciones.add(btnCancelar);
        
        this.add(pnlAcciones, BorderLayout.SOUTH);
        
        // Listeners de botones
        btnCancelar.addActionListener(e -> dispose());
        btnAgregar.addActionListener(e -> procesarSeleccion());
    }

    private void configureDialog() {
        this.setSize(520, 480);
        this.setMinimumSize(new Dimension(500, 400));
        this.setLocationRelativeTo(getOwner());
    }

    private void cargarProductos() {
        modeloTabla.setRowCount(0);
        for (Producto prod : productos) {
            modeloTabla.addRow(new Object[]{
                false, // check
                prod.getIdProducto(),
                prod.getNombreProducto(),
                String.format("S/. %.2f", prod.getPrecio()),
                1 // cantidad inicial
            });
        }
    }

    private void procesarSeleccion() {
        // Asegurar que la edición de celda actual se guarde antes de leer valores
        if (tblProductos.isEditing()) {
            tblProductos.getCellEditor().stopCellEditing();
        }
        
        seleccionados.clear();
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            Boolean check = (Boolean) modeloTabla.getValueAt(i, 0);
            if (check != null && check) {
                int idProducto = (Integer) modeloTabla.getValueAt(i, 1);
                Integer cantidad = (Integer) modeloTabla.getValueAt(i, 4);
                
                if (cantidad == null || cantidad <= 0) {
                    JOptionPane.showMessageDialog(this, 
                        "La cantidad debe ser mayor a 0 para el producto ID: " + idProducto, 
                        "Cantidad Inválida", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Encontrar el producto original
                Producto prodMatch = null;
                for (Producto p : productos) {
                    if (p.getIdProducto() == idProducto) {
                        prodMatch = p;
                        break;
                    }
                }
                
                if (prodMatch != null) {
                    seleccionados.add(new SeleccionProducto(prodMatch, cantidad));
                }
            }
        }
        
        if (seleccionados.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Debe seleccionar al menos un producto marcando su casilla (✔).", 
                "Ningún Producto Seleccionado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        confirmado = true;
        dispose();
    }

    public boolean isConfirmado() { return confirmado; }
    public List<SeleccionProducto> getSeleccionados() { return seleccionados; }
}
