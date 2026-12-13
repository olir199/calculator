import { Calculator } from './components/Calculator'
import { calculate } from './services/calculatorApi'
import './styles/calculator.css'

export default function App() {
  return <main className="desk">
    <Calculator calculate={calculate} />
    <details className="shortcuts"><summary>Keyboard shortcuts</summary>
      <p><kbd>Enter</kbd> Equals · <kbd>Esc</kbd> Clear · <kbd>F9</kbd> Toggle sign</p>
      <p>Use +, − (hyphen), *, and / for operations. Paste a number to enter every digit.</p>
    </details>
  </main>
}
