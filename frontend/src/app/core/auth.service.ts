import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { map, Observable, tap } from 'rxjs';
import { API_URL } from './config';
import { LoginResponse, UsuarioSesion } from './modelos';

/** Lo que se guarda en localStorage al iniciar sesión. */
interface Sesion {
  /** Token JWT que devuelve el backend; se manda en cada petición en la cabecera Authorization. */
  token: string;
  /** Fecha/hora (ISO) en que vence el token; pasada esa hora la sesión deja de ser válida. */
  expiraEn: string;
  /** Datos básicos del usuario logueado (nombre, roles) para mostrar en pantalla y decidir permisos. */
  usuario: UsuarioSesion;
}

/** Clave bajo la cual se guarda la sesión en localStorage del navegador. */
const CLAVE = 'biblioteca.sesion';

/**
 * Maneja la sesión: hace el login, guarda el token JWT en localStorage
 * y expone el usuario actual y sus roles como signals.
 *
 * Un "signal" es un valor reactivo de Angular: cuando cambia, todo lo que lo lee
 * (plantillas, computed) se actualiza solo.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  /** Cliente HTTP para llamar a /auth/login. */
  private readonly http = inject(HttpClient);
  /** Router para navegar al login al cerrar sesión. */
  private readonly router = inject(Router);

  /**
   * Sesión actual (o null si no hay nadie logueado).
   * Al arrancar la app se inicializa con lo guardado en localStorage, así un F5 no cierra la sesión.
   */
  private readonly sesion = signal<Sesion | null>(this.leerSesionGuardada());

  /** Usuario logueado (o null). Es "computed": se recalcula solo cuando cambia {@link sesion}. */
  readonly usuario = computed(() => this.sesion()?.usuario ?? null);
  /** true si hay una sesión iniciada. Lo usan los guards y el layout. */
  readonly autenticado = computed(() => this.sesion() !== null);

  /**
   * Envía usuario y contraseña a POST /api/auth/login.
   * Si el backend responde OK, guarda la sesión en localStorage y en el signal.
   * Devuelve Observable<void> porque a quien llama solo le importa si salió bien o mal.
   */
  login(nombreUsuario: string, contrasena: string): Observable<void> {
    return this.http.post<LoginResponse>(`${API_URL}/auth/login`, { nombreUsuario, contrasena }).pipe(
      // tap: ejecuta un efecto secundario con la respuesta sin modificarla.
      tap((resp) => {
        const sesion: Sesion = { token: resp.token, expiraEn: resp.expiraEn, usuario: resp.usuario };
        localStorage.setItem(CLAVE, JSON.stringify(sesion)); // persiste entre recargas
        this.sesion.set(sesion); // actualiza la UI
      }),
      // map: transforma la respuesta en "undefined" (el componente no necesita el token).
      map(() => undefined),
    );
  }

  /** Cierra la sesión. Si {@code expirada} es true, avisa en la pantalla de login. */
  logout(expirada = false): void {
    localStorage.removeItem(CLAVE);
    this.sesion.set(null);
    // Si la sesión expiró se agrega ?expirada=1 a la URL para que el login muestre el aviso.
    this.router.navigate(['/login'], expirada ? { queryParams: { expirada: 1 } } : {});
  }

  /** Devuelve el token JWT actual (o null). Lo usa el interceptor para armar la cabecera Authorization. */
  token(): string | null {
    return this.sesion()?.token ?? null;
  }

  /** ¿El usuario tiene alguno de los roles indicados? */
  tieneRol(...roles: string[]): boolean {
    // propios: roles que tiene el usuario logueado ([] si no hay sesión).
    const propios = this.usuario()?.roles ?? [];
    // some: alcanza con que tenga UNO de los roles pedidos.
    return roles.some((r) => propios.includes(r));
  }

  /** Recupera la sesión guardada si el token todavía no venció. */
  private leerSesionGuardada(): Sesion | null {
    try {
      const texto = localStorage.getItem(CLAVE);
      if (!texto) return null; // nunca se logueó o ya cerró sesión
      const sesion = JSON.parse(texto) as Sesion;
      // Si la fecha de expiración ya pasó, se descarta la sesión guardada.
      if (new Date(sesion.expiraEn).getTime() <= Date.now()) {
        localStorage.removeItem(CLAVE);
        return null;
      }
      return sesion;
    } catch {
      // JSON corrupto o localStorage inaccesible: se arranca sin sesión.
      return null;
    }
  }
}
