package com.inventory.servlet;

import com.inventory.db.DBUtil;
import org.apache.commons.fileupload.*;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import javax.servlet.ServletException;
import java.io.*;
import java.sql.*;

/**
 * ItemServlet - recibe formulario multipart y guarda item + archivo (imagen).
 */
@WebServlet("/item")
public class ItemServlet extends HttpServlet {
    private static final String UPLOAD_DIR = "images";

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!ServletFileUpload.isMultipartContent(req)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Form must be multipart");
            return;
        }
        DiskFileItemFactory factory = new DiskFileItemFactory();
        ServletFileUpload upload = new ServletFileUpload(factory);
        String name = null, desc = null;
        int stock = 0;
        String fileName = null;

        try {
            for (FileItem item : upload.parseRequest(req)) {
                if (item.isFormField()) {
                    String field = item.getFieldName();
                    String val = item.getString("UTF-8");
                    if (field.equals("name")) name = val;
                    else if (field.equals("description")) desc = val;
                    else if (field.equals("stock")) stock = Integer.parseInt(val);
                } else {
                    fileName = new File(item.getName()).getName();
                    if (fileName != null && !fileName.isEmpty()) {
                        String appPath = getServletContext().getRealPath("");
                        String uploadPath = appPath + File.separator + UPLOAD_DIR;
                        File uploadDir = new File(uploadPath);
                        if (!uploadDir.exists()) uploadDir.mkdirs();

                        String filePath = uploadPath + File.separator + fileName;
                        item.write(new File(filePath));
                    }
                }
            }
            try (Connection c = DBUtil.getConnection()) {
                String sql = "INSERT INTO items (name, description, stock, image_path) VALUES (?, ?, ?, ?)";
                PreparedStatement ps = c.prepareStatement(sql);
                ps.setString(1, name);
                ps.setString(2, desc);
                ps.setInt(3, stock);
                ps.setString(4, UPLOAD_DIR + "/" + (fileName==null?"default.png":fileName));
                ps.executeUpdate();
                ps.close();
            }
            resp.sendRedirect(req.getContextPath() + "/jsp/admin.jsp");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
