<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Registro</title><link rel="stylesheet" href="../css/styles.css"></head>
<body>
<div class="container">
  <h2>Registro de usuario</h2>
  <form action="${pageContext.request.contextPath}/register" method="post">
    <label>Nombre completo</label><br><input type="text" name="fullName" required><br><br>
    <label>Usuario</label><br><input type="text" name="username" required><br><br>
    <label>Correo</label><br><input type="email" name="email" required><br><br>
    <label>Contraseña</label><br><input type="password" name="password" required><br><br>
    <label>Rol</label><br>
    <select name="role">
      <option value="APRENDIZ">APRENDIZ</option>
      <option value="INSTRUCTOR">INSTRUCTOR</option>
      <option value="DIRECTIVO">DIRECTIVO</option>
    </select><br><br>
    <button type="submit">Registrar</button>
  </form>
  <p class="alert">${requestScope.error}</p>
</div>
</body>
</html>
