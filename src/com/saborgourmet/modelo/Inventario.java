package com.saborgourmet.modelo;

import java.sql.Timestamp;

/**
 * Entidad que representa un movimiento de Inventario (Kárdex).
 * Mapea exactamente con la tabla 'inventario'.
 */
public class Inventario {
    private int idInventario; // Mapeado de 'id_inventario'
    private int idProducto; // Mapeado de 'id_producto'
    private String tipoMovimiento; // 'ENTRADA', 'SALIDA'
    private int cantidad;
    private Timestamp fechaMovimiento; // Mapeado de 'fecha_movimiento'
    private String observacion;

    public Inventario() {}

    public Inventario(int idInventario, int idProducto, String tipoMovimiento, int cantidad, Timestamp fechaMovimiento, String observacion) {
        this.idInventario = idInventario;
        this.idProducto = idProducto;
        this.tipoMovimiento = tipoMovimiento;
        this.cantidad = cantidad;
        this.fechaMovimiento = fechaMovimiento;
        this.observacion = observacion;
    }

    public int getIdInventario() {
        return idInventario;
    }

    public void setIdInventario(int idInventario) {
        this.idInventario = idInventario;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public void setTipoMovimiento(String tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento != null ? tipoMovimiento.toUpperCase() : null;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public Timestamp getFechaMovimiento() {
        return fechaMovimiento;
    }

    public void setFechaMovimiento(Timestamp fechaMovimiento) {
        this.fechaMovimiento = fechaMovimiento;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
