package com.saborgourmet.vista;

import com.saborgourmet.dao.ReportesDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * JPanel autónomo para visualizar Reportes y Estadísticas del restaurante.
 * Muestra el Top de productos más vendidos y las últimas ventas en tablas.
 */
public class ReportesVista extends JPanel {
    
    private JTable tblTopProductos;
    private DefaultTableModel modeloTop;
    
    private JTable tblUltimasVentas;
    private DefaultTableModel modeloVentas;
    
    private final ReportesDAO reportesDAO;

    public ReportesVista() {
        this.reportesDAO = new ReportesDAO();
        initComponents();
        cargarDatosReporte();
    }

    private void initComponents() {
        this.setLayout(new BorderLayout(15, 15));
        this.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        this.setBackground(Color.WHITE);
        
        // --- TÍTULO ---
        JLabel lblTitulo = new JLabel("📊 REPORTES Y ESTADÍSTICAS GENERALES DE VENTAS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(new Color(38, 50, 56));
        this.add(lblTitulo, BorderLayout.NORTH);
        
        // --- CONTENIDO ---
        JPanel pnlContenido = new JPanel(new GridLayout(2, 1, 15, 15));
        pnlContenido.setOpaque(false);
        
        // 1. Panel Superior: Top Productos
        JPanel pnlTop = new JPanel(new BorderLayout(10, 10));
        pnlTop.setBackground(Color.WHITE);
        pnlTop.setBorder(BorderFactory.createTitledBorder("Top 5 - Productos más Vendidos"));
        
        modeloTop = new DefaultTableModel(
            new Object[][]{},
            new String[]{"Producto", "Cantidad Vendida", "Ingresos Totales (S/.)"}
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        
        tblTopProductos = new JTable(modeloTop);
        tblTopProductos.setRowHeight(24);
        tblTopProductos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblTopProductos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlTop.add(new JScrollPane(tblTopProductos), BorderLayout.CENTER);
        pnlContenido.add(pnlTop);
        
        // 2. Panel Inferior: Últimas Ventas
        JPanel pnlVentas = new JPanel(new BorderLayout(10, 10));
        pnlVentas.setBackground(Color.WHITE);
        pnlVentas.setBorder(BorderFactory.createTitledBorder("Historial de Últimas 10 Ventas Realizadas"));
        
        modeloVentas = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID Pedido", "Cliente", "Ubicación", "Método de Pago", "Monto Cobrado (S/.)", "Fecha Pago"}
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        
        tblUltimasVentas = new JTable(modeloVentas);
        tblUltimasVentas.setRowHeight(24);
        tblUltimasVentas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblUltimasVentas.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlVentas.add(new JScrollPane(tblUltimasVentas), BorderLayout.CENTER);
        pnlContenido.add(pnlVentas);
        
        this.add(pnlContenido, BorderLayout.CENTER);
    }

    private void cargarDatosReporte() {
        // Cargar Top Productos
        modeloTop.setRowCount(0);
        List<Object[]> topProd = reportesDAO.obtenerTopProductos();
        for (Object[] row : topProd) {
            modeloTop.addRow(new Object[]{
                row[0], // Nombre
                row[1], // Cantidad
                String.format("S/. %.2f", (Double) row[2]) // Monto
            });
        }
        
        // Cargar Últimas Ventas
        modeloVentas.setRowCount(0);
        List<Object[]> ventas = reportesDAO.obtenerUltimasVentas();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (Object[] row : ventas) {
            Timestamp ts = (Timestamp) row[5];
            modeloVentas.addRow(new Object[]{
                row[0], // ID Pedido
                row[1], // Cliente
                row[2], // Mesa
                row[3], // Metodo
                String.format("S/. %.2f", (Double) row[4]), // Monto
                ts != null ? sdf.format(ts) : ""
            });
        }
    }
}
