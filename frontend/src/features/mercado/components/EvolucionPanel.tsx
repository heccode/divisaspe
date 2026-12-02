import { useMemo, useState } from "react";
import { CartesianGrid, Legend, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import type { TasasOfrecidas } from "@/features/cotizaciones/types";
import { MensajeError, PanelTitulo } from "@/shared/components";
import { useConsulta } from "@/shared/utils/useConsulta";
import { mercadoApi } from "../api";
import { fechaCorta } from "@/shared/utils/format";

const RANGOS = [
  { dias: 30, texto: "30 días" },
  { dias: 90, texto: "90 días" },
  { dias: 365, texto: "1 año" },
];

const fechaDesde = (dias: number) => new Date(Date.now() - dias * 86_400_000).toISOString().slice(0, 10);
const MESES_CORTOS = ["ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "set", "oct", "nov", "dic"];
const etiquetaFecha = (f: string, dias: number) => {
  const [anio, mes, dia] = f.split("-").map(Number);
  return dias > 120 ? `${MESES_CORTOS[mes - 1]} ${String(anio).slice(2)}` : `${dia} ${MESES_CORTOS[mes - 1]}`;
};
const redondear = (v: number) => Math.round(v * 1000) / 1000;

function Grafico({ dias, ofrecidas }: { dias: number; ofrecidas: TasasOfrecidas | null }) {
  const { datos, error, cargando } = useConsulta(() => mercadoApi.historial("BCRPData", fechaDesde(dias)));
  const [verDivisape, setVerDivisape] = useState(true);

  const puntos = useMemo(
    () =>
      (datos?.tasas ?? []).map((t) => ({
        fecha: t.fecha,
        compra: t.compra,
        venta: t.venta,
        divisapeCompra: ofrecidas && t.compra != null ? redondear(t.compra * (1 - ofrecidas.margenCompraPct / 100)) : null,
        divisapeVenta: ofrecidas && t.venta != null ? redondear(t.venta * (1 + ofrecidas.margenVentaPct / 100)) : null,
      })),
    [datos, ofrecidas],
  );

  if (cargando) return <div className="estado" aria-live="polite">Cargando la evolución...</div>;
  if (error) return <MensajeError texto={error} className="" />;
  if (puntos.length === 0) return <div className="estado">No hay datos para este periodo.</div>;

  return (
    <>
      {datos && !datos.actualizado && <div className="estado error">{datos.aviso}</div>}
      <label className="form-check form-switch opcion-grafico">
        <input
          className="form-check-input"
          type="checkbox"
          role="switch"
          checked={verDivisape}
          onChange={(e) => setVerDivisape(e.target.checked)}
        />
        <span className="form-check-label">Mostrar la tasa de DivisaPE con el margen vigente</span>
      </label>
      <div className="grafico" role="img" aria-label="Evolución de la compra y venta del dólar en soles">
        <ResponsiveContainer width="100%" height={320}>
          <LineChart data={puntos} margin={{ top: 8, right: 12, bottom: 0, left: 0 }}>
            <CartesianGrid stroke="#e4e0d6" strokeDasharray="3 3" />
            <XAxis dataKey="fecha" tickFormatter={(f: string) => etiquetaFecha(f, dias)} minTickGap={36} tick={{ fontSize: 12 }} />
            <YAxis
              domain={["dataMin - 0.02", "dataMax + 0.02"]}
              tickFormatter={(v: number) => v.toFixed(2)}
              width={48}
              tick={{ fontSize: 12 }}
            />
            <Tooltip formatter={(v) => (typeof v === "number" ? v.toFixed(3) : v)} labelFormatter={(f) => `Fecha: ${fechaCorta(String(f))}`} />
            <Legend />
            <Line type="monotone" dataKey="compra" name="Compra oficial" stroke="#0e7c66" strokeWidth={2} dot={false} />
            <Line type="monotone" dataKey="venta" name="Venta oficial" stroke="#1f4a94" strokeWidth={2} dot={false} />
            {verDivisape && (
              <Line type="monotone" dataKey="divisapeCompra" name="Compra DivisaPE" stroke="#0e7c66" strokeWidth={2} strokeDasharray="6 4" dot={false} />
            )}
            {verDivisape && (
              <Line type="monotone" dataKey="divisapeVenta" name="Venta DivisaPE" stroke="#1f4a94" strokeWidth={2} strokeDasharray="6 4" dot={false} />
            )}
          </LineChart>
        </ResponsiveContainer>
      </div>
      <p className="hint mt-2">
        Línea continua: tasa oficial publicada por el BCRP (sistema bancario SBS). Línea punteada: tasa que ofrecería DivisaPE
        aplicando hoy su margen simulado; no es un dato histórico de DivisaPE.
      </p>
    </>
  );
}

export function EvolucionPanel({ ofrecidas }: { ofrecidas: TasasOfrecidas | null }) {
  const [dias, setDias] = useState(90);

  return (
    <section className="card panel" aria-labelledby="t-evolucion">
      <div className="card-body">
        <div className="panel-head">
          <PanelTitulo
            icono="bi-graph-up"
            id="t-evolucion"
            titulo="Evolución del tipo de cambio"
            descripcion="Compra y venta oficiales publicadas por el BCRP, día a día."
          />
          <div className="btn-group btn-group-sm" role="group" aria-label="Periodo del gráfico">
            {RANGOS.map((r) => (
              <button
                key={r.dias}
                type="button"
                className={"btn " + (dias === r.dias ? "btn-primary" : "btn-outline-secondary")}
                aria-pressed={dias === r.dias}
                onClick={() => setDias(r.dias)}
              >
                {r.texto}
              </button>
            ))}
          </div>
        </div>
        <Grafico key={dias} dias={dias} ofrecidas={ofrecidas} />
      </div>
    </section>
  );
}
