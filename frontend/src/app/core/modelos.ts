// Interfaces TypeScript que reflejan los DTOs de la API.

export interface ApiError {
  timestamp: string;
  estado: number;
  error: string;
  mensaje: string;
  ruta: string;
  errores: { campo: string; mensaje: string }[];
}

// ---------- Autenticación ----------
export interface UsuarioSesion {
  id: number;
  nombreUsuario: string;
  nombre: string;
  apellido: string;
  roles: string[];
}

export interface LoginResponse {
  token: string;
  expiraEn: string;
  usuario: UsuarioSesion;
}

// ---------- Usuarios ----------
export interface Usuario {
  id: number;
  nombreUsuario: string;
  nombre: string;
  apellido: string;
  email: string;
  activo: boolean;
  roles: string[];
}

export interface Rol {
  id: number;
  nombre: string;
  descripcion: string;
}

// ---------- Inventario ----------
export interface Libro {
  id: number;
  isbn: string;
  titulo: string;
  autor: string;
  editorial: string | null;
  anioPublicacion: number | null;
  genero: string | null;
  idioma: string | null;
  clasificacionCdd: number;
  altura: number;
  profundidad: number;
  grosor: number;
  stockMinimo: number;
  stockTotal: number;
  stockDisponible: number;
  bajoStockMinimo: boolean;
}

export interface Fila {
  numero: number;
  espacioOcupado: number;
  espacioLibre: number;
  cantidadEjemplares: number;
}

export interface Bloque {
  id: number;
  codigo: string;
  ubicacion: string;
  cddInicio: number;
  cddFin: number;
  cantidadFilas: number;
  anchuraFila: number;
  alturaFila: number;
  profundidadFila: number;
  activo: boolean;
  cantidadEjemplares: number;
  lleno: boolean;
  filas: Fila[];
}

export type EstadoEjemplar = 'PENDIENTE_UBICACION' | 'DISPONIBLE' | 'PRESTADO' | 'DANADO' | 'RETIRADO';

export interface Ejemplar {
  id: number;
  codigo: string;
  libroId: number;
  libroTitulo: string;
  bloqueId: number | null;
  bloqueCodigo: string | null;
  fila: number | null;
  estado: EstadoEjemplar;
  motivoSinUbicar: string | null;
  fechaIngreso: string;
}

export interface ResultadoUbicacion {
  ubicados: number;
  siguenPendientes: Ejemplar[];
}

// ---------- Membresías ----------
export interface Lector {
  id: number;
  numeroSocio: string;
  nombre: string;
  apellido: string;
  documento: string;
  email: string | null;
  telefono: string | null;
  fechaAlta: string;
  activo: boolean;
  suscripcionVigente: boolean;
  prestamosActivos: number;
}

export interface Plan {
  id: number;
  nombre: string;
  precioMensual: number;
  maxLibros: number;
  diasPrestamo: number;
  multaPorDia: number;
  activo: boolean;
}

export type MedioPago = 'EFECTIVO' | 'TARJETA' | 'TRANSFERENCIA';

export interface Pago {
  id: number;
  fechaPago: string;
  meses: number;
  monto: number;
  medioPago: MedioPago;
}

export interface Suscripcion {
  id: number;
  lectorId: number;
  lectorNombre: string;
  planId: number;
  planNombre: string;
  fechaInicio: string;
  fechaVencimiento: string;
  estado: 'ACTIVA' | 'CANCELADA';
  vigente: boolean;
  pagos: Pago[];
}

export interface Prestamo {
  id: number;
  lectorId: number;
  lectorNombre: string;
  numeroSocio: string;
  ejemplarId: number;
  ejemplarCodigo: string;
  libroTitulo: string;
  fechaPrestamo: string;
  fechaDevolucionPrevista: string;
  fechaDevolucionReal: string | null;
  multaPorDia: number;
  multa: number;
  estado: 'ACTIVO' | 'DEVUELTO';
  vencido: boolean;
  diasRetraso: number;
}

export interface Panel {
  prestamosActivos: number;
  prestamosVencidos: number;
  suscripcionesVigentes: number;
  ejemplaresPendientes: number;
  librosBajoStockMinimo: Libro[];
}
