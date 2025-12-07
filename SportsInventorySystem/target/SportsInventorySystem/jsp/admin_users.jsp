<%@ page import="java.sql.*, com.inventory.db.DBUtil" %>
<%@ page session="true" %>
<%
    String role = (String) session.getAttribute("role");
    if (role == null || !"ADMIN".equals(role)) {
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Usuarios que retiraron</title><link rel="stylesheet" href="../css/styles.css"></head>
<body>
<div class="container">
  <h2>Usuarios que retiraron implementos</h2>
  <table>
    <tr><th>Loan ID</th><th>Usuario</th><th>Email</th><th>Implemento</th><th>Loan Time</th><th>Due Time</th><th>Estado</th></tr>
    <%
      try (Connection c = DBUtil.getConnection()) {
          String q = "SELECT l.id, u.full_name, u.email, i.name, l.loan_time, l.due_time, l.status FROM loans l JOIN users u ON l.user_id=u.id JOIN items i ON l.item_id=i.id";
          PreparedStatement ps = c.prepareStatement(q);
          ResultSet rs = ps.executeQuery();
          while (rs.next()) {
    %>
    <tr>
      <td><%= rs.getInt(1) %></td>
      <td><%= rs.getString(2) %></td>
      <td><%= rs.getString(3) %></td>
      <td><%= rs.getString(4) %></td>
      <td><%= rs.getTimestamp(5) %></td>
      <td><%= rs.getTimestamp(6) %></td>
      <td><%= rs.getString(7) %></td>
    </tr>
    <%      }
          rs.close();
          ps.close();
      } catch (Exception e) { e.printStackTrace(); }
    %>
  </table>
</div>
</body>
</html>
