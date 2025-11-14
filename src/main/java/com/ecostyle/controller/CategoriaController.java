// CategoriaController.java - GESTIÓN DE CATEGORÍAS
package com.ecostyle.controller;

import com.ecostyle.dao.CategoriaDAO;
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

public class CategoriaController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CategoriaDAO dao = new CategoriaDAO();
    private Gson gson = new Gson();

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        configurarCORS(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    // ✅ LISTAR CATEGORÍAS
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        configurarCORS(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            String pathInfo = req.getPathInfo();

            // GET /categorias/subcategorias?id=1
            if (pathInfo != null && pathInfo.equals("/subcategorias")) {
                String idParam = req.getParameter("id");

                if (idParam == null) {
                    resp.setStatus(400);
                    resp.getWriter().write("{\"error\":\"Falta parámetro id\"}");
                    return;
                }

                int idCategoria = Integer.parseInt(idParam);
                List<Map<String, Object>> subcategorias = dao.listarSubcategorias(idCategoria);

                resp.getWriter().write(gson.toJson(subcategorias));
                return;
            }

            // GET /categorias
            List<Map<String, Object>> categorias = dao.listar();
            resp.getWriter().write(gson.toJson(categorias));

        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    // ✅ CREAR CATEGORÍA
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

            String nombre = (String) data.get("nombre");
            boolean ok = dao.crear(nombre);

            if (ok) {
                resp.setStatus(201);
                resp.getWriter().write("{\"success\":true,\"message\":\"Categoría creada\"}");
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

    // ✅ ELIMINAR CATEGORÍA
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        configurarCORS(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {

            String idParam = req.getParameter("id");
            if (idParam == null) {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"Falta parámetro id\"}");
                return;
            }

            int id = Integer.parseInt(idParam);
            boolean ok = dao.eliminar(id);

            if (ok) {
                resp.setStatus(200);
                resp.getWriter().write("{\"success\":true,\"message\":\"Categoría eliminada\"}");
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
