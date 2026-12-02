import type { Moneda } from "@/shared/types/comun";

export interface CotizacionRequest {
  monto: number;
  monedaOrigen: Moneda;
  monedaDestino: Moneda;
}

export interface Cotizacion {
  montoOriginal: number;
  monedaOrigen: Moneda;
  monedaDestino: Moneda;
  tipoCambioAplicado: number;
  montoEstimado: number;
  fechaReferencia: string;
  fuente: string;
  mensaje: string;
}

export type OrigenDato = "PROVEEDOR" | "ALMACENADA";

export interface Oferta {
  montoOriginal: number;
  monedaOrigen: Moneda;
  monedaDestino: Moneda;
  tasaOficial: number;
  tasaOfrecida: number;
  margenPct: number;
  comision: number;
  montoEstimado: number;
  montoReferencial: number;
  diferenciaVsReferencial: number;
  fuenteOficial: string;
  fechaReferencia: string;
  origenDato: OrigenDato;
  desactualizada: boolean;
  advertencia: string | null;
  generadaEn: string;
  mensaje: string;
}

export interface LimiteMoneda {
  moneda: Moneda;
  minimo: number;
  maximo: number;
  comisionMinima: number;
}

export interface TasasOfrecidas {
  fuenteOficial: string;
  fechaReferencia: string;
  oficialCompra: number;
  oficialVenta: number;
  ofrecidaCompra: number;
  ofrecidaVenta: number;
  margenCompraPct: number;
  margenVentaPct: number;
  comisionPct: number;
  limites: LimiteMoneda[];
  origenDato: OrigenDato;
  desactualizada: boolean;
  advertencia: string | null;
  mensaje: string;
}

export type EstadoCotizacion = "VIGENTE" | "ACEPTADA" | "CANCELADA" | "EXPIRADA" | "CONSUMIDA";

export interface CotizacionEmitida {
  id: string;
  usuarioId: number;
  estado: EstadoCotizacion;
  monedaOrigen: Moneda;
  monedaDestino: Moneda;
  importeOrigen: number;
  tasaOficial: number;
  tasaOfrecida: number;
  margenPct: number;
  comision: number;
  importeNeto: number;
  importeFinal: number;
  importeReferencial: number;
  diferenciaVsReferencial: number;
  fuente: string;
  fechaReferencia: string;
  origenDato: OrigenDato;
  advertencia: string | null;
  fechaEmision: string;
  fechaVencimiento: string;
  fechaCambioEstado: string;
  segundosRestantes: number;
  utilizable: boolean;
  mensaje: string;
}
