# Sistema de Gestión de Biblioteca

Proyecto final de **Programación de Aplicaciones en Redes** (FP-UNA, 2026).
Aplicación web desacoplada: API REST con **Spring Boot**, SPA con **Angular** y base de datos **PostgreSQL**.

El sistema gestiona el inventario de una biblioteca (libros, ejemplares y su ubicación en bloques y filas) y la atención a los lectores (suscripciones, pagos y préstamos). La definición funcional completa está en [definicion_proyecto_biblioteca_v2.md](definicion_proyecto_biblioteca_v2.md).

- **Integrante:** Hugo Villagra (proyecto individual, autorizado por el docente)
- **Declaración de uso de IA:** [AI.md](AI.md)

---

## 1. Tecnologías

| Capa | Tecnología |
|---|---|
| Backend | Java 21+ (probado con JDK 25), Spring Boot 4.1, Spring Web MVC, Spring Data JPA, Bean Validation, Maven |
| Seguridad | Spring Security (OAuth2 Resource Server con JWT HS256), contraseñas con BCrypt |
| Base de datos | PostgreSQL 18, migraciones con Flyway |
| Documentación | springdoc-openapi (Swagger UI) |
| Frontend | Angular 22 (standalone, signals, zoneless), Angular Router, HttpClient, Reactive Forms, Bootstrap 5 |

## 2. Requisitos para ejecutar

- **JDK 21 o superior** (`java -version`)
- **Maven 3.9+** (`mvn -v`)
- **Node.js 22+ y npm** (`node -v`)
- **PostgreSQL 16+**, instalado localmente **o** Docker para usar `docker-compose.yml`

## 3. Cómo levantar el sistema

### 3.0 Inicio rápido con los scripts (recomendado)

La carpeta [script/](script) tiene scripts de Bash que automatizan todos los pasos. Funcionan en macOS y Linux (en Windows, usar WSL o Git Bash). Se ejecutan desde la raíz del repositorio:

```bash
# 1. Crear la base y cargar los scripts SQL (elegir una opción)
./script/db.sh               # PostgreSQL instalado localmente (Postgres.app, Homebrew, etc.)
./script/db.sh --docker      # PostgreSQL en Docker (usa docker-compose.yml)

# 2. Levantar backend y frontend en segundo plano
./script/levantar.sh

# 3. (Opcional) Ver en vivo las llamadas a la API
./script/logs.sh

# 4. Detener backend y frontend
./script/detener.sh
```

Cuando termina `levantar.sh`, el sistema queda disponible en:

- Frontend: http://localhost:4200
- API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui.html

Descripción de cada script:

| Script | Qué hace | Opciones |
|---|---|---|
| `db.sh` | Verifica que PostgreSQL esté corriendo, crea el rol y la base `biblioteca` si no existen y aplica los scripts de [sql/](sql) con Flyway. Se puede ejecutar varias veces sin problema: solo aplica los scripts nuevos. | `--docker` levanta y usa el contenedor de `docker-compose.yml` · `--reset` borra la base y la crea de nuevo (pide confirmación; con `-y` no pregunta) · `--sin-migrar` solo crea rol y base |
| `levantar.sh` | Levanta el backend (`mvn spring-boot:run`) y el frontend (`npm start`) en segundo plano. La primera vez ejecuta `npm install`. Antes de arrancar el backend comprueba que la base responda. | `--backend` solo el backend · `--frontend` solo el frontend · `--logs` al terminar queda mostrando las llamadas a la API |
| `logs.sh` | Muestra los logs en vivo (Ctrl+C sale del log; la aplicación sigue corriendo). | sin argumento: llamadas HTTP a la API · `backend` · `frontend` · `todo` · `errores` (solo respuestas 4xx/5xx) |
| `detener.sh` | Detiene el backend y el frontend y libera los puertos 8080 y 4200. La base de datos no se toca (con Docker se detiene con `docker compose stop`). | — |
| `config.sh` | Configuración compartida que cargan los demás scripts. No se ejecuta directamente. | — |
| `Migrar.java` | Programa que usa `db.sh` para aplicar las migraciones de Flyway sin arrancar Spring Boot. | — |

Los logs quedan en la carpeta `logs/` (`backend.log`, `frontend.log` y `accesos.log`, con una línea por cada llamada a la API).

Todos los valores de [config.sh](script/config.sh) se pueden cambiar con variables de entorno al llamar al script, por ejemplo:

```bash
DB_PORT=5433 ./script/db.sh
BACKEND_PORT=9090 FRONTEND_PORT=4300 ./script/levantar.sh
```

| Variable | Valor por defecto |
|---|---|
| `DB_HOST` / `DB_PORT` / `DB_NAME` | `localhost` / `5432` / `biblioteca` |
| `DB_USER` / `DB_PASSWORD` | `biblioteca` / `biblioteca` |
| `PG_SUPERUSER` | el usuario del sistema operativo (superusuario de PostgreSQL local, usado solo para crear el rol y la base) |
| `BACKEND_PORT` / `FRONTEND_PORT` | `8080` / `4200` |

`db.sh`, `levantar.sh` y `logs.sh` muestran su ayuda con `--help`, por ejemplo `./script/db.sh --help`.

Si preferís hacer los pasos a mano, seguí las secciones 3.1 a 3.3.

### 3.1 Base de datos

**Opción A: con Docker** (recomendada para una máquina limpia):

```bash
docker compose up -d
```

Crea la base `biblioteca` con usuario `biblioteca` y contraseña `biblioteca` en el puerto 5432. Si ya tenés un PostgreSQL local usando ese puerto, detenelo antes o usá la opción B.

**Opción B: PostgreSQL instalado localmente:**

```sql
-- en psql, conectado como superusuario
CREATE ROLE biblioteca LOGIN PASSWORD 'biblioteca';
CREATE DATABASE biblioteca OWNER biblioteca;
```

No hace falta crear las tablas: los scripts SQL están en la carpeta [sql/](sql) y **Flyway** los aplica con `./script/db.sh` y también al iniciar el backend (Maven los copia al classpath en `db/migration`):

| Script | Contenido |
|---|---|
| `V1__esquema_inicial.sql` | Tablas, claves, restricciones e índices |
| `V2__datos_iniciales.sql` | Roles fijos y usuario administrador inicial |
| `V3__datos_demo.sql` | Datos de demostración (gestores, planes, bloques, libros, ejemplares, lectores) |

Para crear la base y cargar o actualizar los scripts: `./script/db.sh` (con `--reset` la recrea desde cero). Convención de nombres en `sql/`:

- `V<n>__descripcion.sql`: se ejecuta **una sola vez**, en orden de versión. Un script ya aplicado no se edita; los cambios van en un script nuevo (`V4__...`).
- `R__descripcion.sql`: se **vuelve a ejecutar cada vez que cambia** su contenido (vistas, funciones). Debe poder ejecutarse varias veces (`CREATE OR REPLACE`, `ON CONFLICT DO NOTHING`, etc.).

### 3.2 Backend (API REST): puerto 8080

```bash
cd backend
mvn spring-boot:run
```

- API: http://localhost:8080/api
- **Swagger UI:** http://localhost:8080/swagger-ui.html. Para probar los endpoints protegidos: ejecutar `POST /api/auth/login`, copiar el `token` y pegarlo en el botón **Authorize**.

La configuración está en [application.yml](backend/src/main/resources/application.yml) y se puede cambiar con variables de entorno, sin tocar el código:

| Variable | Valor por defecto |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/biblioteca` |
| `DB_USER` / `DB_PASSWORD` | `biblioteca` / `biblioteca` |
| `CORS_ORIGEN` | `http://localhost:4200` |
| `JWT_SECRETO` | clave de desarrollo (mínimo 32 caracteres) |
| `JWT_DURACION_MINUTOS` | `480` |

Para correr los tests unitarios: `mvn test`.

### 3.3 Frontend (SPA): puerto 4200

```bash
cd frontend
npm install
npm start
```

Abrir http://localhost:4200

## 4. Usuarios de prueba

| Usuario | Contraseña | Rol | Qué puede hacer |
|---|---|---|---|
| `admin` | `admin123` | ADMINISTRADOR | Todo, además de la gestión de usuarios y roles |
| `inventario` | `inventario123` | GESTOR_INVENTARIO | Libros, bloques, ejemplares |
| `membresias` | `membresias123` | GESTOR_MEMBRESIAS | Lectores, planes, suscripciones, pagos, préstamos (y consulta de libros) |

Lectores de demostración: **María González** tiene una suscripción Premium vigente; **Juan Pérez** no tiene suscripción.

## 5. Estructura del proyecto

```
├── backend/                         API REST (Spring Boot)
│   └── src/main/java/py/una/pol/biblioteca/
│       ├── config/                  Seguridad, JWT, CORS, OpenAPI, respuestas 401/403
│       ├── common/                  Formato de error uniforme y manejador global de excepciones
│       ├── auth/                    Login y datos de la sesión
│       ├── usuario/                 Usuarios y roles
│       ├── lector/  plan/  suscripcion/  prestamo/       Membresías y préstamos
│       ├── libro/  bloque/  ejemplar/                    Inventario
│       └── panel/                   Resumen de la pantalla de inicio
│   Cada módulo tiene: Entidad (JPA) → Repository → Service (reglas de negocio) → Controller (REST) + DTOs
├── frontend/                        SPA (Angular)
│   └── src/app/
│       ├── core/                    Servicios HTTP, autenticación, interceptor, guards, modelos
│       ├── layout/                  Barra de navegación (menús según el rol)
│       ├── shared/                  Componentes y pipes reutilizables
│       └── pages/                   Una carpeta por pantalla
├── sql/                             Scripts SQL de la base (migraciones de Flyway)
├── script/                          Scripts para crear la base, levantar, ver logs y detener el sistema
├── docker-compose.yml               PostgreSQL para desarrollo
└── definicion_proyecto_biblioteca_v2.md   Definición funcional del sistema
```

## 6. API REST: resumen de endpoints

| Recurso | Endpoints | Roles |
|---|---|---|
| Autenticación | `POST /api/auth/login`, `GET /api/auth/yo` | público / autenticado |
| Usuarios | `GET POST /api/usuarios`, `GET PUT DELETE /api/usuarios/{id}`, `GET /api/roles` | ADMIN |
| Libros | `GET POST /api/libros`, `GET PUT DELETE /api/libros/{id}`, `GET POST /api/libros/{id}/ejemplares` | lectura: todos · escritura: ADMIN, INVENTARIO |
| Bloques | `GET POST /api/bloques`, `GET PUT DELETE /api/bloques/{id}` | ADMIN, INVENTARIO |
| Ejemplares | `GET /api/ejemplares?estado=`, `POST /api/ejemplares/ubicar-pendientes`, `POST /api/ejemplares/{id}/danado`, `POST /api/ejemplares/{id}/retirar` | lectura: todos · acciones: ADMIN, INVENTARIO |
| Lectores | `GET POST /api/lectores`, `GET PUT DELETE /api/lectores/{id}`, `GET /api/lectores/{id}/suscripciones`, `GET /api/lectores/{id}/prestamos` | ADMIN, MEMBRESIAS |
| Planes | `GET POST /api/planes`, `GET PUT DELETE /api/planes/{id}` | ADMIN, MEMBRESIAS |
| Suscripciones | `POST /api/suscripciones`, `GET /api/suscripciones/{id}`, `POST /api/suscripciones/{id}/pagos`, `POST /api/suscripciones/{id}/cancelar` | ADMIN, MEMBRESIAS |
| Préstamos | `GET POST /api/prestamos`, `GET /api/prestamos/{id}`, `POST /api/prestamos/{id}/devolucion` | ADMIN, MEMBRESIAS |
| Panel | `GET /api/panel` | autenticado |

**Códigos de estado:** `200` OK · `201` Created (con cabecera `Location`) · `204` No Content (eliminar) · `400` datos inválidos · `401` sin token o token inválido · `403` rol insuficiente · `404` recurso inexistente · `409` violación de una regla de negocio (por ejemplo ISBN repetido, ejemplar no disponible o máximo de libros alcanzado).

**Formato de error uniforme** (todas las respuestas de error):

```json
{
  "timestamp": "2026-11-20T10:15:00",
  "estado": 400,
  "error": "Bad Request",
  "mensaje": "Datos inválidos",
  "ruta": "/api/libros",
  "errores": [{ "campo": "titulo", "mensaje": "no debe estar vacío" }]
}
```

## 7. Cumplimiento de los requisitos mínimos

| Req. | Cómo se cumple |
|---|---|
| R1 | 10 entidades en PostgreSQL con varias relaciones 1:N (Libro→Ejemplar, Bloque→Ejemplar, Lector→Suscripción, Suscripción→Pago, Lector→Préstamo…) y una N:M (Usuario↔Rol) |
| R2 | CRUD completo en Libros, Bloques, Lectores, Planes y Usuarios, con verbos y códigos HTTP correctos |
| R3 | Capas controlador → servicio → repositorio; DTOs (records) de entrada y salida; la lógica de negocio está en los servicios y entidades |
| R4 | Bean Validation en los DTOs (`@Valid`) y `GlobalExceptionHandler` con formato JSON uniforme |
| R5 | Swagger UI en `/swagger-ui.html` |
| R6 | Login con BCrypt y JWT; 3 roles con endpoints protegidos (`SecurityConfig`) |
| R7 | CORS solo para el origen del frontend (`app.cors.origen-permitido`), nunca `*` |
| R8 | Guards de Angular por sesión (`authGuard`) y por rol (`rolGuard`); el interceptor envía el token en cada petición |
| R9 | Pantallas: login, panel, listados, formularios de alta/edición y detalle (libros, bloques, lectores, planes, préstamos, usuarios) |
| R10 | HttpClient con estados de carga y error visibles en cada pantalla; formularios reactivos con validación |
| R11 | Repositorio Git y este README |
| R12 | Pasos de esta guía, probados en una base vacía |

## 8. Decisiones de diseño principales

- **Datos calculados, no guardados:** el stock de un libro, la ocupación de las filas, si una suscripción está vigente o si un préstamo está vencido se calculan al consultarlos. Así no hay datos duplicados que puedan quedar inconsistentes.
- **Transiciones de estado en la entidad:** `Ejemplar` solo cambia de estado mediante métodos (`prestar()`, `devolver()`, `marcarDanado()`, `retirar()`), que rechazan las transiciones no permitidas.
- **Regla de ubicación como función pura:** `ReglasUbicacion` decide en qué fila cabe un ejemplar sin acceder a la base de datos, y tiene tests unitarios (`ReglasUbicacionTest`).
- **El préstamo copia la multa del plan:** si el plan cambia después, los préstamos ya registrados no se ven afectados.
- **JWT sin estado:** el servidor no guarda sesiones; cada petición trae su token firmado con los roles del usuario.
- **Historial protegido:** lo que tiene historial (lectores con préstamos, planes con suscripciones, ejemplares) no se elimina; se desactiva o se retira. Los intentos de eliminarlo responden `409`.
