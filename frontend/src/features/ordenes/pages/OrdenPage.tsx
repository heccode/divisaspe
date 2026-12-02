import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import { useCuentaRegresiva } from "@/features/cotizaciones/useCuentaRegresiva";
import { BotonCarga, MensajeError, Modal, PanelTitulo } from "@/shared/components";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import { useConsulta } from "@/shared/utils/useConsulta";
import { useEnvio } from "@/shared/utils/useEnvio";
import { ordenesApi } from "../api";
import { OrdenResumen } from "../components/OrdenResumen";

const CIERRE = {
  VENCIDA: "El plazo para pagar terminó y la orden venció. Puedes generar una nueva cotización.",
  CANCELADA: "Cancelaste esta orden. La cotización usada no se puede volver a utilizar.",
} as const;

export function OrdenPage() {
  const { id = "" } = useParams();
  const { toast } = useNotificaciones();
  const { datos: orden, setDatos, error, cargando, recargar } = useConsulta(() => ordenesApi.orden(id), true, id);
  const restantes = useCuentaRegresiva(
    orden,
    orden?.segundosParaPagar ?? 0,
    orden?.estado === "PENDIENTE_PAGO",
    () => void recargar(),
  );
  const envio = useEnvio();
  const [confirmando, setConfirmando] = useState(false);

  const cancelar = async () => {
    const nueva = await envio.ejecutar(() => ordenesApi.cancelarOrden(id));
    setConfirmando(false);
    if (nueva) {
      setDatos(nueva);
      toast("Orden cancelada.");
    } else {
      void recargar();
    }
  };

  return (
    <section className="card panel cotizacion-panel" aria-labelledby="t-orden-det">
      <div className="card-body">
        <div className="panel-head">
          <PanelTitulo
            icono="bi-bag-check"
            id="t-orden-det"
            titulo="Orden de cambio"
            descripcion="Las condiciones que aceptaste, con tus cuentas y su estado."
          />
          <Link className="btn btn-outline-secondary btn-sm" to="/ordenes">Mis órdenes</Link>
        </div>
        <div className="estado" aria-live="polite">{cargando && !orden && "Cargando la orden..."}</div>
        <MensajeError texto={error} className="" />
        {orden && (
          <>
            <OrdenResumen orden={orden} restantes={restantes} />
            <MensajeError texto={envio.error} />

            {orden.estado === "PENDIENTE_PAGO" && (
              <>
                <div className="msg ok mt-3">
                  <strong>Tu orden está creada.</strong>{" "}
                  <span>Queda esperando el pago. Puedes pagarla ahora de forma simulada o cancelarla mientras no venza el plazo.</span>
                </div>
                <div className="acciones">
                  <Link className="btn btn-primary btn-lg" to={`/ordenes/${encodeURIComponent(id)}/pago`}>
                    <i className="bi bi-credit-card-2-front" /> Pagar (simulación)
                  </Link>
                </div>
                {orden.cancelable && (
                  <div className="acciones mt-2">
                    <BotonCarga type="button" className="btn btn-outline-secondary btn-lg" cargando={envio.cargando}
                      onClick={() => setConfirmando(true)}>
                      Cancelar orden
                    </BotonCarga>
                  </div>
                )}
              </>
            )}
            {orden.estado === "PAGO_CONFIRMADO" && (
              <>
                <div className="msg ok mt-3">
                  <strong>Pago confirmado.</strong> Falta el desembolso simulado para completar la orden.
                </div>
                <div className="acciones">
                  <Link className="btn btn-primary btn-lg" to={`/ordenes/${encodeURIComponent(id)}/pago`}>Continuar con el desembolso</Link>
                </div>
              </>
            )}
            {orden.estado === "COMPLETADA" && (
              <>
                <div className="msg ok mt-3"><strong>Orden completada.</strong> El desembolso simulado ya se realizó.</div>
                <div className="acciones">
                  <Link className="btn btn-primary btn-lg" to={`/ordenes/${encodeURIComponent(id)}/comprobante`}>
                    <i className="bi bi-receipt" /> Ver comprobante
                  </Link>
                  <Link className="btn btn-outline-secondary btn-lg" to={`/ordenes/${encodeURIComponent(id)}/pago`}>Ver el pago</Link>
                </div>
              </>
            )}
            {(orden.estado === "VENCIDA" || orden.estado === "CANCELADA") && (
              <div className="estado mt-3">
                {CIERRE[orden.estado]} <Link to="/">Generar una nueva cotización</Link>
              </div>
            )}
          </>
        )}
      </div>

      <Modal abierto={confirmando} titulo="¿Cancelar esta orden?" tituloId="m-cancelar-orden"
        onCerrar={() => setConfirmando(false)}>
        <div className="modal-app-cuerpo">
          La orden se cancelará y la cotización que usaste no se podrá volver a utilizar. Si aún quieres cambiar, tendrás que
          generar una nueva cotización con la tasa del momento.
        </div>
        <div className="modal-app-pie">
          <button type="button" className="btn btn-outline-secondary" onClick={() => setConfirmando(false)}>
            Mantener la orden
          </button>
          <BotonCarga type="button" className="btn btn-primary" cargando={envio.cargando} onClick={() => void cancelar()}>
            Sí, cancelar
          </BotonCarga>
        </div>
      </Modal>
    </section>
  );
}
