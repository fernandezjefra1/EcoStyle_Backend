// DetalleBoletaDAO.java - DETALLE DE PEDIDOS CON DESCUENTO DE STOCK
package com.ecostyle.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ecostyle.config.ConexionBD;
import com.ecostyle.model.DetalleBoleta;

public class DetalleBoletaDAO {

    // ✅ Agregar detalle de boleta Y descontar stock automáticamente
    public boolean agregar(DetalleBoleta detalle) {
        String sql = "INSERT INTO detalle_boleta (id_boleta, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";
        double subtotal = detalle.getCantidad() * detalle.getPrecio_unitario();

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = ConexionBD.getConexion();
            con.setAutoCommit(false);

            // 1️⃣ Insertar detalle de boleta
            ps = con.prepareStatement(sql);
            ps.setInt(1, detalle.getId_boleta());
            ps.setInt(2, detalle.getId_producto());
            ps.setInt(3, detalle.getCantidad());
            ps.setDouble(4, detalle.getPrecio_unitario());
            ps.setDouble(5, subtotal);

            int result = ps.executeUpdate();

            // 2️⃣ Descontar stock
            if (result > 0) {
                boolean ok = descontarStockProducto(con, detalle.getId_producto(), detalle.getCantidad());
                if (ok) {
                    con.commit();
                    return true;
                } else {
                    con.rollback();
                    return false;
                }
            }

            con.rollback();
            return false;

        } catch (Exception e) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;

        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    private boolean descontarStockProducto(Connection con, int idProducto, int cantidad) throws SQLException {
        String sql = "UPDATE productos SET stock = stock - ? WHERE id_producto = ? AND stock >= ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);
            ps.setInt(3, cantidad);

            return ps.executeUpdate() > 0;
        }
    }

    // ✅ Listar detalles de una boleta (CORREGIDO con imagen_url)
    public List<Map<String, Object>> listarPorBoleta(int idBoleta) {
        List<Map<String, Object>> lista = new ArrayList<>();

        String sql = "SELECT d.*, p.nombre, p.imagen_url " +
                     "FROM detalle_boleta d " +
                     "JOIN productos p ON d.id_producto = p.id_producto " +
                     "WHERE d.id_boleta = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idBoleta);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, Object> detalle = new HashMap<>();
                detalle.put("id_detalle", rs.getInt("id_detalle"));
                detalle.put("id_producto", rs.getInt("id_producto"));
                detalle.put("nombre", rs.getString("nombre"));
                detalle.put("cantidad", rs.getInt("cantidad"));
                detalle.put("precio_unitario", rs.getDouble("precio_unitario"));
                detalle.put("subtotal", rs.getDouble("subtotal"));
                detalle.put("imagen_url", rs.getString("imagen_url")); // ✅ AHORA SÍ ENVÍA LA URL CORRECTA

                lista.add(detalle);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }
}
