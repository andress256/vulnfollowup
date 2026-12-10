import { Pipe, PipeTransform } from '@angular/core';
import { Role, Severity, Status } from './models';

/*
 * El servidor nos manda codigos en ingles como PENDING_REMEDIATION o CRITICAL.
 * Aqui los traducimos a algo que se entienda. El servidor sigue igual,
 * solo cambia lo que se ve en pantalla.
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

// Se usa en el html asi: {{ v.status | label }} y sale el texto en espanol
// Si llega un codigo que no esta en la lista se ensena tal cual
@Pipe({ name: 'label' })
export class LabelPipe implements PipeTransform {
  transform(code: string | null | undefined): string {
    if (!code) return '';
    return LABELS[code as keyof typeof LABELS] ?? code;
  }
}
