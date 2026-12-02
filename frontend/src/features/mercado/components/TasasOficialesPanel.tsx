import { BotonCarga, MensajeError, PanelTitulo } from "@/shared/components";
import { useConsulta } from "@/shared/utils/useConsulta";
import { mercadoApi } from "../api";
import type { TasaVigente } from "../types";
import { AvisoFrescura } from "./AvisoFrescura";
import { fechaCorta } from "@/shared/utils/format";

const tasa = (v: number | null) => (v == null ? "-" : v.toFixed(3));

function FuenteTarjeta({ t }: { t: TasaVigente }) {
  const diaria = t.frecuencia === "DIARIA";
  return (
    <div className="col-md-6">
      <div className="fuente-tarjeta">
        <div className="fuente-cabecera">
          <span className={"badge" + (diaria ? "" : " neutro")}>{diaria ? "Diaria" : "Trimestral"}</span>
          <h3>{t.nombreFuente}</h3>
        </div>
        {t.disponible ? (
          <>
            <dl className="fuente-datos">
              {diaria ? (
                <>
                  <div><dt>Compra</dt><dd>{tasa(t.compra)}</dd></div>
                  <div><dt>Venta</dt><dd>{tasa(t.venta)}</dd></div>
                </>
              ) : (
                <div><dt>Tasa única</dt><dd>{tasa(t.tasaUnica)}</dd></div>
              )}
              <div><dt>Fecha de referencia</dt><dd>{fechaCorta(t.fechaReferencia)}</dd></div>
              <div><dt>Antigüedad</dt><dd>{t.antiguedadDias} {t.antiguedadDias === 1 ? "día" : "días"}</dd></div>
            </dl>
            <AvisoFrescura tasa={t} />
          </>
        ) : (
          <div className="estado error">{t.aviso}</div>
        )}
      </div>
    </div>
  );
}

export function TasasOficialesPanel() {
  const { datos, error, cargando, recargar } = useConsulta(mercadoApi.tasasActuales);

  return (
    <section className="card panel" aria-labelledby="t-oficiales">
      <div className="card-body">
        <div className="panel-head">
          <PanelTitulo
            icono="bi-bank"
            id="t-oficiales"
            titulo="Tasas oficiales"
            descripcion="Datos publicados por entidades públicas, tal como los entrega cada fuente. Soles por cada dólar."
          />
          <BotonCarga type="button" className="btn btn-outline-secondary btn-sm" cargando={cargando} onClick={() => void recargar()}>
            <i className="bi bi-arrow-clockwise" /> Actualizar
          </BotonCarga>
        </div>
        <div className="estado" aria-live="polite">{cargando && "Consultando las fuentes..."}</div>
        <MensajeError texto={error} className="" />
        {datos && !cargando && <div className="row g-3">{datos.map((t) => <FuenteTarjeta key={t.fuente} t={t} />)}</div>}
      </div>
    </section>
  );
}
