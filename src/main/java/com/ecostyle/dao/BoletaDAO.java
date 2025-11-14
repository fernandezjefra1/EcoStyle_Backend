// BoletaDAO.java - GESTIÓN DE PEDIDOS/BOLETAS
package com.ecostyle.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.ecostyle.config.ConexionBD;

public class BoletaDAO {

    // ✅ Crear nueva boleta
    public int crear(int idUsuario, String metodoPago, double total) {
        String numeroBoleta = generarNumeroBoleta();
        String sql = "INSERT INTO boletas (id_usuario, numero_boleta, total, metodo_pago) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, idUsuario);
            ps.setString(2, numeroBoleta);
            ps.setDouble(3, total);
            ps.setString(4, metodoPago);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1); // Retorna el ID de la boleta creada
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    // ✅ Listar boletas del usuario
    public List<Map<String, Object>> listarPorUsuario(int idUsuario) {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT * FROM boletas WHERE id_usuario = ? ORDER BY fecha_emision DESC";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, Object> boleta = new HashMap<>();
                boleta.put("id_boleta", rs.getInt("id_boleta"));
                boleta.put("numero_boleta", rs.getString("numero_boleta"));
                boleta.put("total", rs.getDouble("total"));
                boleta.put("metodo_pago", rs.getString("metodo_pago"));
                boleta.put("estado", rs.getString("estado"));
                boleta.put("fecha_emision", rs.getTimestamp("fecha_emision"));
                lista.add(boleta);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ✅ Obtener boleta por ID
    public Map<String, Object> obtenerPorId(int idBoleta) {
        String sql = "SELECT * FROM boletas WHERE id_boleta = ?";
        Map<String, Object> boleta = null;

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idBoleta);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                boleta = new HashMap<>();
                boleta.put("id_boleta", rs.getInt("id_boleta"));
                boleta.put("numero_boleta", rs.getString("numero_boleta"));
                boleta.put("total", rs.getDouble("total"));
                boleta.put("metodo_pago", rs.getString("metodo_pago"));
                boleta.put("estado", rs.getString("estado"));
                boleta.put("fecha_emision", rs.getTimestamp("fecha_emision"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return boleta;
    }

    // ✅ Actualizar estado de boleta
    public boolean actualizarEstado(int idBoleta, String estado) {
        String sql = "UPDATE boletas SET estado = ? WHERE id_boleta = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setInt(2, idBoleta);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ NUEVO: Listar todas las boletas (para admin)
    public List<Map<String, Object>> listarTodas() {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT b.*, u.nombre as nombre_cliente FROM boletas b " +
                     "JOIN usuarios u ON b.id_usuario = u.id_usuario " +
                     "ORDER BY b.fecha_emision DESC";

        try (Connection con = ConexionBD.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Map<String, Object> boleta = new HashMap<>();
                boleta.put("id_boleta", rs.getInt("id_boleta"));
                boleta.put("numero_boleta", rs.getString("numero_boleta"));
                boleta.put("nombre_cliente", rs.getString("nombre_cliente"));
                boleta.put("total", rs.getDouble("total"));
                boleta.put("estado", rs.getString("estado"));
                boleta.put("fecha_emision", rs.getTimestamp("fecha_emision"));
                lista.add(boleta);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ✅ Generar número de boleta único
    private String generarNumeroBoleta() {
        return "B" + System.currentTimeMillis();
    }
}