import type { CotizacionRequest } from "@/features/cotizaciones/types";
import type { CuentaBancaria } from "@/features/bancos/types";
import type { Moneda } from "@/shared/types/comun";

export interface ConversionRequest extends CotizacionRequest {
  usuarioId?: number;
}

export interface Conversion {
  montoOriginal: number;
  monedaOrigen: Moneda;
  monedaDestino: Moneda;
  tipoCambioAplicado: number;
  resultado: number;
  fechaReferencia: string;
  fuente: string;
  mensaje: string;
  operacionId: number | null;
}

export interface Operacion {
  id: number;
  usuarioId: number;
  monto: number;
  monedaOrigen: Moneda;
  monedaDestino: Moneda;
  tipoCambioAplicado: number;
  resultado: number;
  fechaReferencia: string;
  fuente: string;
  fechaOperacion: string;
  ordenId: string | null;
}

export type EstadoOrden = "PENDIENTE_PAGO" | "PAGO_CONFIRMADO" | "COMPLETADA" | "CANCELADA" | "VENCIDA";

export interface CrearOrdenRequest {
  cotizacionId: string;
  cuentaOrigenId: number;
  cuentaDestinoId: number;
  aceptaCondiciones: boolean;
}

export interface Orden {
  id: string;
  cotizacionId: string;
  usuarioId: number;
  estado: EstadoOrden;
  monedaOrigen: Moneda;
  monedaDestino: Moneda;
  importeOrigen: number;
  tasaOficial: number;
  tasaOfrecida: number;
  margenPct: number;
  comision: number;
  importeNeto: number;
  importeFinal: number;
  fuente: string;
  fechaReferencia: string;
  cuentaOrigen: CuentaBancaria;
  cuentaDestino: CuentaBancaria;
  fechaCreacion: string;
  fechaVencimientoPago: string;
  fechaCambioEstado: string;
  segundosParaPagar: number;
  cancelable: boolean;
  mensaje: string;
}
