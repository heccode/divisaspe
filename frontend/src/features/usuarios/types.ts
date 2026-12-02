import type { Moneda } from "@/shared/types/comun";

export type TipoDocumento = "DNI" | "CE" | "PASAPORTE";
export type EstadoCuenta = "ACTIVA" | "PENDIENTE_VERIFICACION" | "BLOQUEADA" | "INACTIVA";
export type Rol = "CLIENTE" | "ADMINISTRADOR";

export interface Usuario {
  id: number;
  nombre: string;
  apellidos: string | null;
  tipoDocumento: TipoDocumento | null;
  numeroDocumento: string | null;
  email: string;
  ruc: string | null;
  estado: EstadoCuenta;
  rol: Rol;
  correoVerificado: boolean;
  fechaRegistro: string;
  fechaActualizacion: string;
}

export interface UsuarioRequest {
  nombre: string;
  apellidos?: string;
  tipoDocumento?: TipoDocumento;
  numeroDocumento?: string;
  email: string;
  ruc?: string;
}

export interface Preferencias {
  monedaOrigen: Moneda;
  monedaDestino: Moneda;
  notificarOperaciones: boolean;
  notificarTipoCambio: boolean;
}

export type TipoConsentimiento = "TERMINOS_Y_CONDICIONES" | "POLITICA_PRIVACIDAD" | "COMUNICACIONES_COMERCIALES";

export interface Consentimiento {
  tipo: TipoConsentimiento;
  titulo: string;
  obligatorio: boolean;
  otorgado: boolean;
  versionTexto: string | null;
  fecha: string | null;
}

export interface EventoSeguridad {
  id: number;
  tipo: string;
  detalle: string | null;
  fecha: string;
}
