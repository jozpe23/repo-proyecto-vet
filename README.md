# PetaPet

PetaPet gestiona propietarios, mascotas, citas, atenciones, vacunas, productos, ventas y reportes. El frontend usa Angular y el backend usa Spring Boot, Spring Security, JWT y MySQL 8.

## Desarrollo local

Usa JDK 21, Node.js 24, npm y MySQL 8. Ejecuta los comandos desde la raíz del repositorio. En MySQL crea un esquema vacío e importa `sql/BaseDatosPET.sql` seleccionando ese esquema. Por ejemplo, con un cliente MySQL disponible en PowerShell:

```powershell
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS veterinaria_db CHARACTER SET utf8mb4"
mysql -u root -p --default-character-set=utf8mb4 veterinaria_db -e "source sql/BaseDatosPET.sql"
```

Spring valida el esquema existente al arrancar, también en desarrollo. Si ya utilizas el esquema anterior, revisa si existe la columna `venta.stock_descontado`. Si falta, aplica una vez `sql/ActualizarVentas.sql` en ese esquema antes de arrancar. La columna se inicializa a falso para las ventas históricas y evita reponer existencias que la versión anterior no descontó.

Configura `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y `JWT_SECRET`. El secreto JWT debe ser una cadena Base64 de al menos 32 bytes aleatorios. Ejemplo para generar el valor en PowerShell 7:

```powershell
$env:JWT_SECRET = [Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

Con las variables configuradas en la sesión, ejecuta Spring en modo desarrollo:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'dev'
Set-Location backend
.\mvnw.cmd spring-boot:run
```

El perfil `dev` crea cuentas de demostración si no existen. El correo de administrador es `admin@petapet.test` y el de recepcionista es `user@petapet.test`. Puedes configurar sus contraseñas de desarrollo con `VET_ADMIN_PASSWORD` y `VET_USER_PASSWORD`. Los valores locales de prueba están en `UsuariosPruebaConfig`. Si quieres cargar mascotas, productos, citas y ventas de ejemplo, ejecuta `sql/DatosDemostracion.sql` con el esquema seleccionado después del primer arranque en modo `dev`.

En otra terminal:

```powershell
Set-Location frontend
npm ci
npm start
```

Abre `http://localhost:4200`. En desarrollo Angular usa `http://localhost:8080` como API.

## Producción

1. Prepara un esquema MySQL 8 con `sql/BaseDatosPET.sql` o actualiza un esquema existente según la instrucción anterior. Crea un usuario MySQL de aplicación con permisos de lectura y escritura sobre el esquema. Usa una conexión TLS verificada si MySQL está en otro servidor.
2. Compila con `npm ci` y `npm run build` en el frontend, y con `./mvnw clean package` en Linux o `.\mvnw.cmd clean package` en Windows para el backend.
3. Ejecuta el JAR de `backend/target` con `SPRING_PROFILES_ACTIVE=prod`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y un `JWT_SECRET` propio del entorno. Spring valida el esquema de producción.
4. Para el primer arranque de un esquema nuevo, configura `VET_ADMIN_EMAIL` y `VET_ADMIN_PASSWORD`. La contraseña debe tener al menos 12 caracteres y ocupar hasta 72 bytes. Al confirmar el acceso del administrador, retira ambas variables del entorno del servicio. El administrador puede crear el resto de las cuentas desde Angular.
5. Publica `frontend/dist/frontend/browser` en el servidor web con HTTPS. Sirve `index.html` al recargar rutas de Angular y reenvía `/api/` a Spring eliminando ese prefijo. Ejemplo de ubicaciones para un servidor Nginx con HTTPS ya configurado y Spring en el puerto 8080 del mismo host:

```nginx
location /api/ {
    proxy_pass http://127.0.0.1:8080/;
    proxy_set_header Host $host;
    proxy_set_header X-Forwarded-Proto $scheme;
}

location / {
    try_files $uri $uri/ /index.html;
}
```

Si publicas la API en otro origen, configura su URL en `frontend/src/environments/entorno.ts` antes de compilar y especifica el origen público del frontend en `CORS_ORIGINS`. Se pueden separar varios orígenes con coma.

## Permisos

- `ADMIN` accede a usuarios, reportes, atenciones médicas, vacunas, vacunaciones y mantenimiento de productos.
- `ADMIN` y `USER` acceden a propietarios, mascotas, servicios, citas y ventas. Los productos disponibles para vender se consultan desde el catálogo de ventas.

Para verificar la instalación, inicia sesión con ambos roles. Registra un propietario y su mascota, agenda y atiende una cita, registra una vacunación y comprueba que una venta descuente existencias y que su anulación las reponga una sola vez.
