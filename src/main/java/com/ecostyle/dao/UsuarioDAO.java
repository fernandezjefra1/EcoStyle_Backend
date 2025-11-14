// UsuarioDAO.java - GESTIÓN DE USUARIOS CON ROL
package com.ecostyle.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.ecostyle.config.ConexionBD;
import com.ecostyle.model.Usuario;

public class UsuarioDAO {

    // ✅ Listar todos los usuarios
    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios";

        try (Connection con = ConexionBD.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId_usuario(rs.getInt("id_usuario"));
                u.setNombre(rs.getString("nombre"));
                u.setCorreo(rs.getString("correo"));
                u.setPassword(rs.getString("contraseña"));
                u.setRol(rs.getString("rol"));
                u.setDireccion(rs.getString("direccion"));
                u.setTelefono(rs.getString("telefono"));
                lista.add(u);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ✅ Registrar nuevo usuario (CON ROL)
    public boolean registrar(Usuario u) {
        String sql = "INSERT INTO usuarios (nombre, correo, contraseña, rol, direccion, telefono) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getNombre());
            ps.setString(2, u.getCorreo());
            ps.setString(3, u.getPassword());
            ps.setString(4, u.getRol() != null ? u.getRol() : "cliente");
            ps.setString(5, u.getDireccion());
            ps.setString(6, u.getTelefono());
            ps.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Método de Login (CON ROL)
    public Usuario login(String correo, String password) {
        String sql = "SELECT * FROM usuarios WHERE correo = ? AND contraseña = ?";
        Usuario usuario = null;
        
        System.out.println("===========================================");
        System.out.println("🔍 DAO - INTENTANDO LOGIN");
        System.out.println("📧 Correo: " + correo);
        System.out.println("🔑 Password: " + password);
        System.out.println("===========================================");

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                usuario = new Usuario();
                usuario.setId_usuario(rs.getInt("id_usuario"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setCorreo(rs.getString("correo"));
                usuario.setRol(rs.getString("rol"));
                usuario.setDireccion(rs.getString("direccion"));
                usuario.setTelefono(rs.getString("telefono"));
                
                System.out.println("✅ Usuario encontrado: " + usuario.getNombre() + " (Rol: " + usuario.getRol() + ")");
            } else {
                System.out.println("❌ No se encontró usuario");
            }

        } catch (Exception e) {
            System.out.println("💥 ERROR: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("===========================================");
        return usuario;
    }

    // ✅ Obtener usuario por ID
    public Usuario obtenerPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE id_usuario = ?";
        Usuario usuario = null;

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                usuario = new Usuario();
                usuario.setId_usuario(rs.getInt("id_usuario"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setCorreo(rs.getString("correo"));
                usuario.setRol(rs.getString("rol"));
                usuario.setDireccion(rs.getString("direccion"));
                usuario.setTelefono(rs.getString("telefono"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return usuario;
    }

    // ✅ Actualizar usuario (sin modificar el rol)
    public boolean actualizar(Usuario u) {
        String sql;
        
        // Si hay contraseña, actualizarla también
        if (u.getPassword() != null && !u.getPassword().isEmpty()) {
            sql = "UPDATE usuarios SET nombre=?, correo=?, contraseña=?, direccion=?, telefono=? WHERE id_usuario=?";
        } else {
            sql = "UPDATE usuarios SET nombre=?, correo=?, direccion=?, telefono=? WHERE id_usuario=?";
        }

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getNombre());
            ps.setString(2, u.getCorreo());
            
            if (u.getPassword() != null && !u.getPassword().isEmpty()) {
                ps.setString(3, u.getPassword());
                ps.setString(4, u.getDireccion());
                ps.setString(5, u.getTelefono());
                ps.setInt(6, u.getId_usuario());
            } else {
                ps.setString(3, u.getDireccion());
                ps.setString(4, u.getTelefono());
                ps.setInt(5, u.getId_usuario());
            }

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Eliminar usuario
    public boolean eliminar(int id) {
        String sql = "DELETE FROM usuarios WHERE id_usuario = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Verificar si correo existe
    public boolean existeCorreo(String correo) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE correo = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}