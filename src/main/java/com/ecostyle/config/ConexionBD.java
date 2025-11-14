package com.ecostyle.config;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConexionBD {
    private static Connection conexion = null;

    private static final String URL = "jdbc:mysql://localhost:3306/ecostyle_db";
    private static final String USER = "root";
    private static final String PASSWORD = "root"; // ← CAMBIA ESTO POR TU CONTRASEÑA DE MYSQL

    public static Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conexion = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Conexión exitosa a la base de datos.");
            }
        } catch (Exception e) {
            System.out.println("❌ Error en la conexión: " + e.getMessage());
            e.printStackTrace();
        }
        return conexion;
    }
}