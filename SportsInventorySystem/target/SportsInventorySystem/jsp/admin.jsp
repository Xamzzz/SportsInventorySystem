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
<head><meta charset="UTF-8"><title>Admin</title><link rel="stylesheet" href="../css/styles.css"></head>
<body>
<div class="container">
  <h2>Panel Administrador</h2>
  <p><a href="item_form.jsp">Agregar implemento</a> | <a href="<%= request.getContextPath() %>/admin/users">Usuarios que retiraron</a></p>
  <h3>Préstamos activos</h3>
  <table>
    <tr><th>ID</th><th>Implemento</th><th>Usuario</th><th>Due</th><th>Estado</th></tr>
    <%
      try (Connection c = DBUtil.getConnection()) {
          String q = "SELECT l.id, i.name, u.full_name, l.due_time, l.status FROM loans l JOIN items i ON l.item_id=i.id JOIN users u ON l.user_id=u.id";
          PreparedStatement ps = c.prepareStatement(q);
          ResultSet rs = ps.executeQuery();
          while (rs.next()) {
    %>
    <tr>
      <td><%= rs.getInt(1) %></td>
      <td><%= rs.getString(2) %></td>
      <td><%= rs.getString(3) %></td>
      <td><%= rs.getTimestamp(4) %></td>
      <td><%= rs.getString(5) %></td>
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
