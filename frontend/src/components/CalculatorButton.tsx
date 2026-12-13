interface Props {
  label: string
  symbol: string
  kind?: string
  disabled: boolean
  onPress: () => void
}

export function CalculatorButton({ label, symbol, kind = '', disabled, onPress }: Props) {
  return <button type="button" aria-label={label} className={`key ${kind}`} disabled={disabled}
    onClick={onPress}>{symbol}</button>
}
