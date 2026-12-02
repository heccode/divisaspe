import { api } from "@/shared/api/client";
import type { Divisa } from "./types";

export const divisasApi = {
  listar: () => api.get<Divisa[]>("/api/v1/divisas"),
};
