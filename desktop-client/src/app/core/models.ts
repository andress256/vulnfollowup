export type Role = 'ADMIN' | 'ANALYST' | 'VIEWER';
export type Severity = 'NONE' | 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export type Status = 'OPEN' | 'PENDING_REMEDIATION' | 'RESOLVED' | 'CLOSED';

export interface LoginResponse {
  token: string;
  username: string;
  role: Role;
}

export interface Asset {
  id: number;
  name: string;
}

export interface Vulnerability {
  id: number;
  identifier: string;
  title: string;
  description: string;
  reportedAt: string;
  cvssVersion: string;
  cvssVector: string;
  cvssScore: number;
  severity: Severity;
  status: Status;
  responsible: string;
  assets: Asset[];
}

export interface Summary {
  total: number;
  bySeverity: Record<Severity, number>;
  byStatus: Record<Status, number>;
}

export interface ImportReport {
  total: number;
  imported: number;
  rolledBack: boolean;
  errors: string[];
}

export interface ImportJob {
  id: string;
  state: 'RUNNING' | 'DONE' | 'FAILED';
  report: ImportReport | null;
  error: string | null;
}
