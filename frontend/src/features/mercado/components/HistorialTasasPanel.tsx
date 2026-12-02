import { useState, type FormEvent } from "react";
import { BotonCarga, MensajeError, PanelTitulo } from "@/shared/components";
import { useEnvio } from "@/shared/utils/useEnvio";
import { mercadoApi } from "../api";
import type { CodigoFuente, HistorialTasas } from "../types";
import { fechaCorta } from "@/shared/utils/format";

const hoy = () => new Date().toISOString().slice(0, 10);
const hace = (dias: number) => new Date(Date.now() - dias * 86_400_000).toISOString().slice(0, 10);
const tasa = (v: number | null) => (v == null ? "-" : v.toFixed(3));

export function HistorialTasasPanel() {
  const [fuente, setFuente] = useState<CodigoFuente>("BCRPData");
  const [desde, setDesde] = useState(hace(14));
  const [hasta, setHasta] = useState(hoy());
  const [resultado, setResultado] = useState<HistorialTasas | null>(null);
  const envio = useEnvio();

  const consultar = async (ev?: FormEvent) => {
    ev?.preventDefault();
    if (desde > hasta) {
      envio.setError("La fecha inicial no puede ser posterior a la final.");
      return;
    }
    const r = await envio.ejecutar(() => mercadoApi.historial(fuente, desde, hasta));
    if (r) setResultado(r);
  };

  const cambiarFuente = (nueva: CodigoFuente) => {
    setFuente(nueva);
    setResultado(null);
    setDesde(hace(nueva === "BCRPData" ? 14 : 730));
  };

  const diaria = fuente === "BCRPData";

  return (
    <section className="card panel" aria-labelledby="t-historial-tasas">
      <div className="card-body">
        <PanelTitulo
          className="mb-3"
          icono="bi-calendar-range"
          id="t-historial-tasas"
          titulo="Consulta por fecha o rango"
          descripcion="Elige la fuente y el periodo. Los días sin publicación (fines de semana, feriados) no aparecen."
        />
        <form className="filtros-tasas" noValidate onSubmit={(ev) => void consultar(ev)}>
          <div className="form-floating">
            <select id="f-fuente" className="form-select" value={fuente} onChange={(e) => cambiarFuente(e.target.value as CodigoFuente)}>
              <option value="BCRPData">BCRP (diaria)</option>
              <option value="US_TREASURY">Tesoro de EE. UU. (trimestral)</option>
            </select>
            <label htmlFor="f-fuente">Fuente</label>
          </div>
          <div className="form-floating">
            <input id="f-desde" className="form-control" type="date" max={hasta} value={desde} onChange={(e) => setDesde(e.target.value)} />
            <label htmlFor="f-desde">Desde</label>
          </div>
          <div className="form-floating">
            <input id="f-hasta" className="form-control" type="date" max={hoy()} value={hasta} onChange={(e) => setHasta(e.target.value)} />
            <label htmlFor="f-hasta">Hasta</label>
          </div>
          <BotonCarga type="submit" className="btn btn-primary" cargando={envio.cargando}>
            <i className="bi bi-search" /> Consultar
          </BotonCarga>
        </form>

        <MensajeError texto={envio.error} />
        {resultado && (
          <div className="mt-3">
            <p className="hint mb-2">
              {resultado.nombreFuente} · {resultado.cantidad} {resultado.cantidad === 1 ? "registro" : "registros"} del {fechaCorta(resultado.desde)} al {fechaCorta(resultado.hasta)}
            </p>
            {!resultado.actualizado && <div className="estado error mb-2">{resultado.aviso}</div>}
            {resultado.cantidad === 0 ? (
              <div className="estado">No hay tasas publicadas en este periodo.</div>
            ) : (
              <div className="table-responsive tabla-alta">
                <table className="table tabla-mercado align-middle mb-0">
                  <thead>
                    <tr>
                      <th>Fecha</th>
                      {diaria ? <><th>Compra</th><th>Venta</th><th>Punto medio</th></> : <th>Tasa única</th>}
                    </tr>
                  </thead>
                  <tbody>
                    {[...resultado.tasas].reverse().map((t) => (
                      <tr key={t.fecha}>
                        <td>{fechaCorta(t.fecha)}</td>
                        {diaria ? <><td>{tasa(t.compra)}</td><td>{tasa(t.venta)}</td><td>{tasa(t.referencia)}</td></> : <td>{tasa(t.tasaUnica)}</td>}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        )}
      </div>
    </section>
  );
}
