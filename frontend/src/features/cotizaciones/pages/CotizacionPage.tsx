import { Link, useParams } from "react-router-dom";
import { BotonCarga, MensajeError, PanelTitulo } from "@/shared/components";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import { useConsulta } from "@/shared/utils/useConsulta";
import { useEnvio } from "@/shared/utils/useEnvio";
import { cotizacionesApi } from "../api";
import { CotizacionResumen } from "../components/CotizacionResumen";
import { useCuentaRegresiva } from "../useCuentaRegresiva";

const MOTIVO_CIERRE = {
  EXPIRADA: "Esta cotización ya venció. Genera una nueva para ver las condiciones actuales.",
  CANCELADA: "Esta cotización fue cancelada.",
  CONSUMIDA: "Esta cotización ya se usó en una orden de cambio.",
} as const;

export function CotizacionPage() {
  const { id = "" } = useParams();
  const { toast } = useNotificaciones();
  const { datos: cotizacion, setDatos, error, cargando, recargar } = useConsulta(() => cotizacionesApi.obtener(id), true, id);
  const envio = useEnvio();
  const restantes = useCuentaRegresiva(
    cotizacion,
    cotizacion?.segundosRestantes ?? 0,
    cotizacion?.estado === "VIGENTE" || cotizacion?.estado === "ACEPTADA",
    () => void recargar(),
  );

  const cambiar = async (accion: () => Promise<NonNullable<typeof cotizacion>>, aviso: string) => {
    const nueva = await envio.ejecutar(accion);
    if (nueva) {
      setDatos(nueva);
      toast(aviso);
    } else {
      void recargar();
    }
  };

  return (
    <section className="card panel cotizacion-panel" aria-labelledby="t-cotizacion">
      <div className="card-body">
        <div className="panel-head">
          <PanelTitulo
            icono="bi-receipt"
            id="t-cotizacion"
            titulo="Cotización"
            descripcion="Las condiciones de tu cambio, fijas hasta que venza."
          />
          <Link className="btn btn-outline-secondary btn-sm" to="/cotizaciones">Mis cotizaciones</Link>
        </div>
        <div className="estado" aria-live="polite">{cargando && !cotizacion && "Cargando la cotización..."}</div>
        <MensajeError texto={error} className="" />
        {cotizacion && (
          <>
            <CotizacionResumen cotizacion={cotizacion} restantes={restantes} />
            <MensajeError texto={envio.error} />

            {cotizacion.estado === "VIGENTE" && (
              <div className="acciones">
                <BotonCarga type="button" className="btn btn-primary btn-lg" cargando={envio.cargando}
                  onClick={() => void cambiar(() => cotizacionesApi.aceptar(cotizacion.id), "Cotización aceptada. Conserva estas condiciones hasta que venza.")}>
                  <i className="bi bi-check2-circle" /> Aceptar cotización
                </BotonCarga>
                <BotonCarga type="button" className="btn btn-outline-secondary btn-lg" cargando={envio.cargando}
                  onClick={() => void cambiar(() => cotizacionesApi.cancelar(cotizacion.id), "Cotización cancelada.")}>
                  Cancelar
                </BotonCarga>
              </div>
            )}

            {cotizacion.estado === "ACEPTADA" && (
              <div className="acciones">
                {cotizacion.utilizable && (
                  <Link className="btn btn-primary btn-lg" to={`/ordenes/nueva?cotizacion=${encodeURIComponent(cotizacion.id)}`}>
                    <i className="bi bi-arrow-right-circle" /> Continuar con la orden de cambio
                  </Link>
                )}
                <BotonCarga type="button" className="btn btn-outline-secondary btn-lg" cargando={envio.cargando}
                  onClick={() => void cambiar(() => cotizacionesApi.cancelar(cotizacion.id), "Cotización cancelada.")}>
                  Cancelar cotización
                </BotonCarga>
              </div>
            )}

            {cotizacion.estado in MOTIVO_CIERRE && (
              <div className="estado mt-3">
                {MOTIVO_CIERRE[cotizacion.estado as keyof typeof MOTIVO_CIERRE]}{" "}
                {cotizacion.estado === "CONSUMIDA" ? (
                  <Link to="/ordenes">Ver mis órdenes</Link>
                ) : (
                  <Link to="/">Generar una nueva cotización</Link>
                )}
              </div>
            )}
          </>
        )}
      </div>
    </section>
  );
}
