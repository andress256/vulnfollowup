import { Component, computed, inject, signal } from '@angular/core';
import { VulnerabilityService } from '../core/vulnerability.service';
import { Severity, Status, Summary } from '../core/models';
import { LabelPipe } from '../core/labels';

/** One bar of a chart: code (for the label and colour), count and share of the total. */
interface Bar {
  key: string;
  value: number;
  percent: number;
}

@Component({
  selector: 'app-dashboard',
  imports: [LabelPipe],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class Dashboard {
  private readonly service = inject(VulnerabilityService);
  protected readonly summary = signal<Summary | null>(null);
  protected readonly error = signal('');

  // Most serious first, and statuses in the order of the remediation process
  private readonly severityOrder: Severity[] = ['CRITICAL', 'HIGH', 'MEDIUM', 'LOW', 'NONE'];
  private readonly statusOrder: Status[] = ['OPEN', 'PENDING_REMEDIATION', 'RESOLVED', 'CLOSED'];

  protected readonly severityBars = computed(() => this.bars(this.severityOrder, this.summary()?.bySeverity));
  protected readonly statusBars = computed(() => this.bars(this.statusOrder, this.summary()?.byStatus));

  // Key figures shown at the top (same data, just highlighted)
  protected readonly serious = computed(() => {
    const s = this.summary();
    return s ? s.bySeverity.CRITICAL + s.bySeverity.HIGH : 0;
  });
  protected readonly unresolved = computed(() => {
    const s = this.summary();
    return s ? s.byStatus.OPEN + s.byStatus.PENDING_REMEDIATION : 0;
  });

  constructor() {
    this.service.summary().subscribe({
      next: s => this.summary.set(s),
      error: () => this.error.set('No se ha podido cargar el resumen.'),
    });
  }

  private bars(order: string[], counts: Record<string, number> | undefined): Bar[] {
    const total = this.summary()?.total || 0;
    return order.map(key => {
      const value = counts?.[key] ?? 0;
      return { key, value, percent: total ? Math.round((value / total) * 100) : 0 };
    });
  }
}
