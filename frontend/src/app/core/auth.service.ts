import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { map, Observable, tap } from 'rxjs';
import { API_URL } from './config';
import { LoginResponse, UsuarioSesion } from './modelos';

interface Sesion {
  token: string;
  expiraEn: string;
  usuario: UsuarioSesion;
}

const CLAVE = 'biblioteca.sesion';

/**
 * Maneja la sesión: hace el login, guarda el token JWT en localStorage
 * y expone el usuario actual y sus roles como signals.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly sesion = signal<Sesion | null>(this.leerSesionGuardada());

  readonly usuario = computed(() => this.sesion()?.usuario ?? null);
  readonly autenticado = computed(() => this.sesion() !== null);

  login(nombreUsuario: string, contrasena: string): Observable<void> {
    return this.http.post<LoginResponse>(`${API_URL}/auth/login`, { nombreUsuario, contrasena }).pipe(
      tap((resp) => {
        const sesion: Sesion = { token: resp.token, expiraEn: resp.expiraEn, usuario: resp.usuario };
        localStorage.setItem(CLAVE, JSON.stringify(sesion));
        this.sesion.set(sesion);
      }),
      map(() => undefined),
    );
  }

  /** Cierra la sesión. Si {@code expirada} es true, avisa en la pantalla de login. */
  logout(expirada = false): void {
    localStorage.removeItem(CLAVE);
    this.sesion.set(null);
    this.router.navigate(['/login'], expirada ? { queryParams: { expirada: 1 } } : {});
  }

  token(): string | null {
    return this.sesion()?.token ?? null;
  }

  /** ¿El usuario tiene alguno de los roles indicados? */
  tieneRol(...roles: string[]): boolean {
    const propios = this.usuario()?.roles ?? [];
    return roles.some((r) => propios.includes(r));
  }

  /** Recupera la sesión guardada si el token todavía no venció. */
  private leerSesionGuardada(): Sesion | null {
    try {
      const texto = localStorage.getItem(CLAVE);
      if (!texto) return null;
      const sesion = JSON.parse(texto) as Sesion;
      if (new Date(sesion.expiraEn).getTime() <= Date.now()) {
        localStorage.removeItem(CLAVE);
        return null;
      }
      return sesion;
    } catch {
      return null;
    }
  }
}
