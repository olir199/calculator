import { afterEach, expect, it, vi } from 'vitest'
import { calculate } from './calculatorApi'

afterEach(() => vi.unstubAllGlobals())

it.each(['9'.repeat(10_000), '1.230000000000000000001E+123', '0.1000000000000000000001'])(
  'transmits and reads exact JSON numeric tokens', async value => {
    const fetch = vi.fn().mockResolvedValue(new Response('{"result":' + value + '}'))
    vi.stubGlobal('fetch', fetch)
    expect(await calculate(value, '2.', 'MULTIPLY')).toBe(value)
    expect(fetch.mock.calls[0][1].body).toBe(
      '{"firstOperand":' + value + ',"secondOperand":2.0,"operation":"MULTIPLY"}')
  })

it('rejects oversized operands before sending', async () => {
  const fetch = vi.fn()
  vi.stubGlobal('fetch', fetch)
  await expect(calculate('9'.repeat(10_003), '1', 'ADD')).rejects.toThrow('input limit')
  expect(fetch).not.toHaveBeenCalled()
})

it('reports backend division errors', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(
    '{"detail":"Division by zero is not allowed"}', { status: 400 })))
  await expect(calculate('1', '0', 'DIVIDE')).rejects.toThrow('Division by zero')
})

it('handles a failed connection', async () => {
  vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')))
  await expect(calculate('1', '1', 'ADD')).rejects.toThrow('Cannot reach')
})
