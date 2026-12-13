import { afterEach, describe, expect, it, vi } from 'vitest'
import { act, cleanup, fireEvent, render, screen } from '@testing-library/react'
import { Calculator } from './Calculator'
import type { Calculate } from '../types/calculator'

afterEach(cleanup)

function setup(calculate = vi.fn<Calculate>()) {
  render(<Calculator calculate={calculate} />)
  return calculate
}
function key(key: string) { fireEvent.keyDown(window, { key }) }
function click(label: string) { fireEvent.click(screen.getByRole('button', { name: label })) }
function value() { return screen.getByLabelText('Result').textContent }

describe('calculator keypad and keyboard', () => {
  it('edits signed decimals, ignores duplicate decimal points and clears', () => {
    setup()
    click('3')
    click('Decimal point')
    key('.')
    key('5')
    click('Toggle sign')
    expect(value()).toBe('-3.5')
    key('Backspace')
    expect(value()).toBe('-3.')
    click('Clear')
    expect(value()).toBe('0')
  })

  it('replaces a pending operation and uses the result for the next operation', async () => {
    const api = setup()
    api.mockResolvedValueOnce('12').mockResolvedValueOnce('6')
    key('3')
    key('+')
    click('Multiply')
    key('4')
    key('/')
    expect(api).toHaveBeenCalledWith('3', '4', 'MULTIPLY')
    await screen.findByText('12 ÷')
    key('2')
    key('Enter')
    await screen.findByText('6', { selector: 'output' })
    expect(api).toHaveBeenLastCalledWith('12', '2', 'DIVIDE')
  })

  it('submits keyboard subtraction from an explicitly entered zero', async () => {
    const api = setup()
    api.mockResolvedValue('-2')
    key('0')
    key('-')
    key('2')
    key('Enter')
    expect(api).toHaveBeenCalledWith('0', '2', 'SUBTRACT')
    await screen.findByText('-2', { selector: 'output' })
  })

  it('submits only once until the pending calculation finishes', async () => {
    const api = setup()
    let finish!: (value: string) => void
    api.mockReturnValue(new Promise(resolve => { finish = resolve }))
    key('-')
    key('2')
    key('+')
    key('3')
    key('Enter')
    key('Enter')
    click('Equals')
    expect(screen.getByText('Calculating…')).toBeTruthy()
    expect(api).toHaveBeenCalledTimes(1)
    expect(api).toHaveBeenCalledWith('-2', '3', 'ADD')
    await act(async () => finish('1'))
    expect(value()).toBe('1')
  })

  it.each(['Division by zero is not allowed', 'Cannot reach the calculator service.'])(
    'displays the API error and allows clearing: %s', async message => {
      const api = setup()
      api.mockRejectedValueOnce(new Error(message))
      key('1')
      key('/')
      key('0')
      key('=')
      expect((await screen.findByRole('alert')).textContent).toBe(message)
      key('Escape')
      expect(screen.queryByRole('alert')).toBeNull()
      key('7')
      expect(value()).toBe('7')
    })

  it('keeps every digit of a pasted operand and a long result for reuse', async () => {
    const api = setup()
    const operand = '9'.repeat(1000)
    const result = '1' + '0'.repeat(1000)
    api.mockResolvedValue(result)
    fireEvent.paste(window, { clipboardData: { getData: () => operand } })
    key('+')
    key('1')
    key('=')
    expect(api).toHaveBeenCalledWith(operand, '1', 'ADD')
    await screen.findByText(result, { selector: 'output' })
    key('-')
    key('2')
    key('=')
    expect(api).toHaveBeenLastCalledWith(result, '2', 'SUBTRACT')
    await screen.findByText(result + ' − 2 =')
  })
})
