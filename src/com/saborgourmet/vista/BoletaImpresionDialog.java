package com.saborgourmet.vista;

import com.saborgourmet.modelo.Comprobante;
import com.saborgourmet.modelo.DetallePedido;
import com.saborgourmet.modelo.Pago;
import com.saborgourmet.modelo.Pedido;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Diálogo para visualizar e imprimir/guardar el comprobante de venta (Boleta o Factura).
 * Hecho por Sergio Soto Torres.
 */
public class BoletaImpresionDialog extends JDialog {
    private JTextArea txtBoleta;
    private JButton btnGuardar;
    private JButton btnCerrar;
    private String contenidoBoleta;
    private String sugerenciaNombreArchivo;

    public BoletaImpresionDialog(Frame parent, Pedido pedido, Pago pago, Comprobante comprobante, 
                                 List<DetallePedido> detalles, String clienteNombre, String clienteDni, 
                                 String atendidoPor, String mesaNumero, double vuelto) {
        super(parent, "Comprobante de Venta - Sabor Gourmet", true);
        generarContenido(pedido, pago, comprobante, detalles, clienteNombre, clienteDni, atendidoPor, mesaNumero, vuelto);
        initComponents();
        configureDialog();
    }
    
    private void generarContenido(Pedido pedido, Pago pago, Comprobante comprobante, 
                                  List<DetallePedido> detalles, String clienteNombre, String clienteDni, 
                                  String atendidoPor, String mesaNumero, double vuelto) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("        RESTAURANTE SABOR GOURMET       \n");
        sb.append("             RUC: 20123456789           \n");
        sb.append("        Av. Alfredo Mendiola 3520       \n");
        sb.append("               Lima, Perú               \n");
        sb.append("========================================\n");
        sb.append(String.format("COMPROBANTE: %s\n", comprobante.getTipoComprobante()));
        sb.append(String.format("NÚMERO:      %s\n", comprobante.getNumeroComprobante()));
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sb.append(String.format("FECHA:       %s\n", sdf.format(comprobante.getFechaEmision())));
        sb.append(String.format("MESA:        Mesa %s\n", mesaNumero));
        sb.append(String.format("ATENDIDO POR: %s\n", atendidoPor));
        sb.append("========================================\n");
        sb.append(String.format("CLIENTE:     %s\n", clienteNombre.isEmpty() ? "PÚBLICO GENERAL" : clienteNombre));
        sb.append(String.format("DNI/RUC:     %s\n", clienteDni.isEmpty() ? "--------" : clienteDni));
        sb.append("========================================\n");
        sb.append(String.format("%-5s %-18s %-7s %-8s\n", "CANT", "PRODUCTO", "P.UNIT", "TOTAL"));
        sb.append("----------------------------------------\n");
        
        for (DetallePedido det : detalles) {
            String prodNombre = det.getProductoNombre();
            if (prodNombre.length() > 18) {
                prodNombre = prodNombre.substring(0, 15) + "...";
            }
            sb.append(String.format("%-5d %-18s %-7.2f %-8.2f\n", 
                det.getCantidad(), 
                prodNombre, 
                det.getPrecioUnitario(), 
                det.getSubtotal()
            ));
        }
        
        sb.append("========================================\n");
        sb.append(String.format("SUBTOTAL:                     S/. %6.2f\n", pedido.getSubtotal()));
        sb.append(String.format("IGV (18%%):                     S/. %6.2f\n", pedido.getIgv()));
        sb.append(String.format("TOTAL A PAGAR:                S/. %6.2f\n", pedido.getTotal()));
        sb.append("========================================\n");
        sb.append(String.format("MÉTODO DE PAGO:  %s\n", pago.getMetodoPago()));
        if (pago.getMetodoPago().equalsIgnoreCase("EFECTIVO")) {
            double recibido = pedido.getTotal() + vuelto;
            sb.append(String.format("EFECTIVO RECIB.: S/. %6.2f\n", recibido));
            sb.append(String.format("VUELTO:          S/. %6.2f\n", vuelto));
        }
        sb.append("========================================\n");
        sb.append("      ¡GRACIAS POR SU PREFERENCIA!      \n");
        sb.append("========================================\n");
        
        this.contenidoBoleta = sb.toString();
        this.sugerenciaNombreArchivo = comprobante.getTipoComprobante() + "_" + comprobante.getNumeroComprobante() + ".txt";
    }

    private void initComponents() {
        this.setLayout(new BorderLayout(10, 10));
        
        txtBoleta = new JTextArea(contenidoBoleta);
        txtBoleta.setFont(new Font("Courier New", Font.PLAIN, 12));
        txtBoleta.setEditable(false);
        txtBoleta.setMargin(new Insets(10, 15, 10, 15));
        
        JScrollPane scroll = new JScrollPane(txtBoleta);
        this.add(scroll, BorderLayout.CENTER);
        
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        pnlBotones.setBackground(new Color(245, 247, 250));
        pnlBotones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        
        btnGuardar = new JButton("💾 Guardar Boleta");
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGuardar.putClientProperty("FlatLaf.style", "background: #2196f3; foreground: #ffffff;");
        btnGuardar.setFocusPainted(false);
        
        btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        pnlBotones.add(btnGuardar);
        pnlBotones.add(btnCerrar);
        this.add(pnlBotones, BorderLayout.SOUTH);
        
        btnCerrar.addActionListener(e -> this.dispose());
        btnGuardar.addActionListener(e -> guardarArchivo());
    }
    
    private void configureDialog() {
        this.setSize(380, 560);
        this.setResizable(false);
        this.setLocationRelativeTo(getOwner());
    }
    
    private void guardarArchivo() {
        File folder = new File("comprobantes");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        
        String baseName = sugerenciaNombreArchivo.substring(0, sugerenciaNombreArchivo.lastIndexOf('.'));
        File destTxt = new File(folder, baseName + ".txt");
        File destPdf = new File(folder, baseName + ".pdf");
        
        try {
            // Guardar archivo de texto (.txt)
            try (FileWriter writer = new FileWriter(destTxt)) {
                writer.write(contenidoBoleta);
            }
            
            // Guardar archivo PDF (.pdf)
            com.saborgourmet.utilidades.MiniPDFCreator.crearPDF(destPdf.getAbsolutePath(), contenidoBoleta);
            
            JOptionPane.showMessageDialog(this, 
                "Comprobantes guardados exitosamente en la carpeta 'comprobantes':\n" +
                "- TXT: " + destTxt.getName() + "\n" +
                "- PDF: " + destPdf.getName() + "\n\nRuta: " + folder.getAbsolutePath(), 
                "Comprobante Guardado", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, 
                "Error al guardar los comprobantes: " + ex.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
