package com.saborgourmet.vista;

import javax.swing.*;
import java.awt.*;

/**
 * Diálogo modal para registrar el cobro de un pedido.
 * Mapeado exactamente con el esquema de base de datos provisto.
 */
public class PagoDialog extends JDialog {
    
    private final double totalAPagar;
    
    // Componentes del cobro
    private JTextField txtMontoPagar;
    private JComboBox<String> cmbMetodoPago;
    private JTextField txtEfectivoRecibido;
    private JTextField txtVuelto;
    
    // Datos del cliente (Alineado a la tabla clientes)
    private JTextField txtDniCliente; // Solo DNI según tabla de clientes
    private JButton btnBuscarCliente;
    private JTextField txtNombreCliente;
    private JTextField txtApellidoCliente; // Mapeado de 'apellido'
    private JTextField txtTelefonoCliente;
    private JTextField txtCorreoCliente; // Mapeado de 'correo'
    private JTextField txtDireccionCliente;
    
    // Comprobante
    private JComboBox<String> cmbTipoComprobante;
    private JTextField txtNumeroComprobante; // Mapeado de 'numero_comprobante'
    
    // Botones finales
    private JButton btnProcesarPago;
    private JButton btnCancelar;

    public PagoDialog(Frame parent, double totalAPagar) {
        super(parent, "Procesar Cobro - Sabor Gourmet", true);
        this.totalAPagar = totalAPagar;
        initComponents();
        configureDialog();
    }
    
    private void initComponents() {
        this.setLayout(new BorderLayout(10, 10));
        
        // --- 1. PANEL CENTRAL: FORMULARIO ---
        JPanel pnlContenido = new JPanel();
        pnlContenido.setLayout(new BoxLayout(pnlContenido, BoxLayout.Y_AXIS));
        pnlContenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // --- SECCIÓN A: DETALLES DEL COBRO ---
        JPanel pnlCobro = new JPanel(new GridLayout(4, 2, 8, 8));
        pnlCobro.setBorder(BorderFactory.createTitledBorder("Información de Pago"));
        
        pnlCobro.add(new JLabel("Monto Total a Pagar (S/):"));
        txtMontoPagar = new JTextField(String.format("%.2f", totalAPagar));
        txtMontoPagar.setEditable(false);
        txtMontoPagar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtMontoPagar.setHorizontalAlignment(JTextField.RIGHT);
        pnlCobro.add(txtMontoPagar);
        
        pnlCobro.add(new JLabel("Método de Pago:"));
        cmbMetodoPago = new JComboBox<>(new String[]{"EFECTIVO", "TARJETA", "YAPE", "PLIN"});
        pnlCobro.add(cmbMetodoPago);
        
        pnlCobro.add(new JLabel("Efectivo Recibido (S/):"));
        txtEfectivoRecibido = new JTextField();
        txtEfectivoRecibido.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtEfectivoRecibido.setHorizontalAlignment(JTextField.RIGHT);
        pnlCobro.add(txtEfectivoRecibido);
        
        pnlCobro.add(new JLabel("Vuelto (S/):"));
        txtVuelto = new JTextField("0.00");
        txtVuelto.setEditable(false);
        txtVuelto.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtVuelto.setForeground(new Color(46, 125, 50));
        txtVuelto.setHorizontalAlignment(JTextField.RIGHT);
        pnlCobro.add(txtVuelto);
        
        pnlContenido.add(pnlCobro);
        pnlContenido.add(Box.createVerticalStrut(10));
        
        // --- SECCIÓN B: DATOS DEL CLIENTE ---
        JPanel pnlCliente = new JPanel(new GridBagLayout());
        pnlCliente.setBorder(BorderFactory.createTitledBorder("Datos del Cliente (DNI obligatorio para Comprobante)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new java.awt.Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Fila 1: DNI
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.25;
        pnlCliente.add(new JLabel("DNI:"), gbc);
        
        txtDniCliente = new JTextField();
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.50;
        pnlCliente.add(txtDniCliente, gbc);
        
        btnBuscarCliente = new JButton("Buscar");
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.25;
        pnlCliente.add(btnBuscarCliente, gbc);
        
        // Fila 2: Nombre
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.25;
        pnlCliente.add(new JLabel("Nombre:"), gbc);
        txtNombreCliente = new JTextField();
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.75; gbc.gridwidth = 2;
        pnlCliente.add(txtNombreCliente, gbc);
        
        // Fila 3: Apellido
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.25;
        pnlCliente.add(new JLabel("Apellido:"), gbc);
        txtApellidoCliente = new JTextField();
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.75; gbc.gridwidth = 2;
        pnlCliente.add(txtApellidoCliente, gbc);
        
        // Fila 4: Teléfono y Correo
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.25;
        pnlCliente.add(new JLabel("Teléfono:"), gbc);
        txtTelefonoCliente = new JTextField();
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 0.75; gbc.gridwidth = 2;
        pnlCliente.add(txtTelefonoCliente, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.25;
        pnlCliente.add(new JLabel("Correo:"), gbc);
        txtCorreoCliente = new JTextField();
        gbc.gridx = 1; gbc.gridy = 4; gbc.weightx = 0.75; gbc.gridwidth = 2;
        pnlCliente.add(txtCorreoCliente, gbc);
        
        // Fila 5: Dirección
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.25;
        pnlCliente.add(new JLabel("Dirección:"), gbc);
        txtDireccionCliente = new JTextField();
        gbc.gridx = 1; gbc.gridy = 5; gbc.weightx = 0.75; gbc.gridwidth = 2;
        pnlCliente.add(txtDireccionCliente, gbc);
        
        pnlContenido.add(pnlCliente);
        pnlContenido.add(Box.createVerticalStrut(10));
        
        // --- SECCIÓN C: DATOS DEL COMPROBANTE ---
        JPanel pnlComprobante = new JPanel(new GridLayout(2, 2, 8, 8));
        pnlComprobante.setBorder(BorderFactory.createTitledBorder("Tipo de Comprobante"));
        
        pnlComprobante.add(new JLabel("Tipo:"));
        cmbTipoComprobante = new JComboBox<>(new String[]{"BOLETA", "FACTURA"});
        pnlComprobante.add(cmbTipoComprobante);
        
        pnlComprobante.add(new JLabel("N° Comprobante:"));
        txtNumeroComprobante = new JTextField();
        txtNumeroComprobante.setEditable(false);
        pnlComprobante.add(txtNumeroComprobante);
        
        pnlContenido.add(pnlComprobante);
        
        this.add(pnlContenido, BorderLayout.CENTER);
        
        // --- 2. PANEL DE BOTONES (SUR) ---
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        pnlBotones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        
        btnProcesarPago = new JButton("Procesar Pago");
        btnProcesarPago.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnProcesarPago.setBackground(new Color(46, 125, 50));
        btnProcesarPago.setForeground(Color.WHITE);
        btnProcesarPago.putClientProperty("JButton.buttonType", "flat");
        pnlBotones.add(btnProcesarPago);
        
        btnCancelar = new JButton("Cancelar");
        pnlBotones.add(btnCancelar);
        
        this.add(pnlBotones, BorderLayout.SOUTH);
    }
    
    private void configureDialog() {
        this.setSize(460, 620);
        this.setResizable(false);
        this.setLocationRelativeTo(getOwner());
    }
    
    // --- GETTERS Y SETTERS ---
    
    public double getTotalAPagar() {
        return totalAPagar;
    }

    public JTextField getTxtMontoPagar() {
        return txtMontoPagar;
    }

    public JComboBox<String> getCmbMetodoPago() {
        return cmbMetodoPago;
    }

    public JTextField getTxtEfectivoRecibido() {
        return txtEfectivoRecibido;
    }

    public JTextField getTxtVuelto() {
        return txtVuelto;
    }

    public JTextField getTxtDniCliente() {
        return txtDniCliente;
    }

    public JButton getBtnBuscarCliente() {
        return btnBuscarCliente;
    }

    public JTextField getTxtNombreCliente() {
        return txtNombreCliente;
    }

    public JTextField getTxtApellidoCliente() {
        return txtApellidoCliente;
    }

    public JTextField getTxtTelefonoCliente() {
        return txtTelefonoCliente;
    }

    public JTextField getTxtCorreoCliente() {
        return txtCorreoCliente;
    }

    public JTextField getTxtDireccionCliente() {
        return txtDireccionCliente;
    }

    public JComboBox<String> getCmbTipoComprobante() {
        return cmbTipoComprobante;
    }

    public JTextField getTxtNumeroComprobante() {
        return txtNumeroComprobante;
    }

    public JButton getBtnProcesarPago() {
        return btnProcesarPago;
    }

    public JButton getBtnCancelar() {
        return btnCancelar;
    }
}
