// En el contenedor, entrypoint.sh escribe window.DIVISAPE_API (config.js) desde API_URL, sin recompilar.
// En desarrollo se usa VITE_API_URL o, por defecto, el backend local.
const desdeContenedor = window.DIVISAPE_API?.trim();

export const env = {
  apiUrl: (desdeContenedor || import.meta.env.VITE_API_URL || "http://localhost:8080").replace(/\/+$/, ""),
  timeoutMs: 30000,
} as const;
