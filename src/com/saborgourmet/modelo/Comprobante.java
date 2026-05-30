package com.saborgourmet.modelo;

import java.sql.Timestamp;

/**
 * Entidad que representa un Comprobante de pago.
 * Mapea exactamente con la tabla 'comprobantes'.
 */
public class Comprobante {
    private int idComprobante; // Mapeado de 'id_comprobante'
    private int idPago; // Mapeado de 'id_pago'
    private String tipoComprobante; // 'BOLETA', 'FACTURA'
    private String numeroComprobante; // Mapeado de 'numero_comprobante'
    private Timestamp fechaEmision; // Mapeado de 'fecha_emision'

    public Comprobante() {}

    public Comprobante(int idComprobante, int idPago, String tipoComprobante, String numeroComprobante, Timestamp fechaEmision) {
        this.idComprobante = idComprobante;
        this.idPago = idPago;
        this.tipoComprobante = tipoComprobante;
        this.numeroComprobante = numeroComprobante;
        this.fechaEmision = fechaEmision;
    }

    public int getIdComprobante() {
        return idComprobante;
    }

    public void setIdComprobante(int idComprobante) {
        this.idComprobante = idComprobante;
    }

    public int getIdPago() {
        return idPago;
    }

    public void setIdPago(int idPago) {
        this.idPago = idPago;
    }

    public String getTipoComprobante() {
        return tipoComprobante;
    }

    public void setTipoComprobante(String tipoComprobante) {
        this.tipoComprobante = tipoComprobante != null ? tipoComprobante.toUpperCase() : null;
    }

    public String getNumeroComprobante() {
        return numeroComprobante;
    }

    public void setNumeroComprobante(String numeroComprobante) {
        this.numeroComprobante = numeroComprobante;
    }

    public Timestamp getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(Timestamp fechaEmision) {
        this.fechaEmision = fechaEmision;
    }
}
