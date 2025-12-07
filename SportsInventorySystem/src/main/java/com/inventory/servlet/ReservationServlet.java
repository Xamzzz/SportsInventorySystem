package com.inventory.servlet;

import com.inventory.db.DBUtil;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import javax.servlet.*;
import java.io.IOException;
import java.sql.*;
import java.time.*;

/**
 * ReservationServlet - crea reserva validando anticipo mínimo de 10 minutos.
 */
@WebServlet("/reserve")
public class ReservationServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int itemId = Integer.parseInt(req.getParameter("item_id"));
        Integer userId = (Integer) req.getSession().getAttribute("userId");
        if (userId == null) { resp.sendRedirect(req.getContextPath() + "/jsp/login.jsp"); return; }

        String startStr = req.getParameter("start_time");
        String endStr = req.getParameter("end_time");
        LocalDateTime start = LocalDateTime.parse(startStr);
        LocalDateTime end = LocalDateTime.parse(endStr);

        if (Duration.between(LocalDateTime.now(), start).toMinutes() < 10) {
            req.setAttribute("error", "La reserva debe hacerse con al menos 10 minutos de antelación.");
            req.getRequestDispatcher("/jsp/reserve.jsp").forward(req, resp);
            return;
        }
        if (!end.isAfter(start)) {
            req.setAttribute("error", "La hora de fin debe ser posterior a la de inicio.");
            req.getRequestDispatcher("/jsp/reserve.jsp").forward(req, resp);
            return;
        }
        try (Connection c = DBUtil.getConnection()) {
            String sql = "INSERT INTO reservations (item_id, user_id, start_time, end_time) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setInt(1, itemId);
            ps.setInt(2, userId);
            ps.setTimestamp(3, Timestamp.valueOf(start));
            ps.setTimestamp(4, Timestamp.valueOf(end));
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.sendRedirect(req.getContextPath() + "/jsp/inventory.jsp");
    }
}
