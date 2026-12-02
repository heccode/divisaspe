import type { Moneda } from "@/shared/types/comun";
import type { FlujoCuenta } from "./types";

export const TEXTO_FLUJO: Record<FlujoCuenta, { titulo: string; frase: string }> = {
  ENVIO: { titulo: "Agregar cuenta para enviar dinero", frase: "para enviar dinero a la casa de cambio" },
  RECEPCION: { titulo: "Agregar cuenta para recibir dinero", frase: "para recibir dinero de la casa de cambio" },
};

export const TEXTO_MONEDA: Record<Moneda, string> = { USD: "Dólares (USD)", PEN: "Soles (PEN)" };
