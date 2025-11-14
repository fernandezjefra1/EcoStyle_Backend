// ProductoDAO.java - CORREGIDO ✅
package com.ecostyle.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.ecostyle.config.ConexionBD;
import com.ecostyle.model.Producto;

public class ProductoDAO {

    // ✅ Listar todos los productos
    public List<Producto> listar() {
        List<Producto> lista = new ArrayList<>();
        // ✅ CORREGIDO: Ahora usa imagen_url en lugar de imagen_nombre
        String sql = "SELECT id_producto, nombre, descripcion, precio, id_categoria, id_subcategoria, stock, imagen_url FROM productos ORDER BY fecha_creacion DESC";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Producto p = new Producto();
                p.setId_producto(rs.getInt("id_producto"));
                p.setNombre(rs.getString("nombre"));
                p.setDescripcion(rs.getString("descripcion"));
                p.setPrecio(rs.getDouble("precio"));
                p.setId_categoria(rs.getInt("id_categoria"));
                p.setId_subcategoria(rs.getInt("id_subcategoria"));
                p.setStock(rs.getInt("stock"));
                p.setImagen_url(rs.getString("imagen_url"));  // ✅ CORRECTO
                lista.add(p);
            }
            
            System.out.println("✅ ProductoDAO.listar() devolvió " + lista.size() + " productos");
            
        } catch (Exception e) {
            System.err.println("❌ Error en ProductoDAO.listar():");
            e.printStackTrace();
        }
        return lista;
    }

    // ✅ Obtener producto por ID
    public Producto obtenerPorId(int id) {
        String sql = "SELECT * FROM productos WHERE id_producto = ?";
        Producto p = null;

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                p = new Producto();
                p.setId_producto(rs.getInt("id_producto"));
                p.setNombre(rs.getString("nombre"));
                p.setDescripcion(rs.getString("descripcion"));
                p.setPrecio(rs.getDouble("precio"));
                p.setId_categoria(rs.getInt("id_categoria"));
                p.setId_subcategoria(rs.getInt("id_subcategoria"));
                p.setStock(rs.getInt("stock"));
                p.setImagen_url(rs.getString("imagen_url"));  // ✅ CORRECTO
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return p;
    }

    // ✅ Crear nuevo producto
    public boolean crear(Producto p) {
        String sql = "INSERT INTO productos (nombre, descripcion, precio, id_categoria, id_subcategoria, stock, imagen_url) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getId_categoria());
            ps.setInt(5, p.getId_subcategoria());
            ps.setInt(6, p.getStock());
            ps.setString(7, p.getImagen_url());  // ✅ CORRECTO
            
            int resultado = ps.executeUpdate();
            System.out.println("✅ Producto creado: " + (resultado > 0 ? "éxito" : "falló"));
            
            return resultado > 0;
            
        } catch (Exception e) {
            System.err.println("❌ Error al crear producto:");
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Actualizar producto
    public boolean actualizar(Producto p) {
        String sql = "UPDATE productos SET nombre=?, descripcion=?, precio=?, id_categoria=?, id_subcategoria=?, stock=?, imagen_url=? WHERE id_producto=?";
        
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getId_categoria());
            ps.setInt(5, p.getId_subcategoria());
            ps.setInt(6, p.getStock());
            ps.setString(7, p.getImagen_url());  // ✅ CORRECTO
            ps.setInt(8, p.getId_producto());
            
            int resultado = ps.executeUpdate();
            System.out.println("✅ Producto actualizado ID " + p.getId_producto() + ": " + (resultado > 0 ? "éxito" : "falló"));
            
            return resultado > 0;
            
        } catch (Exception e) {
            System.err.println("❌ Error al actualizar producto:");
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Eliminar producto
    public boolean eliminar(int id) {
        String sql = "DELETE FROM productos WHERE id_producto = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            int resultado = ps.executeUpdate();
            System.out.println("✅ Producto eliminado ID " + id + ": " + (resultado > 0 ? "éxito" : "falló"));
            
            return resultado > 0;
        } catch (Exception e) {
            System.err.println("❌ Error al eliminar producto:");
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Buscar productos por nombre
    public List<Producto> buscarPorNombre(String nombre) {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE nombre LIKE ? ORDER BY nombre";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + nombre + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Producto p = new Producto();
                p.setId_producto(rs.getInt("id_producto"));
                p.setNombre(rs.getString("nombre"));
                p.setDescripcion(rs.getString("descripcion"));
                p.setPrecio(rs.getDouble("precio"));
                p.setId_categoria(rs.getInt("id_categoria"));
                p.setId_subcategoria(rs.getInt("id_subcategoria"));
                p.setStock(rs.getInt("stock"));
                p.setImagen_url(rs.getString("imagen_url"));  // ✅ CORRECTO
                lista.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ✅ Productos con stock bajo
    public List<Producto> obtenerProductosBajoStock(int limite) {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE stock <= ? ORDER BY stock ASC";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limite);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Producto p = new Producto();
                p.setId_producto(rs.getInt("id_producto"));
                p.setNombre(rs.getString("nombre"));
                p.setStock(rs.getInt("stock"));
                p.setImagen_url(rs.getString("imagen_url"));  // ✅ CORRECTO
                lista.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ✅ Descontar stock de producto (para cuando se realiza una compra)
    public boolean descontarStock(int idProducto, int cantidad) {
        String sql = "UPDATE productos SET stock = stock - ? WHERE id_producto = ? AND stock >= ?";
        
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);
            ps.setInt(3, cantidad); // Verifica que haya suficiente stock
            
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}