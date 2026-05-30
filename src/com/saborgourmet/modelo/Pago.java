package com.saborgourmet.modelo;

import java.sql.Timestamp;

/**
 * Entidad que representa un Pago.
 * Mapea exactamente con la tabla 'pagos'.
 */
public class Pago {
    private int idPago; // Mapeado de 'id_pago'
    private int idPedido; // Mapeado de 'id_pedido'
    private String metodoPago; // 'EFECTIVO', 'TARJETA', 'YAPE', 'PLIN'
    private double monto;
    private Timestamp fechaPago; // Mapeado de 'fecha_pago'

    public Pago() {}

    public Pago(int idPago, int idPedido, String metodoPago, double monto, Timestamp fechaPago) {
        this.idPago = idPago;
        this.idPedido = idPedido;
        this.metodoPago = metodoPago;
        this.monto = monto;
        this.fechaPago = fechaPago;
    }

    public int getIdPago() {
        return idPago;
    }

    public void setIdPago(int idPago) {
        this.idPago = idPago;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago != null ? metodoPago.toUpperCase() : null;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public Timestamp getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(Timestamp fechaPago) {
        this.fechaPago = fechaPago;
    }
}
