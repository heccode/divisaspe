import { env } from "@/config/env";
import type { ErrorApi } from "@/shared/types/comun";

const CLAVE_TOKEN = "divisape.token";

export class ApiError extends Error {
  readonly status?: number;
  readonly codigo?: string;

  constructor(mensaje: string, status?: number, codigo?: string) {
    super(mensaje);
    this.status = status;
    this.codigo = codigo;
  }
}

const MENSAJES_ERROR: Record<string, string> = {
  BCRP_NO_DISPONIBLE: "No pudimos obtener el tipo de cambio en este momento. Inténtalo de nuevo en unos segundos.",
  CONVERSION_NO_DISPONIBLE: "El servicio de conversión no responde ahora mismo. Inténtalo de nuevo en un momento.",
  CREDENCIALES_INVALIDAS: "Correo o contraseña incorrectos.",
  PROVEEDOR_NO_DISPONIBLE: "No pudimos consultar la fuente de tasas ahora mismo. Inténtalo de nuevo en unos segundos.",
  COTIZACION_NO_ENCONTRADA: "No encontramos esa cotización.",
  TASA_DESACTUALIZADA: "No podemos emitir una cotización porque el tipo de cambio disponible está desactualizado.",
  ORDEN_NO_ENCONTRADA: "No encontramos esa orden.",
  NO_AUTENTICADO: "Tu sesión expiró. Inicia sesión de nuevo.",
  ACCESO_DENEGADO: "No tienes permiso para ver esto.",
  EMAIL_DUPLICADO: "Ya existe una cuenta con ese correo. Prueba iniciando sesión.",
  BASE_DATOS_NO_DISPONIBLE: "No pudimos acceder a los datos guardados. Inténtalo de nuevo en un momento.",
  ERROR_INTERNO: "Algo salió mal de nuestro lado. Inténtalo de nuevo.",
};

let tokenEnMemoria: string | null = null;

export const almacenToken = {
  leer(): string | null {
    try {
      return localStorage.getItem(CLAVE_TOKEN);
    } catch {
      return tokenEnMemoria;
    }
  },
  guardar(token: string): void {
    tokenEnMemoria = token;
    try {
      localStorage.setItem(CLAVE_TOKEN, token);
    } catch {
      // Sin almacenamiento disponible la sesion dura solo mientras la pestana siga abierta.
    }
  },
  borrar(): void {
    tokenEnMemoria = null;
    try {
      localStorage.removeItem(CLAVE_TOKEN);
    } catch {
      // Nada que limpiar.
    }
  },
};

let alSesionInvalida: (() => void) | null = null;

export function registrarManejadorSesionInvalida(manejador: (() => void) | null): void {
  alSesionInvalida = manejador;
}

const RUTAS_PUBLICAS = [
  "/api/v1/tipo-cambio",
  "/api/v1/mercado/",
  "/api/v1/divisas",
  "/api/v1/ruc/",
  "/api/v1/evidencias/",
  "/api/v1/cotizaciones/referencial",
  "/api/v1/cotizaciones/oferta",
  "/api/v1/cotizaciones/tasas-ofrecidas",
  "/api/v1/auth/registro",
  "/api/v1/auth/login",
  "/api/v1/auth/recuperacion/",
  "/api/v1/auth/verificacion-correo/confirmar",
];

interface OpcionesPeticion {
  metodo?: "GET" | "POST" | "PUT";
  cuerpo?: unknown;
}

async function peticion<T>(ruta: string, { metodo = "GET", cuerpo }: OpcionesPeticion = {}): Promise<T> {
  const path = ruta.split("?", 1)[0];
  const publica = RUTAS_PUBLICAS.some((p) => p.endsWith("/") ? path.startsWith(p) : path === p);
  const conversionAnonima = path === "/api/v1/conversiones/referencial"
    && !(cuerpo && typeof cuerpo === "object" && "usuarioId" in cuerpo && cuerpo.usuarioId != null);
  const token = publica || conversionAnonima ? null : almacenToken.leer();
  const cabeceras: Record<string, string> = {};
  if (cuerpo !== undefined) cabeceras["Content-Type"] = "application/json";
  if (token) cabeceras.Authorization = `Bearer ${token}`;

  let resp: Response;
  try {
    resp = await fetch(env.apiUrl + ruta, {
      method: metodo,
      headers: cabeceras,
      body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo),
      signal: AbortSignal.timeout(env.timeoutMs),
    });
  } catch (e) {
    if (e instanceof DOMException && e.name === "TimeoutError") {
      throw new ApiError("El servidor está tardando más de lo normal. Prueba de nuevo en unos segundos.");
    }
    throw new ApiError("No pudimos conectar con el servidor. Revisa que esté encendido.");
  }

  if (!resp.ok) {
    if (resp.status === 401 && token && almacenToken.leer() === token) alSesionInvalida?.();
    let mensaje = `Algo salió mal (error ${resp.status}). Inténtalo de nuevo.`;
    let codigo: string | undefined;
    try {
      const e = (await resp.json()) as ErrorApi;
      codigo = e.codigo;
      mensaje = MENSAJES_ERROR[e.codigo] || e.mensaje || mensaje;
    } catch {
      // Respuesta sin cuerpo JSON: se conserva el mensaje generico.
    }
    throw new ApiError(mensaje, resp.status, codigo);
  }
  if (resp.status === 204) return null as T;
  return (await resp.json()) as T;
}

export const api = {
  get: <T>(ruta: string) => peticion<T>(ruta),
  post: <T>(ruta: string, cuerpo: unknown = {}) => peticion<T>(ruta, { metodo: "POST", cuerpo }),
  put: <T>(ruta: string, cuerpo: unknown) => peticion<T>(ruta, { metodo: "PUT", cuerpo }),
};
