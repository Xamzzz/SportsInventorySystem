package com.inventory.servlet;

import com.inventory.db.DBUtil;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import javax.servlet.*;
import java.io.IOException;
import java.sql.*;
import java.time.*;

/**
 * LoanServlet - crea préstamo aplicando límites por rol y reduce stock.
 */
@WebServlet("/loan")
public class LoanServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int itemId = Integer.parseInt(req.getParameter("item_id"));
        Integer userId = (Integer) req.getSession().getAttribute("userId");
        String role = (String) req.getSession().getAttribute("role");
        if (userId == null) { resp.sendRedirect(req.getContextPath() + "/jsp/login.jsp"); return; }

        LocalDateTime loanTime = LocalDateTime.now();
        LocalDateTime dueTime = null;

        if ("APRENDIZ".equals(role)) dueTime = loanTime.plusHours(1);
        else if ("INSTRUCTOR".equals(role)) dueTime = loanTime.plusHours(5);
        else if ("DIRECTIVO".equals(role)) dueTime = null;
        else dueTime = loanTime.plusHours(1);

        try (Connection c = DBUtil.getConnection()) {
            // Validar stock
            PreparedStatement check = c.prepareStatement("SELECT stock FROM items WHERE id = ?");
            check.setInt(1, itemId);
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                int stock = rs.getInt(1);
                if (stock <= 0) {
                    req.setAttribute("error", "No hay stock disponible");
                    req.getRequestDispatcher("/jsp/inventory.jsp").forward(req, resp);
                    return;
                }
            }
            rs.close(); check.close();

            String insert = "INSERT INTO loans (item_id, user_id, loan_time, due_time, status) VALUES (?,?,?,?, 'PRESTADO')";
            PreparedStatement ps = c.prepareStatement(insert);
            ps.setInt(1, itemId);
            ps.setInt(2, userId);
            ps.setTimestamp(3, Timestamp.valueOf(loanTime));
            if (dueTime != null) ps.setTimestamp(4, Timestamp.valueOf(dueTime));
            else ps.setNull(4, Types.TIMESTAMP);
            ps.executeUpdate();
            ps.close();

            PreparedStatement upd = c.prepareStatement("UPDATE items SET stock = stock - 1 WHERE id = ?");
            upd.setInt(1, itemId);
            upd.executeUpdate();
            upd.close();
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.sendRedirect(req.getContextPath() + "/jsp/inventory.jsp");
    }
}
