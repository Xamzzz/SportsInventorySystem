package com.inventory.servlet;

import com.inventory.db.DBUtil;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import javax.servlet.*;
import java.io.IOException;
import java.sql.*;

/**
 * ReturnServlet - procesa devolución: registra condition_out, actualiza loan y stock.
 */
@WebServlet("/return")
public class ReturnServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int loanId = Integer.parseInt(req.getParameter("loan_id"));
        String conditionOut = req.getParameter("condition_out");
        if (conditionOut == null) conditionOut = "BUENO";

        try (Connection c = DBUtil.getConnection()) {
            // obtener item_id y user_id
            PreparedStatement q = c.prepareStatement("SELECT item_id, user_id FROM loans WHERE id = ?");
            q.setInt(1, loanId);
            ResultSet rs = q.executeQuery();
            int itemId = 0;
            int userId = 0;
            if (rs.next()) {
                itemId = rs.getInt("item_id");
                userId = rs.getInt("user_id");
            }
            rs.close(); q.close();

            // actualizar loan
            PreparedStatement upd = c.prepareStatement("UPDATE loans SET return_time = ?, status = 'DEVUELTO' WHERE id = ?");
            upd.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            upd.setInt(2, loanId);
            upd.executeUpdate();
            upd.close();

            // insertar registro de condición
            PreparedStatement ins = c.prepareStatement("INSERT INTO item_conditions (item_id, user_id, condition_out) VALUES (?,?,?)");
            ins.setInt(1, itemId);
            ins.setInt(2, userId);
            ins.setString(3, conditionOut);
            ins.executeUpdate();
            ins.close();

            // aumentar stock
            PreparedStatement up2 = c.prepareStatement("UPDATE items SET stock = stock + 1 WHERE id = ?");
            up2.setInt(1, itemId);
            up2.executeUpdate();
            up2.close();
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.sendRedirect(req.getContextPath() + "/jsp/admin.jsp");
    }
}
