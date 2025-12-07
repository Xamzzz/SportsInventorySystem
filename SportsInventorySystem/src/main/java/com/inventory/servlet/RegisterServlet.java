package com.inventory.servlet;

import com.inventory.db.DBUtil;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import javax.servlet.*;
import java.io.IOException;
import java.sql.*;

/**
 * RegisterServlet - registra usuarios usando BCrypt para hashear contraseñas.
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String fullName = req.getParameter("fullName");
        String username = req.getParameter("username");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String role = req.getParameter("role");
        if (role == null) role = "APRENDIZ";

        String hashed = BCrypt.hashpw(password, BCrypt.gensalt(12));

        try (Connection c = DBUtil.getConnection()) {
            String sql = "INSERT INTO users (username, password, full_name, email, role) VALUES (?,?,?,?,?)";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, hashed);
            ps.setString(3, fullName);
            ps.setString(4, email);
            ps.setString(5, role);
            ps.executeUpdate();
            ps.close();
            resp.sendRedirect(req.getContextPath() + "/jsp/login.jsp");
        } catch (SQLException e) {
            req.setAttribute("error", "Error al registrar: " + e.getMessage());
            req.getRequestDispatcher("/jsp/register.jsp").forward(req, resp);
        }
    }
}
