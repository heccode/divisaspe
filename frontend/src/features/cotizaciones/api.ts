import { api } from "@/shared/api/client";
import type { Cotizacion, CotizacionEmitida, CotizacionRequest, Oferta, TasasOfrecidas } from "./types";

export const cotizacionesApi = {
  cotizar: (datos: CotizacionRequest) => api.post<Cotizacion>("/api/v1/cotizaciones/referencial", datos),
  ofertar: (datos: CotizacionRequest) => api.post<Oferta>("/api/v1/cotizaciones/oferta", datos),
  emitir: (datos: CotizacionRequest) => api.post<CotizacionEmitida>("/api/v1/cotizaciones", datos),
  obtener: (id: string) => api.get<CotizacionEmitida>(`/api/v1/cotizaciones/${encodeURIComponent(id)}`),
  listar: (usuarioId: number) => api.get<CotizacionEmitida[]>(`/api/v1/usuarios/${usuarioId}/cotizaciones`),
  aceptar: (id: string) => api.post<CotizacionEmitida>(`/api/v1/cotizaciones/${encodeURIComponent(id)}/aceptar`),
  cancelar: (id: string) => api.post<CotizacionEmitida>(`/api/v1/cotizaciones/${encodeURIComponent(id)}/cancelar`),
  tasasOfrecidas: () => api.get<TasasOfrecidas>("/api/v1/cotizaciones/tasas-ofrecidas"),
};
