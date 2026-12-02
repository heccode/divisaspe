import { AvisoFrescura } from "@/features/mercado/components/AvisoFrescura";
import { dinero, fechaOperacion, fechaCorta } from "@/shared/utils/format";
import type { CotizacionEmitida } from "../types";
import { formatoCuenta } from "../useCuentaRegresiva";
import { EstadoBadge } from "./EstadoBadge";

function Vigencia({ cotizacion, restantes }: { cotizacion: CotizacionEmitida; restantes: number }) {
  const abierta = cotizacion.estado === "VIGENTE" || cotizacion.estado === "ACEPTADA";
  if (!abierta || restantes <= 0) return null;
  return (
    <div className={"vigencia" + (restantes <= 30 ? " urgente" : "")} role="timer" aria-live="off">
      <i className="bi bi-hourglass-split" /> Vigencia restante <strong>{formatoCuenta(restantes)}</strong>
    </div>
  );
}

// Importes, condiciones y vigencia de una cotizacion emitida. Todo lo que se muestra viene guardado: no se recalcula.
export function CotizacionResumen({ cotizacion: c, restantes }: { cotizacion: CotizacionEmitida; restantes: number }) {
  return (
    <>
      <div className="cotizacion-cabecera">
        <EstadoBadge estado={c.estado} />
        <Vigencia cotizacion={c} restantes={restantes} />
      </div>

      <div className="cotizacion-total">
        <span className="hint">Recibirás</span>
        <div className="grande">{dinero(c.importeFinal)} {c.monedaDestino}</div>
        <span className="hint">por {dinero(c.importeOrigen)} {c.monedaOrigen}</span>
      </div>

      <h3 className="subtitulo">Desglose de importes</h3>
      <dl className="desglose">
        <div><dt>Importe a cambiar</dt><dd>{dinero(c.importeOrigen)} {c.monedaOrigen}</dd></div>
        <div><dt>Comisión</dt><dd>- {dinero(c.comision)} {c.monedaOrigen}</dd></div>
        <div><dt>Importe que se convierte</dt><dd>{dinero(c.importeNeto)} {c.monedaOrigen}</dd></div>
        <div><dt>Tasa oficial ({c.fuente})</dt><dd>{c.tasaOficial.toFixed(3)}</dd></div>
        <div><dt>Margen de DivisaPE</dt><dd>{c.margenPct.toFixed(2)} %</dd></div>
        <div><dt>Tasa de DivisaPE</dt><dd>{c.tasaOfrecida.toFixed(3)}</dd></div>
        <div className="total"><dt>Importe final</dt><dd>{dinero(c.importeFinal)} {c.monedaDestino}</dd></div>
        <div className="aparte">
          <dt>Con la tasa oficial y sin comisión recibirías</dt>
          <dd>{dinero(c.importeReferencial)} {c.monedaDestino} (diferencia {dinero(c.diferenciaVsReferencial)})</dd>
        </div>
      </dl>

      <h3 className="subtitulo">Condiciones</h3>
      <dl className="desglose">
        <div><dt>Emitida</dt><dd>{fechaOperacion(c.fechaEmision)}</dd></div>
        <div><dt>Vence</dt><dd>{fechaOperacion(c.fechaVencimiento)}</dd></div>
        <div><dt>Fuente cambiaria</dt><dd>{c.fuente}, al {fechaCorta(c.fechaReferencia)}</dd></div>
        <div><dt>Código</dt><dd className="codigo">{c.id}</dd></div>
      </dl>
      <AvisoFrescura tasa={{ origen: c.origenDato, desactualizada: false, aviso: c.advertencia }} />
      <p className="hint mt-3 mb-0">
        Las condiciones quedan fijas mientras la cotización esté vigente: no se recalculan aunque cambie el tipo de cambio.
        {" "}{c.mensaje}
      </p>
    </>
  );
}
