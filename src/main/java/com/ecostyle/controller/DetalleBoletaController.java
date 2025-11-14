package com.ecostyle.controller;

import java.io.BufferedReader;
import java.util.Map;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.ecostyle.dao.DetalleBoletaDAO;
import com.ecostyle.model.DetalleBoleta;
import com.google.gson.Gson;

public class DetalleBoletaController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private DetalleBoletaDAO dao = new DetalleBoletaDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String idBoletaParam = request.getParameter("id_boleta");
            if (idBoletaParam == null) {
                response.setStatus(400);
                response.getWriter().write("{\"error\":\"Falta parámetro id_boleta\"}");
                return;
            }
            int idBoleta = Integer.parseInt(idBoletaParam);
 
            List<Map<String, Object>> lista = dao.listarPorBoleta(idBoleta);
            response.setContentType("application/json");
            response.getWriter().write(gson.toJson(lista));
        } catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            BufferedReader reader = request.getReader();
            DetalleBoleta detalle = gson.fromJson(reader, DetalleBoleta.class);
            boolean ok = dao.agregar(detalle);
            response.setContentType("application/json");
            response.getWriter().write("{\"success\":" + ok + "}");
        } catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}