import api from '@/api/axios'
import type {
  AbsenceRequest,
  CreateAbsenceRequest,
  UpdateVacationRequestPayload,
  VacationBalance,
  VacationPlan,
} from '@/types/vacation'

import type { PaginatedResponse } from '@/types/employee'

interface GetVacationPlansParams {
  page: number
  size: number
  year?: number
  employeeName?: string
  employeeNumber?: string
}

export const getVacationPlans = async (
  params: GetVacationPlansParams,
  signal?: AbortSignal,
): Promise<PaginatedResponse<VacationPlan>> => {
  const response = await api.get<PaginatedResponse<VacationPlan>>(
    '/core/absence/vacation-plans',
    { params, signal },
  )

  return response.data
}

export const getVacationBalance = async (
  employeeId: string,
  year: number,
): Promise<VacationBalance> => {
  const response = await api.get<VacationBalance>(
    `/core/absence/employee/${employeeId}/balance`,
    { params: { year } },
  )
  return response.data
}

export const getAbsenceRequests = async (): Promise<AbsenceRequest[]> => {
  const response = await api.get<AbsenceRequest[]>('/core/absence-request')
  return response.data
}

export const getAbsenceRequestById = async (
  requestId: string,
): Promise<AbsenceRequest> => {
  const response = await api.get<AbsenceRequest>(
    `/core/absence-request/${requestId}`,
  )
  return response.data
}

export const createAbsenceRequest = async (
  request: CreateAbsenceRequest,
): Promise<AbsenceRequest> => {
  const response = await api.post<AbsenceRequest>('/core/absence-request', request)
  return response.data
}

export const approveAbsenceRequest = async (
  requestId: string,
): Promise<AbsenceRequest> => {
  const response = await api.patch<AbsenceRequest>(
    `/core/absence-request/${requestId}/approve`,
  )
  return response.data
}

export const denyAbsenceRequest = async (
  requestId: string,
): Promise<AbsenceRequest> => {
  const response = await api.patch<AbsenceRequest>(
    `/core/absence-request/${requestId}/deny`,
  )
  return response.data
}

export const getVacationRequestsByAbsenceId = async (
  absenceId: string,
): Promise<AbsenceRequest[]> => {
  const response = await api.get<AbsenceRequest[]>(
    `/core/absence-request/vacation/${absenceId}`,
  )
  return response.data
}

export const updateVacationRequest = async (
  requestId: string,
  request: UpdateVacationRequestPayload,
): Promise<AbsenceRequest> => {
  const response = await api.put<AbsenceRequest>(
    `/core/absence-request/${requestId}`,
    request,
  )
  return response.data
}

export const updateAbsenceMaxDays = async (
  absenceId: string,
  maxDays: number,
): Promise<string> => {
  const response = await api.patch<string>(
    `/core/absence/${absenceId}/max-days`, 
    null, 
    {params: { maxDays }},
  )

  return response.data
}