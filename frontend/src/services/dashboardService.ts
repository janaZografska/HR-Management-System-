import api from '@/api/axios'
import type {
  DashboardData,
  DashboardRequestItem,
  DashboardRequestStatus,
} from '@/types/dashboard'
import type { PaginatedResponse } from '@/types/employee'

type AbsenceType =
  | 'VACATION'
  | 'MATERNITY_LEAVE'
  | 'PATERNITY_LEAVE'
  | 'SICK_LEAVE'
  | 'MEDICAL_LEAVE'
  | 'OTHER'
  | 'UNKNOWN'

interface EmployeeSearchResponse {
  totalElements: number
}

interface VacationPlanResponse {
  absenceId: string
  employeeId: string
  employeeName: string
  employeeNumber: number
}

interface AbsenceRequestResponse {
  id: string
  decisionDate: string
  fromDate: string
  toDate: string
  daysUsed: number
  type: AbsenceType
  absenceRequestStatus: DashboardRequestStatus
  absenceId: string
}

type RawAbsenceRequestResponse = Omit<
  AbsenceRequestResponse,
  'type' | 'absenceRequestStatus'
> & {
  type: unknown
  absenceRequestStatus: unknown
}
interface RawAbsenceRecordResponse {
  id: string
  type: unknown
  startDate: string
  endDate: string | null
}
const parseAbsenceType = (value: unknown): AbsenceType => {
  switch (value) {
    case 'VACATION':
    case 'MATERNITY_LEAVE':
    case 'PATERNITY_LEAVE':
    case 'SICK_LEAVE':
    case 'MEDICAL_LEAVE':
    case 'OTHER':
      return value

    default:
      console.warn('Unknown dashboard absence type:', value)
      return 'UNKNOWN'
  }
}

const parseRequestStatus = (
  value: unknown,
): DashboardRequestStatus => {
  switch (value) {
    case 'PENDING':
    case 'APPROVED':
    case 'DENIED':
    case 'CANCELLED':
      return value

    default:
      console.warn('Unknown dashboard request status:', value)
      return 'UNKNOWN'
  }
}

const parseDate = (value: string) => {
  return new Date(`${value}T00:00:00`)
}

const overlapsCurrentMonth = (
  fromDate: string,
  toDate: string | null,
) => {
  const now = new Date()

  const monthStart = new Date(
    now.getFullYear(),
    now.getMonth(),
    1,
  )

  const nextMonthStart = new Date(
    now.getFullYear(),
    now.getMonth() + 1,
    1,
  )

  const start = parseDate(fromDate)
  const end = toDate === null ? null : parseDate(toDate)

  return (
    start < nextMonthStart &&
    (end === null || end >= monthStart)
  )
}

const createRequestItem = (
  request: AbsenceRequestResponse,
  plansById: Map<string, VacationPlanResponse>,
): DashboardRequestItem | null => {
  const plan = plansById.get(request.absenceId)

  if (!plan) {
  console.warn(
    'Dashboard request omitted: vacation plan not found.',
    {
      requestId: request.id,
      absenceId: request.absenceId,
    },
  )

  return null
}

  return {
    id: request.id,
    employeeName: plan.employeeName,
    employeeNumber: plan.employeeNumber,
    fromDate: request.fromDate,
    toDate: request.toDate,
    days: request.daysUsed,
    status: request.absenceRequestStatus,
  }
}

const isRequestItem = (
  item: DashboardRequestItem | null,
): item is DashboardRequestItem => {
  return item !== null
}

const getAllVacationPlans = async (): Promise<
  VacationPlanResponse[]
> => {
  const plans: VacationPlanResponse[] = []
  let page = 0
  let totalPages = 0

  do {
    const response = await api.get<
      PaginatedResponse<VacationPlanResponse>
    >('/core/absence/vacation-plans', {
      params: {
        page,
        size: 100,
      },
    })

    plans.push(...response.data.content)
    totalPages = response.data.totalPages
    page += 1
  } while (page < totalPages)

  return plans
}

const getAllAbsenceRecords = async (): Promise<
  RawAbsenceRecordResponse[]
> => {
  const records: RawAbsenceRecordResponse[] = []
  const year = new Date().getFullYear()
  let page = 0
  let totalPages = 0

  do {
    const response = await api.get<
      PaginatedResponse<RawAbsenceRecordResponse>
    >('/core/absence-request/records', {
      params: {
        year,
        page,
        size: 100,
      },
    })

    records.push(...response.data.content)
    totalPages = response.data.totalPages
    page += 1
  } while (page < totalPages)

  return records
}

export const getDashboardData = async (): Promise<DashboardData> => {
  const [
    totalEmployeesResponse,
    activeEmployeesResponse,
    vacationPlans,
    absenceRequestsResponse,
    rawAbsenceRecords,
  ] = await Promise.all([
    api.get<EmployeeSearchResponse>('/core/employee/search', {
      params: {
        page: 0,
        size: 1,
      },
    }),

    api.get<EmployeeSearchResponse>('/core/employee/search', {
      params: {
        status: 'ACTIVE',
        page: 0,
        size: 1,
      },
    }),

    getAllVacationPlans(),

    api.get<RawAbsenceRequestResponse[]>(
      '/core/absence-request',
    ),

    getAllAbsenceRecords(),
  ])

  const absenceRecords = rawAbsenceRecords.map(record => ({
    ...record,
    type: parseAbsenceType(record.type),
  }))

  const absenceRequests: AbsenceRequestResponse[] =
  absenceRequestsResponse.data.map(request => ({
    ...request,
    type: parseAbsenceType(request.type),
    absenceRequestStatus: parseRequestStatus(
      request.absenceRequestStatus,
    ),
  }))

  const plansById = new Map(
    vacationPlans.map(plan => [plan.absenceId, plan]),
  )

  const approvedRequests = absenceRequests.filter(
    request => request.absenceRequestStatus === 'APPROVED',
  )

  const today = new Date()
  today.setHours(0, 0, 0, 0)

  const nextThirtyDays = new Date(today)
  nextThirtyDays.setDate(nextThirtyDays.getDate() + 30)

  const upcomingVacationRequests = approvedRequests
    .filter(request => {
      if (request.type !== 'VACATION') {
        return false
      }

      const fromDate = parseDate(request.fromDate)

      return fromDate >= today && fromDate <= nextThirtyDays
    })
    .sort(
      (first, second) =>
        parseDate(first.fromDate).getTime() -
        parseDate(second.fromDate).getTime(),
    )

  const recentVacationRequests = absenceRequests
    .filter(request => request.type === 'VACATION')
    .sort(
      (first, second) =>
        parseDate(second.decisionDate).getTime() -
        parseDate(first.decisionDate).getTime(),
    )

  const currentMonthAbsences = absenceRecords.filter(
    record =>
      record.type !== 'VACATION' &&
      overlapsCurrentMonth(
        record.startDate,
        record.endDate,
      ),
  )

  const sickLeaveCount = currentMonthAbsences.filter(
    request => request.type === 'SICK_LEAVE',
  ).length

  const medicalLeaveCount = currentMonthAbsences.filter(
    request => request.type === 'MEDICAL_LEAVE',
  ).length

  const parentalLeaveCount = currentMonthAbsences.filter(
    request =>
      request.type === 'MATERNITY_LEAVE' ||
      request.type === 'PATERNITY_LEAVE',
  ).length

  const otherLeaveCount =
  currentMonthAbsences.length -
  sickLeaveCount -
  medicalLeaveCount -
  parentalLeaveCount

  return {
    stats: {
      totalEmployees:
        totalEmployeesResponse.data.totalElements,

      activeEmployees:
        activeEmployeesResponse.data.totalElements,

      absencesThisMonth:
        currentMonthAbsences.length,

      upcomingVacations:
        upcomingVacationRequests.length,
    },

    upcomingVacations: upcomingVacationRequests
      .map(request =>
        createRequestItem(request, plansById),
      )
      .filter(isRequestItem)
      .slice(0, 3),

    recentVacationRequests: recentVacationRequests
      .map(request =>
        createRequestItem(request, plansById),
      )
      .filter(isRequestItem)
      .slice(0, 3),

    absenceOverview: {
      total: currentMonthAbsences.length,
      categories: [
        {
          label: 'Sick leave',
          value: sickLeaveCount,
          color: '#2CA6A4',
        },
        {
          label: 'Parental leave',
          value: parentalLeaveCount,
          color: '#5B9DEF',
        },
        {
          label: 'Medical leave',
          value: medicalLeaveCount,
          color: '#F4AC32',
        },
        {
          label: 'Other / unknown',
          value: otherLeaveCount,
          color: '#64748B',
        },
      ],
    },
  }
}