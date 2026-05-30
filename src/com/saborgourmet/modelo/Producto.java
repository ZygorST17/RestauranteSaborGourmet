package com.saborgourmet.modelo;

/**
 * Entidad que representa un Producto.
 * Mapea exactamente con la tabla 'productos'.
 */
public class Producto {
    private int idProducto;
    private String nombreProducto; // Mapeado de 'nombre_producto'
    private String descripcion;
    private double precio;
    private int stock;
    private int stockMinimo; // Mapeado de 'stock_minimo'
    private String imagen;
    private String estado; // 'DISPONIBLE', 'NO_DISPONIBLE'
    private int idCategoria;

    public Producto() {}

    public Producto(int idProducto, String nombreProducto, String descripcion, double precio, int stock, int stockMinimo, String imagen, String estado, int idCategoria) {
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
        this.imagen = imagen;
        this.estado = estado;
        this.idCategoria = idCategoria;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    @Override
    public String toString() {
        return nombreProducto + " (S/ " + String.format("%.2f", precio) + ")";
    }
}
