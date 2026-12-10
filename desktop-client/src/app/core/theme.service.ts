import { Injectable, signal } from '@angular/core';

const KEY = 'theme';

// Modo claro / oscuro. Se guarda en el navegador para que se recuerde al volver
@Injectable({ providedIn: 'root' })
export class ThemeService {
  readonly dark = signal(localStorage.getItem(KEY) === 'dark');

  constructor() {
    this.apply();
  }

  toggle(): void {
    this.dark.update(value => !value);
    localStorage.setItem(KEY, this.dark() ? 'dark' : 'light');
    this.apply();
  }

  // El CSS mira el atributo data-theme de <html> para elegir los colores
  private apply(): void {
    document.documentElement.dataset['theme'] = this.dark() ? 'dark' : 'light';
  }
}
