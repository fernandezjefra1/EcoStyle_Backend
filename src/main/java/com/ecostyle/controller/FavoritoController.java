// FavoritoController.java - ENDPOINTS DE FAVORITOS
package com.ecostyle.controller;

import com.ecostyle.dao.FavoritoDAO;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

public class FavoritoController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private FavoritoDAO dao = new FavoritoDAO();
    private Gson gson = new Gson();

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        configurarCORS(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    // ✅ LISTAR FAVORITOS DEL USUARIO
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        configurarCORS(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            String pathInfo = req.getPathInfo();

            // GET /favoritos/verificar?id_usuario=1&id_producto=2
            if (pathInfo != null && pathInfo.equals("/verificar")) {
                String idUsuarioParam = req.getParameter("id_usuario");
                String idProductoParam = req.getParameter("id_producto");

                if (idUsuarioParam == null || idProductoParam == null) {
                    resp.setStatus(400);
                    resp.getWriter().write("{\"error\":\"Faltan parámetros\"}");
                    return;
                }

                int idUsuario = Integer.parseInt(idUsuarioParam);
                int idProducto = Integer.parseInt(idProductoParam);

                boolean esFavorito = dao.esFavorito(idUsuario, idProducto);
                resp.getWriter().write("{\"esFavorito\":" + esFavorito + "}");
                return;
            }

            // GET /favoritos?id_usuario=1
            String idUsuarioParam = req.getParameter("id_usuario");
            if (idUsuarioParam == null) {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"Falta parámetro id_usuario\"}");
                return;
            }

            int idUsuario = Integer.parseInt(idUsuarioParam);
            List<Map<String, Object>> favoritos = dao.listarPorUsuario(idUsuario);

            resp.getWriter().write(gson.toJson(favoritos));

        } catch (NumberFormatException e) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"Parámetros inválidos\"}");
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    // ✅ AGREGAR A FAVORITOS
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        configurarCORS(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            BufferedReader reader = req.getReader();

            Type typeMap = new TypeToken<Map<String, Object>>() {}.getType();
            Map<String, Object> data = gson.fromJson(reader, typeMap);

            int idUsuario = ((Number) data.get("id_usuario")).intValue();
            int idProducto = ((Number) data.get("id_producto")).intValue();

            boolean ok = dao.agregar(idUsuario, idProducto);

            if (ok) {
                resp.setStatus(200);
                resp.getWriter().write("{\"success\":true,\"message\":\"Agregado a favoritos\"}");
            } else {
                resp.setStatus(400);
                resp.getWriter().write("{\"success\":false,\"message\":\"Ya está en favoritos\"}");
            }

        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    // ✅ ELIMINAR FAVORITO
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        configurarCORS(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {

            String idUsuarioParam = req.getParameter("id_usuario");
            String idProductoParam = req.getParameter("id_producto");

            if (idUsuarioParam == null || idProductoParam == null) {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"Faltan parámetros\"}");
                return;
            }

            int idUsuario = Integer.parseInt(idUsuarioParam);
            int idProducto = Integer.parseInt(idProductoParam);

            boolean ok = dao.eliminar(idUsuario, idProducto);

            if (ok) {
                resp.setStatus(200);
                resp.getWriter().write("{\"success\":true,\"message\":\"Eliminado de favoritos\"}");
            } else {
                resp.setStatus(400);
                resp.getWriter().write("{\"success\":false}");
            }

        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    private void configurarCORS(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        resp.setHeader("Access-Control-Max-Age", "3600");
    }
}
