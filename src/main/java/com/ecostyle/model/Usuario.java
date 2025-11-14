package com.ecostyle.model;

import java.util.Date;

public class Usuario {
    private int id_usuario;
    private String nombre;
    private String correo;
    private String password;
    private String rol; // ⭐ ASEGÚRATE QUE ESTÉ
    private String direccion;
    private String telefono;
    private Date fecha_registro;

    // Getters y Setters
    public int getId_usuario() { return id_usuario; }
    public void setId_usuario(int id_usuario) { this.id_usuario = id_usuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRol() { return rol; } // ⭐
    public void setRol(String rol) { this.rol = rol; } // ⭐

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public Date getFecha_registro() { return fecha_registro; }
    public void setFecha_registro(Date fecha_registro) { this.fecha_registro = fecha_registro; }
}