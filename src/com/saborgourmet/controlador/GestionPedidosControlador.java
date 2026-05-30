package com.saborgourmet.controlador;

import com.saborgourmet.dao.ClienteDAO;
import com.saborgourmet.dao.MesaDAO;
import com.saborgourmet.dao.PedidoDAO;
import com.saborgourmet.dao.ProductoDAO;
import com.saborgourmet.modelo.Cliente;
import com.saborgourmet.modelo.Comprobante;
import com.saborgourmet.modelo.DetallePedido;
import com.saborgourmet.modelo.Mesa;
import com.saborgourmet.modelo.Pago;
import com.saborgourmet.modelo.Pedido;
import com.saborgourmet.modelo.Producto;
import com.saborgourmet.modelo.Usuario;
import com.saborgourmet.utilidades.Validador;
import com.saborgourmet.vista.GestionPedidosVista;
import com.saborgourmet.vista.PagoDialog;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Controlador principal que orquesta el flujo de negocio del Módulo de Pedidos por Mesa.
 * Alineado exactamente con el esquema de base de datos provisto.
 */
public class GestionPedidosControlador {
    private final GestionPedidosVista vista;
    
    // DAOs
    private final MesaDAO mesaDAO;
    private final ProductoDAO productoDAO;
    private final PedidoDAO pedidoDAO;
    private final ClienteDAO clienteDAO;
    
    // Datos en memoria
    private List<Mesa> listaMesas;
    private List<Producto> listaProductosOriginal;
    private List<Producto> listaProductosFiltrados;
    private Mesa mesaSeleccionada;
    private Pedido pedidoActivo;
    private List<DetallePedido> detallesEnEdicion;
    
    // Usuario por defecto
    private int idUsuarioActual = 1; 
    private final Usuario usuarioLogueado;

    public GestionPedidosControlador(GestionPedidosVista vista) {
        this(vista, crearDefaultUsuario());
    }

    private static Usuario crearDefaultUsuario() {
        Usuario u = new Usuario(1, "Admin", "Admin", "admin", "admin123", "", "", "ACTIVO", 1);
        u.setNombreRol("Administrador");
        return u;
    }

    public GestionPedidosControlador(GestionPedidosVista vista, Usuario usuario) {
        this.vista = vista;
        this.usuarioLogueado = usuario;
        if (usuario != null) {
            this.idUsuarioActual = usuario.getIdUsuario();
        }
        this.mesaDAO = new MesaDAO();
        this.productoDAO = new ProductoDAO();
        this.pedidoDAO = new PedidoDAO();
        this.clienteDAO = new ClienteDAO();
        this.detallesEnEdicion = new ArrayList<>();
        
        inicializarListeners();
        cargarDatosIniciales();
    }
    
    private void inicializarListeners() {
        // Evento: Al seleccionar una mesa en la lista
        vista.getLstMesas().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Mesa mesa = vista.getLstMesas().getSelectedValue();
                if (mesa != null) {
                    seleccionarMesa(mesa);
                }
            }
        });
        
        // Evento: Botón Actualizar Mesas
        vista.getBtnRefrescarMesas().addActionListener(e -> cargarMesas());
        
        // Evento: Caja de búsqueda de productos (filtrado reactivo)
        vista.getTxtBuscarProducto().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrarProductos(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrarProductos(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrarProductos(); }
        });
        
        // Evento: Botón Añadir Producto
        vista.getBtnAgregarProducto().addActionListener(e -> agregarProductoAListado());
        
        // Evento: Botón seleccionar varios productos
        vista.getBtnSeleccionarVarios().addActionListener(e -> abrirDialogoVariosProductos());
        
        // Evento: Botón Eliminar Item
        vista.getBtnEliminarItem().addActionListener(e -> quitarItemDelListado());
        
        // Evento: Botón Guardar Pedido (persistencia de cambios)
        vista.getBtnGuardarPedido().addActionListener(e -> guardarPedidoTemporal());
        
        // Evento: Botón Cobrar Cuenta
        vista.getBtnPagarCuenta().addActionListener(e -> abrirDialogoPago());
    }
    
    private void cargarDatosIniciales() {
        cargarMesas();
        cargarProductos();
        deshabilitarPanelPedido();
    }
    
    private void cargarMesas() {
        listaMesas = mesaDAO.listarMesas();
        DefaultListModel<Mesa> model = new DefaultListModel<>();
        for (Mesa mesa : listaMesas) {
            model.addElement(mesa);
        }
        vista.getLstMesas().setModel(model);
        mesaSeleccionada = null;
        deshabilitarPanelPedido();
    }
    
    private void cargarProductos() {
        listaProductosOriginal = productoDAO.listarProductos();
        listaProductosFiltrados = new ArrayList<>(listaProductosOriginal);
        actualizarComboProductos();
    }
    
    private void actualizarComboProductos() {
        DefaultComboBoxModel<Producto> model = new DefaultComboBoxModel<>();
        for (Producto prod : listaProductosFiltrados) {
            model.addElement(prod);
        }
        vista.getCmbProductos().setModel(model);
    }
    
    private void filtrarProductos() {
        String query = vista.getTxtBuscarProducto().getText().toLowerCase().trim();
        listaProductosFiltrados.clear();
        for (Producto prod : listaProductosOriginal) {
            if (prod.getNombreProducto().toLowerCase().contains(query)) {
                listaProductosFiltrados.add(prod);
            }
        }
        actualizarComboProductos();
    }
    
    private void deshabilitarPanelPedido() {
        vista.getLblMesaSeleccionada().setText("Seleccione una mesa para comenzar");
        vista.getLblEstadoMesa().setText("");
        vista.getTxtBuscarProducto().setEnabled(false);
        vista.getCmbProductos().setEnabled(false);
        vista.getTxtCantidad().setEnabled(false);
        vista.getBtnAgregarProducto().setEnabled(false);
        vista.getBtnEliminarItem().setEnabled(false);
        vista.getBtnGuardarPedido().setEnabled(false);
        vista.getBtnPagarCuenta().setEnabled(false);
        
        vista.getModeloDetalle().setRowCount(0);
        limpiarTotales();
    }
    
    private void habilitarPanelPedido(Mesa mesa) {
        vista.getLblMesaSeleccionada().setText("Mesa Seleccionada: Mesa " + mesa.getNumeroMesa() + " (" + mesa.getCapacidad() + " pers.)");
        vista.getLblEstadoMesa().setText("Estado: " + mesa.getEstado());
        
        if (mesa.getEstado().equalsIgnoreCase("DISPONIBLE")) {
            vista.getLblEstadoMesa().setForeground(new Color(46, 125, 50));
        } else if (mesa.getEstado().equalsIgnoreCase("OCUPADA")) {
            vista.getLblEstadoMesa().setForeground(new Color(198, 40, 40));
        } else {
            vista.getLblEstadoMesa().setForeground(new Color(230, 124, 115));
        }
        
        vista.getTxtBuscarProducto().setEnabled(true);
        vista.getCmbProductos().setEnabled(true);
        vista.getTxtCantidad().setEnabled(true);
        vista.getBtnAgregarProducto().setEnabled(true);
        vista.getBtnSeleccionarVarios().setEnabled(true);
        
        vista.getBtnEliminarItem().setEnabled(true);
        vista.getBtnGuardarPedido().setEnabled(true);
        
        // El botón pagar cuenta solo está disponible si la mesa está OCUPADA y el usuario no es MOZO (le pertenece a Caja)
        boolean esMozo = usuarioLogueado != null && usuarioLogueado.getNombreRol().equalsIgnoreCase("MOZO");
        if (esMozo) {
            vista.getBtnPagarCuenta().setEnabled(false);
            vista.getBtnPagarCuenta().setToolTipText("Cobros restringidos al Personal de Caja");
        } else {
            vista.getBtnPagarCuenta().setEnabled(mesa.getEstado().equalsIgnoreCase("OCUPADA"));
            vista.getBtnPagarCuenta().setToolTipText(null);
        }
    }
    
    private void seleccionarMesa(Mesa mesa) {
        this.mesaSeleccionada = mesa;
        habilitarPanelPedido(mesa);
        
        // Buscar si existe un pedido pendiente para la mesa (estado PENDIENTE)
        pedidoActivo = pedidoDAO.obtenerPedidoActivoPorMesa(mesa.getIdMesa());
        
        if (pedidoActivo != null) {
            detallesEnEdicion = pedidoDAO.obtenerDetallesPedido(pedidoActivo.getIdPedido());
        } else {
            pedidoActivo = null;
            detallesEnEdicion = new ArrayList<>();
        }
        
        mostrarDetalleEnTabla();
        calcularImportes();
    }
    
    private void mostrarDetalleEnTabla() {
        DefaultTableModel model = vista.getModeloDetalle();
        model.setRowCount(0);
        
        for (DetallePedido det : detallesEnEdicion) {
            model.addRow(new Object[]{
                det.getIdDetalle() == 0 ? "Nuevo" : det.getIdDetalle(),
                det.getProductoNombre(),
                det.getCantidad(),
                String.format("S/ %.2f", det.getPrecioUnitario()),
                String.format("S/ %.2f", det.getSubtotal())
            });
        }
    }
    
    private void agregarProductoAListado() {
        if (mesaSeleccionada == null) return;
        
        Producto prod = (Producto) vista.getCmbProductos().getSelectedItem();
        if (prod == null) return;
        
        String cantStr = vista.getTxtCantidad().getText().trim();
        
        if (!Validador.esNumeroEntero(cantStr)) {
            JOptionPane.showMessageDialog(vista, "La cantidad debe ser un número entero positivo.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int cantidad = Integer.parseInt(cantStr);
        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(vista, "La cantidad debe ser mayor a cero.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validación en tiempo real del stock de la tabla productos
        int stockDisponible = productoDAO.obtenerStock(prod.getIdProducto());
        
        // Calcular la cantidad acumulada localmente en memoria
        int cantidadAcumulada = cantidad;
        DetallePedido itemExistente = null;
        for (DetallePedido d : detallesEnEdicion) {
            if (d.getIdProducto() == prod.getIdProducto()) {
                cantidadAcumulada += d.getCantidad();
                itemExistente = d;
                break;
            }
        }
        
        if (stockDisponible < cantidadAcumulada) {
            JOptionPane.showMessageDialog(vista, 
                "Stock insuficiente para " + prod.getNombreProducto() + ".\nStock disponible en base de datos: " + stockDisponible + 
                "\nCantidad solicitada acumulada: " + cantidadAcumulada, 
                "Falta de Stock", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (itemExistente != null) {
            itemExistente.setCantidad(cantidadAcumulada);
            itemExistente.setSubtotal(cantidadAcumulada * prod.getPrecio());
        } else {
            DetallePedido nuevoDet = new DetallePedido();
            nuevoDet.setIdDetalle(0);
            nuevoDet.setIdProducto(prod.getIdProducto());
            nuevoDet.setProductoNombre(prod.getNombreProducto());
            nuevoDet.setCantidad(cantidad);
            nuevoDet.setPrecioUnitario(prod.getPrecio());
            nuevoDet.setSubtotal(cantidad * prod.getPrecio());
            detallesEnEdicion.add(nuevoDet);
        }
        
        mostrarDetalleEnTabla();
        calcularImportes();
        vista.getTxtCantidad().setText("1");
    }
    
    private void abrirDialogoVariosProductos() {
        if (mesaSeleccionada == null) return;
        
        java.awt.Frame parentFrame = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(vista);
        com.saborgourmet.vista.CatalogoProductosDialog dlg = new com.saborgourmet.vista.CatalogoProductosDialog(parentFrame, listaProductosOriginal);
        dlg.setVisible(true);
        
        if (dlg.isConfirmado()) {
            List<com.saborgourmet.vista.CatalogoProductosDialog.SeleccionProducto> seleccionados = dlg.getSeleccionados();
            StringBuilder stockWarnings = new StringBuilder();
            
            for (com.saborgourmet.vista.CatalogoProductosDialog.SeleccionProducto sel : seleccionados) {
                Producto prod = sel.getProducto();
                int cantidad = sel.getCantidad();
                
                // Validar stock de cada uno
                int stockDisponible = productoDAO.obtenerStock(prod.getIdProducto());
                
                int cantidadAcumulada = cantidad;
                DetallePedido itemExistente = null;
                for (DetallePedido d : detallesEnEdicion) {
                    if (d.getIdProducto() == prod.getIdProducto()) {
                        cantidadAcumulada += d.getCantidad();
                        itemExistente = d;
                        break;
                    }
                }
                
                if (stockDisponible < cantidadAcumulada) {
                    stockWarnings.append("- ").append(prod.getNombreProducto())
                                 .append(": Solicitado acum. ").append(cantidadAcumulada)
                                 .append(", Disponible ").append(stockDisponible).append("\n");
                    continue; // Saltar este producto por falta de stock
                }
                
                // Agregar o actualizar localmente
                if (itemExistente != null) {
                    itemExistente.setCantidad(cantidadAcumulada);
                    itemExistente.setSubtotal(cantidadAcumulada * prod.getPrecio());
                } else {
                    DetallePedido nuevoDet = new DetallePedido();
                    nuevoDet.setIdDetalle(0);
                    nuevoDet.setIdProducto(prod.getIdProducto());
                    nuevoDet.setProductoNombre(prod.getNombreProducto());
                    nuevoDet.setCantidad(cantidad);
                    nuevoDet.setPrecioUnitario(prod.getPrecio());
                    nuevoDet.setSubtotal(cantidad * prod.getPrecio());
                    detallesEnEdicion.add(nuevoDet);
                }
            }
            
            if (stockWarnings.length() > 0) {
                JOptionPane.showMessageDialog(vista, 
                    "Algunos productos no pudieron agregarse por stock insuficiente:\n" + stockWarnings.toString(), 
                    "Stock Insuficiente", JOptionPane.WARNING_MESSAGE);
            }
            
            mostrarDetalleEnTabla();
            calcularImportes();
        }
    }
    
    private void quitarItemDelListado() {
        int selectedRow = vista.getTblDetallePedido().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(vista, "Debe seleccionar una fila del pedido para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(vista, "¿Está seguro de quitar este producto del pedido?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        
        DetallePedido det = detallesEnEdicion.get(selectedRow);
        
        if (det.getIdDetalle() > 0) {
            boolean eliminado = pedidoDAO.eliminarDetalle(det.getIdDetalle());
            if (!eliminado) {
                JOptionPane.showMessageDialog(vista, "No se pudo eliminar el ítem de la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        detallesEnEdicion.remove(selectedRow);
        mostrarDetalleEnTabla();
        calcularImportes();
    }
    
    private void calcularImportes() {
        double subtotal = 0;
        for (DetallePedido det : detallesEnEdicion) {
            subtotal += det.getSubtotal();
        }
        
        double igv = subtotal * 0.18;
        double total = subtotal + igv;
        
        vista.getTxtSubtotal().setText(String.format("%.2f", subtotal));
        vista.getTxtIgv().setText(String.format("%.2f", igv));
        vista.getTxtTotal().setText(String.format("%.2f", total));
    }
    
    private void limpiarTotales() {
        vista.getTxtSubtotal().setText("0.00");
        vista.getTxtIgv().setText("0.00");
        vista.getTxtTotal().setText("0.00");
    }
    
    private boolean guardarPedidoTemporal() {
        if (mesaSeleccionada == null) return false;
        if (detallesEnEdicion.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "No puede guardar un pedido vacío.", "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        double subtotal = Double.parseDouble(vista.getTxtSubtotal().getText().replace(",", "."));
        double igv = Double.parseDouble(vista.getTxtIgv().getText().replace(",", "."));
        double total = Double.parseDouble(vista.getTxtTotal().getText().replace(",", "."));
        
        try {
            // 1. Si no existe pedido activo, lo creamos con estado PENDIENTE
            if (pedidoActivo == null) {
                pedidoActivo = new Pedido();
                pedidoActivo.setIdMesa(mesaSeleccionada.getIdMesa());
                pedidoActivo.setIdUsuario(idUsuarioActual);
                pedidoActivo.setFechaPedido(new Timestamp(System.currentTimeMillis()));
                pedidoActivo.setEstado("PENDIENTE");
                pedidoActivo.setSubtotal(subtotal);
                pedidoActivo.setIgv(igv);
                pedidoActivo.setTotal(total);
                
                int generatedId = pedidoDAO.crearPedido(pedidoActivo);
                if (generatedId == -1) {
                    JOptionPane.showMessageDialog(vista, "Error al registrar el pedido en BD.", "Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                pedidoActivo.setIdPedido(generatedId);
                
                // Cambiar estado de la mesa a 'OCUPADA'
                mesaDAO.actualizarEstadoMesa(mesaSeleccionada.getIdMesa(), "OCUPADA");
            } else {
                // Actualizar cabecera del pedido existente
                pedidoDAO.actualizarTotalesPedido(pedidoActivo.getIdPedido(), subtotal, igv, total);
            }
            
            // 2. Guardar o actualizar detalles
            for (DetallePedido det : detallesEnEdicion) {
                det.setIdPedido(pedidoActivo.getIdPedido());
                pedidoDAO.agregarOActualizarDetalle(det);
            }
            
            JOptionPane.showMessageDialog(vista, "Pedido registrado exitosamente para la Mesa " + mesaSeleccionada.getNumeroMesa(), "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarMesas();
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(vista, "Error al guardar el pedido: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    // --- LÓGICA DE COBRO TRANSACCIONAL ---
    
    private void abrirDialogoPago() {
        if (pedidoActivo == null || detallesEnEdicion.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Debe registrar y guardar el pedido antes de proceder al cobro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!guardarPedidoTemporal()) {
            return;
        }
        
        // Cargar detalles reales desde BD
        detallesEnEdicion = pedidoDAO.obtenerDetallesPedido(pedidoActivo.getIdPedido());
        double totalAPagar = pedidoActivo.getTotal();
        
        java.awt.Frame parentFrame = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(vista);
        PagoDialog dlg = new PagoDialog(parentFrame, totalAPagar);
        inicializarListenersPago(dlg);
        dlg.setVisible(true);
    }
    
    private void inicializarListenersPago(PagoDialog dlg) {
        // Generar número de comprobante por defecto
        dlg.getTxtNumeroComprobante().setText(generarNumeroComprobanteMock(dlg.getCmbTipoComprobante().getSelectedItem().toString()));
        
        dlg.getCmbTipoComprobante().addActionListener(e -> {
            String tipo = dlg.getCmbTipoComprobante().getSelectedItem().toString();
            dlg.getTxtNumeroComprobante().setText(generarNumeroComprobanteMock(tipo));
        });
        
        // Buscar cliente por DNI (Obligatorio en este esquema simplificado de clientes)
        dlg.getBtnBuscarCliente().addActionListener(e -> {
            String dni = dlg.getTxtDniCliente().getText().trim();
            
            if (!Validador.esDniValido(dni)) {
                JOptionPane.showMessageDialog(dlg, "El DNI ingresado debe tener exactamente 8 dígitos.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Cliente cliente = clienteDAO.buscarPorDni(dni);
            if (cliente != null) {
                dlg.getTxtNombreCliente().setText(cliente.getNombre());
                dlg.getTxtApellidoCliente().setText(cliente.getApellido());
                dlg.getTxtTelefonoCliente().setText(cliente.getTelefono());
                dlg.getTxtCorreoCliente().setText(cliente.getCorreo());
                dlg.getTxtDireccionCliente().setText(cliente.getDireccion());
                JOptionPane.showMessageDialog(dlg, "Cliente encontrado.", "Búsqueda", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(dlg, "Cliente nuevo. Complete los datos para registrarlo al pagar.", "Información", JOptionPane.INFORMATION_MESSAGE);
                dlg.getTxtNombreCliente().requestFocus();
            }
        });
        
        // Calcular vuelto en tiempo real
        dlg.getTxtEfectivoRecibido().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { calcularVuelto(); }
            @Override
            public void removeUpdate(DocumentEvent e) { calcularVuelto(); }
            @Override
            public void changedUpdate(DocumentEvent e) { calcularVuelto(); }
            
            private void calcularVuelto() {
                String recibidoStr = dlg.getTxtEfectivoRecibido().getText().trim();
                String metodo = dlg.getCmbMetodoPago().getSelectedItem().toString();
                
                if (!metodo.equalsIgnoreCase("EFECTIVO")) {
                    dlg.getTxtVuelto().setText("0.00");
                    return;
                }
                
                if (Validador.esNumeroDecimal(recibidoStr)) {
                    double recibido = Double.parseDouble(recibidoStr.replace(",", "."));
                    double total = dlg.getTotalAPagar();
                    double vuelto = recibido - total;
                    if (vuelto >= 0) {
                        dlg.getTxtVuelto().setText(String.format("%.2f", vuelto));
                        dlg.getTxtVuelto().setForeground(new Color(46, 125, 50));
                    } else {
                        dlg.getTxtVuelto().setText("Monto insuficiente");
                        dlg.getTxtVuelto().setForeground(Color.RED);
                    }
                } else {
                    dlg.getTxtVuelto().setText("0.00");
                }
            }
        });
        
        // Habilitar/Deshabilitar efectivo
        dlg.getCmbMetodoPago().addActionListener(e -> {
            String metodo = dlg.getCmbMetodoPago().getSelectedItem().toString();
            boolean esEfectivo = metodo.equalsIgnoreCase("EFECTIVO");
            dlg.getTxtEfectivoRecibido().setEnabled(esEfectivo);
            if (!esEfectivo) {
                dlg.getTxtEfectivoRecibido().setText(String.format("%.2f", dlg.getTotalAPagar()));
                dlg.getTxtVuelto().setText("0.00");
            } else {
                dlg.getTxtEfectivoRecibido().setText("");
                dlg.getTxtVuelto().setText("0.00");
            }
        });
        
        dlg.getBtnCancelar().addActionListener(e -> dlg.dispose());
        
        // Ejecución del pago transaccional
        dlg.getBtnProcesarPago().addActionListener(e -> {
            String dni = dlg.getTxtDniCliente().getText().trim();
            String nombre = dlg.getTxtNombreCliente().getText().trim();
            String apellido = dlg.getTxtApellidoCliente().getText().trim();
            String metodoPago = dlg.getCmbMetodoPago().getSelectedItem().toString();
            String tipoComp = dlg.getCmbTipoComprobante().getSelectedItem().toString();
            
            // Validar DNI si se ingresó algo
            if (!Validador.esVacio(dni) && !Validador.esDniValido(dni)) {
                JOptionPane.showMessageDialog(dlg, "El DNI del cliente no es válido.", "Validación", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Si es FACTURA, requerimos DNI/identificación obligatoria para vincular al cliente
            if (tipoComp.equalsIgnoreCase("FACTURA")) {
                if (Validador.esVacio(dni) || Validador.esVacio(nombre) || Validador.esVacio(apellido)) {
                    JOptionPane.showMessageDialog(dlg, "Para emitir una FACTURA debe completar el DNI, Nombre y Apellido del Cliente.", "Error de Facturación", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            if (metodoPago.equalsIgnoreCase("EFECTIVO")) {
                String recibidoStr = dlg.getTxtEfectivoRecibido().getText().trim();
                if (!Validador.esNumeroDecimal(recibidoStr)) {
                    JOptionPane.showMessageDialog(dlg, "Ingrese un monto válido de efectivo recibido.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                double recibido = Double.parseDouble(recibidoStr.replace(",", "."));
                if (recibido < dlg.getTotalAPagar()) {
                    JOptionPane.showMessageDialog(dlg, "El efectivo recibido es menor al total de la cuenta.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            // Buscar/Registrar Cliente
            Integer idCliente = null;
            if (!Validador.esVacio(dni)) {
                Cliente cliExistente = clienteDAO.buscarPorDni(dni);
                if (cliExistente != null) {
                    idCliente = cliExistente.getIdCliente();
                } else {
                    if (Validador.esVacio(nombre) || Validador.esVacio(apellido)) {
                        JOptionPane.showMessageDialog(dlg, "Complete Nombre y Apellido para registrar al nuevo cliente.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    Cliente cliNuevo = new Cliente();
                    cliNuevo.setNombre(nombre);
                    cliNuevo.setApellido(apellido);
                    cliNuevo.setDni(dni);
                    cliNuevo.setTelefono(dlg.getTxtTelefonoCliente().getText().trim());
                    cliNuevo.setCorreo(dlg.getTxtCorreoCliente().getText().trim());
                    cliNuevo.setDireccion(dlg.getTxtDireccionCliente().getText().trim());
                    cliNuevo.setFechaRegistro(new Timestamp(System.currentTimeMillis()));
                    
                    int genId = clienteDAO.insertarCliente(cliNuevo);
                    if (genId == -1) {
                        JOptionPane.showMessageDialog(dlg, "Error al registrar el cliente.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    idCliente = genId;
                }
            }
            
            // Instanciar modelos de Pago y Comprobante
            Pago pago = new Pago();
            pago.setIdPedido(pedidoActivo.getIdPedido());
            pago.setMonto(dlg.getTotalAPagar());
            pago.setMetodoPago(metodoPago);
            pago.setFechaPago(new Timestamp(System.currentTimeMillis()));
            
            Comprobante comprobante = new Comprobante();
            comprobante.setTipoComprobante(tipoComp);
            comprobante.setNumeroComprobante(dlg.getTxtNumeroComprobante().getText());
            comprobante.setFechaEmision(new Timestamp(System.currentTimeMillis()));
            
            pedidoActivo.setIdCliente(idCliente);
            
            // Ejecutar transacción ACID robusta
            try {
                boolean exito = pedidoDAO.procesarPago(pedidoActivo, pago, comprobante, detallesEnEdicion);
                if (exito) {
                    JOptionPane.showMessageDialog(dlg, 
                        "¡Pago Procesado Exitosamente!\nComprobante: " + tipoComp + " N° " + comprobante.getNumeroComprobante() + 
                        "\nInventario actualizado y mesa liberada.", 
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    
                    // Capturar datos para la impresión de la boleta antes de cerrar/limpiar
                    double vueltoVal = 0.00;
                    if (metodoPago.equalsIgnoreCase("EFECTIVO")) {
                        try {
                            vueltoVal = Double.parseDouble(dlg.getTxtVuelto().getText().replace(",", "."));
                        } catch (NumberFormatException nfe) {}
                    }
                    String clienteNombre = String.format("%s %s", nombre, apellido).trim();
                    String atendidoPor = (usuarioLogueado != null) ? (usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellido()) : "Sistema";
                    String mesaNumeroStr = (mesaSeleccionada != null) ? mesaSeleccionada.getNumeroMesa() : "??";
                    
                    // Hacer una copia local de la lista de detalles del comprobante
                    List<DetallePedido> copiaDetalles = new ArrayList<>(detallesEnEdicion);
                    Pedido copiaPedido = new Pedido(
                        pedidoActivo.getIdPedido(), pedidoActivo.getIdCliente(), pedidoActivo.getIdMesa(),
                        pedidoActivo.getIdUsuario(), pedidoActivo.getFechaPedido(), pedidoActivo.getSubtotal(),
                        pedidoActivo.getIgv(), pedidoActivo.getTotal(), pedidoActivo.getEstado()
                    );
                    
                    dlg.dispose();
                    deshabilitarPanelPedido();
                    cargarMesas();
                    
                    // Mostrar diálogo de impresión / guardado del comprobante
                    java.awt.Frame parentFrame = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(vista);
                    com.saborgourmet.vista.BoletaImpresionDialog impDlg = new com.saborgourmet.vista.BoletaImpresionDialog(
                        parentFrame, copiaPedido, pago, comprobante, copiaDetalles, 
                        clienteNombre, dni, atendidoPor, mesaNumeroStr, vueltoVal
                    );
                    impDlg.setVisible(true);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dlg, 
                    "Fallo la transacción de pago:\n" + ex.getMessage(), 
                    "Transacción ACID Revertida", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
    
    private String generarNumeroComprobanteMock(String tipo) {
        Random r = new Random();
        String serie = tipo.equalsIgnoreCase("BOLETA") ? "B001" : "F001";
        return serie + "-" + String.format("%08d", r.nextInt(100000000));
    }
}
