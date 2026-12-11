export type AbsenceType =
  | 'VACATION'
  | 'SICK_LEAVE'
  | 'MEDICAL_LEAVE'
  | 'MATERNITY_LEAVE'
  | 'PATERNITY_LEAVE'
  | 'OTHER';

export type AbsenceStatus =
  | 'ONGOING'
  | 'CLOSED';

export interface AbsenceFormModel {
  employeeId: string | null;
  type: AbsenceType | null;
  startDate: string;
  endDate: string;
  ongoing: boolean;
  reintegrationPlan: string;
}

export interface AbsenceRecord {
  id: string
  employeeId: string
  employeeName: string
  employeeNumber: number
  type: AbsenceType
  startDate: string
  endDate: string | null
  days: number | null
  status: AbsenceStatus
}

export interface AbsenceTypeOption {
  code: AbsenceType;
  description: string;
}

export interface EmployeeOption {
  value: string;
  label: string;
}