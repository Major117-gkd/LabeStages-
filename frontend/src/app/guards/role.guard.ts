import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

/** Usage in routes: canActivate: [roleGuard('ADMIN')] */
export function roleGuard(...allowedRoles: string[]): CanActivateFn {
  return () => {
    const authService = inject(AuthService);
    const router = inject(Router);

    if (!authService.hasToken()) {
      return router.createUrlTree(['/login']);
    }

    const role = authService.getRole();
    if (allowedRoles.length === 0 || allowedRoles.includes(role)) {
      return true;
    }

    // Redirect to dashboard with access denied
    return router.createUrlTree(['/dashboard']);
  };
}
