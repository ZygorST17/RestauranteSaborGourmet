package com.saborgourmet.modelo;

/**
 * Entidad que representa un Detalle de Pedido.
 * Mapea exactamente con la tabla 'detalle_pedidos'.
 */
public class DetallePedido {
    private int idDetalle; // Mapeado de 'id_detalle'
    private int idPedido; // Mapeado de 'id_pedido'
    private int idProducto; // Mapeado de 'id_producto'
    private String productoNombre; // Campo auxiliar útil para la UI
    private int cantidad;
    private double precioUnitario; // Mapeado de 'precio_unitario'
    private double subtotal;

    public DetallePedido() {}

    public DetallePedido(int idDetalle, int idPedido, int idProducto, String productoNombre, int cantidad, double precioUnitario, double subtotal) {
        this.idDetalle = idDetalle;
        this.idPedido = idPedido;
        this.idProducto = idProducto;
        this.productoNombre = productoNombre;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = subtotal;
    }

    public int getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public void setProductoNombre(String productoNombre) {
        this.productoNombre = productoNombre;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}
