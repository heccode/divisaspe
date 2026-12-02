import { useForm } from "react-hook-form";
import { authApi } from "@/features/auth/api";
import { BotonCarga, CampoFlotante, MensajeError, PanelTitulo } from "@/shared/components";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import { primerError } from "@/shared/utils/formularios";
import { validarPassword } from "@/shared/utils/validaciones";
import { useEnvio } from "@/shared/utils/useEnvio";

interface Campos {
  actual: string;
  nueva: string;
  repite: string;
}

export function CambioPasswordForm({ onCambiada }: { onCambiada: () => void }) {
  const { register, handleSubmit, reset, getValues } = useForm<Campos>();
  const { exito } = useNotificaciones();
  const envio = useEnvio();

  const enviar = async (d: Campos) => {
    const r = await envio.ejecutar(() => authApi.cambiarPassword({ passwordActual: d.actual, passwordNueva: d.nueva }));
    if (r) {
      reset();
      exito(
        "Contraseña actualizada",
        "Cerramos tus otras sesiones abiertas. Usa la nueva contraseña la próxima vez que inicies sesión.",
      );
      onCambiada();
    }
  };

  return (
    <section className="card panel h-100" aria-labelledby="t-pass">
      <div className="card-body">
        <PanelTitulo
          className="mb-3"
          icono="bi-shield-lock"
          id="t-pass"
          titulo="Cambiar contraseña"
          descripcion="Necesitas tu contraseña actual para poder cambiarla."
        />
        <form className="vstack gap-3" noValidate onSubmit={handleSubmit(enviar, (e) => envio.setError(primerError(e)))}>
          <CampoFlotante
            id="pass-actual"
            etiqueta="Contraseña actual"
            type="password"
            maxLength={72}
            autoComplete="current-password"
            registro={register("actual", { required: "Escribe tu contraseña actual." })}
          />
          <CampoFlotante
            id="pass-nueva"
            etiqueta="Contraseña nueva"
            type="password"
            maxLength={72}
            autoComplete="new-password"
            ayuda="Mínimo 8 caracteres."
            registro={register("nueva", {
              validate: (v) => validarPassword(v, "La contraseña nueva debe tener al menos 8 caracteres."),
            })}
          />
          <CampoFlotante
            id="pass-repite"
            etiqueta="Repite la contraseña nueva"
            type="password"
            maxLength={72}
            autoComplete="new-password"
            registro={register("repite", {
              validate: (v) => {
                if (v !== getValues("nueva")) return "Las contraseñas nuevas no coinciden.";
                return v !== getValues("actual") || "La contraseña nueva debe ser distinta de la actual.";
              },
            })}
          />
          <MensajeError texto={envio.error} />
          <div>
            <BotonCarga type="submit" className="btn btn-primary btn-lg" cargando={envio.cargando}>
              <i className="bi bi-key" /> Actualizar contraseña
            </BotonCarga>
          </div>
        </form>
      </div>
    </section>
  );
}
