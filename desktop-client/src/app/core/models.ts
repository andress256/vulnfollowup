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