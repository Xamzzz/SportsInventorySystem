# SportsInventorySystem - Proyecto completo Maven (Tomcat7)

## Qué incluye
- Código Java (servlets, utilidades, modelos)
- JSPs + CSS
- pom.xml con dependencias (MySQL, JavaMail, Commons FileUpload, BCrypt)
- SQL script `sql/create_inventory_db.sql`
- Scheduler para alertas por email (SchedulerListener)

## Instrucciones rápidas
1. Instala XAMPP y arranca Apache + MySQL.
2. Ejecuta `sql/create_inventory_db.sql` en phpMyAdmin.
3. Abre NetBeans -> File -> Open Project -> selecciona esta carpeta (debe ser importada como Maven project).
   - Alternativa: File -> Open Project -> seleccionar carpeta con pom.xml y NetBeans lo reconocerá.
4. Si NetBeans no detecta servidor, agrega Tomcat 7 en Tools -> Servers.
5. Ajusta `src/main/java/com/inventory/db/DBUtil.java` si tu usuario/contraseña de MySQL no son los predeterminados.
6. Ajusta `src/main/java/com/inventory/util/MailSender.java` con tu cuenta Gmail y app-password.
7. Ejecuta el proyecto (Run) y accede a:
   `http://localhost:8080/SportsInventorySystem/jsp/login.jsp`
8. Crea usuarios con registro. Para crear un ADMIN, cambia manualmente el role en la tabla `users` con SQL o registra y actualiza el role.

## Notas de seguridad
- Las contraseñas se almacenan con BCrypt.
- En producción evita poner credenciales en código; usa variables de entorno o context params.

