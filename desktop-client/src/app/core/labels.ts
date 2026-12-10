import { Pipe, PipeTransform } from '@angular/core';
import { Role, Severity, Status } from './models';

/**
 * Readable Spanish text for the codes the API sends (severity, status and role).
 * The API keeps sending the codes; only the screen shows these texts.
 */
export const LABELS: Record<Severity | Status | Role, string> = {
  NONE: 'Ninguna',
  LOW: 'Baja',
  MEDIUM: 'Media',
  HIGH: 'Alta',
  CRITICAL: 'Crítica',
  OPEN: 'Abierta',
  PENDING_REMEDIATION: 'Pendiente de remediación',
  RESOLVED: 'Resuelta',
  CLOSED: 'Cerrada',
  ADMIN: 'Administrador',
  ANALYST: 'Analista',
  VIEWER: 'Lector',
};

/** Usage in a template: {{ v.status | label }} */
@Pipe({ name: 'label' })
export class LabelPipe implements PipeTransform {
  transform(code: string | null | undefined): string {
    if (!code) return '';
    return LABELS[code as keyof typeof LABELS] ?? code;
  }
}
