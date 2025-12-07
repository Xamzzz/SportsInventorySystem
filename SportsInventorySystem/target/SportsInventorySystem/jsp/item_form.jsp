<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Nuevo Implemento</title><link rel="stylesheet" href="../css/styles.css"></head>
<body>
<div class="container">
  <h2>Agregar implemento</h2>
  <form action="${pageContext.request.contextPath}/item" method="post" enctype="multipart/form-data">
    <label>Nombre</label><br><input type="text" name="name" required><br><br>
    <label>Descripción</label><br><textarea name="description"></textarea><br><br>
    <label>Stock</label><br><input type="number" name="stock" value="1" min="0"><br><br>
    <label>Imagen</label><br><input type="file" name="file"><br><br>
    <button type="submit">Guardar</button>
  </form>
</div>
</body>
</html>
