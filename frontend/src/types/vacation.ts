export type AbsenceStatus = 'ACTIVE' | 'INACTIVE'
export type AbsenceRequestStatus = 'PENDING' | 'APPROVED' | 'DENIED' | 'CANCELLED'
export type AbsenceType = 'VACATION' | 'MATERNITY_LEAVE' | 'PATERNITY_LEAVE' | 'SICK_LEAVE' | 'MEDICAL_LEAVE'

export interface VacationPlan {
  absenceId: string
  employeeId: string
  employeeName: string
  employeeNumber: number
  year: number
  manualOverride: boolean
  adjustmentReason: string | null
  baseDays: number | null
  educationBonus: number | null
  experienceBonus: number | null
  maxDays: number
  usedDays: number
  remainingDays: number
  validFrom: string
  validTo: string
  absenceStatus: AbsenceStatus
}

export interface AbsenceBalance {
  absenceId: string
  year: number
  manualOverride: boolean
  adjustmentReason: string | null
  baseDays: number | null
  educationBonus: number | null
  experienceBonus: number | null
  maxDays: number
  usedDays: number
  remainingDays: number
  validFrom: string
  validTo: string
}

export interface VacationBalance {
  employeeId: string
  employeeName: string
  employeeNumber: number
  position: string
  previousYear: AbsenceBalance | null
  currentYear: AbsenceBalance
  totalAvailableDays: number
}

export interface CreateAbsenceRequest {
  fromDate: string
  toDate: string
  type: AbsenceType
  absenceId: string
}

export interface AbsenceRequest {
  id: string
  revisionPending: boolean
  proposedFromDate: string | null
  proposedToDate: string | null
  decisionNumber: string
  decisionDate: string
  fromDate: string
  toDate: string
  daysUsed: number
  type: AbsenceType
  absenceRequestStatus: AbsenceRequestStatus
  daysUsedFromPreviousYear: number
  daysUsedFromCurrentYear: number
  absenceId: string
}

export interface VacationUsageFormData {
  employeeId: string
  decisionDate: string
  fromDate: string
  toDate: string
}

export interface UpdateVacationRequestPayload {
  fromDate: string
  toDate: string
}