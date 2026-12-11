import type { AbsenceRequestStatus } from '@/types/vacation'

export type DashboardRequestStatus =
  | AbsenceRequestStatus
  | 'UNKNOWN'

export interface DashboardStats {
  totalEmployees: number
  activeEmployees: number
  absencesThisMonth: number
  upcomingVacations: number
}

export interface DashboardRequestItem {
  id: string
  employeeName: string
  employeeNumber: number
  fromDate: string
  toDate: string
  days: number
  status: DashboardRequestStatus
}

export interface DashboardAbsenceCategory {
  label: string
  value: number
  color: string
}

export interface DashboardAbsenceOverview {
  total: number
  categories: DashboardAbsenceCategory[]
}

export interface DashboardData {
  stats: DashboardStats
  upcomingVacations: DashboardRequestItem[]
  recentVacationRequests: DashboardRequestItem[]
  absenceOverview: DashboardAbsenceOverview
}