import { Routes } from '@angular/router';
import { ROLES } from './core/config';
import { authGuard, invitadoGuard, rolGuard } from './core/guards';
import { Shell } from './layout/shell';
import { Login } from './pages/login/login';
import { PanelPage } from './pages/panel/panel';
import { LibroLista } from './pages/libros/libro-lista';
import { LibroForm } from './pages/libros/libro-form';
import { LibroDetalle } from './pages/libros/libro-detalle';
import { BloqueLista } from './pages/bloques/bloque-lista';
import { BloqueForm } from './pages/bloques/bloque-form';
import { BloqueDetalle } from './pages/bloques/bloque-detalle';
import { EjemplaresPendientes } from './pages/ejemplares/ejemplares-pendientes';
import { LectorLista } from './pages/lectores/lector-lista';
import { LectorForm } from './pages/lectores/lector-form';
import { LectorDetalle } from './pages/lectores/lector-detalle';
import { PlanLista } from './pages/planes/plan-lista';
import { PlanForm } from './pages/planes/plan-form';
import { PrestamoLista } from './pages/prestamos/prestamo-lista';
import { PrestamoNuevo } from './pages/prestamos/prestamo-nuevo';
import { UsuarioLista } from './pages/usuarios/usuario-lista';
import { UsuarioForm } from './pages/usuarios/usuario-form';

// Roles que pueden entrar a cada sección (igual que en SecurityConfig del backend).
/** Cualquier usuario logueado. */
const TODOS = [ROLES.ADMIN, ROLES.INVENTARIO, ROLES.MEMBRESIAS];
/** Administrador o gestor de inventario. */
const INVENTARIO = [ROLES.ADMIN, ROLES.INVENTARIO];
/** Administrador o gestor de membresías. */
const MEMBRESIAS = [ROLES.ADMIN, ROLES.MEMBRESIAS];
/** Solo administrador. */
const ADMIN = [ROLES.ADMIN];

/**
 * Tabla de rutas de la aplicación: qué componente se muestra para cada URL.
 *  - path: la URL (":id" es un parámetro que llega al componente como input).
 *  - component: el componente que se dibuja.
 *  - canActivate / canActivateChild: guards que deciden si se puede entrar (ver core/guards.ts).
 *  - data.roles: roles permitidos, que lee rolGuard.
 *  - title: texto de la pestaña del navegador.
 */
export const routes: Routes = [
  // Pantalla de login, accesible solo si NO hay sesión.
  { path: 'login', component: Login, canActivate: [invitadoGuard], title: 'Ingresar' },
  // Todas las demás pantallas se dibujan dentro de Shell (barra de navegación superior con los menús según el rol).
  {
    path: '',
    component: Shell,
    canActivate: [authGuard], // exige sesión para entrar a cualquier hija
    canActivateChild: [rolGuard], // verifica data.roles de cada ruta hija
    children: [
      // "/" redirige al panel.
      { path: '', pathMatch: 'full', redirectTo: 'panel' },
      { path: 'panel', component: PanelPage, title: 'Panel' },

      // Inventario: la misma pantalla LibroForm sirve para crear (nuevo) y editar (:id/editar).
      { path: 'libros', component: LibroLista, data: { roles: TODOS }, title: 'Libros' },
      { path: 'libros/nuevo', component: LibroForm, data: { roles: INVENTARIO }, title: 'Nuevo libro' },
      { path: 'libros/:id', component: LibroDetalle, data: { roles: TODOS }, title: 'Libro' },
      { path: 'libros/:id/editar', component: LibroForm, data: { roles: INVENTARIO }, title: 'Editar libro' },

      { path: 'bloques', component: BloqueLista, data: { roles: INVENTARIO }, title: 'Bloques' },
      { path: 'bloques/nuevo', component: BloqueForm, data: { roles: INVENTARIO }, title: 'Nuevo bloque' },
      { path: 'bloques/:id', component: BloqueDetalle, data: { roles: INVENTARIO }, title: 'Bloque' },
      { path: 'bloques/:id/editar', component: BloqueForm, data: { roles: INVENTARIO }, title: 'Editar bloque' },

      { path: 'ejemplares/pendientes', component: EjemplaresPendientes, data: { roles: INVENTARIO }, title: 'Pendientes' },

      // Membresías
      { path: 'lectores', component: LectorLista, data: { roles: MEMBRESIAS }, title: 'Lectores' },
      { path: 'lectores/nuevo', component: LectorForm, data: { roles: MEMBRESIAS }, title: 'Nuevo lector' },
      { path: 'lectores/:id', component: LectorDetalle, data: { roles: MEMBRESIAS }, title: 'Lector' },
      { path: 'lectores/:id/editar', component: LectorForm, data: { roles: MEMBRESIAS }, title: 'Editar lector' },

      { path: 'planes', component: PlanLista, data: { roles: MEMBRESIAS }, title: 'Planes' },
      { path: 'planes/nuevo', component: PlanForm, data: { roles: MEMBRESIAS }, title: 'Nuevo plan' },
      { path: 'planes/:id/editar', component: PlanForm, data: { roles: MEMBRESIAS }, title: 'Editar plan' },

      { path: 'prestamos', component: PrestamoLista, data: { roles: MEMBRESIAS }, title: 'Préstamos' },
      { path: 'prestamos/nuevo', component: PrestamoNuevo, data: { roles: MEMBRESIAS }, title: 'Nuevo préstamo' },

      // Administración
      { path: 'usuarios', component: UsuarioLista, data: { roles: ADMIN }, title: 'Usuarios' },
      { path: 'usuarios/nuevo', component: UsuarioForm, data: { roles: ADMIN }, title: 'Nuevo usuario' },
      { path: 'usuarios/:id/editar', component: UsuarioForm, data: { roles: ADMIN }, title: 'Editar usuario' },
    ],
  },
  // Cualquier URL desconocida va al panel.
  { path: '**', redirectTo: 'panel' },
];
