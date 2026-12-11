import api from '@/api/axios';
import type { EmployeeListDto, PaginatedResponse, EmployeeStatusFilter } from '@/types/employee';

interface GetEmployeesParams {
  query?: string;
  status?: EmployeeStatusFilter;
  page?: number;
  size?: number;
}
import type { 
  CreateEmployeeRequest,
  EmployeeDetails,
  UpdateEmployeeRequest,
} from '@/types/employee';

export const getEmployees = async (
  { query, status, page = 0, size = 10 }: GetEmployeesParams,
  signal?: AbortSignal,
): Promise<PaginatedResponse<EmployeeListDto>> => {
  const response = await api.get('/core/employee/search', {
    params: {
      query: query || undefined,
      status: status === 'ALL' ? undefined : status,
      page,
      size,
    },
    signal,
  });
  return response.data
}

export const getAllEmployees = async (): Promise<EmployeeListDto[]> => {
  const response = await api.get<EmployeeListDto[]>('/core/employee')
  return response.data
}

export const getEmployeeById = async (
  id: string,
): Promise<EmployeeDetails> => {
  const response = await api.get<EmployeeDetails>(
    `/core/employee/${id}`,
  )

  return response.data
}

export const createEmployee = async (
  employee: CreateEmployeeRequest,
) => {
  const response = await api.post(
    '/core/employee',
    employee,
  );

  return response.data;
};
export const updateEmployee = async (
  id: string,
  employee: UpdateEmployeeRequest,
) => {
  const response = await api.put(
    `/core/employee/${id}`,
    employee,
  )

  return response.data
}

export const deleteEmployee = async (
  id: string,
) => {
  await api.delete(`/core/employee/${id}`)
}