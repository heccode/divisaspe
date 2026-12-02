import { useState } from "react";
import { useForm } from "react-hook-form";
import { Link } from "react-router-dom";
import { BotonCarga, CampoFlotante, MensajeError } from "@/shared/components";
import { primerError } from "@/shared/utils/formularios";
import { MENSAJE_EMAIL, PATRON_EMAIL } from "@/shared/utils/validaciones";
import { useEnvio } from "@/shared/utils/useEnvio";
import { authApi } from "../api";

interface Campos {
  email: string;
}

export function RecuperarPage() {
  const { register, handleSubmit } = useForm<Campos>();
  const envio = useEnvio();
  const [confirmacion, setConfirmacion] = useState<string | null>(null);

  const enviar = async ({ email }: Campos) => {
    setConfirmacion(null);
    const r = await envio.ejecutar(() => authApi.solicitarRecuperacion(email.trim()));
    if (r) setConfirmacion(r.mensaje);
  };

  return (
    <section className="card panel auth-card" aria-labelledby="t-rec">
      <div className="card-body">
        <span className="step-icon mb-3"><i className="bi bi-envelope-at" /></span>
        <h1 id="t-rec" className="auth-titulo">Recupera tu acceso</h1>
        <p className="hint mb-4">
          Escribe el correo de tu cuenta. Si está registrado, te enviaremos un enlace para crear una contraseña nueva. El
          enlace vale 30 minutos y se puede usar una sola vez.
        </p>

        <form className="vstack gap-3" noValidate onSubmit={handleSubmit(enviar, (e) => envio.setError(primerError(e)))}>
          <CampoFlotante
            id="rec-email"
            etiqueta="Correo electrónico"
            type="email"
            maxLength={160}
            autoComplete="username"
            autoFocus
            registro={register("email", { required: MENSAJE_EMAIL, pattern: { value: PATRON_EMAIL, message: MENSAJE_EMAIL } })}
          />
          <MensajeError texto={envio.error} />
          {confirmacion && <div className="msg ok mt-0" role="status">{confirmacion}</div>}
          <BotonCarga type="submit" className="btn btn-primary btn-lg" cargando={envio.cargando}>
            <i className="bi bi-send" /> Enviar enlace
          </BotonCarga>
        </form>

        <p className="auth-cambio"><Link to="/iniciar-sesion">Volver a iniciar sesión</Link></p>
      </div>
    </section>
  );
}
