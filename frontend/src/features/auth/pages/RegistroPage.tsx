import { useForm } from "react-hook-form";
import { Link, useLocation } from "react-router-dom";
import { BotonCarga, CampoFlotante, MensajeError } from "@/shared/components";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import { primerError } from "@/shared/utils/formularios";
import { MENSAJE_EMAIL, MENSAJE_RUC, PATRON_EMAIL, PATRON_RUC, validarPassword } from "@/shared/utils/validaciones";
import { useEnvio } from "@/shared/utils/useEnvio";
import { useAuth } from "../AuthContext";

interface Campos {
  nombre: string;
  email: string;
  password: string;
  password2: string;
  ruc: string;
  aceptaTerminos: boolean;
  aceptaComunicaciones: boolean;
}

export function RegistroPage() {
  const { register, handleSubmit, getValues } = useForm<Campos>();
  const { registrar } = useAuth();
  const { toast } = useNotificaciones();
  const { state } = useLocation();
  const envio = useEnvio();

  const enviar = async (datos: Campos) => {
    const ruc = datos.ruc.trim();
    const usuario = await envio.ejecutar(() =>
      registrar({
        nombre: datos.nombre.trim(),
        email: datos.email.trim(),
        password: datos.password,
        ...(ruc ? { ruc } : {}),
        aceptaTerminos: true,
        aceptaComunicaciones: datos.aceptaComunicaciones,
      }),
    );
    if (usuario) {
      toast(`Cuenta creada, ${usuario.nombre}. Revisa la verificación de correo en tu perfil.`);
    }
  };

  return (
    <section className="card panel auth-card" aria-labelledby="t-reg">
      <div className="card-body">
        <span className="step-icon mb-3"><i className="bi bi-person-plus" /></span>
        <h1 id="t-reg" className="auth-titulo">Crea tu cuenta</h1>
        <p className="hint mb-4">Regístrate para guardar tus conversiones y consultarlas cuando quieras.</p>

        <form className="vstack gap-3" noValidate onSubmit={handleSubmit(enviar, (e) => envio.setError(primerError(e)))}>
          <CampoFlotante
            id="reg-nombre"
            etiqueta="Nombre"
            maxLength={120}
            autoComplete="off"
            autoFocus
            registro={register("nombre", { validate: (v) => v.trim() !== "" || "Escribe tu nombre para continuar." })}
          />
          <CampoFlotante
            id="reg-email"
            etiqueta="Correo electrónico"
            type="email"
            maxLength={160}
            autoComplete="off"
            registro={register("email", { required: MENSAJE_EMAIL, pattern: { value: PATRON_EMAIL, message: MENSAJE_EMAIL } })}
          />
          <CampoFlotante
            id="reg-password"
            etiqueta="Contraseña"
            type="password"
            maxLength={72}
            autoComplete="new-password"
            ayuda="Mínimo 8 caracteres."
            registro={register("password", {
              validate: (v) => validarPassword(v, "La contraseña debe tener al menos 8 caracteres."),
            })}
          />
          <CampoFlotante
            id="reg-password2"
            etiqueta="Repite la contraseña"
            type="password"
            maxLength={72}
            autoComplete="new-password"
            registro={register("password2", {
              validate: (v) => v === getValues("password") || "Las contraseñas no coinciden.",
            })}
          />
          <CampoFlotante
            id="reg-ruc"
            etiqueta="RUC (opcional)"
            inputMode="numeric"
            maxLength={11}
            autoComplete="off"
            ayuda="Si tienes RUC, ponlo con sus 11 dígitos. Solo revisamos que el formato sea correcto."
            registro={register("ruc", { validate: (v) => v.trim() === "" || PATRON_RUC.test(v.trim()) || MENSAJE_RUC })}
          />
          <div className="vstack gap-2">
            <div className="form-check">
              <input
                className="form-check-input"
                type="checkbox"
                id="reg-terminos"
                {...register("aceptaTerminos", {
                  validate: (v) => v || "Para crear tu cuenta debes aceptar los términos y la política de privacidad.",
                })}
              />
              <label className="form-check-label small" htmlFor="reg-terminos">
                Acepto los términos y condiciones y la política de privacidad y tratamiento de datos.
              </label>
            </div>
            <div className="form-check">
              <input className="form-check-input" type="checkbox" id="reg-comunicaciones" {...register("aceptaComunicaciones")} />
              <label className="form-check-label small" htmlFor="reg-comunicaciones">
                Quiero recibir novedades y ofertas por correo (opcional).
              </label>
            </div>
          </div>
          <MensajeError texto={envio.error} />
          <BotonCarga type="submit" className="btn btn-primary btn-lg" cargando={envio.cargando}>
            <i className="bi bi-person-plus" /> Crear cuenta
          </BotonCarga>
        </form>

        <p className="auth-cambio">¿Ya tienes cuenta? <Link to="/iniciar-sesion" state={state}>Inicia sesión</Link></p>
      </div>
    </section>
  );
}
