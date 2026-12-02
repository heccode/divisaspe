import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import { useCuentaRegresiva, formatoCuenta } from "@/features/cotizaciones/useCuentaRegresiva";
import { EstadoOrdenBadge } from "@/features/ordenes/components/EstadoOrdenBadge";
import { BotonCarga, MensajeError, PanelTitulo } from "@/shared/components";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import type { Moneda } from "@/shared/types/comun";
import { dinero, fechaOperacion } from "@/shared/utils/format";
import { useConsulta } from "@/shared/utils/useConsulta";
import { useEnvio } from "@/shared/utils/useEnvio";
import { pagosApi } from "../api";
import { PasosProceso } from "../components/PasosProceso";

type Escenario = "EXITO" | "PAGO_RECHAZADO" | "DESEMBOLSO_RECHAZADO";

const pausa = (ms: number) => new Promise<void>((r) => setTimeout(r, ms));

export function PagoOrdenPage() {
  const { id = "" } = useParams();
  const { toast } = useNotificaciones();
  const { datos: liq, setDatos, error, cargando, recargar } = useConsulta(async () => {
    const estado = await pagosApi.estado(id);
    if (estado.orden.estado !== "PENDIENTE_PAGO" || estado.instrucciones) return estado;
    return pagosApi.instrucciones(id);
  }, true, id);
  const orden = liq?.orden ?? null;
  const restantes = useCuentaRegresiva(
    liq,
    orden?.segundosParaPagar ?? 0,
    orden?.estado === "PENDIENTE_PAGO",
    () => void recargar(),
  );
  const envio = useEnvio();
  const [procesando, setProcesando] = useState<"pago" | "desembolso" | null>(null);
  const [importe, setImporte] = useState<string | null>(null);
  const [moneda, setMoneda] = useState<Moneda | null>(null);
  const [escenario, setEscenario] = useState<Escenario>("EXITO");
  const [rechazarDesembolso, setRechazarDesembolso] = useState(false);

  const desembolsar = async (rechazar: boolean) => {
    setProcesando("desembolso");
    await pausa(1200);
    const r = await envio.ejecutar(() => pagosApi.liquidar(id, rechazar ? "RECHAZAR" : "APROBAR"));
    setProcesando(null);
    if (!r) {
      void recargar();
      return;
    }
    setDatos(r);
    if (r.orden.estado === "COMPLETADA") toast("Orden completada (simulación).");
    else toast("El banco simulado rechazó el desembolso. Puedes reintentarlo.", true);
  };

  const confirmarPago = async () => {
    if (!orden || !liq?.instrucciones || restantes <= 0 || procesando) return;
    const monto = (importe ?? dinero(orden.importeOrigen)).trim().replace(",", ".");
    const valor = Number(monto);
    if (!/^\d+(\.\d{1,2})?$/.test(monto) || !(valor > 0)) {
      envio.setError("Ingresa un importe mayor que cero con hasta dos decimales.");
      return;
    }
    setProcesando("pago");
    await pausa(900);
    const r = await envio.ejecutar(() => pagosApi.pagar(id, {
      importe: valor,
      moneda: moneda ?? orden.monedaOrigen,
      resultadoSimulado: escenario === "PAGO_RECHAZADO" ? "RECHAZAR" : "APROBAR",
    }));
    if (!r) {
      setProcesando(null);
      void recargar();
      return;
    }
    setDatos(r);
    if (r.orden.estado === "PAGO_CONFIRMADO") {
      await desembolsar(escenario === "DESEMBOLSO_RECHAZADO");
    } else {
      setProcesando(null);
      toast("El pago fue rechazado. La orden sigue pendiente.", true);
    }
  };

  const ins = liq?.instrucciones ?? null;

  return (
    <section className="card panel cotizacion-panel" aria-labelledby="t-pago">
      <div className="card-body">
        <div className="panel-head">
          <PanelTitulo
            icono="bi-credit-card-2-front"
            id="t-pago"
            titulo="Pago de tu orden"
            descripcion="Instrucciones, confirmación y desembolso, todo simulado."
          />
          <Link className="btn btn-outline-secondary btn-sm" to={`/ordenes/${encodeURIComponent(id)}`}>Ver la orden</Link>
        </div>
        <div className="estado" aria-live="polite">{cargando && !liq && "Preparando las instrucciones de pago..."}</div>
        <MensajeError texto={error} className="" />
        {error && <p className="hint mt-2 mb-0"><Link to="/ordenes">Volver a mis órdenes</Link></p>}

        {liq && orden && (
          <>
            <div className="aviso-simulacion" role="note">
              <i className="bi bi-exclamation-triangle" aria-hidden="true" /> <strong>Simulación académica.</strong>{" "}
              {liq.aviso.replace("SIMULACIÓN ACADÉMICA: ", "")}
            </div>

            <div className="cotizacion-cabecera">
              <EstadoOrdenBadge estado={orden.estado} />
              {restantes > 0 && (
                <div className={"vigencia" + (restantes <= 60 ? " urgente" : "")} role="timer" aria-live="off">
                  <i className="bi bi-hourglass-split" /> Tiempo para pagar <strong>{formatoCuenta(restantes)}</strong>
                </div>
              )}
            </div>

            <div className="cotizacion-total">
              <span className="hint">Debes transferir (de forma simulada)</span>
              <div className="grande">{dinero(orden.importeOrigen)} {orden.monedaOrigen}</div>
              <span className="hint">y recibirás {dinero(orden.importeFinal)} {orden.monedaDestino}</span>
            </div>

            {ins && (
              <>
                <h3 className="subtitulo">Instrucciones de pago (ficticias)</h3>
                <dl className="desglose">
                  <div><dt>Beneficiario</dt><dd>{ins.beneficiario}</dd></div>
                  <div><dt>Banco</dt><dd>{ins.banco}</dd></div>
                  <div><dt>Cuenta</dt><dd className="codigo">{ins.cuenta}</dd></div>
                  <div><dt>CCI</dt><dd className="codigo">{ins.cci}</dd></div>
                  <div><dt>Referencia</dt><dd className="codigo">{ins.referencia}</dd></div>
                  <div><dt>Concepto</dt><dd className="codigo">{ins.concepto}</dd></div>
                  <div className="total"><dt>Importe</dt><dd>{dinero(ins.importe)} {ins.moneda}</dd></div>
                  <div><dt>Vigentes hasta</dt><dd>{fechaOperacion(ins.fechaVencimiento)}</dd></div>
                </dl>
              </>
            )}

            {(procesando || liq.pagos.length > 0 || orden.estado !== "PENDIENTE_PAGO") && (
              <>
                <h3 className="subtitulo">Procesamiento</h3>
                <PasosProceso liq={liq} procesando={procesando} />
              </>
            )}

            <MensajeError texto={envio.error} />

            {orden.estado === "PENDIENTE_PAGO" && ins && restantes > 0 && (
              <form className="form-orden mt-3" onSubmit={(e) => { e.preventDefault(); void confirmarPago(); }}>
                <h3 className="subtitulo">Confirmar la transferencia simulada</h3>
                <p className="hint mb-0">
                  No se transfiere dinero real. Indica lo que dices haber transferido: el sistema valida que el importe y la moneda
                  coincidan con los de la orden.
                </p>
                <div className="row g-2">
                  <div className="col-sm-7">
                    <div className="form-floating">
                      <input id="pago-importe" className="form-control" inputMode="decimal" placeholder="Importe"
                        value={importe ?? dinero(orden.importeOrigen)} onChange={(e) => setImporte(e.target.value)}
                        disabled={procesando !== null} />
                      <label htmlFor="pago-importe">Importe transferido</label>
                    </div>
                  </div>
                  <div className="col-sm-5">
                    <div className="form-floating">
                      <select id="pago-moneda" className="form-select" value={moneda ?? orden.monedaOrigen}
                        onChange={(e) => setMoneda(e.target.value as Moneda)} disabled={procesando !== null}>
                        <option value="USD">USD</option>
                        <option value="PEN">PEN</option>
                      </select>
                      <label htmlFor="pago-moneda">Moneda</label>
                    </div>
                  </div>
                </div>
                <div className="form-floating">
                  <select id="pago-escenario" className="form-select" value={escenario}
                    onChange={(e) => setEscenario(e.target.value as Escenario)} disabled={procesando !== null}>
                    <option value="EXITO">Operación exitosa</option>
                    <option value="PAGO_RECHAZADO">El banco simulado rechaza la transferencia</option>
                    <option value="DESEMBOLSO_RECHAZADO">El pago se confirma y el desembolso es rechazado</option>
                  </select>
                  <label htmlFor="pago-escenario">Resultado de la simulación</label>
                </div>
                <div className="acciones">
                  <BotonCarga type="submit" className="btn btn-primary btn-lg" cargando={procesando !== null}>
                    <i className="bi bi-send-check" /> Confirmar pago simulado
                  </BotonCarga>
                </div>
              </form>
            )}

            {orden.estado === "PAGO_CONFIRMADO" && (
              <div className="mt-3">
                {liq.desembolso?.estado === "RECHAZADO" && !procesando && (
                  <div className="msg error mt-0">
                    <strong>Desembolso rechazado.</strong> {liq.desembolso.motivoRechazo} Tu pago sigue confirmado: puedes reintentar.
                  </div>
                )}
                <div className="form-orden mt-3">
                  <div className="form-floating">
                    <select id="desembolso-resultado" className="form-select" value={rechazarDesembolso ? "RECHAZAR" : "APROBAR"}
                      onChange={(e) => setRechazarDesembolso(e.target.value === "RECHAZAR")} disabled={procesando !== null}>
                      <option value="APROBAR">El banco simulado aprueba el desembolso</option>
                      <option value="RECHAZAR">El banco simulado rechaza el desembolso</option>
                    </select>
                    <label htmlFor="desembolso-resultado">Resultado de la simulación</label>
                  </div>
                  <div className="acciones mt-0">
                    <BotonCarga type="button" className="btn btn-primary btn-lg" cargando={procesando !== null}
                      onClick={() => void desembolsar(rechazarDesembolso)}>
                      <i className="bi bi-cash-coin" /> {liq.desembolso ? "Reintentar desembolso" : "Procesar desembolso"}
                    </BotonCarga>
                  </div>
                </div>
              </div>
            )}

            {orden.estado === "COMPLETADA" && liq.desembolso && (
              <div className="msg ok mt-3" aria-live="polite">
                <strong>Operación completada (simulación).</strong>{" "}
                Se abonaron {dinero(liq.desembolso.importe)} {liq.desembolso.moneda} en {liq.desembolso.destino}.
                <em>Referencia del desembolso: {liq.desembolso.referencia}</em>
                <div className="acciones">
                  <Link className="btn btn-primary" to={`/ordenes/${encodeURIComponent(id)}/comprobante`}>
                    <i className="bi bi-receipt" /> Ver comprobante
                  </Link>
                  <Link className="btn btn-outline-secondary" to="/historial">Ver historial</Link>
                </div>
              </div>
            )}

            {(orden.estado === "VENCIDA" || orden.estado === "CANCELADA") && (
              <div className="estado mt-3">
                {orden.estado === "VENCIDA" ? "El plazo para pagar terminó y la orden venció." : "Esta orden fue cancelada."}{" "}
                <Link to="/">Generar una nueva cotización</Link>
              </div>
            )}

            {liq.pagos.length > 0 && (
              <>
                <h3 className="subtitulo">Intentos de pago</h3>
                <ul className="intentos">
                  {liq.pagos.map((p) => (
                    <li key={p.id}>
                      <span className={`badge ${p.estado === "CONFIRMADO" ? "orden-completada" : "orden-vencida"}`}>
                        {p.estado === "CONFIRMADO" ? "Confirmado" : "Rechazado"}
                      </span>
                      <span>{dinero(p.importe)} {p.moneda} · {fechaOperacion(p.fecha)}</span>
                      <span className="hint">{p.estado === "CONFIRMADO" ? `Ref. ${p.referencia}` : p.motivoRechazo}</span>
                    </li>
                  ))}
                </ul>
              </>
            )}
          </>
        )}
      </div>
    </section>
  );
}
