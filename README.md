# 🚗 RentACarNow — Backend

API REST para la gestión de alquiler de autos. Permite a los usuarios registrarse, explorar el catálogo, reservar vehículos, dejar reseñas y guardar favoritos. Los dueños (OWNER) gestionan su flota, empleados y reservas; los administradores (ADMIN) gestionan categorías, features y políticas del sitio.

---

## ⚙️ Tecnologías

- **Java 21**
- **Spring Boot 4.1.0**
- **Spring Security + JWT** (HS256, RBAC por roles y permisos)
- **Spring Data JPA / Hibernate**
- **PostgreSQL 16** (Docker, puerto `5430`)
- **Spring Mail** (Brevo SMTP) para verificación y recuperación de contraseña
- **springdoc OpenAPI** (Swagger UI)
- **Testcontainers 2.0.5** para tests de integración
- **Docker / Docker Compose**

---

## 🚀 Instalación local

### 🧩 Requisitos previos

- Java 21+
- Docker Desktop (recomendado para la base de datos)
- No necesitás instalar Maven: el wrapper (`mvnw`) está incluido

### 📦 Cloná el repositorio

```bash
git clone <url-del-repo-backend>
cd rentacarnow
```

### 🐳 Opción A — Todo con Docker (recomendado)

Levanta PostgreSQL + backend:

```bash
docker compose up -d
```

El backend queda disponible en `http://localhost:8081`.

> La base arranca con el seed de `db/seed_full.sql` (roles, permisos, usuarios, autos, categorías, features y políticas).

### ☕ Opción B — Backend local + Postgres en Docker

```bash
docker compose up -d postgres
./mvnw spring-boot:run
```

En Windows:

```powershell
docker compose up -d postgres
.\mvnw.cmd spring-boot:run
```

> Las variables de entorno tienen valores por defecto para desarrollo, así que no hace falta crear ningún archivo para levantarlo localmente.

### 🔧 Variables de entorno (opcional)

El proyecto usa variables de entorno con defaults. Para sobreescribirlas podés:

- Usar el archivo `.env` (lo consume **Docker Compose**), basado en `.env.example`.
- O definirlas en tu shell antes de correr la app.

| Variable | Default |
|----------|---------|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5430/rentacarnow` |
| `SPRING_DATASOURCE_USERNAME` | `rentacarnow` |
| `SPRING_DATASOURCE_PASSWORD` | `rentacarnow` |
| `JWT_SECRET` | (clave de desarrollo) |
| `JWT_EXPIRATION_MS` | `86400000` |
| `APP_UPLOAD_DIR` | `D:/Codigo/proy_final_dh/uploads/cars` |
| `SPRING_MAIL_HOST` | `smtp-relay.brevo.com` |
| `SPRING_MAIL_PORT` | `587` |
| `SPRING_MAIL_USERNAME` / `SPRING_MAIL_PASSWORD` | vacío |
| `APP_MAIL_FROM` | `no-reply@rentacarnow.com` |
| `APP_MAIL_ENABLED` | `true` |
| `APP_FRONTEND_URL` | `http://localhost:5173` |

> Para desarrollo sin SMTP configurado, poné `APP_MAIL_ENABLED=false` (el alta de usuarios queda verificada automáticamente).

---

## 🗄️ Base de datos

- Imagen: `postgres:16`
- Puerto host: `5430` → contenedor `5432`
- Base / usuario / contraseña: `rentacarnow`
- Esquema: `spring.jpa.hibernate.ddl-auto=update`
- Seed: `db/seed_full.sql`

### 👤 Usuarios de prueba

| Email | Contraseña | Rol |
|-------|------------|-----|
| `admin@rentacarnow.com` | `Admin123!` | ADMIN |
| `owner@rentacarnow.com` | `Owner123!` | OWNER verificado |
| `flota@rentacarnow.com` | `Flota123!` | OWNER |
| `employee@rentacarnow.com` | `Employee123!` | EMPLOYEE |
| `user@rentacarnow.com` | `User123!` | USER |

---

## 📬 Endpoints principales (API REST)

Base URL: `http://localhost:8081/api`

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/users` | Registro de usuario | ❌ |
| POST | `/users/login` | Login y generación de JWT | ❌ |
| POST | `/users/forgot-password` | Solicitar recuperación | ❌ |
| POST | `/users/reset-password` | Resetear contraseña | ❌ |
| GET | `/users/{email}` | Perfil de usuario | ✅ |
| PUT | `/users/{id}` | Actualizar perfil | ✅ |
| POST | `/users/employees` | Crear empleado | ✅ (OWNER) |
| PUT | `/users/{id}/role` | Cambiar rol | ✅ (ADMIN) |
| GET | `/cars` | Listado / búsqueda de autos | ❌ |
| GET | `/cars/random` | Autos destacados | ❌ |
| GET | `/cars/{plate}` | Detalle por patente | ❌ |
| GET | `/cars/{id}/availability` | Disponibilidad | ❌ |
| POST | `/cars` | Crear auto | ✅ (OWNER/ADMIN) |
| PUT | `/cars/{plate}` | Editar auto | ✅ (OWNER/ADMIN) |
| DELETE | `/cars/{id}` | Eliminar auto | ✅ (OWNER/ADMIN) |
| POST | `/cars/{plate}/images` | Subir imágenes | ✅ (OWNER/ADMIN) |
| GET / POST | `/categories` | Listar / crear categorías | ✅ (ADMIN) |
| PUT / DELETE | `/categories/{id}` | Editar / eliminar categoría | ✅ (ADMIN) |
| GET / POST | `/features` | Listar / crear features | ✅ (ADMIN) |
| PUT / DELETE | `/features/{id}` | Editar / eliminar feature | ✅ (ADMIN) |
| GET / POST | `/policies` | Listar / crear políticas | ✅ (ADMIN) |
| GET | `/policies/slug/{slug}` | Política por slug | ❌ |
| POST | `/reservations` | Crear reserva | ✅ |
| GET | `/reservations/my` | Mis reservas | ✅ |
| GET | `/reservations/history` | Historial (OWNER/ADMIN) | ✅ |
| PUT / DELETE | `/reservations/{id}` | Editar / cancelar reserva | ✅ |
| POST | `/reservations/{id}/dispatch` | Retirar vehículo | ✅ |
| POST | `/reservations/{id}/complete` | Finalizar reserva | ✅ |
| POST | `/reservations/{id}/revert` | Revertir estado | ✅ |
| POST | `/ratings` | Crear reseña | ✅ |
| GET | `/ratings/car/{carId}` | Reseñas de un auto | ❌ |
| GET | `/ratings/car/{carId}/average` | Promedio de puntaje | ❌ |
| GET | `/ratings/my` | Mis reseñas | ✅ |
| GET / POST / DELETE | `/favorites` | Favoritos | ✅ |
| GET | `/favorites/{carId}/check` | ¿Está en favoritos? | ✅ |
| GET / POST | `/roles` | Listar / crear roles | ✅ (ADMIN) |

> 📌 **Swagger UI:** `http://localhost:8081/swagger-ui/index.html`
> 📄 **OpenAPI JSON:** `http://localhost:8081/v3/api-docs`

---

## 🧪 Testing

- **Unitarios:** JUnit 5 + Mockito (servicios, reglas de negocio, RBAC, precios, estados de reserva).
- **Integración:** Testcontainers levanta un PostgreSQL 16 efímero (no toca tu base de desarrollo).
- Perfil `test` con mail deshabilitado (`src/test/resources/application-test.properties`).

```bash
./mvnw test
```

En Windows:

```powershell
.\mvnw.cmd test
```

> Requiere Docker corriendo (Testcontainers descarga `postgres:16-alpine` la primera vez).
>
> Solo unitarios: `.\mvnw.cmd test "-Dtest=*ServiceImplTest,PhoneUtilsTest,PermissionServiceTest"`

---

## ☁️ Deploy

El backend está preparado para correr en contenedores (`Dockerfile.dev`). Para producción se recomienda:

- Definir `SPRING_DATASOURCE_*`, `JWT_SECRET` y credenciales SMTP como secretos.
- Usar una base PostgreSQL gestionada.
- Servir sobre HTTPS detrás de un proxy inverso.

---

## 👤 Autores

- Completar con los integrantes del equipo.

---

## 📄 Licencia

MIT

---

## 📞 Soporte

¿Encontraste un bug o tenés una sugerencia?

- 🐛 Reportar bug en el issue tracker del repo
- 📧 Email: soporte@rentacarnow.com
