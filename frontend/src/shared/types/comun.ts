export type Moneda = "USD" | "PEN";

export interface MensajeResponse {
  mensaje: string;
}

export interface ErrorApi {
  codigo: string;
  mensaje: string;
}
