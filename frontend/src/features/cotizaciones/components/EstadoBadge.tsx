import type { EstadoCotizacion } from "../types";

const ETIQUETAS: Record<EstadoCotizacion, string> = {
  VIGENTE: "Vigente",
  ACEPTADA: "Aceptada",
  CANCELADA: "Cancelada",
  EXPIRADA: "Vencida",
  CONSUMIDA: "Usada en una orden",
};

export function EstadoBadge({ estado }: { estado: EstadoCotizacion }) {
  return <span className={`badge estado-${estado.toLowerCase()}`}>{ETIQUETAS[estado]}</span>;
}
