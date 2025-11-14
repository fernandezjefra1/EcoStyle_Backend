// CarritoDAO.java - GESTIÓN COMPLETA DEL CARRITO
package com.ecostyle.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ecostyle.config.ConexionBD;

public class CarritoDAO {

    // ✅ Agregar producto al carrito
    public boolean agregar(int idUsuario, int idProducto, int cantidad) {
        // Verificar si el producto ya existe en el carrito
        String sqlCheck = "SELECT cantidad FROM carrito WHERE id_usuario = ? AND id_producto = ?";
        String sqlUpdate = "UPDATE carrito SET cantidad = cantidad + ? WHERE id_usuario = ? AND id_producto = ?";
        String sqlInsert = "INSERT INTO carrito (id_usuario, id_producto, cantidad) VALUES (?, ?, ?)";

        try (Connection con = ConexionBD.getConexion()) {
            PreparedStatement psCheck = con.prepareStatement(sqlCheck);
            psCheck.setInt(1, idUsuario);
            psCheck.setInt(2, idProducto);
            ResultSet rs = psCheck.executeQuery();

            if (rs.next()) {
                // Ya existe, actualizar cantidad
                PreparedStatement psUpdate = con.prepareStatement(sqlUpdate);
                psUpdate.setInt(1, cantidad);
                psUpdate.setInt(2, idUsuario);
                psUpdate.setInt(3, idProducto);
                return psUpdate.executeUpdate() > 0;
            } else {
                // No existe, insertar nuevo
                PreparedStatement psInsert = con.prepareStatement(sqlInsert);
                psInsert.setInt(1, idUsuario);
                psInsert.setInt(2, idProducto);
                psInsert.setInt(3, cantidad);
                return psInsert.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

 // ✅ Listar carrito del usuario con detalles de productos (incluye imagen_url)
    public List<Map<String, Object>> listarPorUsuario(int idUsuario) {
        List<Map<String, Object>> lista = new ArrayList<>();

        String sql = "SELECT c.id_carrito, c.cantidad, p.id_producto, p.nombre, p.precio, p.imagen_url, p.stock " +
                     "FROM carrito c " +
                     "JOIN productos p ON c.id_producto = p.id_producto " +
                     "WHERE c.id_usuario = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("id_carrito", rs.getInt("id_carrito"));
                item.put("id_producto", rs.getInt("id_producto"));
                item.put("nombre", rs.getString("nombre"));
                item.put("precio", rs.getDouble("precio"));
                item.put("cantidad", rs.getInt("cantidad"));
                item.put("stock", rs.getInt("stock"));
                item.put("imagen_url", rs.getString("imagen_url")); // ✅ AHORA SÍ ENVÍAS LA URL REAL
                item.put("subtotal", rs.getDouble("precio") * rs.getInt("cantidad"));

                lista.add(item);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }


    // ✅ Actualizar cantidad de un producto en el carrito
    public boolean actualizarCantidad(int idCarrito, int cantidad) {
        String sql = "UPDATE carrito SET cantidad = ? WHERE id_carrito = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setInt(2, idCarrito);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Eliminar producto del carrito
    public boolean eliminar(int idCarrito) {
        String sql = "DELETE FROM carrito WHERE id_carrito = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCarrito);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Vaciar carrito del usuario
    public boolean vaciar(int idUsuario) {
        String sql = "DELETE FROM carrito WHERE id_usuario = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Contar productos en el carrito
    public int contarProductos(int idUsuario) {
        String sql = "SELECT COUNT(*) as total FROM carrito WHERE id_usuario = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
}