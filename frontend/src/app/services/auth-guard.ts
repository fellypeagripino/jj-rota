import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

// Só deixa abrir as telas do sistema quem fez login
export const authGuard: CanActivateFn = () => {
  const router = inject(Router);
  return localStorage.getItem('jjrota-token') ? true : router.createUrlTree(['/login']);
};

