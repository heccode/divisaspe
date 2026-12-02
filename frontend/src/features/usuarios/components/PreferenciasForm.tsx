import { useEffect } from "react";
import { useForm } from "react-hook-form";
import { BotonCarga, CampoSelect, MensajeError, PanelTitulo } from "@/shared/components";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import { primerError } from "@/shared/utils/formularios";
import { useConsulta } from "@/shared/utils/useConsulta";
import { useEnvio } from "@/shared/utils/useEnvio";
import { usuariosApi } from "../api";
import type { Preferencias } from "../types";

export function PreferenciasForm({ usuarioId }: { usuarioId: number }) {
  const { register, handleSubmit, reset, getValues } = useForm<Preferencias>();
  const { exito } = useNotificaciones();
  const carga = useConsulta(() => usuariosApi.preferencias(usuarioId));
  const envio = useEnvio();

  useEffect(() => {
    if (carga.datos) reset(carga.datos);
  }, [carga.datos, reset]);

  const enviar = async (d: Preferencias) => {
    const guardado = await envio.ejecutar(() => usuariosApi.guardarPreferencias(usuarioId, d));
    if (guardado) exito("Preferencias guardadas", "Usaremos estos ajustes la próxima vez que entres.");
  };

  return (
    <section className="card panel h-100" aria-labelledby="t-pref">
      <div className="card-body">
        <PanelTitulo className="mb-3" icono="bi-sliders" id="t-pref" titulo="Preferencias" descripcion="Ajusta cómo quieres usar DivisaPE." />
        <form className="vstack gap-3" noValidate onSubmit={handleSubmit(enviar, (e) => envio.setError(primerError(e)))}>
          <div className="row g-3">
            <div className="col-12 col-md-6">
              <CampoSelect id="pref-origen" etiqueta="Moneda de origen habitual" registro={register("monedaOrigen")}>
                <option value="USD">Dólares (USD)</option>
                <option value="PEN">Soles (PEN)</option>
              </CampoSelect>
            </div>
            <div className="col-12 col-md-6">
              <CampoSelect
                id="pref-destino"
                etiqueta="Moneda de destino habitual"
                registro={register("monedaDestino", {
                  validate: (v) => v !== getValues("monedaOrigen") || "La moneda de origen y la de destino deben ser distintas.",
                })}
              >
                <option value="PEN">Soles (PEN)</option>
                <option value="USD">Dólares (USD)</option>
              </CampoSelect>
            </div>
          </div>
          <div className="form-check form-switch">
            <input className="form-check-input" type="checkbox" role="switch" id="pref-operaciones" {...register("notificarOperaciones")} />
            <label className="form-check-label" htmlFor="pref-operaciones">Avisarme por correo de mis operaciones</label>
          </div>
          <div className="form-check form-switch">
            <input className="form-check-input" type="checkbox" role="switch" id="pref-tipocambio" {...register("notificarTipoCambio")} />
            <label className="form-check-label" htmlFor="pref-tipocambio">Avisarme de cambios importantes en el tipo de cambio</label>
          </div>
          <MensajeError texto={envio.error ?? carga.error} />
          <div>
            <BotonCarga type="submit" className="btn btn-primary btn-lg" cargando={envio.cargando}>
              <i className="bi bi-check2-circle" /> Guardar preferencias
            </BotonCarga>
          </div>
        </form>
      </div>
    </section>
  );
}
