import { isLosslessNumber, LosslessNumber, parse, stringify } from 'lossless-json'
import type { Calculate } from '../types/calculator'

function operand(input: string) {
  // A trailing decimal point is valid during entry. JSON requires a fractional digit.
  const value = input.endsWith('.') ? input + '0' : input
  if (value.length > 10_002) throw new Error('An operand exceeds the 10,002-character input limit.')
  if (!/^-?(?:0|[1-9]\d*)(?:\.\d+)?(?:[eE][+-]?\d+)?$/.test(value)) {
    throw new Error('Enter a valid decimal number.')
  }
  return new LosslessNumber(value)
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null
}

export const calculate: Calculate = async (first, second, operation) => {
  const body = stringify({ firstOperand: operand(first), secondOperand: operand(second), operation })
  let response: Response
  let text: string
  try {
    response = await fetch('/api/calculator/calculate', {
      method: 'POST', headers: { 'Content-Type': 'application/json' }, body,
      signal: AbortSignal.timeout(30_000),
    })
    text = await response.text()
  } catch {
    throw new Error('Cannot reach the calculator service. Clear and try again.')
  }

  let data: unknown
  try {
    data = parse(text)
  } catch {
    // Development proxies can return an empty or non-JSON error response.
  }
  if (!response.ok) {
    if (isRecord(data)) {
      const fields = isRecord(data.errors) ? Object.values(data.errors).filter(v => typeof v === 'string') : []
      if (fields.length) throw new Error(fields.join('. '))
      if (typeof data.detail === 'string') throw new Error(data.detail)
    }
    throw new Error(`Calculator service unavailable (HTTP ${response.status}). Clear and try again.`)
  }
  if (!isRecord(data) || !isLosslessNumber(data.result)) throw new Error('Invalid calculator response.')
  return data.result.value
}
