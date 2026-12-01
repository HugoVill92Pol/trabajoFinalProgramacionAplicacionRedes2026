import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './config';
import {
  Bloque,
  Ejemplar,
  EstadoEjemplar,
  Lector,
  MedioPago,
  Pago,
  Panel,
  Plan,
  Prestamo,
  ResultadoUbicacion,
  Rol,
  Suscripcion,
  Usuario,
  Libro,
} from './modelos';

// Un servicio por recurso REST. Cada método corresponde a un endpoint de la API.
//
// Conceptos comunes a todos los servicios de este archivo:
//  - @Injectable({ providedIn: 'root' }): Angular crea UNA sola instancia del servicio
//    para toda la aplicación (singleton) y la entrega a quien la pida con inject().
//  - http: cliente HTTP de Angular. Cada llamada (get/post/put/delete) devuelve un
//    Observable: la petición NO se envía hasta que alguien hace .subscribe().
//    El token JWT lo agrega automáticamente el interceptor (auth.interceptor.ts).
//  - url: dirección base del recurso en el backend (ej: http://localhost:8080/api/libros).
//  - HttpParams: arma los parámetros de consulta de la URL (?q=texto&estado=...).
//  - Partial<T>: tipo de TypeScript que significa "un objeto T con todos los campos opcionales";
//    se usa al crear/actualizar porque no se envían campos como el id.

/** Operaciones sobre libros (el título/obra, no la copia física). Endpoint: /api/libros */
@Injectable({ providedIn: 'root' })
export class LibroService {
  /** Cliente HTTP inyectado por Angular para hacer las peticiones. */
  private readonly http = inject(HttpClient);
  /** URL base del recurso libros. */
  private readonly url = `${API_URL}/libros`;

  /**
   * GET /api/libros[?q=texto] — lista los libros.
   * @param q texto de búsqueda opcional por título, autor o ISBN. Si viene vacío no se envía el parámetro.
   */
  listar(q = ''): Observable<Libro[]> {
    // params: solo se crea el parámetro "q" si hay texto; si no, se pide la lista completa.
    const params = q ? new HttpParams().set('q', q) : undefined;
    return this.http.get<Libro[]>(this.url, { params });
  }
  /** GET /api/libros/{id} — trae un libro por su id. */
  obtener(id: number): Observable<Libro> {
    return this.http.get<Libro>(`${this.url}/${id}`);
  }
  /** POST /api/libros — crea un libro nuevo con los datos del formulario. */
  crear(datos: Partial<Libro>): Observable<Libro> {
    return this.http.post<Libro>(this.url, datos);
  }
  /** PUT /api/libros/{id} — reemplaza los datos de un libro existente. */
  actualizar(id: number, datos: Partial<Libro>): Observable<Libro> {
    return this.http.put<Libro>(`${this.url}/${id}`, datos);
  }
  /** DELETE /api/libros/{id} — elimina un libro (el backend rechaza si tiene ejemplares/préstamos). */
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
  /** GET /api/libros/{id}/ejemplares — lista las copias físicas de ese libro. */
  ejemplares(id: number): Observable<Ejemplar[]> {
    return this.http.get<Ejemplar[]>(`${this.url}/${id}/ejemplares`);
  }
  /**
   * POST /api/libros/{id}/ejemplares — da de alta {@code cantidad} copias nuevas del libro.
   * El backend intenta ubicarlas automáticamente en un bloque y devuelve los ejemplares creados.
   */
  registrarEjemplares(id: number, cantidad: number): Observable<Ejemplar[]> {
    return this.http.post<Ejemplar[]>(`${this.url}/${id}/ejemplares`, { cantidad });
  }
}

/** Operaciones sobre bloques (estantes/sectores físicos donde se guardan los ejemplares). Endpoint: /api/bloques */
@Injectable({ providedIn: 'root' })
export class BloqueService {
  /** Cliente HTTP inyectado. */
  private readonly http = inject(HttpClient);
  /** URL base del recurso bloques. */
  private readonly url = `${API_URL}/bloques`;

  /** GET /api/bloques — lista todos los bloques. */
  listar(): Observable<Bloque[]> {
    return this.http.get<Bloque[]>(this.url);
  }
  /** GET /api/bloques/{id} — trae un bloque por id. */
  obtener(id: number): Observable<Bloque> {
    return this.http.get<Bloque>(`${this.url}/${id}`);
  }
  /** POST /api/bloques — crea un bloque. */
  crear(datos: Partial<Bloque>): Observable<Bloque> {
    return this.http.post<Bloque>(this.url, datos);
  }
  /** PUT /api/bloques/{id} — modifica un bloque. */
  actualizar(id: number, datos: Partial<Bloque>): Observable<Bloque> {
    return this.http.put<Bloque>(`${this.url}/${id}`, datos);
  }
  /** DELETE /api/bloques/{id} — elimina un bloque (el backend lo impide si tiene ejemplares). */
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

/** Operaciones sobre ejemplares (cada copia física de un libro). Endpoint: /api/ejemplares */
@Injectable({ providedIn: 'root' })
export class EjemplarService {
  /** Cliente HTTP inyectado. */
  private readonly http = inject(HttpClient);
  /** URL base del recurso ejemplares. */
  private readonly url = `${API_URL}/ejemplares`;

  /**
   * GET /api/ejemplares[?estado=...] — lista ejemplares.
   * @param estado filtro opcional por estado (ej: PENDIENTE_UBICACION, DISPONIBLE, PRESTADO...).
   */
  listar(estado?: EstadoEjemplar): Observable<Ejemplar[]> {
    const params = estado ? new HttpParams().set('estado', estado) : undefined;
    return this.http.get<Ejemplar[]>(this.url, { params });
  }
  /**
   * POST /api/ejemplares/ubicar-pendientes — le pide al backend que intente ubicar en algún
   * bloque a todos los ejemplares que quedaron sin ubicar. Devuelve cuántos se ubicaron y cuántos no.
   */
  ubicarPendientes(): Observable<ResultadoUbicacion> {
    return this.http.post<ResultadoUbicacion>(`${this.url}/ubicar-pendientes`, {});
  }
  /** POST /api/ejemplares/{id}/danado — marca el ejemplar como dañado (deja de poder prestarse). */
  marcarDanado(id: number): Observable<Ejemplar> {
    return this.http.post<Ejemplar>(`${this.url}/${id}/danado`, {});
  }
  /** POST /api/ejemplares/{id}/retirar — retira el ejemplar del inventario (baja lógica). */
  retirar(id: number): Observable<Ejemplar> {
    return this.http.post<Ejemplar>(`${this.url}/${id}/retirar`, {});
  }
}

/** Operaciones sobre lectores (los socios de la biblioteca). Endpoint: /api/lectores */
@Injectable({ providedIn: 'root' })
export class LectorService {
  /** Cliente HTTP inyectado. */
  private readonly http = inject(HttpClient);
  /** URL base del recurso lectores. */
  private readonly url = `${API_URL}/lectores`;

  /**
   * GET /api/lectores[?q=texto] — lista lectores.
   * @param q búsqueda opcional por nombre, apellido, documento o número de socio.
   */
  listar(q = ''): Observable<Lector[]> {
    const params = q ? new HttpParams().set('q', q) : undefined;
    return this.http.get<Lector[]>(this.url, { params });
  }
  /** GET /api/lectores/{id} — trae un lector por id. */
  obtener(id: number): Observable<Lector> {
    return this.http.get<Lector>(`${this.url}/${id}`);
  }
  /** POST /api/lectores — registra un lector nuevo. */
  crear(datos: Partial<Lector>): Observable<Lector> {
    return this.http.post<Lector>(this.url, datos);
  }
  /** PUT /api/lectores/{id} — modifica los datos de un lector. */
  actualizar(id: number, datos: Partial<Lector>): Observable<Lector> {
    return this.http.put<Lector>(`${this.url}/${id}`, datos);
  }
  /** DELETE /api/lectores/{id} — elimina un lector. */
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
  /** GET /api/lectores/{id}/suscripciones — historial de suscripciones (membresías) del lector. */
  suscripciones(id: number): Observable<Suscripcion[]> {
    return this.http.get<Suscripcion[]>(`${this.url}/${id}/suscripciones`);
  }
  /** GET /api/lectores/{id}/prestamos — historial de préstamos del lector. */
  prestamos(id: number): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>(`${this.url}/${id}/prestamos`);
  }
}

/** Operaciones sobre planes de membresía (precio mensual, límite de préstamos, etc.). Endpoint: /api/planes */
@Injectable({ providedIn: 'root' })
export class PlanService {
  /** Cliente HTTP inyectado. */
  private readonly http = inject(HttpClient);
  /** URL base del recurso planes. */
  private readonly url = `${API_URL}/planes`;

  /**
   * GET /api/planes?soloActivos=true|false — lista planes.
   * @param soloActivos si es true, el backend devuelve solo los planes activos (para ofrecer al suscribir).
   */
  listar(soloActivos = false): Observable<Plan[]> {
    return this.http.get<Plan[]>(this.url, { params: new HttpParams().set('soloActivos', soloActivos) });
  }
  /** GET /api/planes/{id} — trae un plan por id. */
  obtener(id: number): Observable<Plan> {
    return this.http.get<Plan>(`${this.url}/${id}`);
  }
  /** POST /api/planes — crea un plan. */
  crear(datos: Partial<Plan>): Observable<Plan> {
    return this.http.post<Plan>(this.url, datos);
  }
  /** PUT /api/planes/{id} — modifica un plan. */
  actualizar(id: number, datos: Partial<Plan>): Observable<Plan> {
    return this.http.put<Plan>(`${this.url}/${id}`, datos);
  }
  /** DELETE /api/planes/{id} — elimina un plan. */
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

/** Operaciones sobre suscripciones (un lector contratando un plan) y sus pagos. Endpoint: /api/suscripciones */
@Injectable({ providedIn: 'root' })
export class SuscripcionService {
  /** Cliente HTTP inyectado. */
  private readonly http = inject(HttpClient);
  /** URL base del recurso suscripciones. */
  private readonly url = `${API_URL}/suscripciones`;

  /**
   * POST /api/suscripciones — suscribe un lector a un plan y registra el primer pago.
   * @param lectorId lector que se suscribe.
   * @param planId plan elegido.
   * @param meses cantidad de meses que paga por adelantado.
   * @param medioPago forma de pago (efectivo, tarjeta, etc.).
   */
  crear(lectorId: number, planId: number, meses: number, medioPago: MedioPago): Observable<Suscripcion> {
    return this.http.post<Suscripcion>(this.url, { lectorId, planId, meses, medioPago });
  }
  /**
   * POST /api/suscripciones/{id}/pagos — registra un pago que extiende la vigencia de la suscripción.
   * @param meses meses que se agregan a la vigencia.
   */
  pagar(id: number, meses: number, medioPago: MedioPago): Observable<Pago> {
    return this.http.post<Pago>(`${this.url}/${id}/pagos`, { meses, medioPago });
  }
  /** POST /api/suscripciones/{id}/cancelar — cancela la suscripción. */
  cancelar(id: number): Observable<Suscripcion> {
    return this.http.post<Suscripcion>(`${this.url}/${id}/cancelar`, {});
  }
}

/**
 * Valores posibles del filtro de la lista de préstamos.
 * '' = todos; ACTIVO = no devueltos (incluye los vencidos); VENCIDO = no devueltos y pasados de fecha; DEVUELTO = ya devueltos.
 */
export type FiltroPrestamo = '' | 'ACTIVO' | 'VENCIDO' | 'DEVUELTO';

/** Operaciones sobre préstamos (un lector se lleva un ejemplar). Endpoint: /api/prestamos */
@Injectable({ providedIn: 'root' })
export class PrestamoService {
  /** Cliente HTTP inyectado. */
  private readonly http = inject(HttpClient);
  /** URL base del recurso préstamos. */
  private readonly url = `${API_URL}/prestamos`;

  /**
   * GET /api/prestamos[?filtro=...] — lista préstamos.
   * @param filtro ver {@link FiltroPrestamo}; vacío = todos.
   */
  listar(filtro: FiltroPrestamo = ''): Observable<Prestamo[]> {
    const params = filtro ? new HttpParams().set('filtro', filtro) : undefined;
    return this.http.get<Prestamo[]>(this.url, { params });
  }
  /**
   * POST /api/prestamos — registra un préstamo.
   * @param lectorId lector que se lleva el libro (debe tener suscripción vigente).
   * @param ejemplarCodigo código de la copia física (el que está en la etiqueta del ejemplar).
   */
  registrar(lectorId: number, ejemplarCodigo: string): Observable<Prestamo> {
    return this.http.post<Prestamo>(this.url, { lectorId, ejemplarCodigo });
  }
  /**
   * POST /api/prestamos/{id}/devolucion — registra la devolución del ejemplar.
   * @param volvioDanado true si el ejemplar volvió roto; el backend lo marca como dañado.
   */
  devolver(id: number, volvioDanado: boolean): Observable<Prestamo> {
    return this.http.post<Prestamo>(`${this.url}/${id}/devolucion`, { volvioDanado });
  }
}

/** Operaciones sobre usuarios del sistema (empleados que inician sesión) y sus roles. Endpoint: /api/usuarios */
@Injectable({ providedIn: 'root' })
export class UsuarioService {
  /** Cliente HTTP inyectado. */
  private readonly http = inject(HttpClient);
  /** URL base del recurso usuarios. */
  private readonly url = `${API_URL}/usuarios`;

  /** GET /api/usuarios — lista los usuarios del sistema. */
  listar(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(this.url);
  }
  /** GET /api/usuarios/{id} — trae un usuario por id. */
  obtener(id: number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.url}/${id}`);
  }
  /**
   * POST /api/usuarios — crea un usuario.
   * Se tipa como {@code object} porque el cuerpo incluye la contraseña y los nombres de los roles,
   * que no forman parte del modelo {@link Usuario} que devuelve la API.
   */
  crear(datos: object): Observable<Usuario> {
    return this.http.post<Usuario>(this.url, datos);
  }
  /** PUT /api/usuarios/{id} — modifica un usuario (la contraseña es opcional al editar). */
  actualizar(id: number, datos: object): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.url}/${id}`, datos);
  }
  /** DELETE /api/usuarios/{id} — elimina un usuario. */
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
  /** GET /api/roles — lista los roles disponibles (para los checkbox del formulario de usuario). */
  roles(): Observable<Rol[]> {
    return this.http.get<Rol[]>(`${API_URL}/roles`);
  }
}

/** Datos del panel de inicio (contadores/resumen). Endpoint: /api/panel */
@Injectable({ providedIn: 'root' })
export class PanelService {
  /** Cliente HTTP inyectado. */
  private readonly http = inject(HttpClient);

  /** GET /api/panel — trae los números resumidos que se muestran en la pantalla principal. */
  resumen(): Observable<Panel> {
    return this.http.get<Panel>(`${API_URL}/panel`);
  }
}
