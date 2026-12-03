import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';
import { ApiErrorResponse } from '../models/sigem.models';

export const apiErrorInterceptor: HttpInterceptorFn = (req, next) => {
  return next(req).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        const body = error.error as Partial<ApiErrorResponse> | null;
        const message =
          body?.message ??
          (error.status === 0
            ? 'No se puede conectar con el servidor SIGEM.'
            : 'Ha ocurrido un error inesperado al procesar la operación.');
        return throwError(() => new Error(message));
      }
      return throwError(() => new Error('Error inesperado en la comunicación.'));
    })
  );
};
