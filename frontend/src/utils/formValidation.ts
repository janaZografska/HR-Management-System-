export const requiredRule = (
  value: unknown,
): true | string => {
  if (typeof value === 'string') {
    return (
      value.trim().length > 0 ||
      'This field is required.'
    );
  }

  return (
    (
      value !== null &&
      value !== undefined
    ) ||
    'This field is required.'
  );
};