# Notas System (Backend)

API REST en Spring Boot para un sistema de gestión de notas escolar **multi-tenant** (varios colegios sobre la
misma instalación, aislados por `tenant_id` vía Hibernate `@TenantId`).

---

## 1. Requisitos previos

| Herramienta | Versión | Notas |
|---|---|---|
| **JDK** | **21** | Obligatorio. El proyecto no compila con Java 8/11/17. Verifica con `java -version`. Si tu `JAVA_HOME`/PATH apunta a otra versión, instala JDK 21 (ej. Temurin/Oracle) y ajusta `JAVA_HOME` antes de compilar. |
| **Maven** | 3.9.x | No es obligatorio instalarlo aparte: el repo incluye el wrapper (`mvnw` / `mvnw.cmd`), que descarga Maven 3.9.14 automáticamente la primera vez. |
| **Docker** + Docker Compose | reciente | Forma recomendada: levanta PostgreSQL y el backend con un solo comando (ver sección 5). |
| **PostgreSQL** | 16.x | Solo si corres el backend sin Docker. Debe estar en `localhost:5432` (o ajustar `DB_URL`, ver sección 4). |
| **Git** | cualquiera | Para clonar el repositorio. |

No se necesita Node/npm — este repositorio es solo el backend (no hay frontend aquí).

### IDE (opcional pero recomendado)
El proyecto usa **Lombok** intensivamente (`@Getter`, `@Setter`, `@RequiredArgsConstructor`, etc.). Si tu editor
marca errores de compilación que Maven no marca, instala el plugin de Lombok correspondiente:
- **VS Code**: extensión "Lombok Annotations Support for VS Code".
- **IntelliJ IDEA**: plugin "Lombok" (viene incluido en versiones recientes) + habilitar *Annotation Processing*.

---

## 2. Clonar el repositorio

```bash
git clone https://github.com/SKsergio/notaSystemJava.git
cd notaSystemJava
```

---

## 3. Base de datos

Se usa **PostgreSQL 16**. **Flyway** crea y actualiza las **tablas** al arrancar, con los
scripts de `src/main/resources/db/migration`, pero **no crea la base de datos en sí**. Hibernate solo valida que las
entidades coincidan con las tablas (`ddl-auto=validate`).

- **Con Docker** (sección 5) no hay que hacer nada: el contenedor `db` crea la base `sirio_system` la primera vez y
  guarda los datos en el volumen `pgdata`.
- **Sin Docker**, créala una sola vez a mano:

  ```bash
  psql -U postgres -c "CREATE DATABASE sirio_system;"
  ```

> ⚠️ **Importante**: deja `DDL_AUTO=validate`. Con `create`, **cada reinicio borraría y recrearía todo el schema**;
> con `update`, Hibernate cambiaría tablas fuera de las migraciones.

> Cada cambio en una entidad que afecte a las tablas necesita una migración nueva (`V3__descripcion.sql`, ...). No
> edites una migración ya aplicada: Flyway detecta el cambio y la app no arranca.

---

## 4. Configuración (variables de entorno)

La configuración se lee de variables de entorno. Para desarrollo, copia la plantilla y completa los valores:

```bash
cp .env.example .env
```

`application.properties` importa ese `.env` de la raíz del proyecto (`spring.config.import=optional:file:.env[.properties]`)
y `docker-compose.yml` también lo lee. **No subas `.env` al repositorio** (ya está en `.gitignore`).

| Variable | Obligatoria | Default | Descripción |
|---|---|---|---|
| `DB_URL` | Sí | — | URL JDBC, ej. `jdbc:postgresql://localhost:5432/sirio_system`. En Docker el compose la sobrescribe con el host `db`. |
| `DB_USERNAME` | Sí | — | Usuario de PostgreSQL (`postgres` en la plantilla) |
| `DB_PASSWORD` | Sí | — | Contraseña de PostgreSQL. Docker la usa también para crear el usuario de la BD. |
| `DDL_AUTO` | No | `validate` | Estrategia de Hibernate para el schema. Dejar en `validate`: las tablas las maneja Flyway |
| `SHOW_SQL` | No | `false` | Mostrar el SQL generado en el log |
| `PHOTO_DIR` | No | `uploads/photos` | Carpeta donde se guardan las fotos subidas |
| `JWT_SECRET` | Sí | — | Secreto HMAC-SHA256 para firmar los JWT. **Debe tener al menos 32 caracteres**: la app falla al arrancar si es más corto. |
| `JWT_EXPIRATION_MS` | No | `86400000` (24h) | Tiempo de vida del token en milisegundos |
| `JWT_ISSUER` | No | `sirio` | Claim `iss` del JWT |
| `ADMIN_EMAIL` | Sí | — | Correo del superadmin inicial (creado automáticamente al primer arranque) |
| `ADMIN_PASSWORD` | Sí | — | Contraseña del superadmin inicial |

---

## 5. Levantar el proyecto

### Opción A: Docker (recomendada)

Levanta PostgreSQL y el backend; la base de datos, las tablas y los datos iniciales se crean solos:

```bash
docker compose up -d --build   # construir y levantar BD + app
docker compose logs -f app     # ver logs del backend
docker compose down            # detener (los datos quedan en el volumen)
docker compose down -v         # detener y BORRAR la base de datos y las fotos
```

- El backend queda en http://localhost:8080 y PostgreSQL en `localhost:5432`.
- Las fotos subidas se guardan en el volumen `uploads`.
- La imagen se compila sin tests (`-DskipTests`), porque el único test necesita una base de datos levantada.

### Opción B: local con el wrapper de Maven

Con PostgreSQL corriendo y el `.env` apuntando a `localhost`, puedes levantar solo la BD con Docker
(`docker compose up -d db`) o usar una instalación propia:

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / Mac / Git Bash
./mvnw spring-boot:run
```

O compilando el jar y ejecutándolo directo:

```bash
./mvnw clean package
java -jar target/notas-0.0.1-SNAPSHOT.jar
```

### Datos iniciales

Al arrancar por primera vez, los *seeders* (`config/seeders/`) crean automáticamente:
- Un tenant de prueba.
- Los roles base (`ADMIN`, `TEACHER`, `STUDENT`, `MANAGER`) y sus permisos.
- El administrador inicial (`ADMIN_EMAIL` / `ADMIN_PASSWORD`), ya marcado como **superadmin** y con membresía en
  el tenant de prueba.

---

## 6. Verificar que quedó arriba

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs
- **Login de prueba**: `POST /api/auth/login` con `{ "email": "<ADMIN_EMAIL>", "password": "<ADMIN_PASSWORD>" }`
  (los valores de tu `.env`).

---

## 7. Stack principal

- **Spring Boot 4.0.5** (Java 21) — Web MVC, Data JPA, Security, Validation.
- **Hibernate multi-tenant** (`@TenantId`, discriminador por columna `tenant_id`, resuelto por `TenantContext`/JWT).
- **JWT** (`io.jsonwebtoken` / jjwt 0.12.6) para autenticación stateless.
- **MapStruct** para mapeo entidad ↔ DTO.
- **springdoc-openapi** para Swagger UI.
- **PostgreSQL 16** con el driver JDBC `org.postgresql`.
- **Docker / Docker Compose** para levantar la BD y el backend.
- **Lombok** para reducir boilerplate.

---

## 8. Documentación adicional

Ver [`documentation/main/`](documentation/main/) para el detalle de la arquitectura de seguridad/multi-tenancy
(`doc_authv1.md`) y del flujo de personas institucionales y su relación con usuarios (`person.md`).
