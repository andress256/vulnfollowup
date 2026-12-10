import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { LabelPipe } from './core/labels';
import { ThemeService } from './core/theme.service';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive, LabelPipe],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
// Componente principal, el que tiene el menu de arriba y dentro carga las pantallas
export class App {
  protected readonly auth = inject(AuthService);
  protected readonly theme = inject(ThemeService);
  private readonly router = inject(Router);

  // Al cerrar sesion borramos la sesion y volvemos al login
  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
