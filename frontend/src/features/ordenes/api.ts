import { api } from "@/shared/api/client";
import type { Conversion, ConversionRequest, CrearOrdenRequest, Operacion, Orden } from "./types";

export const ordenesApi = {
  convertir: (datos: ConversionRequest) => api.post<Conversion>("/api/v1/conversiones/referencial", datos),
  crearOrden: (datos: CrearOrdenRequest) => api.post<Orden>("/api/v1/ordenes", datos),
  orden: (id: string) => api.get<Orden>(`/api/v1/ordenes/${encodeURIComponent(id)}`),
  ordenes: (usuarioId: number) => api.get<Orden[]>(`/api/v1/usuarios/${usuarioId}/ordenes`),
  cancelarOrden: (id: string) => api.post<Orden>(`/api/v1/ordenes/${encodeURIComponent(id)}/cancelar`),
  historial: (usuarioId: number) => api.get<Operacion[]>(`/api/v1/usuarios/${usuarioId}/historial`),
};
