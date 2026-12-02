import { api } from "@/shared/api/client";
import type { LiquidacionOrden, PagoSimuladoRequest, ResultadoSimulado } from "./types";

const base = (id: string) => `/api/v1/ordenes/${encodeURIComponent(id)}`;

export const pagosApi = {
  estado: (id: string) => api.get<LiquidacionOrden>(`${base(id)}/liquidacion`),
  instrucciones: (id: string) => api.post<LiquidacionOrden>(`${base(id)}/instrucciones-pago`),
  pagar: (id: string, datos: PagoSimuladoRequest) => api.post<LiquidacionOrden>(`${base(id)}/pagos`, datos),
  liquidar: (id: string, resultadoSimulado: ResultadoSimulado) =>
    api.post<LiquidacionOrden>(`${base(id)}/liquidacion`, { resultadoSimulado }),
};
