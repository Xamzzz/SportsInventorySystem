package com.inventory.servlet;

import com.inventory.db.DBUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import javax.servlet.*;
import java.io.IOException;
import java.sql.*;

/**
 * AdminUsersServlet - lista usuarios que han retirado implementos.
 */
@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try (Connection c = DBUtil.getConnection()) {
            String q = "SELECT u.id, u.full_name, u.email, u.username, l.id AS loan_id, i.name AS item_name, l.loan_time, l.due_time, l.status FROM loans l JOIN users u ON l.user_id=u.id JOIN items i ON l.item_id=i.id";
            PreparedStatement ps = c.prepareStatement(q);
            ResultSet rs = ps.executeQuery();
            req.setAttribute("loansResult", rs); // WARNING: passing ResultSet to JSP isn't ideal; but kept simple
            // Instead of passing ResultSet directly, one would map to DTOs. Here we forward and re-query in JSP.
            rs.close();
            ps.close();
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/jsp/admin_users.jsp").forward(req, resp);
    }
}
