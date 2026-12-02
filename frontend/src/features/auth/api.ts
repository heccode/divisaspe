import { api } from "@/shared/api/client";
import type { MensajeResponse } from "@/shared/types/comun";
import type { Usuario } from "@/features/usuarios/types";
import type { AuthResponse, CambioPasswordRequest, LoginRequest, RegistroRequest } from "./types";

interface CorreoSimulado {
  asunto: string;
  enlace: string;
  aviso: string;
}

export const authApi = {
  registro: (datos: RegistroRequest) => api.post<AuthResponse>("/api/v1/auth/registro", datos),
  login: (datos: LoginRequest) => api.post<AuthResponse>("/api/v1/auth/login", datos),
  logout: () => api.post<MensajeResponse>("/api/v1/auth/logout"),
  yo: () => api.get<Usuario>("/api/v1/auth/me"),
  cambiarPassword: (datos: CambioPasswordRequest) => api.put<MensajeResponse>("/api/v1/auth/password", datos),
  solicitarRecuperacion: (email: string) => api.post<MensajeResponse>("/api/v1/auth/recuperacion/solicitar", { email }),
  restablecer: (token: string, passwordNueva: string) =>
    api.post<MensajeResponse>("/api/v1/auth/recuperacion/restablecer", { token, passwordNueva }),
  confirmarCorreo: (token: string) => api.post<MensajeResponse>("/api/v1/auth/verificacion-correo/confirmar", { token }),
  mensajeSimulado: () => api.get<CorreoSimulado | null>("/api/v1/auth/verificacion-correo/mensaje-simulado"),
  reenviarVerificacion: () => api.post<MensajeResponse>("/api/v1/auth/verificacion-correo/reenviar"),
};
