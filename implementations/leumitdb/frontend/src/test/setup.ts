import '@testing-library/jest-dom/vitest'

class ResizeObserverStub {
  observe() {}
  unobserve() {}
  disconnect() {}
}

Object.defineProperty(globalThis, 'ResizeObserver', {
  configurable: true,
  value: globalThis.ResizeObserver ?? ResizeObserverStub,
})

Object.defineProperty(globalThis, 'DOMMatrixReadOnly', {
  configurable: true,
  value:
    globalThis.DOMMatrixReadOnly ??
    class DOMMatrixReadOnlyStub {
      m22 = 1
      constructor() {}
    },
})

function createMemoryStorage(): Storage {
  const values = new Map<string, string>()

  return {
    clear: () => values.clear(),
    getItem: (key) => values.get(key) ?? null,
    key: (index) => Array.from(values.keys())[index] ?? null,
    get length() {
      return values.size
    },
    removeItem: (key) => {
      values.delete(key)
    },
    setItem: (key, value) => {
      values.set(key, value)
    },
  }
}

Object.defineProperty(globalThis, 'localStorage', {
  configurable: true,
  value: createMemoryStorage(),
})
