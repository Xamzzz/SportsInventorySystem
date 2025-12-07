<%@ page import="java.sql.*, com.inventory.db.DBUtil" %>
<%@ page session="true" %>
<%
    String role = (String) session.getAttribute("role");
    if (role == null) {
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Inventario</title><link rel="stylesheet" href="../css/styles.css"></head>
<body>
<div class="container">
  <h2>Inventario - Rol: <%= role %></h2>
  <p>Bienvenido, <%= session.getAttribute("fullName") %> | <a href="<%= request.getContextPath() %>/jsp/login.jsp">Salir</a></p>

  <table>
    <tr><th>Foto</th><th>Nombre</th><th>Stock</th><th>Acciones</th></tr>
    <%
      try (Connection c = DBUtil.getConnection()) {
          PreparedStatement ps = c.prepareStatement("SELECT * FROM items");
          ResultSet rs = ps.executeQuery();
          while (rs.next()) {
              int id = rs.getInt("id");
    %>
    <tr>
      <td><img class="thumb" src="../<%= rs.getString("image_path") %>" alt=""></td>
      <td><%= rs.getString("name") %></td>
      <td><%= rs.getInt("stock") %></td>
      <td>
        <form class="inline" action="<%= request.getContextPath() %>/loan" method="post">
            <input type="hidden" name="item_id" value="<%= id %>">
            <button type="submit">Prestar</button>
        </form>
        <a href="reserve.jsp?item_id=<%= id %>">Reservar</a>
      </td>
    </tr>
    <%      }
          rs.close();
          ps.close();
      } catch (Exception e) { e.printStackTrace(); }
    %>
  </table>

  <% if ("ADMIN".equals(role)) { %>
    <p><a href="admin.jsp">Panel Admin</a></p>
  <% } %>
</div>
</body>
</html>
