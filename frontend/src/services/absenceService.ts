import api from '@/api/axios'
import type { PaginatedResponse } from '@/types/employee'
import type { AbsenceRecord } from '@/types/absence'

interface GetAbsenceRecordsParams {
  search?: string
  year?: number
  type?: string
  page: number
  size: number
}

export const getAbsenceRecords = async (
  params: GetAbsenceRecordsParams,
  signal?: AbortSignal,
): Promise<PaginatedResponse<AbsenceRecord>> => {
  const response = await api.get<PaginatedResponse<AbsenceRecord>>(
    '/core/absence-request/records',
    {
      params,
      signal,
    },
  )

  return response.data
}

export const getCurrentlyAbsentCount = async (): Promise<number> => {
  const response = await api.get<{ count: number }>(
    '/core/absence-request/records/currently-absent/count',
  )

  return response.data.count
}

export interface CreateAbsenceRecordRequest {
  employeeId: string
  type: 'SICK_LEAVE' | 'MEDICAL_LEAVE' | 'MATERNITY_LEAVE' | 'PATERNITY_LEAVE' | 'OTHER'
  fromDate: string
  toDate: string | null
  note: string | null
}

export const createAbsenceRecord = async (
  request: CreateAbsenceRecordRequest,
) => {
  const response = await api.post(
    '/core/absence-request',
    request,
  )

  return response.data
}

export interface AbsenceRequestDetails {
  id: string
  employeeId: string
  type: string
  fromDate: string
  toDate: string | null
  note: string | null
}

export interface UpdateAbsenceRecordRequest {
  fromDate: string
  toDate: string | null
  note: string | null
}

export const getAbsenceRecordById = async (
  id: string,
): Promise<AbsenceRequestDetails> => {
  const response = await api.get<AbsenceRequestDetails>(
    `/core/absence-request/${id}`,
  )

  return response.data
}

export const updateAbsenceRecord = async (
  id: string,
  request: UpdateAbsenceRecordRequest,
) => {
  const response = await api.put(
    `/core/absence-request/${id}`,
    request,
  )

  return response.data
}