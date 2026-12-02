import type { Moneda } from "@/shared/types/comun";

export type FlujoCuenta = "ENVIO" | "RECEPCION";

export interface Banco {
  id: number;
  codigo: string;
  nombre: string;
  prefijoCci: string;
}

export interface CuentaBancaria {
  id: number;
  flujo: FlujoCuenta;
  moneda: Moneda;
  banco: Banco;
  numeroCuenta: string;
  cci: string;
  titular: string;
  fechaRegistro: string;
}

export interface CuentaBancariaRequest {
  flujo: FlujoCuenta;
  moneda: Moneda;
  bancoId: number;
  numeroCuenta: string;
  cci: string;
  titular: string;
}
