import {
  EmployeeStatusEnum,
  EmployeeContactTypeEnum,
  EmployeeDegreeEnum,
  EmployeeAddressStatusEnum,
} from '@/types/employee'

import type {
  CreateEmployeeRequest,
  EmployeeFormData,
  EmployeeDetails,
  UpdateEmployeeRequest,
} from '@/types/employee'

export const formatDate = (
  date: Date | null,
): string | null => {
  if (!date) {
    return null
  }

  const year = date.getFullYear()
  const month = String(
    date.getMonth() + 1,
  ).padStart(2, '0')

  const day = String(
    date.getDate(),
  ).padStart(2, '0')

  return `${year}-${month}-${day}`
}

export const mapPriorExperience = (
  years: number | null,
  months: number | null,
): string | null => {
  const y = years ?? 0
  const m = months ?? 0

  if (y === 0 && m === 0) {
    return null
  }

  if (m === 0) {
    return `P${y}Y`
  }

  if (y === 0) {
    return `P${m}M`
  }

  return `P${y}Y${m}M`
}

export const parsePriorExperience = (
  period: string | null,
) => {
  if (!period) {
    return {
      years: 0,
      months: 0,
    }
  }

  const yearsMatch = period.match(/(\d+)Y/)
  const monthsMatch = period.match(/(\d+)M/)

  return {
    years: yearsMatch
      ? Number(yearsMatch[1])
      : 0,

    months: monthsMatch
      ? Number(monthsMatch[1])
      : 0,
  }
}

const getDegree = (
  form: EmployeeFormData,
): EmployeeDegreeEnum => {
  if (form.hasPhdDegree) {
    return EmployeeDegreeEnum.PHD
  }

  if (form.hasMasterDegree) {
    return EmployeeDegreeEnum.MASTERS
  }

  if (form.hasBachelorDegree) {
    return EmployeeDegreeEnum.BACHELORS
  }

  return EmployeeDegreeEnum.NONE
}

export const createEmptyEmployeeForm =
  (): EmployeeFormData => ({
    firstName: '',
    lastName: '',
    personalId: '',

    gender: null,
    nationality: '',
    userId: null,

    corporateEmail: '',
    corporatePhone: '',
    privateEmail: '',
    privatePhone: '',

    postalCode: '',
    municipality: '',
    street: '',

    bankAccount: '',

    dateOfBirth: '',
    employeeType: null,
    startDate: null,
    endDate: null,

    identificationNumber: '',
    priorExperienceYears: 0,
    priorExperienceMonths: 0,
    position: null,

    hasBachelorDegree: false,
    hasMasterDegree: false,
    hasPhdDegree: false,

    internalNote: '',
    status: EmployeeStatusEnum.ACTIVE,
  })

const getEmployeeContacts = (
  employee: EmployeeDetails,
) => {
  const personalContact =
    employee.employeeContacts.find(
      contact =>
        contact.contactType ===
        EmployeeContactTypeEnum.PERSONAL,
    )

  const corporateContact =
    employee.employeeContacts.find(
      contact =>
        contact.contactType ===
        EmployeeContactTypeEnum.CORPORATE,
    )

  return {
    personalContact,
    corporateContact,
  }
}

export const mapEmployeeToForm = (
  employee: EmployeeDetails,
): EmployeeFormData => {
  const {
    personalContact,
    corporateContact,
  } = getEmployeeContacts(employee)

  const priorExperience =
    parsePriorExperience(
      employee.employeeInfo.priorExperience,
    )

  return {
    firstName: employee.firstName,
    lastName: employee.lastName,
    personalId: employee.personalId,

    gender: employee.gender,
    nationality: employee.nationality,
    userId: employee.userId,

    corporateEmail:
      corporateContact?.email ?? '',

    corporatePhone:
      corporateContact?.phoneNumber ?? '',

    privateEmail:
      personalContact?.email ?? '',

    privatePhone:
      personalContact?.phoneNumber ?? '',

    postalCode:
      employee.employeeAddress.postalCode,

    municipality:
      employee.employeeAddress.municipality,

    street:
      employee.employeeAddress.street,

    bankAccount:
      String(
        employee.employeeFinance.bankAccount,
      ),

    dateOfBirth: employee.employeeInfo.dateOfBirth,

    employeeType:
      employee.employeeInfo.employeeType,

    startDate:
      employee.employeeInfo.startDate
        ? new Date(
            employee.employeeInfo.startDate,
          )
        : null,

    endDate:
      employee.employeeInfo.endDate
        ? new Date(
            employee.employeeInfo.endDate,
          )
        : null,

    identificationNumber:
      employee.employeeInfo.identificationNumber,

    priorExperienceYears:
      priorExperience.years,

    priorExperienceMonths:
      priorExperience.months,

    position:
      employee.employeeInfo.position,

    hasBachelorDegree: employee.employeeInfo.bachelorCompleted,
    hasMasterDegree: employee.employeeInfo.masterCompleted,
    hasPhdDegree: employee.employeeInfo.phdCompleted,

    internalNote:
      employee.employeeReport?.internalNote ?? '',

    status: employee.status,
  }
}

export const mapFormToCreateRequest = (
  form: EmployeeFormData,
): CreateEmployeeRequest | null => {
  const startDate = formatDate(
    form.startDate,
  )

  const endDate = formatDate(
    form.endDate,
  )

  if (
    !form.gender
    || !form.employeeType
    || !form.position
    || !startDate
  ) {
    return null
  }

  return {
    firstName: form.firstName,
    lastName: form.lastName,
    personalId: form.personalId,

    gender: form.gender,
    nationality: form.nationality,
    userId: form.userId,

    employeeContacts: [
      {
        email: form.privateEmail,
        phoneNumber: form.privatePhone,
        contactType:
          EmployeeContactTypeEnum.PERSONAL,
      },
      {
        email: form.corporateEmail,
        phoneNumber: form.corporatePhone,
        contactType:
          EmployeeContactTypeEnum.CORPORATE,
      },
    ],

    postalCode: form.postalCode,
    municipality: form.municipality,
    street: form.street,

    bankAccount: Number(
      form.bankAccount,
    ),

    dateOfBirth: form.dateOfBirth,

    employeeType: form.employeeType,
    bachelorCompleted: form.hasBachelorDegree,
    masterCompleted: form.hasMasterDegree,
    phdCompleted: form.hasPhdDegree,
    degree: getDegree(form),

    startDate,
    endDate,

    identificationNumber:
      form.identificationNumber,

    priorExperience:
      mapPriorExperience(
        form.priorExperienceYears,
        form.priorExperienceMonths,
      ),

    position: form.position,

    internalNote: form.internalNote,
  }
}

export const mapFormToUpdateRequest = (
  form: EmployeeFormData,
  employee: EmployeeDetails,
): UpdateEmployeeRequest | null => {
  const startDate = formatDate(
    form.startDate,
  )

  const endDate = formatDate(
    form.endDate,
  )

  if (
    !form.gender
    || !form.employeeType
    || !form.position
    || !startDate
  ) {
    return null
  }

  const {
    personalContact,
    corporateContact,
  } = getEmployeeContacts(employee)

  if (
    !personalContact
    || !corporateContact
  ) {
    return null
  }

  return {
    firstName: form.firstName,
    lastName: form.lastName,
    personalId: form.personalId,

    gender: form.gender,
    nationality: form.nationality,
    userId: form.userId,

    status: form.status,

    employeeContacts: [
      {
        uuid: personalContact.id,
        email: form.privateEmail,
        phoneNumber: form.privatePhone,
        contactType:
          EmployeeContactTypeEnum.PERSONAL,
        contactStatus:
          personalContact.contactStatus,
      },
      {
        uuid: corporateContact.id,
        email: form.corporateEmail,
        phoneNumber: form.corporatePhone,
        contactType:
          EmployeeContactTypeEnum.CORPORATE,
        contactStatus:
          corporateContact.contactStatus,
      },
    ],

    employeeFinance: {
      bankAccount: Number(
        form.bankAccount,
      ),
      bankStatus:
        employee.employeeFinance.bankStatus,
    },

    employeeAddress: {
      postalCode: form.postalCode,
      municipality: form.municipality,
      street: form.street,
      status:
        employee.employeeAddress.status ?? EmployeeAddressStatusEnum.ACTIVE,
    },

    employeeInfo: {
      dateOfBirth: form.dateOfBirth,
      employeeType: form.employeeType,
      bachelorCompleted: form.hasBachelorDegree,
    masterCompleted: form.hasMasterDegree,
    phdCompleted: form.hasPhdDegree,
    degree: getDegree(form),
      startDate,
      endDate,

      identificationNumber:
        form.identificationNumber,

      priorExperience:
        mapPriorExperience(
          form.priorExperienceYears,
          form.priorExperienceMonths,
        ) ?? 'P0Y',

      position: form.position,

      infoStatus: employee.employeeInfo.infoStatus,
    },

    employeeReportDto: {
      internalNote: form.internalNote,
      reportStatus: employee.employeeReport.reportStatus,
    },
  }
}