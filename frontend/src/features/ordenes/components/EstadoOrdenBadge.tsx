import type { EstadoOrden } from "../types";

const ETIQUETAS: Record<EstadoOrden, string> = {
  PENDIENTE_PAGO: "Pendiente de pago",
  PAGO_CONFIRMADO: "Pago confirmado",
  COMPLETADA: "Completada",
  CANCELADA: "Cancelada",
  VENCIDA: "Vencida",
};

export function EstadoOrdenBadge({ estado }: { estado: EstadoOrden }) {
  return <span className={`badge orden-${estado.toLowerCase().replace("_", "-")}`}>{ETIQUETAS[estado]}</span>;
}
