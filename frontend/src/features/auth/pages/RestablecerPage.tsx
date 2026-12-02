import { useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { BotonCarga, CampoFlotante, MensajeError } from "@/shared/components";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import { primerError } from "@/shared/utils/formularios";
import { validarPassword } from "@/shared/utils/validaciones";
import { useEnvio } from "@/shared/utils/useEnvio";
import { authApi } from "../api";

interface Campos {
  password: string;
  password2: string;
}

export function RestablecerPage() {
  const [params, setParams] = useSearchParams();
  // El token viaja en la URL del correo; se guarda en el estado y se quita de la barra de direcciones.
  const [token] = useState(() => params.get("token"));
  const { register, handleSubmit, getValues } = useForm<Campos>();
  const { toast } = useNotificaciones();
  const navegar = useNavigate();
  const envio = useEnvio();

  useEffect(() => {
    setParams({}, { replace: true });
  }, [setParams]);

  const enviar = async ({ password }: Campos) => {
    if (!token) return;
    const r = await envio.ejecutar(() => authApi.restablecer(token, password));
    if (r) {
      navegar("/iniciar-sesion");
      toast("Contraseña actualizada. Inicia sesión con la nueva.");
    }
  };

  return (
    <section className="card panel auth-card" aria-labelledby="t-rest">
      <div className="card-body">
        <span className="step-icon mb-3"><i className="bi bi-shield-lock" /></span>
        <h1 id="t-rest" className="auth-titulo">Crea una contraseña nueva</h1>
        <p className="hint mb-4">
          Elige una contraseña que no uses en otros sitios. Al guardarla se cerrarán tus sesiones abiertas.
        </p>

        {token ? (
          <form className="vstack gap-3" noValidate onSubmit={handleSubmit(enviar, (e) => envio.setError(primerError(e)))}>
            <CampoFlotante
              id="rest-password"
              etiqueta="Contraseña nueva"
              type="password"
              maxLength={72}
              autoComplete="new-password"
              autoFocus
              ayuda="Mínimo 8 caracteres."
              registro={register("password", {
                validate: (v) => validarPassword(v, "La contraseña debe tener al menos 8 caracteres."),
              })}
            />
            <CampoFlotante
              id="rest-password2"
              etiqueta="Repite la contraseña"
              type="password"
              maxLength={72}
              autoComplete="new-password"
              registro={register("password2", {
                validate: (v) => v === getValues("password") || "Las contraseñas no coinciden.",
              })}
            />
            <MensajeError texto={envio.error} />
            <BotonCarga type="submit" className="btn btn-primary btn-lg" cargando={envio.cargando}>
              <i className="bi bi-key" /> Guardar contraseña
            </BotonCarga>
          </form>
        ) : (
          <MensajeError texto="El enlace está incompleto. Pide uno nuevo desde «Recupera tu acceso»." />
        )}

        <p className="auth-cambio"><Link to="/recuperar">Pedir un enlace nuevo</Link></p>
      </div>
    </section>
  );
}
