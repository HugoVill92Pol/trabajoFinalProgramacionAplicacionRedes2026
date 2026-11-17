// Interfaces TypeScript que reflejan los DTOs de la API.
// Solo existen en tiempo de compilación: sirven para que el editor autocomplete y TypeScript avise
// si se usa un campo que no existe. Los nombres coinciden con los records *Response del backend.
// "string | null" = el campo puede venir vacío. Las fechas llegan como texto ISO (ej "2026-11-16").

/** Formato de todas las respuestas de error del backend (ApiError.java). */
export interface ApiError {
  /** Cuándo ocurrió. */
  timestamp: string;
  /** Código HTTP (400, 401, 403, 404, 409, 500). */
  estado: number;
  /** Nombre del código HTTP (ej "Conflict"). */
  error: string;
  /** Mensaje legible para mostrar al usuario. */
  mensaje: string;
  /** URL que falló. */
  ruta: string;
  /** Errores de validación por campo (vacío si no aplica). */
  errores: { campo: string; mensaje: string }[];
}

// ---------- Autenticación ----------
/** Usuario logueado, tal como lo devuelve el login. */
export interface UsuarioSesion {
  id: number;
  nombreUsuario: string;
  nombre: string;
  apellido: string;
  /** Nombres de roles, ej ["ADMINISTRADOR"]; deciden qué menús y pantallas ve. */
  roles: string[];
}

/** Respuesta de POST /api/auth/login. */
export interface LoginResponse {
  /** Token JWT a enviar en la cabecera Authorization. */
  token: string;
  /** Fecha/hora de vencimiento del token. */
  expiraEn: string;
  usuario: UsuarioSesion;
}

// ---------- Usuarios ----------
/** Usuario del sistema (empleado), para la pantalla de administración. */
export interface Usuario {
  id: number;
  nombreUsuario: string;
  nombre: string;
  apellido: string;
  email: string;
  /** false = desactivado, no puede iniciar sesión. */
  activo: boolean;
  roles: string[];
}

/** Rol disponible (para los checkbox del formulario de usuario). */
export interface Rol {
  id: number;
  nombre: string;
  descripcion: string;
}

// ---------- Inventario ----------
/** Libro (la obra). El stock no se guarda: lo calcula el backend contando ejemplares. */
export interface Libro {
  id: number;
  isbn: string;
  titulo: string;
  autor: string;
  editorial: string | null;
  anioPublicacion: number | null;
  genero: string | null;
  idioma: string | null;
  /** Clasificación Decimal Dewey; decide en qué bloque se guarda. */
  clasificacionCdd: number;
  /** Alto del libro en cm (debe caber en el alto de la fila). */
  altura: number;
  /** Ancho de tapa en cm (debe caber en la profundidad de la fila). */
  profundidad: number;
  /** Grosor del lomo en cm (lo que ocupa a lo largo de la fila). */
  grosor: number;
  /** Mínimo de copias deseado. */
  stockMinimo: number;
  /** Copias no retiradas. */
  stockTotal: number;
  /** Copias en estado DISPONIBLE. */
  stockDisponible: number;
  /** true si stockTotal < stockMinimo. */
  bajoStockMinimo: boolean;
}

/** Ocupación de una fila de un bloque (calculada por el backend). */
export interface Fila {
  /** Número de fila (1, 2, 3...). */
  numero: number;
  /** cm ocupados (suma de grosores). */
  espacioOcupado: number;
  /** cm libres. */
  espacioLibre: number;
  /** Ejemplares en la fila. */
  cantidadEjemplares: number;
}

/** Bloque (sector con filas iguales) que guarda los libros de un rango CDD. */
export interface Bloque {
  id: number;
  /** Código visible, ej "A1". */
  codigo: string;
  /** Descripción del lugar físico. */
  ubicacion: string;
  /** Inicio del rango Dewey que guarda. */
  cddInicio: number;
  /** Fin del rango Dewey que guarda. */
  cddFin: number;
  cantidadFilas: number;
  /** Largo de cada fila (cm). */
  anchuraFila: number;
  /** Alto de cada fila (cm). */
  alturaFila: number;
  /** Fondo de cada fila (cm). */
  profundidadFila: number;
  activo: boolean;
  /** Total de ejemplares en el bloque. */
  cantidadEjemplares: number;
  /** true si ninguna fila tiene espacio libre. */
  lleno: boolean;
  /** Ocupación fila por fila. */
  filas: Fila[];
}

/** Estados posibles de un ejemplar (ver EstadoEjemplar.java para las transiciones). */
export type EstadoEjemplar = 'PENDIENTE_UBICACION' | 'DISPONIBLE' | 'PRESTADO' | 'DANADO' | 'RETIRADO';

/** Copia física de un libro. */
export interface Ejemplar {
  id: number;
  /** Código de la etiqueta, ej "EJ-000012". */
  codigo: string;
  libroId: number;
  libroTitulo: string;
  /** Bloque donde está (null si no está ubicado). */
  bloqueId: number | null;
  bloqueCodigo: string | null;
  /** Fila dentro del bloque (null si no está ubicado). */
  fila: number | null;
  estado: EstadoEjemplar;
  /** Por qué no se pudo ubicar (solo si está PENDIENTE_UBICACION). */
  motivoSinUbicar: string | null;
  /** Fecha en que se registró. */
  fechaIngreso: string;
}

/** Resultado de "Ubicar pendientes". */
export interface ResultadoUbicacion {
  /** Cuántos se ubicaron. */
  ubicados: number;
  /** Los que siguen sin lugar. */
  siguenPendientes: Ejemplar[];
}

// ---------- Membresías ----------
/** Lector (socio de la biblioteca). */
export interface Lector {
  id: number;
  /** Número generado por el sistema, ej "S-1000". */
  numeroSocio: string;
  nombre: string;
  apellido: string;
  documento: string;
  email: string | null;
  telefono: string | null;
  fechaAlta: string;
  activo: boolean;
  /** true si hoy tiene una suscripción activa y sin vencer (requisito para préstamos). */
  suscripcionVigente: boolean;
  /** Préstamos sin devolver. */
  prestamosActivos: number;
}

/** Plan de membresía. */
export interface Plan {
  id: number;
  nombre: string;
  precioMensual: number;
  /** Máximo de préstamos simultáneos. */
  maxLibros: number;
  /** Duración de cada préstamo en días. */
  diasPrestamo: number;
  /** Multa por cada día de retraso. */
  multaPorDia: number;
  /** false = no se ofrece para nuevas suscripciones. */
  activo: boolean;
}

/** Formas de pago aceptadas. */
export type MedioPago = 'EFECTIVO' | 'TARJETA' | 'TRANSFERENCIA';

/** Pago de una suscripción. */
export interface Pago {
  id: number;
  fechaPago: string;
  /** Meses que cubre. */
  meses: number;
  /** Calculado por el backend: precio mensual × meses. */
  monto: number;
  medioPago: MedioPago;
}

/** Suscripción de un lector a un plan, con sus pagos. */
export interface Suscripcion {
  id: number;
  lectorId: number;
  lectorNombre: string;
  planId: number;
  planNombre: string;
  fechaInicio: string;
  /** Hasta cuándo está pagada (inclusive). */
  fechaVencimiento: string;
  estado: 'ACTIVA' | 'CANCELADA';
  /** true si está ACTIVA y no vencida hoy. */
  vigente: boolean;
  pagos: Pago[];
}

/** Préstamo de un ejemplar a un lector. */
export interface Prestamo {
  id: number;
  lectorId: number;
  lectorNombre: string;
  numeroSocio: string;
  ejemplarId: number;
  ejemplarCodigo: string;
  libroTitulo: string;
  fechaPrestamo: string;
  /** Hasta cuándo debería devolverse. */
  fechaDevolucionPrevista: string;
  /** Cuándo se devolvió (null si sigue activo). */
  fechaDevolucionReal: string | null;
  /** Multa por día copiada del plan al momento del préstamo. */
  multaPorDia: number;
  /** Multa cobrada al devolver. */
  multa: number;
  estado: 'ACTIVO' | 'DEVUELTO';
  /** Calculado: activo y con fecha prevista pasada. */
  vencido: boolean;
  /** Días de atraso (hasta hoy o hasta la devolución). */
  diasRetraso: number;
}

/** Contadores del panel de inicio (GET /api/panel). */
export interface Panel {
  prestamosActivos: number;
  prestamosVencidos: number;
  suscripcionesVigentes: number;
  ejemplaresPendientes: number;
  librosBajoStockMinimo: Libro[];
}
