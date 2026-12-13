export const symbols = { ADD: '+', SUBTRACT: '−', MULTIPLY: '×', DIVIDE: '÷' } as const
export type Operation = keyof typeof symbols
export type Calculate = (first: string, second: string, operation: Operation) => Promise<string>
