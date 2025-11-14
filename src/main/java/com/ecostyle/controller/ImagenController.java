// ImagenController.java - UPLOAD DE IMÁGENES
package com.ecostyle.controller;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@WebServlet("/api/upload-imagen")
public class ImagenController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    // 🔧 RUTA DONDE SE GUARDARÁN LAS IMÁGENES
    // IMPORTANTE: Esta ruta debe apuntar a tu carpeta img/productos en el frontend
    private static final String UPLOAD_DIR = "C:/EcoStyle/EcoStyle_Frontend/js/img/productos/";
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        configurarCORS(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        // Verificar que sea multipart/form-data
        if (!ServletFileUpload.isMultipartContent(req)) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"Debe ser multipart/form-data\"}");
            return;
        }

        try {
            // Configurar upload
            DiskFileItemFactory factory = new DiskFileItemFactory();
            ServletFileUpload upload = new ServletFileUpload(factory);
            upload.setFileSizeMax(5 * 1024 * 1024); // Máximo 5MB

            // Crear directorio si no existe
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // Procesar archivo
            List<FileItem> items = upload.parseRequest(req);
            
            for (FileItem item : items) {
                if (!item.isFormField()) {
                    // Es un archivo
                    String nombreOriginal = new File(item.getName()).getName();
                    String extension = nombreOriginal.substring(nombreOriginal.lastIndexOf("."));
                    
                    // Generar nombre único
                    String nombreUnico = "producto-" + UUID.randomUUID().toString() + extension;
                    
                    // Guardar archivo
                    File archivoGuardado = new File(UPLOAD_DIR + nombreUnico);
                    item.write(archivoGuardado);
                    
                    // Retornar nombre del archivo
                    resp.setStatus(200);
                    resp.getWriter().write("{\"success\":true,\"imagen_nombre\":\"" + nombreUnico + "\"}");
                    return;
                }
            }
            
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"No se encontró archivo\"}");
            
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        configurarCORS(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    private void configurarCORS(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        resp.setHeader("Access-Control-Max-Age", "3600");
    }
}