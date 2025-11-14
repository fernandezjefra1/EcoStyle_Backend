package com.ecostyle.controller;

import com.ecostyle.dao.ProductoDAO;
import com.ecostyle.model.Producto;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public class ProductoController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ProductoDAO dao;
    private Gson gson;

    // ✅ CONSTRUCTOR
    public ProductoController() {
        super();
        this.dao = new ProductoDAO();
        this.gson = new Gson();
    }

    // ✅ LISTAR PRODUCTOS O BUSCAR POR ID (GET)
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        configurarCORS(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            // 🔍 Verificar si viene el parámetro "id"
            String idParam = request.getParameter("id");
            
            if (idParam != null && !idParam.isEmpty()) {
                // Buscar UN producto por ID
                int id = Integer.parseInt(idParam);
                Producto producto = dao.obtenerPorId(id);
                
                if (producto != null) {
                    response.getWriter().write(gson.toJson(producto));
                } else {
                    response.setStatus(404);
                    response.getWriter().write("{\"error\":\"Producto no encontrado\"}");
                }
            } else {
                // Listar TODOS los productos
                List<Producto> productos = dao.listar();
                response.getWriter().write(gson.toJson(productos));
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(400);
            response.getWriter().write("{\"error\":\"ID inválido\"}");
        } catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    // ✅ INSERTAR PRODUCTO (POST)
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        configurarCORS(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            // Leer el JSON del body
            Producto producto = gson.fromJson(request.getReader(), Producto.class);

            // Guardar el producto usando el DAO
            boolean exito = dao.crear(producto);

            if (exito) {
                response.setStatus(201);
                response.getWriter().write("{\"mensaje\":\"✅ Producto guardado correctamente\"}");
            } else {
                response.setStatus(400);
                response.getWriter().write("{\"error\":\"❌ No se pudo guardar el producto\"}");
            }

        } catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\":\"Error interno: " + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    // ✅ ACTUALIZAR PRODUCTO (PUT)
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        configurarCORS(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            Producto producto = gson.fromJson(request.getReader(), Producto.class);
            boolean exito = dao.actualizar(producto);

            if (exito) {
                response.setStatus(200);
                response.getWriter().write("{\"mensaje\":\"✅ Producto actualizado correctamente\"}");
            } else {
                response.setStatus(400);
                response.getWriter().write("{\"error\":\"❌ No se pudo actualizar el producto\"}");
            }

        } catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\":\"Error interno: " + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    // ✅ ELIMINAR PRODUCTO (DELETE)
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        configurarCORS(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            String idParam = request.getParameter("id");
            if (idParam == null) {
                response.setStatus(400);
                response.getWriter().write("{\"error\":\"Falta el parámetro 'id'\"}");
                return;
            }

            int id = Integer.parseInt(idParam);
            boolean exito = dao.eliminar(id);

            if (exito) {
                response.setStatus(200);
                response.getWriter().write("{\"mensaje\":\"✅ Producto eliminado correctamente\"}");
            } else {
                response.setStatus(400);
                response.getWriter().write("{\"error\":\"❌ No se pudo eliminar el producto\"}");
            }

        } catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\":\"Error interno: " + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    // ✅ CORS
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        configurarCORS(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }

    private void configurarCORS(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        response.setHeader("Access-Control-Max-Age", "3600");
    }
}