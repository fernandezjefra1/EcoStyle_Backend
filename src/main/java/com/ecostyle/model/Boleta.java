package com.ecostyle.model;

import java.util.Date;

public class Boleta {
    private int id_boleta;
    private int id_usuario;
    private int id_carrito;
    private Date fecha_emision;
    private String metodo_pago;
    private double total;

    public int getId_boleta() { return id_boleta; }
    public void setId_boleta(int id_boleta) { this.id_boleta = id_boleta; }
    public int getId_usuario() { return id_usuario; }
    public void setId_usuario(int id_usuario) { this.id_usuario = id_usuario; }
    public int getId_carrito() { return id_carrito; }
    public void setId_carrito(int id_carrito) { this.id_carrito = id_carrito; }
    public Date getFecha_emision() { return fecha_emision; }
    public void setFecha_emision(Date fecha_emision) { this.fecha_emision = fecha_emision; }
    public String getMetodo_pago() { return metodo_pago; }
    public void setMetodo_pago(String metodo_pago) { this.metodo_pago = metodo_pago; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}
