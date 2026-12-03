import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'dashboard',
  },
  {
    path: 'dashboard',
    loadChildren: () => import('./features/dashboard/dashboard.routes').then((m) => m.DASHBOARD_ROUTES),
  },
  {
    path: 'naves-nodriza',
    loadChildren: () =>
      import('./features/naves-nodriza/naves-nodriza.routes').then((m) => m.NAVES_NODRIZA_ROUTES),
  },
  {
    path: 'aeronaves',
    loadChildren: () => import('./features/aeronaves/aeronaves.routes').then((m) => m.AERONAVES_ROUTES),
  },
  {
    path: 'pasajeros',
    loadChildren: () => import('./features/pasajeros/pasajeros.routes').then((m) => m.PASAJEROS_ROUTES),
  },
  {
    path: 'revisiones',
    loadChildren: () =>
      import('./features/revisiones/revisiones.routes').then((m) => m.REVISIONES_ROUTES),
  },
  {
    path: '**',
    redirectTo: 'dashboard',
  },
];
