import {
  EmployeeGenderEnum,
} from '@/types/employee'

import {
  embgRule,
} from '@/utils/employeeValidation'

interface EmbgData {
  dateOfBirth: string
  gender: EmployeeGenderEnum
}

export const deriveDataFromEmbg = (
  embg: string,
): EmbgData | null => {
  if (embgRule(embg) !== true) {
    return null
  }

  const day = embg.substring(0, 2)
  const month = embg.substring(2, 4)
  const yearPart = embg.substring(4, 7)

  const yearNumber = Number(yearPart)

  const fullYear =
    yearNumber <= 100
      ? 2000 + yearNumber
      : 1000 + yearNumber

  const genderCode = Number(
    embg.substring(9, 12),
  )

  const gender =
    genderCode < 500
      ? EmployeeGenderEnum.MALE
      : EmployeeGenderEnum.FEMALE

  return {
    dateOfBirth:
      `${fullYear}-${month}-${day}`,
    gender,
  }
}