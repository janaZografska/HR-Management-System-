import { banks } from '@/constants'

export const requiredRule = (
  value: unknown,
): true | string => {
  if (typeof value === 'string') {
    return value.trim().length > 0
      || 'This field is required.'
  }

  return (
    value !== null
    && value !== undefined
  ) || 'This field is required.'
}

export const emailRule = (
  value: unknown,
): true | string => {
  if (typeof value !== 'string' || !value) {
    return true
  }

  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)
    || 'Invalid email format.'
}

export const internalNoteRule = (
  value: unknown,
): true | string => {
  if (typeof value !== 'string' || !value) {
    return true
  }

  return value.length <= 1000
    || 'Internal note cannot exceed 1000 characters.'
}

export const embgRule = (
  value: unknown,
): true | string => {
  if (typeof value !== 'string' || !value) {
    return true
  }

  if (!/^\d{13}$/.test(value)) {
    return 'Invalid identification number.'
  }

  const regionCode = value.substring(7, 10)

  if (
    regionCode !== '450'
    && regionCode !== '455'
  ) {
    return 'Invalid identification number.'
  }

  return true
}

export const getBankByAccount = (
  account: string,
) => {
  if (account.length < 3) {
    return undefined
  }

  const bankCode = account.substring(0, 3)

  return banks.find(
    bank => String(bank.code) === bankCode,
  )
}

export const bankAccountRule = (
  value: unknown,
): true | string => {
  if (typeof value !== 'string' || !value) {
    return true
  }

  return getBankByAccount(value)
    ? true
    : 'Unknown bank code.'
}