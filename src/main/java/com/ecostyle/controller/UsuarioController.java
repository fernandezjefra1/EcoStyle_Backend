package com.ecostyle.controller;

import com.ecostyle.dao.UsuarioDAO;
import com.ecostyle.model.Usuario;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

public class UsuarioController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private UsuarioDAO dao;
    private Gson gson;

    public UsuarioController() {
        super();
        this.dao = new UsuarioDAO();
        this.gson = new Gson();
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        configurarCORS(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        configurarCORS(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        try {
            List<Usuario> usuarios = dao.listar();
            resp.getWriter().write(gson.toJson(usuarios));
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        configurarCORS(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        String pathInfo = req.getPathInfo();
        
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║  📥 PETICIÓN RECIBIDA                    ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println("🔗 PathInfo: " + pathInfo);
        System.out.println("🌐 URL completa: " + req.getRequestURL());
        
        try {
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = req.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            String jsonBody = sb.toString();
            
            System.out.println("📦 Body recibido: " + jsonBody);
            
            if (pathInfo != null && pathInfo.equals("/login")) {
                handleLogin(jsonBody, resp);
            } else {
                handleRegistro(jsonBody, resp);
            }
            
        } catch (Exception e) {
            System.out.println("💥 ERROR: " + e.getMessage());
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
        
        System.out.println("╚══════════════════════════════════════════╝\n");
    }
    
    private void configurarCORS(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        resp.setHeader("Access-Control-Max-Age", "3600");
    }
    
    private void handleLogin(String jsonBody, HttpServletResponse resp) throws IOException {
        System.out.println("🔐 Procesando LOGIN...");
        
        if (jsonBody == null || jsonBody.trim().isEmpty()) {
            System.out.println("❌ Body vacío");
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"Body vacío\"}");
            return;
        }
        
        Usuario credenciales = gson.fromJson(jsonBody, Usuario.class);
        
        if (credenciales == null) {
            System.out.println("❌ No se pudo parsear el JSON");
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"JSON inválido\"}");
            return;
        }
        
        System.out.println("📧 Correo: " + credenciales.getCorreo());
        System.out.println("🔑 Password: " + credenciales.getPassword());  // ✅ Usa getPassword()
        
        Usuario usuario = dao.login(credenciales.getCorreo(), credenciales.getPassword());  // ✅ Usa getPassword()
        
        if (usuario != null) {
            usuario.setPassword(null);  // ✅ No enviar password al frontend
            resp.setStatus(200);
            resp.getWriter().write(gson.toJson(usuario));
            System.out.println("✅ LOGIN EXITOSO - Usuario: " + usuario.getNombre());
        } else {
            resp.setStatus(401);
            resp.getWriter().write("{\"error\":\"Credenciales incorrectas\"}");
            System.out.println("❌ LOGIN FALLIDO");
        }
    }
    
    private void handleRegistro(String jsonBody, HttpServletResponse resp) throws IOException {
        System.out.println("📝 Procesando REGISTRO...");
        
        if (jsonBody == null || jsonBody.trim().isEmpty()) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"Body vacío\"}");
            return;
        }
        
        Usuario nuevo = gson.fromJson(jsonBody, Usuario.class);
        
        boolean ok = dao.registrar(nuevo);
        
        if (ok) {
            resp.setStatus(201);
            resp.getWriter().write("{\"success\":true,\"message\":\"Usuario registrado\"}");
            System.out.println("✅ Usuario registrado: " + nuevo.getCorreo());
        } else {
            resp.setStatus(400);
            resp.getWriter().write("{\"success\":false,\"message\":\"Error al registrar usuario\"}");
            System.out.println("❌ Error al registrar");
        }
    }
 // UsuarioController.java - AGREGAR MÉTODO PUT PARA ACTUALIZAR PERFIL

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        configurarCORS(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        try {
            BufferedReader reader = req.getReader();
            Usuario usuario = gson.fromJson(reader, Usuario.class);
            
            boolean ok = dao.actualizar(usuario);
            
            if (ok) {
                resp.setStatus(200);
                resp.getWriter().write("{\"success\":true,\"message\":\"Usuario actualizado\"}");
            } else {
                resp.setStatus(400);
                resp.getWriter().write("{\"success\":false,\"message\":\"Error al actualizar\"}");
            }
            
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }
}