export enum EmployeeStatusEnum {
  ACTIVE = 'ACTIVE',
  ARCHIVED = 'ARCHIVED',
}

export enum EmployeeGenderEnum {
  MALE = 'MALE',
  FEMALE = 'FEMALE',
  OTHER = 'OTHER',
}

export enum EmployeeTypeEnum {
  FULL_TIME = 'FULL_TIME',
  PART_TIME = 'PART_TIME',
  EXTERNAL = 'EXTERNAL',
  INTERN = 'INTERN',
}

export enum EmployeePositionEnum {
  CEO = 'CEO',
  HR = 'HR',
  FE_DEV = 'FE_DEV',
  BE_DEV = 'BE_DEV',
  QA = 'QA',
}
export enum EmployeeDegreeEnum {
  NONE = 'NONE',
  BACHELORS = 'BACHELORS',
  MASTERS = 'MASTERS',
  PHD = 'PHD',
}

export enum EmployeeContactTypeEnum {
  PERSONAL = 'PERSONAL',
  CORPORATE = 'CORPORATE',
}

export enum EmployeeContactStatusEnum {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
}

export enum BankStatusEnum {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
}

export enum EmployeeInfoStatusEnum {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
}

export enum EmployeeAddressStatusEnum {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
}

export enum EmployeeReportStatusEnum {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
}
export type EmployeeStatusFilter =
  | 'ALL'
  | EmployeeStatusEnum

export interface Employee {
  id: string
  userId: string
  firstName: string
  lastName: string
  personalId: string
  email: string
  department: string
  status: EmployeeStatusEnum
  employeeNumber: number
  gender: EmployeeGenderEnum
  nationality: string
}

export interface EmployeeDetails {
  id: string
  userId: string | null
  firstName: string
  lastName: string
  personalId: string
  status: EmployeeStatusEnum
  employeeNumber: number
  gender: EmployeeGenderEnum
  nationality: string

  employeeContacts: EmployeeContact[]
  employeeAddress: EmployeeAddress
  employeeFinance: EmployeeFinance
  employeeInfo: EmployeeInfo
  employeeReport: EmployeeReport
}

export interface EmployeeContact {
  id: string
  employeeId: string
  email: string
  phoneNumber: string
  contactType: EmployeeContactTypeEnum
  contactStatus: EmployeeContactStatusEnum
}

export interface EmployeeFinance {
  id: string
  employeeId: string
  bankAccount: number
  bankStatus: BankStatusEnum
}
export interface EmployeeAddress {
  id: string
  employeeId: string
  postalCode: string
  street: string
  municipality: string
  status: EmployeeAddressStatusEnum
}

export interface EmployeeInfo {
  dateOfBirth: string
  id: string
  employeeId: string
  employeeType: EmployeeTypeEnum
  startDate: string
  endDate: string | null
  identificationNumber: string
  priorExperience: string | null
  position: EmployeePositionEnum
  infoStatus: EmployeeInfoStatusEnum
  bachelorCompleted: boolean
  masterCompleted: boolean
  phdCompleted: boolean
  degree: EmployeeDegreeEnum
}

export interface EmployeeReport {
  id: string
  employeeId: string
  internalNote: string
  reportStatus: EmployeeReportStatusEnum
}

export interface CreateEmployeeContactRequest {
  email: string
  phoneNumber: string
  contactType: EmployeeContactTypeEnum
}

export interface CreateEmployeeRequest {
  firstName: string
  lastName: string
  personalId: string

  gender: EmployeeGenderEnum
  nationality: string
  userId: string | null

  employeeContacts: CreateEmployeeContactRequest[]

  postalCode: string
  municipality: string
  street: string

  bankAccount: number

  dateOfBirth: string
  employeeType: EmployeeTypeEnum
  startDate: string
  endDate: string | null
  identificationNumber: string
  priorExperience: string | null
  position: EmployeePositionEnum

  internalNote: string
  bachelorCompleted: boolean
  masterCompleted: boolean
  phdCompleted: boolean
  degree: EmployeeDegreeEnum
}

export interface EmployeeFormData {
  firstName: string
  lastName: string
  personalId: string

  gender: EmployeeGenderEnum | null
  nationality: string
  userId: string | null

  corporateEmail: string
  corporatePhone: string
  privateEmail: string
  privatePhone: string

  postalCode: string
  municipality: string
  street: string

  bankAccount: string

  dateOfBirth: string
  employeeType: EmployeeTypeEnum | null
  startDate: Date | null
  endDate: Date | null


  identificationNumber: string

  priorExperienceYears: number | null
  priorExperienceMonths: number | null

  position: EmployeePositionEnum | null

  hasBachelorDegree: boolean
  hasMasterDegree: boolean
  hasPhdDegree: boolean

  internalNote: string
  status: EmployeeStatusEnum
}
export interface UpdateEmployeeContactRequest {
  uuid: string
  email: string
  phoneNumber: string
  contactType: EmployeeContactTypeEnum
  contactStatus: EmployeeContactStatusEnum
}

export interface UpdateEmployeeFinanceRequest {
  bankAccount: number
  bankStatus: BankStatusEnum
}

export interface UpdateEmployeeAddressRequest {
  postalCode: string
  municipality: string
  street: string
  status: EmployeeAddressStatusEnum
}

export interface UpdateEmployeeInfoRequest {
  dateOfBirth: string
  employeeType: EmployeeTypeEnum
  startDate: string
  endDate: string | null
  identificationNumber: string
  priorExperience: string
  position: EmployeePositionEnum
  infoStatus: EmployeeInfoStatusEnum
  bachelorCompleted: boolean
  masterCompleted: boolean
  phdCompleted: boolean
  degree: EmployeeDegreeEnum
}

export interface UpdateEmployeeReportRequest {
  internalNote: string
  reportStatus: EmployeeReportStatusEnum
}

export interface UpdateEmployeeRequest {
  firstName: string
  lastName: string
  personalId: string
  gender: EmployeeGenderEnum
  nationality: string
  userId: string | null
  status: EmployeeStatusEnum

  employeeContacts: UpdateEmployeeContactRequest[]
  employeeFinance: UpdateEmployeeFinanceRequest
  employeeAddress: UpdateEmployeeAddressRequest
  employeeInfo: UpdateEmployeeInfoRequest
  employeeReportDto: UpdateEmployeeReportRequest
}

export interface EmployeeListDto {
    id: string;
    employeeNumber: number;
    firstName: string;
    lastName: string;
    email: string;
    municipality: string;
    status: EmployeeStatusEnum;
}

export interface PaginatedResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  numberOfElements: number;
  empty: boolean;
}