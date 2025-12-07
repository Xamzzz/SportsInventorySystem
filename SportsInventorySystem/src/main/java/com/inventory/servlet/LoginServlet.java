package com.inventory.servlet;

import com.inventory.db.DBUtil;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
import java.io.IOException;
import java.sql.*;

/**
 * LoginServlet - valida credenciales usando BCrypt.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try (Connection c = DBUtil.getConnection()) {
            String sql = "SELECT id, username, password, role, full_name, email FROM users WHERE username = ?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String pwdDB = rs.getString("password");
                if (BCrypt.checkpw(password, pwdDB)) {
                    HttpSession session = req.getSession();
                    session.setAttribute("userId", rs.getInt("id"));
                    session.setAttribute("username", rs.getString("username"));
                    session.setAttribute("role", rs.getString("role"));
                    session.setAttribute("fullName", rs.getString("full_name"));
                    session.setAttribute("email", rs.getString("email"));
                    resp.sendRedirect(req.getContextPath() + "/jsp/inventory.jsp");
                } else {
                    req.setAttribute("error", "Credenciales inválidas");
                    req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
                }
            } else {
                req.setAttribute("error", "Usuario no encontrado");
                req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
