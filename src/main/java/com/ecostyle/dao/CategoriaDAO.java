// CategoriaDAO.java - GESTIÓN DE CATEGORÍAS Y SUBCATEGORÍAS
package com.ecostyle.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.ecostyle.config.ConexionBD;

public class CategoriaDAO {

    // ✅ Listar todas las categorías
    public List<Map<String, Object>> listar() {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT * FROM categorias ORDER BY nombre_categoria";

        try (Connection con = ConexionBD.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Map<String, Object> cat = new HashMap<>();
                cat.put("id_categoria", rs.getInt("id_categoria"));
                cat.put("nombre", rs.getString("nombre_categoria"));
                lista.add(cat);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ✅ Listar subcategorías por categoría
    public List<Map<String, Object>> listarSubcategorias(int idCategoria) {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT * FROM subcategorias WHERE id_categoria = ? ORDER BY nombre_subcategoria";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCategoria);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, Object> sub = new HashMap<>();
                sub.put("id_subcategoria", rs.getInt("id_subcategoria"));
                sub.put("nombre", rs.getString("nombre_subcategoria"));
                lista.add(sub);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ✅ Crear categoría
    public boolean crear(String nombre) {
        String sql = "INSERT INTO categorias (nombre_categoria) VALUES (?)";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Eliminar categoría
    public boolean eliminar(int id) {
        String sql = "DELETE FROM categorias WHERE id_categoria = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}