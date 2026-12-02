import type { Moneda } from "@/shared/types/comun";

export interface Comprobante {
  id: string;
  numero: string;
  ordenId: string;
  monedaOrigen: Moneda;
  importeOrigen: number;
  comision: number;
  importeNeto: number;
  tasaOfrecida: number;
  monedaDestino: Moneda;
  importeDestino: number;
  cuentaOrigen: string;
  cuentaDestino: string;
  referenciaPago: string;
  referenciaDesembolso: string;
  fechaEmision: string;
  aviso: string;
}
