package com.saborgourmet.dao;

import com.saborgourmet.conexion.ConexionBD;
import com.saborgourmet.modelo.Pedido;
import com.saborgourmet.modelo.DetallePedido;
import com.saborgourmet.modelo.Pago;
import com.saborgourmet.modelo.Comprobante;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para la entidad Pedido y DetallePedido.
 * Implementa la lógica transaccional ACID alineada con el esquema exacto.
 */
public class PedidoDAO {
    private final ConexionBD conexionBD;

    public PedidoDAO() {
        this.conexionBD = ConexionBD.getInstancia();
    }

    /**
     * Busca un pedido activo ('PENDIENTE') asociado a una mesa específica.
     * @param idMesa Identificador de la mesa.
     * @return El Pedido encontrado, o null si la mesa no tiene un pedido activo.
     */
    public Pedido obtenerPedidoActivoPorMesa(int idMesa) {
        String sql = "SELECT id_pedido, id_cliente, id_mesa, id_usuario, fecha_pedido, subtotal, igv, total, estado " +
                     "FROM pedidos WHERE id_mesa = ? AND estado = 'PENDIENTE'";
        
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, idMesa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pedido ped = new Pedido();
                    ped.setIdPedido(rs.getInt("id_pedido"));
                    
                    int idCliente = rs.getInt("id_cliente");
                    ped.setIdCliente(rs.wasNull() ? null : idCliente);
                    
                    ped.setIdMesa(rs.getInt("id_mesa"));
                    ped.setIdUsuario(rs.getInt("id_usuario"));
                    ped.setFechaPedido(rs.getTimestamp("fecha_pedido"));
                    ped.setSubtotal(rs.getDouble("subtotal"));
                    ped.setIgv(rs.getDouble("igv"));
                    ped.setTotal(rs.getDouble("total"));
                    ped.setEstado(rs.getString("estado"));
                    return ped;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en PedidoDAO.obtenerPedidoActivoPorMesa: " + e.getMessage());
        }
        return null;
    }

    /**
     * Obtiene el listado de detalles de un pedido específico.
     * @param idPedido Identificador del pedido.
     * @return Lista de DetallePedido.
     */
    public List<DetallePedido> obtenerDetallesPedido(int idPedido) {
        List<DetallePedido> detalles = new ArrayList<>();
        String sql = "SELECT dp.id_detalle, dp.id_pedido, dp.id_producto, p.nombre_producto AS producto_nombre, " +
                     "dp.cantidad, dp.precio_unitario, dp.subtotal " +
                     "FROM detalle_pedidos dp " +
                     "JOIN productos p ON dp.id_producto = p.id_producto " +
                     "WHERE dp.id_pedido = ? " +
                     "ORDER BY dp.id_detalle ASC";
        
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetallePedido det = new DetallePedido();
                    det.setIdDetalle(rs.getInt("id_detalle"));
                    det.setIdPedido(rs.getInt("id_pedido"));
                    det.setIdProducto(rs.getInt("id_producto"));
                    det.setProductoNombre(rs.getString("producto_nombre"));
                    det.setCantidad(rs.getInt("cantidad"));
                    det.setPrecioUnitario(rs.getDouble("precio_unitario"));
                    det.setSubtotal(rs.getDouble("subtotal"));
                    detalles.add(det);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en PedidoDAO.obtenerDetallesPedido: " + e.getMessage());
        }
        return detalles;
    }

    /**
     * Crea una cabecera de pedido con estado 'PENDIENTE' en la base de datos.
     * @param pedido Datos del pedido a registrar.
     * @return El ID generado para el pedido, o -1 en caso de error.
     */
    public int crearPedido(Pedido pedido) {
        String sql = "INSERT INTO pedidos (id_cliente, id_mesa, id_usuario, fecha_pedido, subtotal, igv, total, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            if (pedido.getIdCliente() != null) {
                ps.setInt(1, pedido.getIdCliente());
            } else {
                ps.setNull(1, java.sql.Types.INTEGER);
            }
            ps.setInt(2, pedido.getIdMesa());
            ps.setInt(3, pedido.getIdUsuario());
            ps.setTimestamp(4, pedido.getFechaPedido());
            ps.setDouble(5, pedido.getSubtotal());
            ps.setDouble(6, pedido.getIgv());
            ps.setDouble(7, pedido.getTotal());
            ps.setString(8, pedido.getEstado().toUpperCase());
            
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en PedidoDAO.crearPedido: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Agrega un nuevo producto al pedido o incrementa su cantidad si ya existe.
     * @param detalle Información del producto y cantidad.
     * @return true si se guardó correctamente, false en caso contrario.
     */
    public boolean agregarOActualizarDetalle(DetallePedido detalle) {
        String sqlSelect = "SELECT id_detalle, cantidad FROM detalle_pedidos WHERE id_pedido = ? AND id_producto = ?";
        
        try (Connection con = conexionBD.getConexion()) {
            int idDetalleExistente = -1;
            int cantidadExistente = 0;
            
            try (PreparedStatement psSel = con.prepareStatement(sqlSelect)) {
                psSel.setInt(1, detalle.getIdPedido());
                psSel.setInt(2, detalle.getIdProducto());
                try (ResultSet rs = psSel.executeQuery()) {
                    if (rs.next()) {
                        idDetalleExistente = rs.getInt("id_detalle");
                        cantidadExistente = rs.getInt("cantidad");
                    }
                }
            }
            
            if (idDetalleExistente != -1) {
                // Actualizar cantidad y subtotal
                String sqlUpdate = "UPDATE detalle_pedidos SET cantidad = ?, subtotal = ? WHERE id_detalle = ?";
                try (PreparedStatement psUp = con.prepareStatement(sqlUpdate)) {
                    int nuevaCantidad = cantidadExistente + detalle.getCantidad();
                    double nuevoSubtotal = nuevaCantidad * detalle.getPrecioUnitario();
                    
                    psUp.setInt(1, nuevaCantidad);
                    psUp.setDouble(2, nuevoSubtotal);
                    psUp.setInt(3, idDetalleExistente);
                    return psUp.executeUpdate() > 0;
                }
            } else {
                // Insertar nueva línea
                String sqlInsert = "INSERT INTO detalle_pedidos (id_pedido, id_producto, cantidad, precio_unitario, subtotal) " +
                                   "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement psIns = con.prepareStatement(sqlInsert)) {
                    psIns.setInt(1, detalle.getIdPedido());
                    psIns.setInt(2, detalle.getIdProducto());
                    psIns.setInt(3, detalle.getCantidad());
                    psIns.setDouble(4, detalle.getPrecioUnitario());
                    psIns.setDouble(5, detalle.getSubtotal());
                    return psIns.executeUpdate() > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en PedidoDAO.agregarOActualizarDetalle: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina una línea de detalle de un pedido.
     * @param idDetalle Identificador de la línea de detalle.
     * @return true si la eliminación fue exitosa, false en caso contrario.
     */
    public boolean eliminarDetalle(int idDetalle) {
        String sql = "DELETE FROM detalle_pedidos WHERE id_detalle = ?";
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDetalle);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error en PedidoDAO.eliminarDetalle: " + e.getMessage());
            return false;
        }
    }

    /**
     * Actualiza los importes acumulados del pedido.
     * @param idPedido Identificador del pedido.
     * @param subtotal Suma de subtotales.
     * @param igv Importe del IGV.
     * @param total Importe total.
     * @return true si la actualización es exitosa.
     */
    public boolean actualizarTotalesPedido(int idPedido, double subtotal, double igv, double total) {
        String sql = "UPDATE pedidos SET subtotal = ?, igv = ?, total = ? WHERE id_pedido = ?";
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, subtotal);
            ps.setDouble(2, igv);
            ps.setDouble(3, total);
            ps.setInt(4, idPedido);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error en PedidoDAO.actualizarTotalesPedido: " + e.getMessage());
            return false;
        }
    }

    /**
     * Realiza el cobro de un pedido mediante una transacción ACID robusta.
     * 1. Actualiza el estado del pedido a 'PAGADO' y asocia el cliente.
     * 2. Cambia el estado de la mesa a 'DISPONIBLE'.
     * 3. Registra el pago en la tabla 'pagos'.
     * 4. Registra el comprobante (Boleta o Factura) en la tabla 'comprobantes'.
     * 5. Modifica la columna 'stock' en la tabla 'productos' por cada ítem.
     * 6. Registra un movimiento de 'SALIDA' en la tabla 'inventario'.
     *
     * @param pedido Cabecera del pedido actualizada.
     * @param pago Registro del pago.
     * @param comprobante Registro del comprobante.
     * @param detalles Detalles del pedido.
     * @return true si toda la transacción se completó con éxito, de lo contrario lanza excepción.
     * @throws SQLException Si hay algún problema en base de datos o stock insuficiente (provoca Rollback).
     */
    public boolean procesarPago(Pedido pedido, Pago pago, Comprobante comprobante, List<DetallePedido> detalles) throws SQLException {
        Connection con = null;
        PreparedStatement psPedido = null;
        PreparedStatement psMesa = null;
        PreparedStatement psPago = null;
        PreparedStatement psComprobante = null;
        PreparedStatement psStockSelect = null;
        PreparedStatement psStockUpdate = null;
        PreparedStatement psInventarioInsert = null;
        
        try {
            con = conexionBD.getConexion();
            con.setAutoCommit(false); // INICIO DE LA TRANSACCIÓN ACID
            
            // 1. Actualizar el pedido (estado = 'PAGADO', id_cliente, subtotal, igv, total)
            String sqlPedido = "UPDATE pedidos SET estado = 'PAGADO', id_cliente = ?, subtotal = ?, igv = ?, total = ? WHERE id_pedido = ?";
            psPedido = con.prepareStatement(sqlPedido);
            if (pedido.getIdCliente() != null) {
                psPedido.setInt(1, pedido.getIdCliente());
            } else {
                psPedido.setNull(1, java.sql.Types.INTEGER);
            }
            psPedido.setDouble(2, pedido.getSubtotal());
            psPedido.setDouble(3, pedido.getIgv());
            psPedido.setDouble(4, pedido.getTotal());
            psPedido.setInt(5, pedido.getIdPedido());
            psPedido.executeUpdate();
            
            // 2. Registrar el Pago
            String sqlPago = "INSERT INTO pagos (id_pedido, metodo_pago, monto, fecha_pago) VALUES (?, ?, ?, ?)";
            psPago = con.prepareStatement(sqlPago, Statement.RETURN_GENERATED_KEYS);
            psPago.setInt(1, pago.getIdPedido());
            psPago.setString(2, pago.getMetodoPago().toUpperCase());
            psPago.setDouble(3, pago.getMonto());
            psPago.setTimestamp(4, pago.getFechaPago());
            psPago.executeUpdate();
            
            int idPago = -1;
            try (ResultSet rsPago = psPago.getGeneratedKeys()) {
                if (rsPago.next()) {
                    idPago = rsPago.getInt(1);
                } else {
                    throw new SQLException("Error al obtener la llave generada del Pago.");
                }
            }
            
            // 3. Registrar el Comprobante
            String sqlComprobante = "INSERT INTO comprobantes (id_pago, tipo_comprobante, numero_comprobante, fecha_emision) VALUES (?, ?, ?, ?)";
            psComprobante = con.prepareStatement(sqlComprobante);
            psComprobante.setInt(1, idPago);
            psComprobante.setString(2, comprobante.getTipoComprobante().toUpperCase());
            psComprobante.setString(3, comprobante.getNumeroComprobante());
            psComprobante.setTimestamp(4, comprobante.getFechaEmision());
            psComprobante.executeUpdate();
            
            // 4. Reducir stock y registrar movimientos de inventario por cada ítem
            String sqlStockSelect = "SELECT stock, stock_minimo FROM productos WHERE id_producto = ? FOR UPDATE";
            psStockSelect = con.prepareStatement(sqlStockSelect);
            
            String sqlStockUpdate = "UPDATE productos SET stock = stock - ? WHERE id_producto = ?";
            psStockUpdate = con.prepareStatement(sqlStockUpdate);
            
            String sqlInventarioInsert = "INSERT INTO inventario (id_producto, tipo_movimiento, cantidad, fecha_movimiento, observacion) " +
                                         "VALUES (?, 'SALIDA', ?, ?, ?)";
            psInventarioInsert = con.prepareStatement(sqlInventarioInsert);
            
            for (DetallePedido det : detalles) {
                // Verificar stock actual con bloqueo de fila
                psStockSelect.setInt(1, det.getIdProducto());
                try (ResultSet rsStock = psStockSelect.executeQuery()) {
                    if (rsStock.next()) {
                        int stockActual = rsStock.getInt("stock");
                        if (stockActual < det.getCantidad()) {
                            throw new SQLException("Stock insuficiente para '" + det.getProductoNombre() + 
                                    "'. Stock actual: " + stockActual + ", Requerido: " + det.getCantidad());
                        }
                    } else {
                        throw new SQLException("El producto '" + det.getProductoNombre() + 
                                "' (ID: " + det.getIdProducto() + ") no existe en el catálogo.");
                    }
                }
                
                // Descontar del stock en la tabla productos
                psStockUpdate.setInt(1, det.getCantidad());
                psStockUpdate.setInt(2, det.getIdProducto());
                psStockUpdate.executeUpdate();
                
                // Registrar movimiento de SALIDA en la tabla inventario
                psInventarioInsert.setInt(1, det.getIdProducto());
                psInventarioInsert.setInt(2, det.getCantidad());
                psInventarioInsert.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
                psInventarioInsert.setString(4, "Salida por venta de Pedido ID: " + pedido.getIdPedido());
                psInventarioInsert.executeUpdate();
            }
            
            // 5. Actualizar el estado de la mesa a 'DISPONIBLE'
            String sqlMesa = "UPDATE mesas SET estado = 'DISPONIBLE' WHERE id_mesa = ?";
            psMesa = con.prepareStatement(sqlMesa);
            psMesa.setInt(1, pedido.getIdMesa());
            psMesa.executeUpdate();
            
            con.commit(); // Confirmar transacción
            return true;
            
        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback(); // Cancelar cambios
                    System.err.println("Transacción revertida (Rollback ejecutado): " + e.getMessage());
                } catch (SQLException ex) {
                    System.err.println("Error al ejecutar rollback: " + ex.getMessage());
                }
            }
            throw e; // Lanzar para el controlador
        } finally {
            if (psPedido != null) psPedido.close();
            if (psMesa != null) psMesa.close();
            if (psPago != null) psPago.close();
            if (psComprobante != null) psComprobante.close();
            if (psStockSelect != null) psStockSelect.close();
            if (psStockUpdate != null) psStockUpdate.close();
            if (psInventarioInsert != null) psInventarioInsert.close();
            if (con != null) {
                con.setAutoCommit(true); // Restaurar autocommit
            }
        }
    }
}
