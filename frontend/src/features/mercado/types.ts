export interface TipoCambio {
  fechaReferencia: string;
  compra: number;
  venta: number;
  fuente: string;
}

export type CodigoFuente = "BCRPData" | "US_TREASURY";

export interface TasaMercado {
  fecha: string;
  compra: number | null;
  venta: number | null;
  tasaUnica: number | null;
  referencia: number;
}

export interface TasaVigente {
  fuente: CodigoFuente;
  nombreFuente: string;
  frecuencia: "DIARIA" | "TRIMESTRAL";
  disponible: boolean;
  fechaReferencia: string | null;
  compra: number | null;
  venta: number | null;
  tasaUnica: number | null;
  referencia: number | null;
  origen: "PROVEEDOR" | "ALMACENADA" | "NO_DISPONIBLE";
  antiguedadDias: number;
  desactualizada: boolean;
  umbralDesactualizadoDias: number;
  aviso: string | null;
}

export interface HistorialTasas {
  fuente: CodigoFuente;
  nombreFuente: string;
  frecuencia: "DIARIA" | "TRIMESTRAL";
  desde: string;
  hasta: string;
  cantidad: number;
  actualizado: boolean;
  aviso: string | null;
  tasas: TasaMercado[];
}

export interface FilaComparacion {
  fechaTesoro: string;
  tasaTesoro: number;
  fechaBcrp: string;
  bcrpCompra: number;
  bcrpVenta: number;
  bcrpPuntoMedio: number;
  diferencia: number;
  diferenciaPorcentual: number;
  mismaFecha: boolean;
}

export interface Comparacion {
  desde: string;
  hasta: string;
  actualizado: boolean;
  nota: string;
  filas: FilaComparacion[];
}
