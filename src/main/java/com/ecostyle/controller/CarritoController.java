// CarritoController.java - ENDPOINTS DEL CARRITO
package com.ecostyle.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.ecostyle.dao.CarritoDAO;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class CarritoController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CarritoDAO dao = new CarritoDAO();
    private Gson gson = new Gson();

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        configurarCORS(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    // ✅ LISTAR CARRITO DEL USUARIO
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        configurarCORS(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            String pathInfo = req.getPathInfo();

            // GET /carrito/contar?id_usuario=1
            if (pathInfo != null && pathInfo.equals("/contar")) {
                String idUsuarioParam = req.getParameter("id_usuario");
                if (idUsuarioParam == null) {
                    resp.setStatus(400);
                    resp.getWriter().write("{\"error\":\"Falta parámetro id_usuario\"}");
                    return;
                }

                int idUsuario = Integer.parseInt(idUsuarioParam);
                int total = dao.contarProductos(idUsuario);

                resp.getWriter().write("{\"total\":" + total + "}");
                return;
            }

            // GET /carrito?id_usuario=1
            String idUsuarioParam = req.getParameter("id_usuario");
            if (idUsuarioParam == null) {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"Falta parámetro id_usuario\"}");
                return;
            }

            int idUsuario = Integer.parseInt(idUsuarioParam);
            List<Map<String, Object>> carrito = dao.listarPorUsuario(idUsuario);

            resp.getWriter().write(gson.toJson(carrito));

        } catch (NumberFormatException e) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"ID de usuario inválido\"}");
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    // ✅ AGREGAR PRODUCTO AL CARRITO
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
            int cantidad = data.containsKey("cantidad")
                    ? ((Number) data.get("cantidad")).intValue()
                    : 1;

            boolean ok = dao.agregar(idUsuario, idProducto, cantidad);

            if (ok) {
                resp.setStatus(200);
                resp.getWriter().write("{\"success\":true,\"message\":\"Producto agregado al carrito\"}");
            } else {
                resp.setStatus(400);
                resp.getWriter().write("{\"success\":false,\"message\":\"No se pudo agregar al carrito\"}");
            }

        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    // ✅ ACTUALIZAR CANTIDAD
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        configurarCORS(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            BufferedReader reader = req.getReader();

            Type typeMap = new TypeToken<Map<String, Object>>() {}.getType();
            Map<String, Object> data = gson.fromJson(reader, typeMap);

            int idCarrito = ((Number) data.get("id_carrito")).intValue();
            int cantidad = ((Number) data.get("cantidad")).intValue();

            boolean ok = dao.actualizarCantidad(idCarrito, cantidad);

            if (ok) {
                resp.setStatus(200);
                resp.getWriter().write("{\"success\":true,\"message\":\"Cantidad actualizada\"}");
            } else {
                resp.setStatus(400);
                resp.getWriter().write("{\"success\":false,\"message\":\"No se pudo actualizar\"}");
            }

        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    // ✅ ELIMINAR PRODUCTO O VACIAR CARRITO
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        configurarCORS(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            String pathInfo = req.getPathInfo();

            // DELETE /carrito/vaciar?id_usuario=1
            if (pathInfo != null && pathInfo.equals("/vaciar")) {

                String idUsuarioParam = req.getParameter("id_usuario");
                if (idUsuarioParam == null) {
                    resp.setStatus(400);
                    resp.getWriter().write("{\"error\":\"Falta parámetro id_usuario\"}");
                    return;
                }

                int idUsuario = Integer.parseInt(idUsuarioParam);

                boolean ok = dao.vaciar(idUsuario);

                if (ok) {
                    resp.setStatus(200);
                    resp.getWriter().write("{\"success\":true,\"message\":\"Carrito vaciado\"}");
                } else {
                    resp.setStatus(400);
                    resp.getWriter().write("{\"success\":false}");
                }
                return;
            }

            // DELETE /carrito?id=1
            String idParam = req.getParameter("id");
            if (idParam == null) {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"Falta parámetro id\"}");
                return;
            }

            int idCarrito = Integer.parseInt(idParam);
            boolean ok = dao.eliminar(idCarrito);

            if (ok) {
                resp.setStatus(200);
                resp.getWriter().write("{\"success\":true,\"message\":\"Producto eliminado del carrito\"}");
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
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        resp.setHeader("Access-Control-Max-Age", "3600");
    }
}
