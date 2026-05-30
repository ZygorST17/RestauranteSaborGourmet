package com.saborgourmet.modelo;

/**
 * Entidad que representa un Usuario del sistema.
 * Mapea exactamente con la tabla 'usuarios'.
 */
public class Usuario {
    private int idUsuario; // Mapeado de 'id_usuario'
    private String nombre;
    private String apellido;
    private String usuario;
    private String contraseña; // Mapeado de 'contraseña' con 'ñ'
    private String telefono;
    private String correo;
    private String estado; // 'ACTIVO', 'INACTIVO'
    private int idRol; // Mapeado de 'id_rol'
    
    // Campo auxiliar para almacenar el nombre del rol asociado
    private String nombreRol;

    public Usuario() {}

    public Usuario(int idUsuario, String nombre, String apellido, String usuario, String contraseña, String telefono, String correo, String estado, int idRol) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.usuario = usuario;
        this.contraseña = contraseña;
        this.telefono = telefono;
        this.correo = correo;
        this.estado = estado;
        this.idRol = idRol;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getContraseña() {
        return contraseña;
    }

    public void setContraseña(String contraseña) {
        this.contraseña = contraseña;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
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
        return nombre + " " + apellido + " (" + (nombreRol != null ? nombreRol : "Rol ID: " + idRol) + ")";
    }
}
