package com.saborgourmet.modelo;

/**
 * Entidad que representa un Rol de usuario en el sistema.
 * Mapea exactamente con la tabla 'roles'.
 */
public class Rol {
    private int idRol; // Mapeado de 'id_rol'
    private String nombreRol; // Mapeado de 'nombre_rol'

    public Rol() {}

    public Rol(int idRol, String nombreRol) {
        this.idRol = idRol;
        this.nombreRol = nombreRol;
    }

    public int getIdRol() {
        return idRol;
    }

    public void setIdRol(int idRol) {
        this.idRol = idRol;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }

    @Override
    public String toString() {
        return nombreRol;
    }
}
