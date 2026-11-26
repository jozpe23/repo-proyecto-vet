import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { entorno } from '../../environments/entorno';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

export const jwtInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  if (!peticion.url.startsWith(entorno.urlApi + '/') || peticion.url.endsWith('/auth/login')) {
    return siguiente(peticion);
  }

  const authService = inject(AuthService);
  const router = inject(Router);
  const token = authService.obtenerToken();

  if (token) {
    const peticionAutorizada = peticion.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`,
      },
    });
    return siguiente(peticionAutorizada).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 401 && authService.obtenerToken() === token) {
          authService.cerrarSesion();
          void router.navigate(['/login']);
        }
        return throwError(() => error);
      }),
    );
  }

  return siguiente(peticion);
};
