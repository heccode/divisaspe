import { api } from "@/shared/api/client";
import type { Comprobante } from "./types";

export const comprobantesApi = {
  deLaOrden: (ordenId: string) => api.get<Comprobante>(`/api/v1/ordenes/${encodeURIComponent(ordenId)}/comprobante`),
};
