# Pastelería 1000 Sabores — Backend

API REST de la tienda Pastelería 1000 Sabores, desarrollada para Desarrollo Fullstack II (DUOC UC).

Se conecta a MariaDB o MySQL y entrega al frontend los usuarios, productos, categorías, compras y boletas.

## Tecnologías

- Java 17 y Spring Boot 3.5.7.
- Spring Data JPA con MariaDB o MySQL (MySQL Connector/J).
- Spring Security con JWT (access token y refresh token) y contraseñas con BCrypt.
- Swagger (springdoc-openapi) para consultar y probar la API.
- JUnit 5 y Mockito para las pruebas, con H2 en memoria solo durante las pruebas.
- Maven Wrapper: no hace falta instalar Maven.

## Funcionalidades

- Registro, login y renovación del token con rotación del refresh.
- Catálogo de ejemplo (8 categorías y 16 productos) la primera vez que arranca.
- CRUD de productos y categorías. Un código de producto o un nombre de categoría repetido responde `409 Conflict`.
- Validación del RUN (dígito verificador) en el servidor.
- Compras con pago simulado y boletas. El total y los beneficios se calculan en el servidor.
- Cambio de estado de las boletas, con devolución de stock al cancelar.
- Acceso según el rol del usuario:

| Rol | Puede |
| --- | --- |
| ADMIN | Todo: productos, categorías, usuarios, boletas y compras |
| VENDEDOR | Consultar productos y boletas, sin modificar nada |
| CLIENTE | Comprar y revisar sus propias boletas |

## Requisitos

- JDK 17 o superior. Compruébalo con `java -version`.
- MariaDB o MySQL corriendo, por ejemplo con XAMPP.

## Cómo levantar el backend

### 1. Crear la base de datos

En phpMyAdmin o en la consola de MySQL:

```sql
CREATE DATABASE pasteleria_db;
```

La aplicación no crea la base; solo crea las tablas la primera vez (paso 3).

### 2. Crear el archivo `.env`

En la carpeta del proyecto, copia el ejemplo:

```powershell
copy .env.example .env
```

Abre `.env` y completa los valores:

| Variable | Qué poner |
| --- | --- |
| `DB_URL` | Déjala igual si usas XAMPP en el puerto 3306 con la base `pasteleria_db` |
| `DB_USER` / `DB_PASSWORD` | Tu usuario y contraseña de MySQL. En XAMPP suele ser `root` con contraseña vacía |
| `JPA_DDL_AUTO` | `update` la primera vez (crea las tablas). Después puedes usar `validate` |
| `JWT_SECRET` | Una clave aleatoria de al menos 32 bytes en Base64 (ver abajo) |
| `DEMO_ADMIN_PASSWORD`, `DEMO_VENDEDOR_PASSWORD`, `DEMO_CLIENTE_PASSWORD` | Contraseñas de 4 a 10 caracteres para las cuentas demo |

Para generar `JWT_SECRET` en PowerShell:

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

O con Git Bash, Linux o macOS: `openssl rand -base64 32`.

Copia el resultado en `JWT_SECRET=` dentro del `.env`.

El archivo `.env` está en `.gitignore`: **nunca se sube a GitHub**. Si falta `JWT_SECRET`, o tiene menos de 32 bytes, la aplicación no arranca y muestra el motivo.

### 3. Ejecutar

Desde la carpeta del proyecto (es la carpeta donde se lee el `.env`):

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux o macOS se usa `./mvnw spring-boot:run`.

La primera vez se crean las tablas y las tres cuentas demo:

| Correo | Rol | Contraseña |
| --- | --- | --- |
| admin@duoc.cl | ADMIN | La de `DEMO_ADMIN_PASSWORD` |
| vendedor@duoc.cl | VENDEDOR | La de `DEMO_VENDEDOR_PASSWORD` |
| cliente@gmail.com | CLIENTE | La de `DEMO_CLIENTE_PASSWORD` |

Si las cuentas ya existen, conservan sus contraseñas: cambiar estas variables no las restablece.

Si la tienda no tiene productos, también se carga un **catálogo de ejemplo**: 8 categorías y 16 productos, con stock, stock crítico y descuentos. Sus imágenes están en el frontend (`public/images/productos`). Solo ocurre cuando no hay ningún producto, así que no duplica ni modifica datos existentes. Para que la tienda parta vacía, usa `DEMO_CATALOGO=false` en el `.env`.

### 4. Usar la API

- API: http://localhost:8080/api/v1
- Swagger: http://localhost:8080/swagger-ui.html
- OpenAPI (JSON): http://localhost:8080/v3/api-docs

En Swagger:

1. Ejecuta `POST /api/v1/auth/login` con un correo y contraseña demo.
2. Copia el `token` de la respuesta.
3. Presiona **Authorize** y pega el token.

En el frontend React, configura `VITE_API_URL=http://localhost:8080/api/v1`. Su origen debe coincidir con `APP_CORS_ORIGINS` (por defecto `http://localhost:5173`).

## Con Docker (opcional)

Con el mismo `.env` completo, incluidas `DB_NAME`, `DB_USER` (distinto de `root`) y `MYSQL_ROOT_PASSWORD`:

```bash
docker compose up --build
```

Docker levanta MySQL y el backend; no necesitas XAMPP ni Java.

## Pruebas

```powershell
.\mvnw.cmd test
```

Las pruebas no necesitan MariaDB: la prueba de arranque usa H2 en memoria y una clave JWT solo para pruebas.

## Autenticación (JWT)

- `POST /auth/login` entrega un **access token** (1 hora) y un **refresh token** (7 días).
- Cada token tiene 3 partes separadas por puntos:
  - encabezado: algoritmo HS256;
  - contenido: `sub` (correo), `rol`, `tipo` (`access` o `refresh`), `jti` (identificador único), `iat` (emitido) y `exp` (vence);
  - firma con `JWT_SECRET`.
- El frontend envía el access token en cada petición: `Authorization: Bearer <token>`.
- `POST /auth/refresh` recibe el refresh y entrega un access y un refresh **nuevos**. El refresh usado queda inválido: si se reutiliza, responde `401`. Al reiniciar el servidor, hay que volver a iniciar sesión.

## Equipo

- Jael Reyes.
- Aileen Oyaneder.
- Benjamín Riquelme Pozo.

Desarrollo Fullstack II · Sección 003D
Docente: Víctor Hugo Gómez Atabales

## Documentación

- [Frontend](https://github.com/jaelreyes/pasteleria-react).
- [Documentación y evidencias](https://github.com/jaelreyes/pasteleria-react/tree/main/docs).
