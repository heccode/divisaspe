import { Link } from "react-router-dom";
import { BotonCarga, PanelTitulo } from "@/shared/components";
import { useConsulta } from "@/shared/utils/useConsulta";
import { mercadoApi } from "../api";
import { AvisoFrescura } from "./AvisoFrescura";
import { fechaCorta } from "@/shared/utils/format";

export function TipoCambioPanel() {
  const { datos, error, cargando, recargar } = useConsulta(mercadoApi.tasasActuales);
  const tc = datos?.find((t) => t.fuente === "BCRPData");
  const sinDato = tc && !tc.disponible;

  return (
    <section className="card panel h-100" aria-labelledby="t-tc">
      <div className="card-body">
        <div className="panel-head">
          <PanelTitulo
            icono="bi-graph-up-arrow"
            id="t-tc"
            titulo="Tipo de cambio"
            descripcion="Soles por cada dólar, según la SBS. Los datos vienen del BCRP."
          />
          <BotonCarga type="button" className="btn btn-outline-secondary btn-sm" cargando={cargando} onClick={() => void recargar()}>
            <i className="bi bi-arrow-clockwise" /> Actualizar
          </BotonCarga>
        </div>
        <div className={"estado" + (error || sinDato ? " error" : "")} aria-live="polite">
          {cargando ? "Consultando el tipo de cambio..." : error ?? (sinDato ? tc.aviso : null)}
        </div>
        {tc?.disponible && !cargando && !error && (
          <>
            <dl className="row g-3 datos">
              <div className="col-6"><div className="stat stat-main"><dt>Compra</dt><dd>{tc.compra}</dd></div></div>
              <div className="col-6"><div className="stat stat-main"><dt>Venta</dt><dd>{tc.venta}</dd></div></div>
              <div className="col-6"><div className="stat"><dt>Datos al</dt><dd>{fechaCorta(tc.fechaReferencia)}</dd></div></div>
              <div className="col-6"><div className="stat"><dt>Fuente</dt><dd>BCRPData</dd></div></div>
            </dl>
            <AvisoFrescura tasa={tc} />
          </>
        )}
        <Link className="enlace-resultado" to="/mercado">Ver historial, gráficos y tasa de DivisaPE</Link>
      </div>
    </section>
  );
}
