<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Login</title><link rel="stylesheet" href="../css/styles.css"></head>
<body>
<div class="container">
  <h2>Iniciar sesión</h2>
  <form action="${pageContext.request.contextPath}/login" method="post">
    <label>Usuario</label><br>
    <input type="text" name="username" required><br><br>
    <label>Contraseña</label><br>
    <input type="password" name="password" required><br><br>
    <button type="submit">Entrar</button>
  </form>
  <p>¿No tienes cuenta? <a href="register.jsp">Regístrate</a></p>
  <p class="alert">${requestScope.error}</p>
</div>
</body>
</html>
