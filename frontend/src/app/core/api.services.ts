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

@Injectable({ providedIn: 'root' })
export class LibroService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/libros`;

  listar(q = ''): Observable<Libro[]> {
    const params = q ? new HttpParams().set('q', q) : undefined;
    return this.http.get<Libro[]>(this.url, { params });
  }
  obtener(id: number): Observable<Libro> {
    return this.http.get<Libro>(`${this.url}/${id}`);
  }
  crear(datos: Partial<Libro>): Observable<Libro> {
    return this.http.post<Libro>(this.url, datos);
  }
  actualizar(id: number, datos: Partial<Libro>): Observable<Libro> {
    return this.http.put<Libro>(`${this.url}/${id}`, datos);
  }
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
  ejemplares(id: number): Observable<Ejemplar[]> {
    return this.http.get<Ejemplar[]>(`${this.url}/${id}/ejemplares`);
  }
  registrarEjemplares(id: number, cantidad: number): Observable<Ejemplar[]> {
    return this.http.post<Ejemplar[]>(`${this.url}/${id}/ejemplares`, { cantidad });
  }
}

@Injectable({ providedIn: 'root' })
export class BloqueService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/bloques`;

  listar(): Observable<Bloque[]> {
    return this.http.get<Bloque[]>(this.url);
  }
  obtener(id: number): Observable<Bloque> {
    return this.http.get<Bloque>(`${this.url}/${id}`);
  }
  crear(datos: Partial<Bloque>): Observable<Bloque> {
    return this.http.post<Bloque>(this.url, datos);
  }
  actualizar(id: number, datos: Partial<Bloque>): Observable<Bloque> {
    return this.http.put<Bloque>(`${this.url}/${id}`, datos);
  }
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

@Injectable({ providedIn: 'root' })
export class EjemplarService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/ejemplares`;

  listar(estado?: EstadoEjemplar): Observable<Ejemplar[]> {
    const params = estado ? new HttpParams().set('estado', estado) : undefined;
    return this.http.get<Ejemplar[]>(this.url, { params });
  }
  ubicarPendientes(): Observable<ResultadoUbicacion> {
    return this.http.post<ResultadoUbicacion>(`${this.url}/ubicar-pendientes`, {});
  }
  marcarDanado(id: number): Observable<Ejemplar> {
    return this.http.post<Ejemplar>(`${this.url}/${id}/danado`, {});
  }
  retirar(id: number): Observable<Ejemplar> {
    return this.http.post<Ejemplar>(`${this.url}/${id}/retirar`, {});
  }
}

@Injectable({ providedIn: 'root' })
export class LectorService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/lectores`;

  listar(q = ''): Observable<Lector[]> {
    const params = q ? new HttpParams().set('q', q) : undefined;
    return this.http.get<Lector[]>(this.url, { params });
  }
  obtener(id: number): Observable<Lector> {
    return this.http.get<Lector>(`${this.url}/${id}`);
  }
  crear(datos: Partial<Lector>): Observable<Lector> {
    return this.http.post<Lector>(this.url, datos);
  }
  actualizar(id: number, datos: Partial<Lector>): Observable<Lector> {
    return this.http.put<Lector>(`${this.url}/${id}`, datos);
  }
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
  suscripciones(id: number): Observable<Suscripcion[]> {
    return this.http.get<Suscripcion[]>(`${this.url}/${id}/suscripciones`);
  }
  prestamos(id: number): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>(`${this.url}/${id}/prestamos`);
  }
}

@Injectable({ providedIn: 'root' })
export class PlanService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/planes`;

  listar(soloActivos = false): Observable<Plan[]> {
    return this.http.get<Plan[]>(this.url, { params: new HttpParams().set('soloActivos', soloActivos) });
  }
  obtener(id: number): Observable<Plan> {
    return this.http.get<Plan>(`${this.url}/${id}`);
  }
  crear(datos: Partial<Plan>): Observable<Plan> {
    return this.http.post<Plan>(this.url, datos);
  }
  actualizar(id: number, datos: Partial<Plan>): Observable<Plan> {
    return this.http.put<Plan>(`${this.url}/${id}`, datos);
  }
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

@Injectable({ providedIn: 'root' })
export class SuscripcionService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/suscripciones`;

  crear(lectorId: number, planId: number, meses: number, medioPago: MedioPago): Observable<Suscripcion> {
    return this.http.post<Suscripcion>(this.url, { lectorId, planId, meses, medioPago });
  }
  pagar(id: number, meses: number, medioPago: MedioPago): Observable<Pago> {
    return this.http.post<Pago>(`${this.url}/${id}/pagos`, { meses, medioPago });
  }
  cancelar(id: number): Observable<Suscripcion> {
    return this.http.post<Suscripcion>(`${this.url}/${id}/cancelar`, {});
  }
}

export type FiltroPrestamo = '' | 'ACTIVO' | 'VENCIDO' | 'DEVUELTO';

@Injectable({ providedIn: 'root' })
export class PrestamoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/prestamos`;

  listar(filtro: FiltroPrestamo = ''): Observable<Prestamo[]> {
    const params = filtro ? new HttpParams().set('filtro', filtro) : undefined;
    return this.http.get<Prestamo[]>(this.url, { params });
  }
  registrar(lectorId: number, ejemplarCodigo: string): Observable<Prestamo> {
    return this.http.post<Prestamo>(this.url, { lectorId, ejemplarCodigo });
  }
  devolver(id: number, volvioDanado: boolean): Observable<Prestamo> {
    return this.http.post<Prestamo>(`${this.url}/${id}/devolucion`, { volvioDanado });
  }
}

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/usuarios`;

  listar(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(this.url);
  }
  obtener(id: number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.url}/${id}`);
  }
  crear(datos: object): Observable<Usuario> {
    return this.http.post<Usuario>(this.url, datos);
  }
  actualizar(id: number, datos: object): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.url}/${id}`, datos);
  }
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
  roles(): Observable<Rol[]> {
    return this.http.get<Rol[]>(`${API_URL}/roles`);
  }
}

@Injectable({ providedIn: 'root' })
export class PanelService {
  private readonly http = inject(HttpClient);

  resumen(): Observable<Panel> {
    return this.http.get<Panel>(`${API_URL}/panel`);
  }
}
