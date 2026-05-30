package com.saborgourmet.modelo;

import java.sql.Timestamp;

/**
 * Entidad que representa un Pedido.
 * Mapea exactamente con la tabla 'pedidos'.
 */
public class Pedido {
    private int idPedido;
    private Integer idCliente; // Mapeado de 'id_cliente', puede ser nulo
    private int idMesa; // Mapeado de 'id_mesa'
    private int idUsuario; // Mapeado de 'id_usuario'
    private Timestamp fechaPedido; // Mapeado de 'fecha_pedido'
    private double subtotal;
    private double igv;
    private double total;
    private String estado; // 'PENDIENTE', 'PREPARACION', 'ENTREGADO', 'PAGADO'

    public Pedido() {}

    public Pedido(int idPedido, Integer idCliente, int idMesa, int idUsuario, Timestamp fechaPedido, double subtotal, double igv, double total, String estado) {
        this.idPedido = idPedido;
        this.idCliente = idCliente;
        this.idMesa = idMesa;
        this.idUsuario = idUsuario;
        this.fechaPedido = fechaPedido;
        this.subtotal = subtotal;
        this.igv = igv;
        this.total = total;
        this.estado = estado;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdMesa() {
        return idMesa;
    }

    public void setIdMesa(int idMesa) {
        this.idMesa = idMesa;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Timestamp getFechaPedido() {
        return fechaPedido;
    }

    public void setFechaPedido(Timestamp fechaPedido) {
        this.fechaPedido = fechaPedido;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getIgv() {
        return igv;
    }

    public void setIgv(double igv) {
        this.igv = igv;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
