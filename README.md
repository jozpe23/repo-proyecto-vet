# PetaPet — Sistema de Gestión Veterinaria

Aplicación web para gestionar propietarios, mascotas, citas, atenciones médicas, vacunaciones, productos, ventas y reportes. Proyecto académico de Ingeniería de Software.

## Tecnologías

| Área | Tecnologías |
| --- | --- |
| Backend | Java 21, Spring Boot, Spring Security, JWT |
| Frontend | Angular, TypeScript, HTML, CSS |
| Persistencia | Spring Data JPA, Hibernate, MySQL 8 |

## Funcionalidades

- Gestión de propietarios, mascotas y servicios veterinarios.
- Registro de citas, atenciones y vacunaciones.
- Administración de usuarios, vacunas y productos.
- Registro y anulación de ventas con control de existencias.
- Consulta de reportes y acceso a módulos según el rol del usuario.

## Arquitectura

```text
Angular → Controller → Service → Repository → MySQL
```

El backend expone una API REST organizada por capas, con DTOs, inyección de dependencias, validaciones y persistencia mediante JPA. Angular utiliza HttpClient, routing, guards de autenticación y roles, e interceptor HTTP para adjuntar el token JWT.

El esquema relacional se encuentra en [sql/BaseDatosPET.sql](sql/BaseDatosPET.sql).

## Seguridad y reglas de negocio

- Autenticación con Spring Security y JWT; contraseñas almacenadas mediante hash BCrypt.
- El rol ADMIN administra usuarios, reportes, atenciones, vacunas, vacunaciones y productos. ADMIN y USER pueden acceder a propietarios, mascotas, servicios, citas y ventas.
- Las citas atendidas conservan sus datos históricos.
- El registro de ventas valida existencias y calcula importes en el backend. Las transacciones permiten actualizar el stock al registrar una venta y reponerlo una sola vez al anularla, cuando corresponde.

## Ejecución local

Requisitos: JDK 21, Node.js 24 con npm y MySQL 8.

1. Crear un esquema vacío llamado `veterinaria_db` e importar [BaseDatosPET.sql](sql/BaseDatosPET.sql). El backend valida el esquema al iniciar.
2. Configurar las variables de entorno `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y `JWT_SECRET`. La clave JWT debe ser Base64 y contener al menos 32 bytes aleatorios. Ejemplo para PowerShell 7:

```powershell
$env:JWT_SECRET = [Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
$env:SPRING_PROFILES_ACTIVE = 'dev'
cd backend
.\mvnw.cmd spring-boot:run
```

En Linux/macOS, configurar las variables de entorno y ejecutar `./mvnw spring-boot:run` desde `backend`.

El perfil dev crea las cuentas locales `admin@petapet.test` y `user@petapet.test`. Configurar sus contraseñas con `VET_ADMIN_PASSWORD` y `VET_USER_PASSWORD` antes del primer arranque. Después, cargar los datos ficticios mediante [DatosDemostracion.sql](sql/DatosDemostracion.sql).

3. Desde la raíz, en otra terminal:

```bash
cd frontend
npm ci
npm start
```

Frontend: http://localhost:4200. Backend: http://localhost:8080.

Si se utiliza una versión anterior de la base de datos sin la columna `venta.stock_descontado`, aplicar una sola vez [ActualizarVentas.sql](sql/ActualizarVentas.sql).

## Configuración de despliegue

Compilar el backend con Maven y el frontend con `npm run build`. Utilizar el perfil prod, una clave JWT propia y variables de conexión exclusivas del entorno. Para el primer arranque de una base nueva, configurar `VET_ADMIN_EMAIL` y `VET_ADMIN_PASSWORD`, y retirar ambas variables tras comprobar el acceso.

Servir `frontend/dist/frontend/browser` mediante HTTPS, con fallback a `index.html` para las rutas Angular. Redirigir `/api/` al backend eliminando ese prefijo. Si la API tiene otro origen, ajustar la URL en `frontend/src/environments/entorno.ts` y los orígenes autorizados mediante `CORS_ORIGINS`.
