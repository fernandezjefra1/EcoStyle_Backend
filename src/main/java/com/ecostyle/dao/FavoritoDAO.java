// FavoritoDAO.java - GESTIÓN DE FAVORITOS
package com.ecostyle.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.ecostyle.config.ConexionBD;

public class FavoritoDAO {

    // ✅ Agregar producto a favoritos
    public boolean agregar(int idUsuario, int idProducto) {
        String sql = "INSERT INTO favoritos (id_usuario, id_producto) VALUES (?, ?)";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idProducto);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false; // ya existe
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Eliminar de favoritos
    public boolean eliminar(int idUsuario, int idProducto) {
        String sql = "DELETE FROM favoritos WHERE id_usuario = ? AND id_producto = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idProducto);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ ✅ ✅ Listar favoritos DEL USUARIO con IMAGEN_URL CORRECTA
    public List<Map<String, Object>> listarPorUsuario(int idUsuario) {
        List<Map<String, Object>> lista = new ArrayList<>();

        String sql = "SELECT f.id_favorito, p.id_producto, p.nombre, p.descripcion, " +
                     "p.precio, p.stock, p.imagen_url " +           // ✅ CAMBIO REAL AQUÍ
                     "FROM favoritos f " +
                     "JOIN productos p ON f.id_producto = p.id_producto " +
                     "WHERE f.id_usuario = ? " +
                     "ORDER BY f.fecha_agregado DESC";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("id_favorito", rs.getInt("id_favorito"));
                item.put("id_producto", rs.getInt("id_producto"));
                item.put("nombre", rs.getString("nombre"));
                item.put("descripcion", rs.getString("descripcion"));
                item.put("precio", rs.getDouble("precio"));
                item.put("stock", rs.getInt("stock"));
                item.put("imagen_url", rs.getString("imagen_url"));   // ✅ ENVIAMOS URL REAL

                lista.add(item);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    // ✅ Verificar si un producto está en favoritos
    public boolean esFavorito(int idUsuario, int idProducto) {
        String sql = "SELECT COUNT(*) as existe FROM favoritos WHERE id_usuario = ? AND id_producto = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idProducto);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("existe") > 0;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
