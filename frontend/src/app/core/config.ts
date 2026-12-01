/**
 * URL base de la API REST del backend (Spring Boot escucha en el puerto 8080).
 * Todos los servicios arman sus URLs a partir de esta constante.
 */
export const API_URL = 'http://localhost:8080/api';

/**
 * Nombres de los roles (iguales a los del backend).
 * Se usan en app.routes.ts (qué rol puede entrar a cada pantalla) y en el menú.
 * "as const" hace que TypeScript trate los valores como literales fijos y no como string genérico.
 */
export const ROLES = {
  /** Acceso total, incluida la gestión de usuarios. */
  ADMIN: 'ADMINISTRADOR',
  /** Gestiona libros, ejemplares y bloques. */
  INVENTARIO: 'GESTOR_INVENTARIO',
  /** Gestiona lectores, planes, suscripciones y préstamos. */
  MEMBRESIAS: 'GESTOR_MEMBRESIAS',
} as const;
