import { useEffect, useRef, useState } from 'react'
import { symbols, type Calculate, type Operation } from '../types/calculator'
import { CalculatorButton } from './CalculatorButton'
import { CalculatorDisplay } from './CalculatorDisplay'

const keys = [
  ['C', 'Clear', 'utility'], ['±', 'Toggle sign', 'utility'], ['⌫', 'Backspace', 'utility'], ['÷', 'Divide', 'operator'],
  ['7', '7'], ['8', '8'], ['9', '9'], ['×', 'Multiply', 'operator'],
  ['4', '4'], ['5', '5'], ['6', '6'], ['−', 'Subtract', 'operator'],
  ['1', '1'], ['2', '2'], ['3', '3'], ['+', 'Add', 'operator'],
  ['0', '0', 'wide'], ['.', 'Decimal point'], ['=', 'Equals', 'equals'],
]
const operations: Record<string, Operation> = { '+': 'ADD', '−': 'SUBTRACT', '×': 'MULTIPLY', '÷': 'DIVIDE' }
const shortcuts: Record<string, string> = {
  Enter: '=', Escape: 'C', Delete: 'C', c: 'C', Backspace: '⌫', F9: '±', '*': '×', '/': '÷', '-': '−',
}

export function Calculator({ calculate }: { calculate: Calculate }) {
  const [entry, setEntry] = useState('')
  const [first, setFirst] = useState('')
  const [operation, setOperation] = useState<Operation | null>(null)
  const [history, setHistory] = useState('')
  const [finished, setFinished] = useState(false)
  const [error, setError] = useState('')
  const [pending, setPending] = useState(false)
  const inFlight = useRef(false)
  const value = entry || first || '0'
  const expression = operation ? `${first} ${symbols[operation]} ${entry}` : history

  function clear() {
    setEntry('')
    setFirst('')
    setOperation(null)
    setHistory('')
    setFinished(false)
    setError('')
  }

  async function evaluate(next?: Operation) {
    if (!operation || !entry || inFlight.current) return
    inFlight.current = true
    setPending(true)
    try {
      const result = await calculate(first, entry, operation)
      setHistory(`${expression} =`)
      setFinished(!next)
      setFirst(next ? result : '')
      setEntry(next ? '' : result)
      setOperation(next ?? null)
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Calculation failed.')
    } finally {
      inFlight.current = false
      setPending(false)
    }
  }

  function press(key: string) {
    if (inFlight.current) return
    if (key === 'C') return clear()
    if (error) return
    if (key === '=') return void evaluate()
    const next = operations[key]
    if (next) {
      if (operation && entry) return void evaluate(next)
      setFirst(value)
      setOperation(next)
      setEntry('')
      setFinished(false)
      setHistory('')
      return
    }
    const input = finished ? '' : entry
    if (key === '±') {
      const operand = entry || '0'
      setEntry(operand.startsWith('-') ? operand.slice(1) : '-' + operand)
    } else if (key === '⌫') {
      setEntry(input.includes('E') || input.includes('e') ? '0' : input.slice(0, -1).replace(/^-$|^$/, '0'))
    } else if (key === '.') {
      if (input.includes('.') || /e/i.test(input)) return
      setEntry((input || '0') + '.')
    } else if (/^\d$/.test(key)) {
      if (/e/i.test(input)) return
      setEntry(input.replace(/^(-?)0$/, '$1') + key)
    } else return
    setHistory('')
    setFinished(key === '±' && finished)
  }

  useEffect(() => {
    function onKey(event: KeyboardEvent) {
      if (event.altKey || event.ctrlKey || event.metaKey || (event.target instanceof Element && event.target.closest('summary'))) return
      const key = shortcuts[event.key] ?? event.key
      if (!keys.some(([symbol]) => symbol === key)) return
      event.preventDefault()
      if (event.repeat && key === '=') return
      if (event.key === '-' && !entry) press('±')
      else press(key)
    }
    function onPaste(event: ClipboardEvent) {
      if (inFlight.current || error) return
      const pasted = event.clipboardData?.getData('text/plain').trim()
      if (pasted && /^-?(?:0|[1-9]\d*)(?:\.\d+)?(?:[eE][+-]?\d+)?$/.test(pasted)) {
        event.preventDefault()
        setEntry(pasted)
        setHistory('')
        setFinished(false)
      }
    }
    window.addEventListener('keydown', onKey)
    window.addEventListener('paste', onPaste)
    return () => {
      window.removeEventListener('keydown', onKey)
      window.removeEventListener('paste', onPaste)
    }
  })

  return <section className="instrument" aria-label="Standard calculator">
    <div className="faceplate"><h1>Calculator</h1><span className="grille" aria-hidden="true" /></div>
    <CalculatorDisplay expression={expression} value={value} pending={pending} error={error} />
    <div className="keypad">
      {keys.map(([symbol, label, kind]) => <CalculatorButton key={symbol} symbol={symbol} label={label}
        kind={kind} disabled={pending || (!!error && symbol !== 'C')} onPress={() => press(symbol)} />)}
    </div>
  </section>
}
