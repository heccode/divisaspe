import type { LiquidacionOrden } from "../types";

type EstadoPaso = "pendiente" | "activo" | "ok" | "error";

const ICONOS: Record<EstadoPaso, string> = {
  pendiente: "bi-circle",
  activo: "bi-arrow-repeat paso-giro",
  ok: "bi-check-circle-fill",
  error: "bi-x-circle-fill",
};

// Avance del proceso simulado: transferencia -> pago confirmado -> desembolso y orden completada.
export function PasosProceso({ liq, procesando }: { liq: LiquidacionOrden; procesando: "pago" | "desembolso" | null }) {
  const estado = liq.orden.estado;
  const pagada = estado === "PAGO_CONFIRMADO" || estado === "COMPLETADA";
  const ultimoPago = liq.pagos[0];

  const transferencia: EstadoPaso = procesando === "pago" ? "activo" : pagada ? "ok" : ultimoPago?.estado === "RECHAZADO" ? "error" : "pendiente";
  const confirmacion: EstadoPaso = pagada ? "ok" : "pendiente";
  const desembolso: EstadoPaso =
    procesando === "desembolso" ? "activo"
      : estado === "COMPLETADA" ? "ok"
        : estado === "PAGO_CONFIRMADO" && liq.desembolso?.estado === "RECHAZADO" ? "error"
          : "pendiente";

  const pasos: [string, EstadoPaso][] = [
    ["Verificación de la transferencia (importe y moneda)", transferencia],
    ["Pago confirmado", confirmacion],
    ["Desembolso simulado y orden completada", desembolso],
  ];

  return (
    <ol className="pasos" aria-label="Avance del proceso" aria-live="polite">
      {pasos.map(([texto, e]) => (
        <li key={texto} className={`paso ${e}`}>
          <i className={`bi ${ICONOS[e]}`} aria-hidden="true" /> {texto}
        </li>
      ))}
    </ol>
  );
}
