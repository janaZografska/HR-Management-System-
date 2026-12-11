export interface OptionItem {
  code: string | number
  description: string
}

export function mapOptions(options: OptionItem[]) {
  return options.map((option) => ({
    title: option.description,
    value: option.code,
  }))
}

export function getOptionLabel(
  options: OptionItem[],
  value: string | number,
) {
  return (
    options.find(
      option =>
        String(option.code) === String(value),
    )?.description ?? String(value)
  )
}