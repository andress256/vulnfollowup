import { Component, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { VulnerabilityService } from '../core/vulnerability.service';
import { ImportJob } from '../core/models';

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

  protected onFile(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0];
    this.job.set(null);
    this.error.set('');
    if (!file) return;
    this.fileName.set(file.name);
    file.text().then(text => (this.content = text));
  }

  protected start(): void {
    if (!this.content) {
      this.error.set('Choose a JSON file first.');
      return;
    }
    this.running.set(true);
    this.error.set('');
    this.service.startImport(this.content).subscribe({
      next: res => this.poll(res.jobId),
      error: (err: HttpErrorResponse) => {
        this.running.set(false);
        this.error.set(err.status === 403 ? 'Only ADMIN can import.' : 'The file could not be sent (is it valid JSON?).');
      },
    });
  }

  // The import runs in the background on the server: ask for its state until it ends.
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
        this.error.set('Could not read the import state.');
      },
    });
  }
}
