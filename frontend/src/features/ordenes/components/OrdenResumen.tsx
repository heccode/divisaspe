import { dinero, fechaOperacion, fechaCorta } from "@/shared/utils/format";
import { formatoCuenta } from "@/features/cotizaciones/useCuentaRegresiva";
import type { Orden } from "../types";
import { DatosCuenta } from "./DatosCuenta";
import { EstadoOrdenBadge } from "./EstadoOrdenBadge";

// Condiciones, cuentas y fechas de una orden. Todo viene guardado en la orden: no se recalcula.
export function OrdenResumen({ orden: o, restantes }: { orden: Orden; restantes: number }) {
  return (
    <>
      <div className="cotizacion-cabecera">
        <EstadoOrdenBadge estado={o.estado} />
        {restantes > 0 && (
          <div className={"vigencia" + (restantes <= 60 ? " urgente" : "")} role="timer" aria-live="off">
            <i className="bi bi-hourglass-split" /> Tiempo para pagar <strong>{formatoCuenta(restantes)}</strong>
          </div>
        )}
      </div>

      <div className="cotizacion-total">
        <span className="hint">Recibirás</span>
        <div className="grande">{dinero(o.importeFinal)} {o.monedaDestino}</div>
        <span className="hint">por {dinero(o.importeOrigen)} {o.monedaOrigen}</span>
      </div>

      <h3 className="subtitulo">Condiciones de la operación</h3>
      <dl className="desglose">
        <div><dt>Importe a cambiar</dt><dd>{dinero(o.importeOrigen)} {o.monedaOrigen}</dd></div>
        <div><dt>Comisión</dt><dd>- {dinero(o.comision)} {o.monedaOrigen}</dd></div>
        <div><dt>Importe que se convierte</dt><dd>{dinero(o.importeNeto)} {o.monedaOrigen}</dd></div>
        <div><dt>Tasa oficial ({o.fuente}, al {fechaCorta(o.fechaReferencia)})</dt><dd>{o.tasaOficial.toFixed(3)}</dd></div>
        <div><dt>Margen de DivisaPE</dt><dd>{o.margenPct.toFixed(2)} %</dd></div>
        <div><dt>Tasa de DivisaPE</dt><dd>{o.tasaOfrecida.toFixed(3)}</dd></div>
        <div className="total"><dt>Importe final</dt><dd>{dinero(o.importeFinal)} {o.monedaDestino}</dd></div>
      </dl>

      <h3 className="subtitulo">Cuentas</h3>
      <dl className="desglose">
        <div><dt>Envías desde</dt><dd className="cuenta"><DatosCuenta cuenta={o.cuentaOrigen} /></dd></div>
        <div><dt>Recibes en</dt><dd className="cuenta"><DatosCuenta cuenta={o.cuentaDestino} /></dd></div>
      </dl>

      <h3 className="subtitulo">Fechas</h3>
      <dl className="desglose">
        <div><dt>Orden creada</dt><dd>{fechaOperacion(o.fechaCreacion)}</dd></div>
        <div><dt>Plazo para pagar</dt><dd>{fechaOperacion(o.fechaVencimientoPago)}</dd></div>
        {o.estado !== "PENDIENTE_PAGO" && (
          <div><dt>Último cambio de estado</dt><dd>{fechaOperacion(o.fechaCambioEstado)}</dd></div>
        )}
        <div><dt>Código de la orden</dt><dd className="codigo">{o.id}</dd></div>
        <div><dt>Cotización de origen</dt><dd className="codigo">{o.cotizacionId}</dd></div>
      </dl>
      <p className="hint mt-3 mb-0">{o.mensaje}</p>
    </>
  );
}
