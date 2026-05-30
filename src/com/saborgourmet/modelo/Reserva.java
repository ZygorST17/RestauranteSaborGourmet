package com.saborgourmet.modelo;

import java.sql.Date;
import java.sql.Time;

/**
 * Entidad que representa una Reserva en el restaurante.
 * Mapea con la tabla 'reservas'.
 */
public class Reserva {
    private int idReserva;
    private int idCliente;
    private int idMesa;
    private Date fechaReserva;
    private Time horaReserva;
    private int cantidadPersonas;
    private String estado; // 'PND', 'CONF', 'CANC' o similar, guardado como CHAR
    private String observaciones;
    
    // Atributos de conveniencia para visualización en tablas (JOINs)
    private String clienteNombre;
    private String mesaNumero;

    public Reserva() {}

    public Reserva(int idReserva, int idCliente, int idMesa, Date fechaReserva, Time horaReserva, int cantidadPersonas, String estado, String observaciones) {
        this.idReserva = idReserva;
        this.idCliente = idCliente;
        this.idMesa = idMesa;
        this.fechaReserva = fechaReserva;
        this.horaReserva = horaReserva;
        this.cantidadPersonas = cantidadPersonas;
        this.estado = estado;
        this.observaciones = observaciones;
    }

    public int getIdReserva() {
        return idReserva;
    }

    public void setIdReserva(int idReserva) {
        this.idReserva = idReserva;
    }

    public int get宣传IdCliente() { // Para evitar confusión con get/set de idCliente
        return idCliente;
    }
    
    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdMesa() {
        return idMesa;
    }

    public void setIdMesa(int idMesa) {
        this.idMesa = idMesa;
    }

    public Date getFechaReserva() {
        return fechaReserva;
    }

    public void setFechaReserva(Date fechaReserva) {
        this.fechaReserva = fechaReserva;
    }

    public Time getHoraReserva() {
        return horaReserva;
    }

    public void setHoraReserva(Time horaReserva) {
        this.horaReserva = horaReserva;
    }

    public int getCantidadPersonas() {
        return cantidadPersonas;
    }

    public void setCantidadPersonas(int cantidadPersonas) {
        this.cantidadPersonas = cantidadPersonas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getMesaNumero() {
        return mesaNumero;
    }

    public void setMesaNumero(String mesaNumero) {
        this.mesaNumero = mesaNumero;
    }
}
