import type { Usuario } from "@/features/usuarios/types";

export interface AuthResponse {
  token: string;
  tipo: string;
  expiraEn: string;
  usuario: Usuario;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegistroRequest {
  nombre: string;
  email: string;
  password: string;
  ruc?: string;
  aceptaTerminos: boolean;
  aceptaComunicaciones: boolean;
}

export interface CambioPasswordRequest {
  passwordActual: string;
  passwordNueva: string;
}
