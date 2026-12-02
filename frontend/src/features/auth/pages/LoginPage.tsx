import { useForm } from "react-hook-form";
import { Link, useLocation } from "react-router-dom";
import { BotonCarga, CampoFlotante, MensajeError } from "@/shared/components";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import { primerError } from "@/shared/utils/formularios";
import { MENSAJE_EMAIL, PATRON_EMAIL } from "@/shared/utils/validaciones";
import { useEnvio } from "@/shared/utils/useEnvio";
import { useAuth } from "../AuthContext";

interface Campos {
  email: string;
  password: string;
}

export function LoginPage() {
  const { register, handleSubmit } = useForm<Campos>();
  const { iniciarSesion } = useAuth();
  const { toast } = useNotificaciones();
  const { state } = useLocation();
  const envio = useEnvio();

  const enviar = async (datos: Campos) => {
    const usuario = await envio.ejecutar(() => iniciarSesion({ email: datos.email.trim(), password: datos.password }));
    if (usuario) {
      toast(`Hola de nuevo, ${usuario.nombre}.`);
    }
  };

  return (
    <section className="card panel auth-card" aria-labelledby="t-login">
      <div className="card-body">
        <span className="step-icon mb-3"><i className="bi bi-box-arrow-in-right" /></span>
        <h1 id="t-login" className="auth-titulo">Inicia sesión</h1>
        <p className="hint mb-4">Entra con tu correo y tu contraseña para ver y guardar tus conversiones.</p>

        <form className="vstack gap-3" noValidate onSubmit={handleSubmit(enviar, (e) => envio.setError(primerError(e)))}>
          <CampoFlotante
            id="login-email"
            etiqueta="Correo electrónico"
            type="email"
            maxLength={160}
            autoComplete="username"
            autoFocus
            registro={register("email", {
              required: MENSAJE_EMAIL,
              pattern: { value: PATRON_EMAIL, message: MENSAJE_EMAIL },
            })}
          />
          <CampoFlotante
            id="login-password"
            etiqueta="Contraseña"
            type="password"
            maxLength={72}
            autoComplete="current-password"
            registro={register("password", { required: "Escribe tu contraseña para continuar." })}
          />
          <div className="auth-olvido small"><Link to="/recuperar">¿Olvidaste tu contraseña?</Link></div>
          <MensajeError texto={envio.error} />
          <BotonCarga type="submit" className="btn btn-primary btn-lg" cargando={envio.cargando}>
            <i className="bi bi-box-arrow-in-right" /> Iniciar sesión
          </BotonCarga>
        </form>

        <p className="auth-cambio">¿Aún no tienes cuenta? <Link to="/registro" state={state}>Regístrate</Link></p>
      </div>
    </section>
  );
}
