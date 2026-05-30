package com.saborgourmet.vista;

import com.saborgourmet.dao.ClienteDAO;
import com.saborgourmet.modelo.Cliente;
import com.saborgourmet.utilidades.Validador;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * JPanel autónomo para el Directorio de Clientes.
 * Permite visualizar, buscar y registrar clientes.
 */
public class ClientesVista extends JPanel {
    
    private JTable tblClientes;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    
    // Campos del formulario
    private JTextField txtDni;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtTelefono;
    private JTextField txtCorreo;
    private JTextField txtDireccion;
    private JButton btnRegistrar;
    
    private final ClienteDAO clienteDAO;

    public ClientesVista() {
        this.clienteDAO = new ClienteDAO();
        initComponents();
        cargarClientes();
    }

    private void initComponents() {
        this.setLayout(new BorderLayout(15, 15));
        this.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        this.setBackground(Color.WHITE);
        
        // --- PANEL SUPERIOR: TÍTULO Y BÚSQUEDA ---
        JPanel pnlNorte = new JPanel(new BorderLayout(10, 10));
        pnlNorte.setOpaque(false);
        
        JLabel lblTitulo = new JLabel("👥 DIRECTORIO DE CLIENTES DEL RESTAURANTE");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(new Color(38, 50, 56));
        pnlNorte.add(lblTitulo, BorderLayout.WEST);
        
        JPanel pnlBuscar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        pnlBuscar.setOpaque(false);
        pnlBuscar.add(new JLabel("Buscar Cliente:"));
        txtBuscar = new JTextField(20);
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pnlBuscar.add(txtBuscar);
        pnlNorte.add(pnlBuscar, BorderLayout.EAST);
        
        this.add(pnlNorte, BorderLayout.NORTH);
        
        // --- 1. TABLA (CENTRO) ---
        modeloTabla = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID Cli.", "DNI", "Nombre", "Apellido", "Teléfono", "Correo", "Dirección", "F. Registro"}
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        
        tblClientes = new JTable(modeloTabla);
        tblClientes.setRowHeight(25);
        tblClientes.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblClientes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        JScrollPane scrollTable = new JScrollPane(tblClientes);
        this.add(scrollTable, BorderLayout.CENTER);
        
        // Filtrado reactivo en la tabla
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modeloTabla);
        tblClientes.setRowSorter(sorter);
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
                    // Filtrar por DNI (columna 1), Nombre (columna 2) o Apellido (columna 3)
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 1, 2, 3));
                }
            }
        });
        
        // --- 2. FORMULARIO DE CLIENTE (ESTE) ---
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Registrar Nuevo Cliente"));
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setPreferredSize(new Dimension(320, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // DNI
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("DNI:"), gbc);
        txtDni = new JTextField();
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtDni, gbc);
        
        // Nombre
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Nombre:"), gbc);
        txtNombre = new JTextField();
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtNombre, gbc);
        
        // Apellido
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Apellido:"), gbc);
        txtApellido = new JTextField();
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtApellido, gbc);
        
        // Teléfono
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Teléfono:"), gbc);
        txtTelefono = new JTextField();
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtTelefono, gbc);
        
        // Correo
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Correo:"), gbc);
        txtCorreo = new JTextField();
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtCorreo, gbc);
        
        // Dirección
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Dirección:"), gbc);
        txtDireccion = new JTextField();
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtDireccion, gbc);
        
        // Botón Guardar
        btnRegistrar = new JButton(" Registrar Cliente ");
        btnRegistrar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRegistrar.putClientProperty("FlatLaf.style", "background: #009688; foreground: #ffffff;");
        btnRegistrar.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 6, 6, 6);
        pnlForm.add(btnRegistrar, gbc);
        
        // Espaciador vertical
        gbc.gridy = 7; gbc.weighty = 1.0;
        pnlForm.add(Box.createGlue(), gbc);
        
        this.add(pnlForm, BorderLayout.EAST);
        
        // Evento botón registrar
        btnRegistrar.addActionListener(e -> guardarCliente());
    }

    private void cargarClientes() {
        modeloTabla.setRowCount(0);
        List<Cliente> lista = clienteDAO.listarClientes();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        for (Cliente c : lista) {
            modeloTabla.addRow(new Object[]{
                c.getIdCliente(),
                c.getDni(),
                c.getNombre(),
                c.getApellido(),
                c.getTelefono() != null ? c.getTelefono() : "",
                c.getCorreo() != null ? c.getCorreo() : "",
                c.getDireccion() != null ? c.getDireccion() : "",
                c.getFechaRegistro() != null ? sdf.format(c.getFechaRegistro()) : ""
            });
        }
    }

    private void resetFormulario() {
        txtDni.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtDireccion.setText("");
    }

    private void guardarCliente() {
        String dni = txtDni.getText().trim();
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();
        String direccion = txtDireccion.getText().trim();
        
        if (!Validador.esDniValido(dni)) {
            JOptionPane.showMessageDialog(this, "El DNI debe tener exactamente 8 dígitos.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (Validador.esVacio(nombre) || Validador.esVacio(apellido)) {
            JOptionPane.showMessageDialog(this, "Nombre y Apellido son obligatorios.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Verificar si ya existe el DNI
        if (clienteDAO.buscarPorDni(dni) != null) {
            JOptionPane.showMessageDialog(this, "Ya existe un cliente registrado con este número de DNI.", "DNI Duplicado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Cliente c = new Cliente();
        c.setDni(dni);
        c.setNombre(nombre);
        c.setApellido(apellido);
        c.setTelefono(telefono);
        c.setCorreo(correo);
        c.setDireccion(direccion);
        c.setFechaRegistro(new Timestamp(System.currentTimeMillis()));
        
        int genId = clienteDAO.insertarCliente(c);
        if (genId != -1) {
            JOptionPane.showMessageDialog(this, "Cliente registrado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            resetFormulario();
            cargarClientes();
        } else {
            JOptionPane.showMessageDialog(this, "Fallo al registrar cliente en base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
