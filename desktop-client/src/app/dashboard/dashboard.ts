import { Component, inject, signal } from '@angular/core';
import { KeyValuePipe } from '@angular/common';
import { VulnerabilityService } from '../core/vulnerability.service';
import { Summary } from '../core/models';
import { LabelPipe } from '../core/labels';

@Component({
  selector: 'app-dashboard',
  imports: [KeyValuePipe, LabelPipe],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class Dashboard {
  private readonly service = inject(VulnerabilityService);
  protected readonly summary = signal<Summary | null>(null);
  protected readonly error = signal('');

  constructor() {
    this.service.summary().subscribe({
      next: s => this.summary.set(s),
      error: () => this.error.set('Could not load the summary.'),
    });
  }

  protected noSort = (): number => 0; // keep the order sent by the API

  protected width(value: number): string {
    const total = this.summary()?.total || 1;
    return `${Math.round((value / total) * 100)}%`;
  }
}
