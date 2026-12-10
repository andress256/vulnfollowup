import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly error = signal('');
  protected readonly loading = signal(false);

  // Los dos campos son obligatorios y la contrasena tiene que tener minimo 4 letras
  protected readonly form = this.fb.nonNullable.group({
    username: ['', Validators.required],
    password: ['', [Validators.required, Validators.minLength(4)]],
  });

  // Cuando le das a iniciar sesion
  submit(): void {
    // si falta algo marcamos los campos en rojo y no enviamos nada
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.error.set('');
    this.loading.set(true);
    const { username, password } = this.form.getRawValue();
    this.auth.login(username, password).subscribe({
      next: () => this.router.navigate(['/vulnerabilities']),
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        // 401 quiere decir usuario o contrasena mal, cualquier otra cosa es que no llega al servidor
        this.error.set(
          err.status === 401
            ? 'El usuario o la contraseña no son correctos.'
            : 'No se puede conectar con el servidor. Comprueba que el backend está arrancado en https://localhost:8080 y que has aceptado su certificado.'
        );
      },
    });
  }
}