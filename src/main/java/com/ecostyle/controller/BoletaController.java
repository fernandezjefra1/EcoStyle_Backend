// BoletaController.java - ENDPOINTS DE BOLETAS (PEDIDOS)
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

import com.ecostyle.dao.BoletaDAO;
import com.ecostyle.dao.CarritoDAO;
import com.ecostyle.dao.DetalleBoletaDAO;
import com.ecostyle.model.DetalleBoleta;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class BoletaController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private BoletaDAO boletaDAO = new BoletaDAO();
    private DetalleBoletaDAO detalleDAO = new DetalleBoletaDAO();
    private CarritoDAO carritoDAO = new CarritoDAO();

    private Gson gson = new Gson();

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        configurarCORS(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    // ✅ LISTAR BOLETAS / DETALLE / TODAS
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        configurarCORS(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            String pathInfo = req.getPathInfo();

            // ✅ GET /boletas/todas (admin)
            if (pathInfo != null && pathInfo.equals("/todas")) {
                List<Map<String, Object>> boletas = boletaDAO.listarTodas();
                resp.getWriter().write(gson.toJson(boletas));
                return;
            }

            // ✅ GET /boletas/detalle?id=1
            if (pathInfo != null && pathInfo.equals("/detalle")) {
                String idParam = req.getParameter("id");
                if (idParam == null) {
                    resp.setStatus(400);
                    resp.getWriter().write("{\"error\":\"Falta parámetro id\"}");
                    return;
                }

                int idBoleta = Integer.parseInt(idParam);

                Map<String, Object> boleta = boletaDAO.obtenerPorId(idBoleta);
                List<Map<String, Object>> detalles = detalleDAO.listarPorBoleta(idBoleta);

                // ✅ Convertir imagen_nombre → imagen_url para el frontend
                for (Map<String, Object> item : detalles) {
                    Object img = item.get("imagen_url");

                    if (img == null || img.toString().trim().isEmpty()) {
                        img = item.get("imagen_nombre"); // fallback
                    }

                    item.put("imagen_url", img);
                    item.remove("imagen_nombre");
                }

                boleta.put("detalles", detalles);

                resp.getWriter().write(gson.toJson(boleta));
                return;
            }

            // ✅ GET /boletas?id_usuario=1
            String idUsuarioParam = req.getParameter("id_usuario");

            if (idUsuarioParam == null) {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"Falta parámetro id_usuario\"}");
                return;
            }

            int idUsuario = Integer.parseInt(idUsuarioParam);
            List<Map<String, Object>> boletas = boletaDAO.listarPorUsuario(idUsuario);

            resp.getWriter().write(gson.toJson(boletas));

        } catch (NumberFormatException e) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"Parámetros inválidos\"}");
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    // ✅ CREAR BOLETA (finalizar pedido)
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
            String metodoPago = (String) data.get("metodo_pago");

            // ✅ Obtener carrito
            List<Map<String, Object>> carrito = carritoDAO.listarPorUsuario(idUsuario);

            if (carrito.isEmpty()) {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"El carrito está vacío\"}");
                return;
            }

            // ✅ Calcular total
            double total = carrito.stream()
                    .mapToDouble(item -> ((Number) item.get("subtotal")).doubleValue())
                    .sum();

            // ✅ Crear boleta
            int idBoleta = boletaDAO.crear(idUsuario, metodoPago, total);

            if (idBoleta <= 0) {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"No se pudo crear la boleta\"}");
                return;
            }

            boolean todoOk = true;

            // ✅ Registrar detalles
            for (Map<String, Object> item : carrito) {
                int idProducto = ((Number) item.get("id_producto")).intValue();
                int cantidad = ((Number) item.get("cantidad")).intValue();
                double precio = ((Number) item.get("precio")).doubleValue();

                DetalleBoleta detalle = new DetalleBoleta();
                detalle.setId_boleta(idBoleta);
                detalle.setId_producto(idProducto);
                detalle.setCantidad(cantidad);
                detalle.setPrecio_unitario(precio);
                detalle.setSubtotal(cantidad * precio);

                boolean agregado = detalleDAO.agregar(detalle);

                if (!agregado) {
                    todoOk = false;
                    resp.setStatus(400);
                    resp.getWriter().write(
                            "{\"error\":\"Stock insuficiente para el producto ID: " + idProducto + "\"}"
                    );
                    return;
                }
            }

            // ✅ Si todo bien → vaciar carrito y responder boleta
            if (todoOk) {
                carritoDAO.vaciar(idUsuario);
                Map<String, Object> boleta = boletaDAO.obtenerPorId(idBoleta);

                resp.setStatus(201);
                resp.getWriter().write(gson.toJson(boleta));
            }

        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    // ✅ ACTUALIZAR ESTADO DE BOLETA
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

            int idBoleta = ((Number) data.get("id_boleta")).intValue();
            String estado = (String) data.get("estado");

            boolean ok = boletaDAO.actualizarEstado(idBoleta, estado);

            if (ok) {
                resp.getWriter().write("{\"success\":true,\"message\":\"Estado actualizado\"}");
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
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        resp.setHeader("Access-Control-Max-Age", "3600");
    }
}
