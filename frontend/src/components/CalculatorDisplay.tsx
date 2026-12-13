interface Props {
  expression: string
  value: string
  pending: boolean
  error: string
}

export function CalculatorDisplay({ expression, value, pending, error }: Props) {
  return <div className="screen">
    <div className="screen-caption">Display <span aria-hidden="true">DEC</span></div>
    <div className="expression" aria-label="Expression" tabIndex={0}>{expression}</div>
    <output className="readout" aria-label="Result" tabIndex={0}>{value}</output>
    {pending && <div role="status">Calculating…</div>}
    {error && <div role="alert">{error}</div>}
  </div>
}
