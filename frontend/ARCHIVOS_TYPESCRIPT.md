# Archivos TypeScript del frontend y pantallas donde se usan

Hay 32 archivos `.ts` en [`src/`](src/), sin contar tests. Se dividen en cuatro grupos:

- **Arranque**: inician la aplicación.
- **Pantallas** (`pages/`): un archivo por pantalla.
- **Núcleo** (`core/`): servicios, sesión, seguridad y modelos.
- **Compartidos** (`shared/`): piezas visuales reutilizables.

Los roles se abrevian así: **ADMIN** = Administrador, **INV** = Gestor de inventario, **MEM** = Gestor de membresías.

---

## 1. Pantallas: qué archivo las implementa y qué usa cada una

| Pantalla | Ruta (URL) | Archivo del componente | Roles | Servicios de API que usa | Otros archivos que usa |
|---|---|---|---|---|---|
| Login | `/login` | [login.ts](src/app/pages/login/login.ts) | público | — (usa `AuthService.login`) | auth.service, errores |
| Panel | `/panel` | [panel.ts](src/app/pages/panel/panel.ts) | todos | PanelService | auth.service, config, errores, modelos, estado-carga |
| Libros: listado | `/libros` | [libro-lista.ts](src/app/pages/libros/libro-lista.ts) | ADMIN, INV, MEM | LibroService | auth.service, config, errores, modelos, estado-carga |
| Libros: alta / edición | `/libros/nuevo`, `/libros/:id/editar` | [libro-form.ts](src/app/pages/libros/libro-form.ts) | ADMIN, INV | LibroService | errores, estado-carga |
| Libros: detalle (con ejemplares) | `/libros/:id` | [libro-detalle.ts](src/app/pages/libros/libro-detalle.ts) | ADMIN, INV, MEM | LibroService, EjemplarService | auth.service, config, errores, modelos, estado-carga, etiquetas |
| Bloques: listado | `/bloques` | [bloque-lista.ts](src/app/pages/bloques/bloque-lista.ts) | ADMIN, INV | BloqueService | errores, modelos, estado-carga |
| Bloques: alta / edición | `/bloques/nuevo`, `/bloques/:id/editar` | [bloque-form.ts](src/app/pages/bloques/bloque-form.ts) | ADMIN, INV | BloqueService | errores, estado-carga |
| Bloques: detalle (ocupación por fila) | `/bloques/:id` | [bloque-detalle.ts](src/app/pages/bloques/bloque-detalle.ts) | ADMIN, INV | BloqueService | errores, modelos, estado-carga |
| Ejemplares pendientes | `/ejemplares/pendientes` | [ejemplares-pendientes.ts](src/app/pages/ejemplares/ejemplares-pendientes.ts) | ADMIN, INV | EjemplarService | errores, modelos, estado-carga, etiquetas |
| Lectores: listado | `/lectores` | [lector-lista.ts](src/app/pages/lectores/lector-lista.ts) | ADMIN, MEM | LectorService | errores, modelos, estado-carga |
| Lectores: alta / edición | `/lectores/nuevo`, `/lectores/:id/editar` | [lector-form.ts](src/app/pages/lectores/lector-form.ts) | ADMIN, MEM | LectorService | errores, estado-carga |
| Lectores: detalle (suscripción, pagos, préstamos) | `/lectores/:id` | [lector-detalle.ts](src/app/pages/lectores/lector-detalle.ts) | ADMIN, MEM | LectorService, PlanService, SuscripcionService | errores, modelos, estado-carga, etiquetas |
| Planes: listado | `/planes` | [plan-lista.ts](src/app/pages/planes/plan-lista.ts) | ADMIN, MEM | PlanService | errores, modelos, estado-carga |
| Planes: alta / edición | `/planes/nuevo`, `/planes/:id/editar` | [plan-form.ts](src/app/pages/planes/plan-form.ts) | ADMIN, MEM | PlanService | errores, estado-carga |
| Préstamos: listado y devolución | `/prestamos` | [prestamo-lista.ts](src/app/pages/prestamos/prestamo-lista.ts) | ADMIN, MEM | PrestamoService | errores, modelos, estado-carga, etiquetas |
| Préstamos: nuevo | `/prestamos/nuevo` | [prestamo-nuevo.ts](src/app/pages/prestamos/prestamo-nuevo.ts) | ADMIN, MEM | PrestamoService, LectorService, LibroService | errores, modelos, estado-carga |
| Usuarios: listado | `/usuarios` | [usuario-lista.ts](src/app/pages/usuarios/usuario-lista.ts) | ADMIN | UsuarioService | auth.service, errores, modelos, estado-carga, etiquetas |
| Usuarios: alta / edición | `/usuarios/nuevo`, `/usuarios/:id/editar` | [usuario-form.ts](src/app/pages/usuarios/usuario-form.ts) | ADMIN | UsuarioService | auth.service, errores, modelos, estado-carga, etiquetas |

Todas las pantallas excepto Login se muestran dentro de [shell.ts](src/app/layout/shell.ts), que contiene la barra de navegación.

---

## 2. Archivos de uso general: en qué pantallas aparecen

### Arranque

| Archivo | Para qué sirve | Dónde se usa |
|---|---|---|
| [main.ts](src/main.ts) | Punto de entrada: arranca Angular con `App` y `appConfig` | Al cargar la aplicación (todas las pantallas) |
| [app/app.ts](src/app/app.ts) | Componente raíz; solo contiene `<router-outlet>` | Todas las pantallas |
| [app/app.config.ts](src/app/app.config.ts) | Registra el router, `HttpClient` y el interceptor de autenticación | Todas las pantallas |
| [app/app.routes.ts](src/app/app.routes.ts) | Tabla de rutas: URL → componente, con guards y roles | Todas las pantallas (decide cuál se muestra) |

### Layout

| Archivo | Para qué sirve | Dónde se usa |
|---|---|---|
| [layout/shell.ts](src/app/layout/shell.ts) | Barra de navegación con los menús según el rol, nombre del usuario y botón "Salir" | Todas las pantallas excepto Login |

### Núcleo (`core/`)

| Archivo | Para qué sirve | Dónde se usa |
|---|---|---|
| [core/config.ts](src/app/core/config.ts) | `API_URL` (dirección del backend) y nombres de los roles (`ROLES`) | Indirectamente en todas (a través de los servicios). Directamente: app.routes, shell, Panel, Libros listado, Libros detalle |
| [core/modelos.ts](src/app/core/modelos.ts) | Interfaces que describen los datos de la API (Libro, Lector, Prestamo, etc.) | Todas las pantallas que muestran datos |
| [core/auth.service.ts](src/app/core/auth.service.ts) | Sesión: login, logout, token JWT en `localStorage`, usuario actual y sus roles | Login, shell, Panel, Libros listado y detalle, Usuarios listado y alta/edición. Indirectamente en todas (guards e interceptor) |
| [core/auth.interceptor.ts](src/app/core/auth.interceptor.ts) | Agrega `Authorization: Bearer <token>` a cada petición y cierra la sesión ante un 401 | Todas las pantallas que llaman a la API (se registra en app.config) |
| [core/guards.ts](src/app/core/guards.ts) | `authGuard` (exige sesión), `rolGuard` (exige rol), `invitadoGuard` (impide volver al login si ya hay sesión) | Se aplican en app.routes: `invitadoGuard` en Login y `authGuard`/`rolGuard` en todas las demás |
| [core/errores.ts](src/app/core/errores.ts) | `mensajeError` (convierte errores HTTP en texto) y `mensajeValidacion` (mensajes de los formularios) | Todas las pantallas. `mensajeValidacion` solo en los formularios: Login, Libro, Bloque, Lector, Plan, Préstamo nuevo, Usuario |
| [core/api.services.ts](src/app/core/api.services.ts) | Un servicio por recurso REST; cada método llama a un endpoint (detalle en la tabla siguiente) | Todas las pantallas excepto Login |

**Servicios de [api.services.ts](src/app/core/api.services.ts) y pantallas que los usan:**

| Servicio | Endpoints | Pantallas |
|---|---|---|
| `LibroService` | `/api/libros` | Libros (listado, alta/edición, detalle), Préstamo nuevo |
| `BloqueService` | `/api/bloques` | Bloques (listado, alta/edición, detalle) |
| `EjemplarService` | `/api/ejemplares` | Libros detalle (marcar dañado, retirar), Ejemplares pendientes |
| `LectorService` | `/api/lectores` | Lectores (listado, alta/edición, detalle), Préstamo nuevo |
| `PlanService` | `/api/planes` | Planes (listado, alta/edición), Lectores detalle (elegir plan) |
| `SuscripcionService` | `/api/suscripciones` | Lectores detalle (suscribir, pagar, cancelar) |
| `PrestamoService` | `/api/prestamos` | Préstamos (listado/devolución, nuevo) |
| `UsuarioService` | `/api/usuarios`, `/api/roles` | Usuarios (listado, alta/edición) |
| `PanelService` | `/api/panel` | Panel |

### Compartidos (`shared/`)

| Archivo | Para qué sirve | Dónde se usa |
|---|---|---|
| [shared/estado-carga.ts](src/app/shared/estado-carga.ts) | Componente `<app-estado-carga>`: muestra "Cargando…" o el mensaje de error | Todas las pantallas excepto Login |
| [shared/etiquetas.ts](src/app/shared/etiquetas.ts) | Pipe `etiqueta` (por ejemplo `PENDIENTE_UBICACION` → "Pendiente de ubicación") y `colorEstadoEjemplar` (color del badge) | shell (roles), Libros detalle, Ejemplares pendientes, Lectores detalle, Préstamos listado, Usuarios listado y alta/edición. `colorEstadoEjemplar` solo en Libros detalle |

---

## 3. Cómo se conectan

```
main.ts → app.ts → app.config.ts (router + HttpClient + auth.interceptor)
                       └─ app.routes.ts ─┬─ /login → login.ts (invitadoGuard)
                                         └─ shell.ts (authGuard + rolGuard)
                                              └─ pages/*.ts  ──usa──► core/api.services.ts ──HTTP──► backend /api
                                                    │                     (el interceptor agrega el token)
                                                    ├─ core/errores.ts, core/modelos.ts
                                                    └─ shared/estado-carga.ts, shared/etiquetas.ts
```
