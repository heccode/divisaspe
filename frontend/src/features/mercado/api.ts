import { api } from "@/shared/api/client";
import type { CodigoFuente, Comparacion, HistorialTasas, TasaVigente, TipoCambio } from "./types";

const consulta = (params: Record<string, string | undefined>) => {
  const q = new URLSearchParams();
  Object.entries(params).forEach(([clave, valor]) => valor && q.set(clave, valor));
  const texto = q.toString();
  return texto ? `?${texto}` : "";
};

export const mercadoApi = {
  tipoCambio: () => api.get<TipoCambio>("/api/v1/tipo-cambio"),
  tasasActuales: () => api.get<TasaVigente[]>("/api/v1/mercado/tasas/actual"),
  historial: (fuente: CodigoFuente, desde?: string, hasta?: string) =>
    api.get<HistorialTasas>(`/api/v1/mercado/tasas/historial${consulta({ fuente, desde, hasta })}`),
  comparacion: (desde?: string, hasta?: string) =>
    api.get<Comparacion>(`/api/v1/mercado/comparacion${consulta({ desde, hasta })}`),
};
