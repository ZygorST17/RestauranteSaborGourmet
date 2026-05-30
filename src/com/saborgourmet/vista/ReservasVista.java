package com.saborgourmet.vista;

import com.saborgourmet.dao.ClienteDAO;
import com.saborgourmet.dao.MesaDAO;
import com.saborgourmet.dao.ReservaDAO;
import com.saborgourmet.modelo.Cliente;
import com.saborgourmet.modelo.Mesa;
import com.saborgourmet.modelo.Reserva;
import com.saborgourmet.utilidades.Validador;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * JPanel autónomo para el Control y Gestión de Reservas.
 * Permite registrar reservas buscando o agregando clientes al instante,
 * y muestra la lista de reservas registradas.
 */
public class ReservasVista extends JPanel {
    
    private JTable tblReservas;
    private DefaultTableModel modeloTabla;
    
    // Campos del formulario
    private JTextField txtDni;
    private JButton btnBuscarCliente;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JComboBox<Mesa> cmbMesas;
    private JTextField txtFecha;
    private JTextField txtHora;
    private JTextField txtPersonas;
    private JComboBox<String> cmbEstado;
    private JTextField txtObservaciones;
    private JButton btnGuardar;
    
    private final ReservaDAO reservaDAO;
    private final ClienteDAO clienteDAO;
    private final MesaDAO mesaDAO;
    
    private Cliente clienteEncontrado = null;

    public ReservasVista() {
        this.reservaDAO = new ReservaDAO();
        this.clienteDAO = new ClienteDAO();
        this.mesaDAO = new MesaDAO();
        
        initComponents();
        cargarComboMesas();
        cargarReservas();
        resetFormulario();
    }

    private void initComponents() {
        this.setLayout(new BorderLayout(15, 15));
        this.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        this.setBackground(Color.WHITE);
        
        // --- TÍTULO ---
        JLabel lblTitulo = new JLabel("📅 CONTROL DE RESERVAS DE MESAS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(new Color(38, 50, 56));
        this.add(lblTitulo, BorderLayout.NORTH);
        
        // --- 1. TABLA (CENTRO) ---
        modeloTabla = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID Res.", "Cliente", "Mesa", "Fecha", "Hora", "Cant. Personas", "Estado", "Obs."}
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        
        tblReservas = new JTable(modeloTabla);
        tblReservas.setRowHeight(25);
        tblReservas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblReservas.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        JScrollPane scrollTable = new JScrollPane(tblReservas);
        this.add(scrollTable, BorderLayout.CENTER);
        
        // --- 2. FORMULARIO REGISTRO (ESTE) ---
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Registrar Nueva Reserva"));
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setPreferredSize(new Dimension(360, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // DNI Cliente
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("DNI Cliente:"), gbc);
        
        JPanel pnlDni = new JPanel(new BorderLayout(5, 0));
        pnlDni.setOpaque(false);
        txtDni = new JTextField();
        pnlDni.add(txtDni, BorderLayout.CENTER);
        btnBuscarCliente = new JButton("Buscar");
        btnBuscarCliente.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        pnlDni.add(btnBuscarCliente, BorderLayout.EAST);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(pnlDni, gbc);
        
        // Nombre Cliente
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Nombre:"), gbc);
        txtNombre = new JTextField();
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtNombre, gbc);
        
        // Apellido Cliente
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Apellido:"), gbc);
        txtApellido = new JTextField();
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtApellido, gbc);
        
        // Mesa
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Mesa:"), gbc);
        cmbMesas = new JComboBox<>();
        cmbMesas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(cmbMesas, gbc);
        
        // Fecha Reserva
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Fecha (AAAA-MM-DD):"), gbc);
        txtFecha = new JTextField();
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtFecha, gbc);
        
        // Hora Reserva
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Hora (HH:MM):"), gbc);
        txtHora = new JTextField();
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtHora, gbc);
        
        // Cant. Personas
        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Personas:"), gbc);
        txtPersonas = new JTextField("2");
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtPersonas, gbc);
        
        // Estado
        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Estado:"), gbc);
        cmbEstado = new JComboBox<>(new String[]{"RESERVADO", "CONFIRMADO", "CANCELADO"});
        cmbEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(cmbEstado, gbc);
        
        // Observaciones
        gbc.gridx = 0; gbc.gridy = 8; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Obs:"), gbc);
        txtObservaciones = new JTextField();
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnlForm.add(txtObservaciones, gbc);
        
        // Botón Guardar
        btnGuardar = new JButton(" Guardar Reserva ");
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGuardar.putClientProperty("FlatLaf.style", "background: #009688; foreground: #ffffff;");
        btnGuardar.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        pnlForm.add(btnGuardar, gbc);
        
        // Espaciador vertical
        gbc.gridy = 10; gbc.weighty = 1.0;
        pnlForm.add(Box.createGlue(), gbc);
        
        this.add(pnlForm, BorderLayout.EAST);
        
        // Listeners
        btnBuscarCliente.addActionListener(e -> buscarClientePorDni());
        btnGuardar.addActionListener(e -> guardarReserva());
    }

    private void cargarComboMesas() {
        cmbMesas.removeAllItems();
        List<Mesa> lista = mesaDAO.listarMesas();
        for (Mesa m : lista) {
            cmbMesas.addItem(m);
        }
    }

    private void cargarReservas() {
        modeloTabla.setRowCount(0);
        List<Reserva> lista = reservaDAO.listarReservas();
        SimpleDateFormat sdfFecha = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdfHora = new SimpleDateFormat("HH:mm");
        for (Reserva r : lista) {
            modeloTabla.addRow(new Object[]{
                r.getIdReserva(),
                r.getClienteNombre(),
                "Mesa " + r.getMesaNumero(),
                r.getFechaReserva() != null ? sdfFecha.format(r.getFechaReserva()) : "",
                r.getHoraReserva() != null ? sdfHora.format(r.getHoraReserva()) : "",
                r.getCantidadPersonas(),
                r.getEstado(),
                r.getObservaciones()
            });
        }
    }

    private void resetFormulario() {
        txtDni.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtNombre.setEditable(true);
        txtApellido.setEditable(true);
        
        // Fechas por defecto
        SimpleDateFormat sdfF = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdfH = new SimpleDateFormat("HH:mm");
        txtFecha.setText(sdfF.format(new java.util.Date()));
        txtHora.setText("20:00");
        txtPersonas.setText("2");
        txtObservaciones.setText("");
        cmbEstado.setSelectedIndex(0);
        
        clienteEncontrado = null;
    }

    private void buscarClientePorDni() {
        String dni = txtDni.getText().trim();
        if (!Validador.esDniValido(dni)) {
            JOptionPane.showMessageDialog(this, "Ingrese un DNI válido de 8 dígitos.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Cliente c = clienteDAO.buscarPorDni(dni);
        if (c != null) {
            clienteEncontrado = c;
            txtNombre.setText(c.getNombre());
            txtApellido.setText(c.getApellido());
            txtNombre.setEditable(false);
            txtApellido.setEditable(false);
            JOptionPane.showMessageDialog(this, "Cliente encontrado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } else {
            clienteEncontrado = null;
            txtNombre.setText("");
            txtApellido.setText("");
            txtNombre.setEditable(true);
            txtApellido.setEditable(true);
            JOptionPane.showMessageDialog(this, "Cliente no existe. Complete el Nombre y Apellido para registrarlo al guardar.", "Cliente Nuevo", JOptionPane.INFORMATION_MESSAGE);
            txtNombre.requestFocus();
        }
    }

    private void guardarReserva() {
        String dni = txtDni.getText().trim();
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String fechaStr = txtFecha.getText().trim();
        String horaStr = txtHora.getText().trim();
        String personasStr = txtPersonas.getText().trim();
        String estado = (String) cmbEstado.getSelectedItem();
        String obs = txtObservaciones.getText().trim();
        
        if (!Validador.esDniValido(dni)) {
            JOptionPane.showMessageDialog(this, "El DNI del cliente debe tener 8 dígitos.", "Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (Validador.esVacio(nombre) || Validador.esVacio(apellido)) {
            JOptionPane.showMessageDialog(this, "Debe completar Nombre y Apellido del Cliente.", "Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Mesa mesa = (Mesa) cmbMesas.getSelectedItem();
        if (mesa == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una mesa.", "Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validar formato de fecha y hora
        Date fechaRes;
        try {
            fechaRes = Date.valueOf(fechaStr);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Use AAAA-MM-DD.", "Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Time horaRes;
        try {
            // Permitir formato HH:mm y añadir :00
            if (horaStr.length() == 5) {
                horaStr += ":00";
            }
            horaRes = Time.valueOf(horaStr);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Formato de hora inválido. Use HH:MM.", "Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!Validador.esNumeroEntero(personasStr)) {
            JOptionPane.showMessageDialog(this, "Cantidad de personas inválida.", "Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int personas = Integer.parseInt(personasStr);
        
        // 1. Registrar Cliente si no existe
        int idCliente;
        if (clienteEncontrado != null) {
            idCliente = clienteEncontrado.getIdCliente();
        } else {
            Cliente cli = new Cliente();
            cli.setNombre(nombre);
            cli.setApellido(apellido);
            cli.setDni(dni);
            cli.setFechaRegistro(new Timestamp(System.currentTimeMillis()));
            
            int genId = clienteDAO.insertarCliente(cli);
            if (genId == -1) {
                JOptionPane.showMessageDialog(this, "Fallo al registrar el cliente.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            idCliente = genId;
        }
        
        // Validar conflicto de reserva en la misma fecha y hora (mínimo 2 horas de diferencia)
        Reserva conflictiva = reservaDAO.obtenerReservaConflictiva(mesa.getIdMesa(), fechaRes, horaRes);
        if (conflictiva != null) {
            SimpleDateFormat sdfHora = new SimpleDateFormat("HH:mm");
            String horaConflictivaStr = sdfHora.format(conflictiva.getHoraReserva());
            JOptionPane.showMessageDialog(this, 
                "Conflicto de Horario: La mesa número " + mesa.getNumeroMesa() + 
                " ya tiene una reserva activa a las " + horaConflictivaStr + " para la fecha " + fechaStr + ".\n" +
                "Debe haber una diferencia mínima de 2 horas entre reservas de la misma mesa.", 
                "Conflicto de Reserva", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 2. Registrar Reserva
        Reserva res = new Reserva();
        res.setIdCliente(idCliente);
        res.setIdMesa(mesa.getIdMesa());
        res.setFechaReserva(fechaRes);
        res.setHoraReserva(horaRes);
        res.setCantidadPersonas(personas);
        res.setEstado(estado);
        res.setObservaciones(obs);
        
        boolean exito = reservaDAO.registrarReserva(res);
        if (exito) {
            JOptionPane.showMessageDialog(this, "Reserva registrada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            resetFormulario();
            cargarReservas();
        } else {
            JOptionPane.showMessageDialog(this, "Error al guardar la reserva.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
