import { useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "@/features/auth/AuthContext";
import { bancosApi } from "@/features/bancos/api";
import { cotizacionesApi } from "@/features/cotizaciones/api";
import { CotizacionResumen } from "@/features/cotizaciones/components/CotizacionResumen";
import { EstadoBadge } from "@/features/cotizaciones/components/EstadoBadge";
import { useCuentaRegresiva } from "@/features/cotizaciones/useCuentaRegresiva";
import { BotonCarga, MensajeError, PanelTitulo } from "@/shared/components";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import { dinero, fechaOperacion } from "@/shared/utils/format";
import { useConsulta } from "@/shared/utils/useConsulta";
import { useEnvio } from "@/shared/utils/useEnvio";
import { ordenesApi } from "../api";
import { etiquetaCuenta } from "../components/DatosCuenta";

// Paso 1: elegir una cotizacion aceptada. Paso 2: elegir cuentas y confirmar las condiciones.
function ElegirCotizacion() {
  const { usuario } = useAuth();
  const { datos, error, cargando } = useConsulta(() => cotizacionesApi.listar(usuario!.id), usuario !== null);
  const abiertas = (datos ?? []).filter((c) => c.estado === "ACEPTADA" || c.estado === "VIGENTE");

  return (
    <section className="card panel cotizacion-panel" aria-labelledby="t-elegir">
      <div className="card-body">
        <PanelTitulo
          icono="bi-receipt"
          id="t-elegir"
          titulo="Elige una cotización"
          descripcion="Una orden se crea con una cotización aceptada y vigente."
        />
        <div className="estado" aria-live="polite">
          {cargando && "Buscando tus cotizaciones..."}
          {!cargando && !error && abiertas.length === 0 && (
            <>No tienes cotizaciones vigentes. <Link to="/">Genera una desde el conversor</Link>.</>
          )}
        </div>
        <MensajeError texto={error} className="" />
        {abiertas.length > 0 && (
          <ul className="lista-cotizaciones">
            {abiertas.map((c) => (
              <li key={c.id}>
                <div>
                  <strong>{dinero(c.importeOrigen)} {c.monedaOrigen} → {dinero(c.importeFinal)} {c.monedaDestino}</strong>
                  <span className="hint d-block">Emitida {fechaOperacion(c.fechaEmision)} · vence {fechaOperacion(c.fechaVencimiento)}</span>
                </div>
                <EstadoBadge estado={c.estado} />
                {c.estado === "ACEPTADA" ? (
                  <Link className="btn btn-primary btn-sm" to={`/ordenes/nueva?cotizacion=${c.id}`}>Elegir</Link>
                ) : (
                  <Link className="btn btn-outline-primary btn-sm" to={`/cotizaciones/${c.id}`}>Aceptar primero</Link>
                )}
              </li>
            ))}
          </ul>
        )}
      </div>
    </section>
  );
}

function CrearOrden({ cotizacionId }: { cotizacionId: string }) {
  const { usuario } = useAuth();
  const navegar = useNavigate();
  const { toast } = useNotificaciones();
  const { datos: cotizacion, error, cargando, recargar } = useConsulta(() => cotizacionesApi.obtener(cotizacionId));
  const { datos: cuentas, error: errorCuentas, cargando: cargandoCuentas } = useConsulta(
    () => bancosApi.cuentas(usuario!.id), usuario !== null,
  );
  const restantes = useCuentaRegresiva(
    cotizacion,
    cotizacion?.segundosRestantes ?? 0,
    cotizacion?.estado === "VIGENTE" || cotizacion?.estado === "ACEPTADA",
    () => void recargar(),
  );
  const envio = useEnvio();
  const [origen, setOrigen] = useState("");
  const [destino, setDestino] = useState("");
  const [acepta, setAcepta] = useState(false);

  const utilizable = cotizacion?.estado === "ACEPTADA" && cotizacion.utilizable;
  const deEnvio = (cuentas ?? []).filter((c) => c.flujo === "ENVIO" && c.moneda === cotizacion?.monedaOrigen);
  const deRecepcion = (cuentas ?? []).filter((c) => c.flujo === "RECEPCION" && c.moneda === cotizacion?.monedaDestino);
  const origenElegido = origen || (deEnvio.length === 1 ? String(deEnvio[0].id) : "");
  const destinoElegido = destino || (deRecepcion.length === 1 ? String(deRecepcion[0].id) : "");
  const verificada = usuario?.estado === "ACTIVA";
  const listo = verificada && restantes > 0 && utilizable && origenElegido !== "" && destinoElegido !== "" && acepta;

  const crear = async () => {
    if (!cotizacion || !listo) return;
    const orden = await envio.ejecutar(() =>
      ordenesApi.crearOrden({
        cotizacionId: cotizacion.id,
        cuentaOrigenId: Number(origenElegido),
        cuentaDestinoId: Number(destinoElegido),
        aceptaCondiciones: acepta,
      }),
    );
    if (orden) {
      toast("Orden creada. Queda pendiente de pago.");
      navegar(`/ordenes/${orden.id}`);
    }
  };

  return (
    <section className="card panel cotizacion-panel" aria-labelledby="t-nueva">
      <div className="card-body">
        <div className="panel-head">
          <PanelTitulo
            icono="bi-arrow-right-circle"
            id="t-nueva"
            titulo="Crear orden de cambio"
            descripcion="Se usarán las condiciones de tu cotización aceptada, sin recalcular."
          />
          <Link className="btn btn-outline-secondary btn-sm" to={`/cotizaciones/${cotizacionId}`}>Ver cotización</Link>
        </div>
        <div className="estado" aria-live="polite">{cargando && !cotizacion && "Verificando tu cotización..."}</div>
        <MensajeError texto={error} className="" />
        {cotizacion && (
          <>
            <CotizacionResumen cotizacion={cotizacion} restantes={restantes} />
            {!utilizable ? (
              <div className="estado error mt-3">
                {cotizacion.estado === "VIGENTE"
                  ? "Primero tienes que aceptar la cotización."
                  : "Esta cotización ya no se puede usar para una orden."}{" "}
                <Link to={`/cotizaciones/${cotizacion.id}`}>Volver a la cotización</Link>
              </div>
            ) : (
              <form className="form-orden" noValidate onSubmit={(ev) => { ev.preventDefault(); void crear(); }}>
                {!verificada && (
                  <p className="estado error">Activa tu cuenta desde <Link to="/perfil">Mi perfil</Link> para crear la orden.</p>
                )}
                <h3 className="subtitulo">Tus cuentas</h3>
                {cargandoCuentas && <p className="hint" role="status">Cargando tus cuentas...</p>}
                <MensajeError texto={errorCuentas} />
                <div className="form-floating">
                  <select id="o-origen" className="form-select" value={origenElegido} onChange={(e) => setOrigen(e.target.value)}>
                    <option value="">Elige la cuenta desde la que envías {cotizacion.monedaOrigen}</option>
                    {deEnvio.map((c) => <option key={c.id} value={c.id}>{etiquetaCuenta(c)}</option>)}
                  </select>
                  <label htmlFor="o-origen">Cuenta de envío ({cotizacion.monedaOrigen})</label>
                </div>
                <div className="form-floating">
                  <select id="o-destino" className="form-select" value={destinoElegido} onChange={(e) => setDestino(e.target.value)}>
                    <option value="">Elige la cuenta en la que recibes {cotizacion.monedaDestino}</option>
                    {deRecepcion.map((c) => <option key={c.id} value={c.id}>{etiquetaCuenta(c)}</option>)}
                  </select>
                  <label htmlFor="o-destino">Cuenta de recepción ({cotizacion.monedaDestino})</label>
                </div>
                {cuentas && (deEnvio.length === 0 || deRecepcion.length === 0) && (
                  <p className="hint mb-0">
                    Te falta registrar {deEnvio.length === 0 && <>una cuenta de <strong>envío en {cotizacion.monedaOrigen}</strong></>}
                    {deEnvio.length === 0 && deRecepcion.length === 0 && " y "}
                    {deRecepcion.length === 0 && <>una cuenta de <strong>recepción en {cotizacion.monedaDestino}</strong></>}.{" "}
                    <Link to="/cuentas-bancarias">Ir a mis cuentas</Link>
                  </p>
                )}

                <div className="form-check mt-3">
                  <input id="o-acepta" className="form-check-input" type="checkbox" checked={acepta}
                    onChange={(e) => setAcepta(e.target.checked)} />
                  <label className="form-check-label" htmlFor="o-acepta">
                    Confirmo las condiciones: envío <strong>{dinero(cotizacion.importeOrigen)} {cotizacion.monedaOrigen}</strong> y
                    recibo <strong>{dinero(cotizacion.importeFinal)} {cotizacion.monedaDestino}</strong> con la tasa
                    de {cotizacion.tasaOfrecida.toFixed(3)}.
                  </label>
                </div>
                <MensajeError texto={envio.error} />
                <div className="acciones">
                  <BotonCarga type="submit" className="btn btn-primary btn-lg" cargando={envio.cargando} disabled={!listo}>
                    <i className="bi bi-check2-circle" /> Crear orden de cambio
                  </BotonCarga>
                </div>
              </form>
            )}
          </>
        )}
      </div>
    </section>
  );
}

export function NuevaOrdenPage() {
  const [parametros] = useSearchParams();
  const id = parametros.get("cotizacion");
  return id ? <CrearOrden key={id} cotizacionId={id} /> : <ElegirCotizacion />;
}
