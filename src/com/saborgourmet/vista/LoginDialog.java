package com.saborgourmet.vista;

import com.saborgourmet.dao.UsuarioDAO;
import com.saborgourmet.modelo.Usuario;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.SQLException;

/**
 * Diálogo de Login para autenticar usuarios en el sistema "Sabor Gourmet".
 */
public class LoginDialog extends JDialog {
    private JTextField txtUsuario;
    private JPasswordField txtContrasenia;
    private JButton btnAcceder;
    private JButton btnCancelar;
    
    private Usuario usuarioAutenticado;
    private final UsuarioDAO usuarioDAO;

    public LoginDialog(Frame parent) {
        super(parent, "Iniciar Sesión - Sabor Gourmet", true);
        this.usuarioDAO = new UsuarioDAO();
        initComponents();
        configureDialog();
        setupListeners();
    }
    
    private void initComponents() {
        this.setLayout(new BorderLayout(10, 10));
        
        // Panel del encabezado con logo o título
        JPanel pnlHeader = new JPanel();
        pnlHeader.setBackground(new Color(33, 150, 243));
        pnlHeader.setPreferredSize(new Dimension(0, 70));
        pnlHeader.setLayout(new GridBagLayout());
        JLabel lblTitulo = new JLabel("SABOR GOURMET POS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        pnlHeader.add(lblTitulo);
        this.add(pnlHeader, BorderLayout.NORTH);
        
        // Panel central: Formulario
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Campo: Usuario
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Usuario:"), gbc);
        
        txtUsuario = new JTextField(15);
        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.7;
        pnlForm.add(txtUsuario, gbc);
        
        // Campo: Contraseña
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Contraseña:"), gbc);
        
        txtContrasenia = new JPasswordField(15);
        txtContrasenia.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.7;
        pnlForm.add(txtContrasenia, gbc);
        
        // Créditos del desarrollador
        JLabel lblCredito = new JLabel("Hecho por Sergio Soto Torres", SwingConstants.CENTER);
        lblCredito.setFont(new Font("Segoe UI", Font.ITALIC, 9));
        lblCredito.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 8, 0, 8);
        pnlForm.add(lblCredito, gbc);
        
        this.add(pnlForm, BorderLayout.CENTER);
        
        // Panel inferior: Botones
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btnAcceder = new JButton("Acceder");
        btnAcceder.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAcceder.setBackground(new Color(46, 125, 50));
        btnAcceder.setForeground(Color.WHITE);
        
        btnCancelar = new JButton("Cancelar");
        btnCancelar.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        pnlButtons.add(btnAcceder);
        pnlButtons.add(btnCancelar);
        this.add(pnlButtons, BorderLayout.SOUTH);
    }
    
    private void configureDialog() {
        this.setSize(380, 250);
        this.setResizable(false);
        this.setLocationRelativeTo(null);
    }
    
    private void setupListeners() {
        // Al pulsar Cancelar
        btnCancelar.addActionListener(e -> {
            usuarioAutenticado = null;
            this.dispose();
        });
        
        // Al pulsar Acceder (o dar Enter en el password field)
        ActionListener loginAction = e -> ejecutarLogin();
        btnAcceder.addActionListener(loginAction);
        txtContrasenia.addActionListener(loginAction);
        txtUsuario.addActionListener(loginAction);
    }
    
    private void ejecutarLogin() {
        String userStr = txtUsuario.getText().trim();
        String passStr = new String(txtContrasenia.getPassword()).trim();
        
        if (userStr.isEmpty() || passStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe completar todos los campos.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Validar contra la BD usando UsuarioDAO con captura de excepciones de conexión
        try {
            Usuario usuario = usuarioDAO.login(userStr, passStr);
            if (usuario != null) {
                usuarioAutenticado = usuario;
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos, o usuario inactivo.", "Error de Acceso", JOptionPane.ERROR_MESSAGE);
                txtContrasenia.setText("");
                txtContrasenia.requestFocus();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Error al conectar con la Base de Datos:\n" + ex.getMessage() + 
                "\n\nVerifica que MySQL esté iniciado en el puerto 3307 y la base de datos se llame 'restaurante_sabor_gourmet'.", 
                "Error de Base de Datos", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public Usuario getUsuarioAutenticado() {
        return usuarioAutenticado;
    }
    
    // Getters públicos para personalización o testing
    public JTextField getTxtUsuario() { return txtUsuario; }
    public JPasswordField getTxtContrasenia() { return txtContrasenia; }
    public JButton getBtnAcceder() { return btnAcceder; }
    public JButton getBtnCancelar() { return btnCancelar; }
}
