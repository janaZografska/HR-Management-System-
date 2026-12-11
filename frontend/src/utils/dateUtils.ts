export const parseIsoDate = (
  value: string,
): Date | null => {
  if (!value) {
    return null;
  }

  const date = new Date(
    `${value}T00:00:00`,
  );

  return Number.isNaN(date.getTime())
    ? null
    : date;
};

export const formatDateToIso = (
  date: Date | null,
): string => {
  if (!date) {
    return '';
  }

  const year = date.getFullYear();

  const month = String(
    date.getMonth() + 1,
  ).padStart(2, '0');

  const day = String(
    date.getDate(),
  ).padStart(2, '0');

  return `${year}-${month}-${day}`;
};

export const formatIsoDateForDisplay = (
  value: string | null | undefined,
): string => {
  if (!value) {
    return '—';
  }

  const parts = value.split('-');

  if (parts.length !== 3) {
    return value;
  }

  const [year, month, day] = parts;

  return `${day}.${month}.${year}`;
};

export const calculateCalendarDays = (
  startDate: string,
  endDate: string,
): number | null => {
  if (!startDate || !endDate) {
    return null;
  }

  const start = new Date(
    `${startDate}T00:00:00`,
  );

  const end = new Date(
    `${endDate}T00:00:00`,
  );

  if (
    Number.isNaN(start.getTime()) ||
    Number.isNaN(end.getTime()) ||
    end < start
  ) {
    return null;
  }

  const startUtc = Date.UTC(start.getFullYear(),start.getMonth(),start.getDate());
  const endUtc = Date.UTC(end.getFullYear(),end.getMonth(),end.getDate());
  return Math.round((endUtc-startUtc)/86400000)+1;
};
