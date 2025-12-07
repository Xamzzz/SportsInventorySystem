package com.inventory.util;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.util.Timer;
import java.util.TimerTask;
import java.sql.*;
import com.inventory.db.DBUtil;

/**
 * SchedulerListener - revisa loans periódicamente y envía alertas.
 */
@WebListener
public class SchedulerListener implements ServletContextListener {
    private Timer timer;

    public void contextInitialized(ServletContextEvent sce) {
        timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                checkLoansAndSendAlerts();
            }
        }, 0, 5 * 60 * 1000);
    }

    public void contextDestroyed(ServletContextEvent sce) {
        if (timer != null) timer.cancel();
    }

    private void checkLoansAndSendAlerts() {
        try (Connection c = DBUtil.getConnection()) {
            String sql = "SELECT l.id, l.due_time, u.email, u.full_name FROM loans l JOIN users u ON l.user_id = u.id WHERE l.status = 'PRESTADO' AND l.due_time IS NOT NULL";
            PreparedStatement ps = c.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            java.time.Instant now = java.time.Instant.now();

            while (rs.next()) {
                int loanId = rs.getInt("id");
                Timestamp due = rs.getTimestamp("due_time");
                String email = rs.getString("email");
                String name = rs.getString("full_name");
                if (due == null) continue;
                java.time.Instant dueInstant = due.toInstant();
                long minutesLeft = java.time.Duration.between(now, dueInstant).toMinutes();

                if (minutesLeft <= 15 && minutesLeft > 0) {
                    String subj = "Aviso: préstamo a punto de vencer";
                    String body = "Hola " + name + ",\nTu préstamo (ID " + loanId + ") vence en " + minutesLeft + " minutos. Por favor devuélvelo a tiempo.";
                    try { MailSender.sendEmail(email, subj, body); } catch (Exception ex) { ex.printStackTrace(); }
                } else if (minutesLeft <= 0) {
                    String subj = "Aviso: préstamo vencido";
                    String body = "Hola " + name + ",\nTu préstamo (ID " + loanId + ") ha vencido. Por favor devuélvelo lo antes posible.";
                    try { MailSender.sendEmail(email, subj, body); } catch (Exception ex) { ex.printStackTrace(); }

                    String upd = "UPDATE loans SET status='ATRASADO' WHERE id = ?";
                    PreparedStatement ups = c.prepareStatement(upd);
                    ups.setInt(1, loanId);
                    ups.executeUpdate();
                    ups.close();
                }
            }
            rs.close();
            ps.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
