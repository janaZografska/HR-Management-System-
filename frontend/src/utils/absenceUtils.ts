import { absenceTypes } from '@/constants';

import type {
  AbsenceType,
  AbsenceTypeOption,
} from '@/types/absence';

const absenceTypeIcons: Record<
  AbsenceType,
  string
> = {
  VACATION: 'mdi-beach',
  SICK_LEAVE: 'mdi-thermometer',
  MEDICAL_LEAVE: 'mdi-medical-bag',
  MATERNITY_LEAVE: 'mdi-human-female-girl',
  PATERNITY_LEAVE: 'mdi-human-male-child',
  OTHER: 'mdi-dots-horizontal-circle-outline',
};

export const getAbsenceTypeIcon = (
  type: AbsenceType,
): string => {
  return absenceTypeIcons[type];
};

export const getAbsenceTypeLabel = (
  type: AbsenceType,
): string => {
  return (
    absenceTypes.find(
      absenceType =>
        absenceType.code === type,
    )?.description ??
    type
  );
};

export const getAbsenceTypeOptions =
  (): AbsenceTypeOption[] => {
    return absenceTypes.map(type => ({
      code: type.code as AbsenceType,
      description: type.description,
    }));
  };