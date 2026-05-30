package com.saborgourmet.dao;

import com.saborgourmet.conexion.ConexionBD;
import com.saborgourmet.modelo.Reserva;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para la gestión de Reservas en base de datos.
 */
public class ReservaDAO {
    private final ConexionBD conexionBD;

    public ReservaDAO() {
        this.conexionBD = ConexionBD.getInstancia();
    }

    /**
     * Obtiene todas las reservas registradas, con datos del cliente y número de mesa.
     */
    public List<Reserva> listarReservas() {
        List<Reserva> lista = new ArrayList<>();
        String sql = "SELECT r.id_reserva, r.id_cliente, r.id_mesa, r.fecha_reserva, r.hora_reserva, " +
                     "r.cantidad_personas, r.estado, r.observaciones, " +
                     "CONCAT(c.nombre, ' ', c.apellido) AS cliente_nombre, m.numero_mesa " +
                     "FROM reservas r " +
                     "JOIN clientes c ON r.id_cliente = c.id_cliente " +
                     "JOIN mesas m ON r.id_mesa = m.id_mesa " +
                     "ORDER BY r.fecha_reserva DESC, r.hora_reserva DESC";
                     
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
             
            while (rs.next()) {
                Reserva r = new Reserva();
                r.setIdReserva(rs.getInt("id_reserva"));
                r.setIdCliente(rs.getInt("id_cliente"));
                r.setIdMesa(rs.getInt("id_mesa"));
                r.setFechaReserva(rs.getDate("fecha_reserva"));
                r.setHoraReserva(rs.getTime("hora_reserva"));
                r.setCantidadPersonas(rs.getInt("cantidad_personas"));
                r.setEstado(rs.getString("estado").trim());
                r.setObservaciones(rs.getString("observaciones"));
                r.setClienteNombre(rs.getString("cliente_nombre"));
                r.setMesaNumero(rs.getString("numero_mesa"));
                lista.add(r);
            }
        } catch (SQLException e) {
            System.err.println("Error en ReservaDAO.listarReservas: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Registra una nueva reserva. Si es para el día de hoy, actualiza el estado de la mesa a 'RESERVADA'.
     */
    public boolean registrarReserva(Reserva r) {
        String sql = "INSERT INTO reservas (id_cliente, id_mesa, fecha_reserva, hora_reserva, cantidad_personas, estado, observaciones) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
                     
        Connection con = null;
        try {
            con = conexionBD.getConexion();
            con.setAutoCommit(false);
            
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, r.getIdCliente());
                ps.setInt(2, r.getIdMesa());
                ps.setDate(3, r.getFechaReserva());
                ps.setTime(4, r.getHoraReserva());
                ps.setInt(5, r.getCantidadPersonas());
                ps.setString(6, r.getEstado());
                ps.setString(7, r.getObservaciones());
                ps.executeUpdate();
                
                // Actualizar estado de la mesa si la reserva es para hoy
                Date hoy = new Date(System.currentTimeMillis());
                if (r.getFechaReserva().toString().equals(hoy.toString())) {
                    String sqlMesa = "UPDATE mesas SET estado = 'RESERVADA' WHERE id_mesa = ?";
                    try (PreparedStatement psMesa = con.prepareStatement(sqlMesa)) {
                        psMesa.setInt(1, r.getIdMesa());
                        psMesa.executeUpdate();
                    }
                }
                
                con.commit();
                return true;
            } catch (SQLException ex) {
                if (con != null) con.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            System.err.println("Error en ReservaDAO.registrarReserva: " + e.getMessage());
            return false;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ex) {
                    System.err.println("Error al cerrar conexión en ReservaDAO: " + ex.getMessage());
                }
            }
        }
    }

    /**
     * Verifica si existe una reserva activa para una mesa específica en una fecha determinada.
     */
    public boolean existeReserva(int idMesa, Date fecha) {
        String sql = "SELECT COUNT(*) FROM reservas WHERE id_mesa = ? AND fecha_reserva = ? AND estado != 'CANCELADO'";
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMesa);
            ps.setDate(2, fecha);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en ReservaDAO.existeReserva: " + e.getMessage());
        }
        return false;
    }

    /**
     * Verifica si existe un conflicto de reserva en la misma mesa y fecha con menos de 2 horas de diferencia.
     * Retorna el objeto Reserva conflictivo si existe, o null si no hay conflicto.
     */
    public Reserva obtenerReservaConflictiva(int idMesa, Date fecha, Time hora) {
        String sql = "SELECT id_reserva, hora_reserva, estado FROM reservas " +
                     "WHERE id_mesa = ? AND fecha_reserva = ? AND estado != 'CANCELADO'";
        try (Connection con = conexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMesa);
            ps.setDate(2, fecha);
            try (ResultSet rs = ps.executeQuery()) {
                java.time.LocalTime nuevaHora = hora.toLocalTime();
                while (rs.next()) {
                    Time horaExistente = rs.getTime("hora_reserva");
                    java.time.LocalTime existenteHora = horaExistente.toLocalTime();
                    long diffMinutes = Math.abs(java.time.Duration.between(nuevaHora, existenteHora).toMinutes());
                    if (diffMinutes < 120) { // Menos de 2 horas (120 minutos)
                        Reserva r = new Reserva();
                        r.setIdReserva(rs.getInt("id_reserva"));
                        r.setHoraReserva(horaExistente);
                        r.setEstado(rs.getString("estado"));
                        return r;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en ReservaDAO.obtenerReservaConflictiva: " + e.getMessage());
        }
        return null;
    }
}
