import { api } from "@/shared/api/client";
import type { Banco, CuentaBancaria, CuentaBancariaRequest } from "./types";

export const bancosApi = {
  bancos: () => api.get<Banco[]>("/api/v1/bancos"),
  cuentas: (usuarioId: number) => api.get<CuentaBancaria[]>(`/api/v1/usuarios/${usuarioId}/cuentas-bancarias`),
  registrarCuenta: (usuarioId: number, datos: CuentaBancariaRequest) =>
    api.post<CuentaBancaria>(`/api/v1/usuarios/${usuarioId}/cuentas-bancarias`, datos),
};
