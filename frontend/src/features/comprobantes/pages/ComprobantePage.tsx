import { Link, useParams } from "react-router-dom";
import { MensajeError, PanelTitulo } from "@/shared/components";
import { dinero, fechaOperacion } from "@/shared/utils/format";
import { useConsulta } from "@/shared/utils/useConsulta";
import { comprobantesApi } from "../api";
import type { Comprobante } from "../types";

function aTexto(c: Comprobante): string {
  return [
    `COMPROBANTE ${c.numero}`,
    c.aviso,
    "",
    `Fecha de emisión: ${fechaOperacion(c.fechaEmision)}`,
    `Orden: ${c.ordenId}`,
    `Importe enviado: ${dinero(c.importeOrigen)} ${c.monedaOrigen}`,
    `Comisión: ${dinero(c.comision)} ${c.monedaOrigen}`,
    `Importe convertido: ${dinero(c.importeNeto)} ${c.monedaOrigen}`,
    `Tasa de DivisaPE: ${c.tasaOfrecida.toFixed(3)}`,
    `Importe recibido: ${dinero(c.importeDestino)} ${c.monedaDestino}`,
    `Cuenta de envío: ${c.cuentaOrigen}`,
    `Cuenta de recepción: ${c.cuentaDestino}`,
    `Referencia del pago: ${c.referenciaPago}`,
    `Referencia del desembolso: ${c.referenciaDesembolso}`,
    "",
  ].join("\n");
}

function descargar(c: Comprobante) {
  const url = URL.createObjectURL(new Blob([aTexto(c)], { type: "text/plain;charset=utf-8" }));
  const enlace = document.createElement("a");
  enlace.href = url;
  enlace.download = `comprobante-${c.numero}.txt`;
  enlace.click();
  URL.revokeObjectURL(url);
}

export function ComprobantePage() {
  const { id = "" } = useParams();
  const { datos: c, error, cargando } = useConsulta(() => comprobantesApi.deLaOrden(id), true, id);

  return (
    <section className="card panel cotizacion-panel" aria-labelledby="t-comprobante">
      <div className="card-body">
        <div className="panel-head">
          <PanelTitulo
            icono="bi-receipt"
            id="t-comprobante"
            titulo="Comprobante"
            descripcion="Constancia de la operación simulada."
          />
          <Link className="btn btn-outline-secondary btn-sm" to={`/ordenes/${encodeURIComponent(id)}`}>Ver la orden</Link>
        </div>
        <div className="estado" aria-live="polite">{cargando && "Cargando el comprobante..."}</div>
        <MensajeError texto={error} className="" />
        {c && (
          <>
            <div className="aviso-simulacion" role="note">
              <i className="bi bi-exclamation-triangle" aria-hidden="true" /> <strong>Simulación académica.</strong>{" "}
              Este comprobante no tiene validez tributaria ni financiera. No se movió dinero real.
            </div>
            <div className="cotizacion-total">
              <span className="hint">Comprobante {c.numero}</span>
              <div className="grande">{dinero(c.importeDestino)} {c.monedaDestino}</div>
              <span className="hint">por {dinero(c.importeOrigen)} {c.monedaOrigen}</span>
            </div>
            <dl className="desglose">
              <div><dt>Importe enviado</dt><dd>{dinero(c.importeOrigen)} {c.monedaOrigen}</dd></div>
              <div><dt>Comisión</dt><dd>- {dinero(c.comision)} {c.monedaOrigen}</dd></div>
              <div><dt>Importe convertido</dt><dd>{dinero(c.importeNeto)} {c.monedaOrigen}</dd></div>
              <div><dt>Tasa de DivisaPE</dt><dd>{c.tasaOfrecida.toFixed(3)}</dd></div>
              <div className="total"><dt>Importe recibido</dt><dd>{dinero(c.importeDestino)} {c.monedaDestino}</dd></div>
              <div><dt>Cuenta de envío</dt><dd>{c.cuentaOrigen}</dd></div>
              <div><dt>Cuenta de recepción</dt><dd>{c.cuentaDestino}</dd></div>
              <div><dt>Referencia del pago</dt><dd className="codigo">{c.referenciaPago}</dd></div>
              <div><dt>Referencia del desembolso</dt><dd className="codigo">{c.referenciaDesembolso}</dd></div>
              <div><dt>Emitido</dt><dd>{fechaOperacion(c.fechaEmision)}</dd></div>
              <div><dt>Orden</dt><dd className="codigo">{c.ordenId}</dd></div>
            </dl>
            <div className="acciones">
              <button type="button" className="btn btn-primary" onClick={() => descargar(c)}>
                <i className="bi bi-download" /> Descargar comprobante
              </button>
              <Link className="btn btn-outline-secondary" to="/historial">Ver historial</Link>
            </div>
          </>
        )}
      </div>
    </section>
  );
}
