import { Component, computed, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { VulnerabilityService } from '../core/vulnerability.service';
import { ImportJob } from '../core/models';

// Una linea del informe de errores separada en columnas para la tabla
interface ErrorRow {
  position: string;
  identifier: string;
  reason: string;
}

@Component({
  selector: 'app-import',
  templateUrl: './import.html',
  styleUrl: './import.css',
})
export class ImportPage {
  private readonly service = inject(VulnerabilityService);

  protected readonly fileName = signal('');
  protected readonly running = signal(false);
  protected readonly job = signal<ImportJob | null>(null);
  protected readonly error = signal('');
  private content = '';

  // El servidor manda los errores asi: "#3 (VFU-0003): motivo"
  // Los partimos en posicion, identificador y motivo para ensenarlos en la tabla
  protected readonly errorRows = computed<ErrorRow[]>(() =>
    (this.job()?.report?.errors ?? []).map(line => {
      const match = /^#(\d+) \((.*?)\): (.*)$/.exec(line);
      return match
        ? { position: match[1], identifier: match[2], reason: match[3] }
        : { position: '-', identifier: '-', reason: line };
    })
  );

  // Cuando eliges un fichero lo leemos y guardamos su contenido para enviarlo luego
  protected onFile(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0];
    this.job.set(null);
    this.error.set('');
    this.content = '';
    this.fileName.set(file?.name ?? '');
    if (!file) return;
    file.text().then(text => (this.content = text));
  }

  protected start(): void {
    if (!this.content) {
      this.error.set('Primero elige un fichero JSON.');
      return;
    }
    // Antes de mandarlo miramos que sea un JSON bien escrito
    try {
      JSON.parse(this.content);
    } catch {
      this.error.set('El fichero no es un JSON válido. Revisa que lo has exportado bien.');
      return;
    }
    this.running.set(true);
    this.job.set(null);
    this.error.set('');
    this.service.startImport(this.content).subscribe({
      next: res => this.poll(res.jobId),
      error: (err: HttpErrorResponse) => {
        this.running.set(false);
        this.error.set(err.status === 403
          ? 'Solo un administrador puede importar.'
          : 'No se ha podido enviar el fichero. Comprueba que contiene una lista de vulnerabilidades.');
      },
    });
  }

  // La importacion va en segundo plano en el servidor, asi que cada medio segundo
  // le preguntamos como va hasta que termina
  private poll(jobId: string): void {
    this.service.importStatus(jobId).subscribe({
      next: job => {
        this.job.set(job);
        if (job.state === 'RUNNING') {
          setTimeout(() => this.poll(jobId), 500);
        } else {
          this.running.set(false);
        }
      },
      error: () => {
        this.running.set(false);
        this.error.set('No se ha podido consultar el estado de la importación.');
      },
    });
  }
}
