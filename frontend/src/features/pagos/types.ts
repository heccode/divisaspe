import type { Orden } from "@/features/ordenes/types";
import type { Moneda } from "@/shared/types/comun";

export type ResultadoSimulado = "APROBAR" | "RECHAZAR";

export interface InstruccionPago {
  referencia: string;
  beneficiario: string;
  banco: string;
  cuenta: string;
  cci: string;
  concepto: string;
  importe: number;
  moneda: Moneda;
  fechaEmision: string;
  fechaVencimiento: string;
  aviso: string;
}

export interface Pago {
  id: string;
  estado: "CONFIRMADO" | "RECHAZADO";
  importe: number;
  moneda: Moneda;
  referencia: string | null;
  motivoRechazo: string | null;
  fecha: string;
}

export interface Desembolso {
  id: string;
  estado: "EXITOSO" | "RECHAZADO";
  importe: number;
  moneda: Moneda;
  destino: string;
  referencia: string | null;
  motivoRechazo: string | null;
  fecha: string;
}

export interface LiquidacionOrden {
  orden: Orden;
  instrucciones: InstruccionPago | null;
  pagos: Pago[];
  desembolso: Desembolso | null;
  comprobanteId: string | null;
  aviso: string;
}

export interface PagoSimuladoRequest {
  importe: number;
  moneda: Moneda;
  resultadoSimulado: ResultadoSimulado;
}
