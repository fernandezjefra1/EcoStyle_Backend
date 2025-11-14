package com.ecostyle.model;

public class DetalleBoleta {
    private int id_detalle;
    private int id_boleta;
    private int id_producto;
    private int cantidad;
    private double precio_unitario; // ⭐ AGREGAR
    private double subtotal;

    // Getters y Setters
    public int getId_detalle() { return id_detalle; }
    public void setId_detalle(int id_detalle) { this.id_detalle = id_detalle; }
    
    public int getId_boleta() { return id_boleta; }
    public void setId_boleta(int id_boleta) { this.id_boleta = id_boleta; }
    
    public int getId_producto() { return id_producto; }
    public void setId_producto(int id_producto) { this.id_producto = id_producto; }
    
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    
    public double getPrecio_unitario() { return precio_unitario; } // ⭐ AGREGAR
    public void setPrecio_unitario(double precio_unitario) { this.precio_unitario = precio_unitario; } // ⭐ AGREGAR
    
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
}