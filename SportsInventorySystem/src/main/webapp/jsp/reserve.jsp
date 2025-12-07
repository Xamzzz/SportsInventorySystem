<%@ page import="java.time.*" %>
<%
  String sid = request.getParameter("item_id");
  int itemId = sid != null ? Integer.parseInt(sid) : 0;
%>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Reservar</title><link rel="stylesheet" href="../css/styles.css"></head>
<body>
<div class="container">
  <h2>Reservar implemento</h2>
  <form action="${pageContext.request.contextPath}/reserve" method="post">
    <input type="hidden" name="item_id" value="<%= itemId %>">
    <label>Inicio</label><br><input type="datetime-local" name="start_time" required><br><br>
    <label>Fin</label><br><input type="datetime-local" name="end_time" required><br><br>
    <button type="submit">Reservar</button>
  </form>
  <p class="alert">${requestScope.error}</p>
</div>
</body>
</html>
