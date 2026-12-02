import "@testing-library/jest-dom/vitest";

// Newer Node.js versions define their own global `localStorage`, which is undefined unless Node is
// started with --localstorage-file. It hides jsdom's storage, so give the tests a simple in-memory one.
function memoryStorage() {
  const data = new Map();
  return {
    getItem: (k) => (data.has(k) ? data.get(k) : null),
    setItem: (k, v) => data.set(k, String(v)),
    removeItem: (k) => data.delete(k),
    clear: () => data.clear(),
    key: (i) => [...data.keys()][i] ?? null,
    get length() {
      return data.size;
    },
  };
}

let usable = false;
try {
  usable = typeof globalThis.localStorage?.clear === "function";
} catch {
  usable = false;
}
if (!usable) {
  Object.defineProperty(globalThis, "localStorage", { value: memoryStorage(), configurable: true, writable: true });
}

// Each test starts logged out.
beforeEach(() => localStorage.clear());
