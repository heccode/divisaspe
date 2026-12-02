import { Link } from "react-router-dom";
import { authApi } from "@/features/auth/api";
import { BotonCarga, MensajeError, PanelTitulo } from "@/shared/components";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import { useConsulta } from "@/shared/utils/useConsulta";
import { useEnvio } from "@/shared/utils/useEnvio";
import type { EstadoCuenta, Usuario } from "../types";

const ESTADOS: Record<EstadoCuenta, string> = {
  ACTIVA: "Activa",
  PENDIENTE_VERIFICACION: "Pendiente de verificación",
  BLOQUEADA: "Bloqueada",
  INACTIVA: "Inactiva",
};

export function EstadoCuentaPanel({ usuario }: { usuario: Usuario }) {
  const { toast } = useNotificaciones();
  const envio = useEnvio();
  const { datos: mensaje, error, cargando, recargar } = useConsulta(
    authApi.mensajeSimulado, !usuario.correoVerificado, usuario.email,
  );
  const enlace = mensaje ? new URL(mensaje.enlace) : null;

  const reenviar = async () => {
    const r = await envio.ejecutar(() => authApi.reenviarVerificacion());
    if (r) {
      toast(r.mensaje);
      await recargar();
    }
  };

  return (
    <section className="card panel h-100" aria-labelledby="t-cuenta">
      <div className="card-body">
        <PanelTitulo
          className="mb-3"
          icono="bi-patch-check"
          id="t-cuenta"
          titulo="Estado de la cuenta"
          descripcion="Tu correo debe estar verificado para mantener la cuenta activa."
        />
        <dl className="cuenta-datos">
          <div><dt>Estado</dt><dd>{ESTADOS[usuario.estado] ?? usuario.estado}</dd></div>
          <div><dt>Perfil</dt><dd>{usuario.rol === "ADMINISTRADOR" ? "Administrador" : "Cliente"}</dd></div>
          <div><dt>Correo</dt><dd>{usuario.correoVerificado ? "Verificado" : "Sin verificar"}</dd></div>
        </dl>
        <MensajeError texto={envio.error} />
        {!usuario.correoVerificado && (
          <div>
            <MensajeError texto={error} />
            {mensaje && enlace && !cargando ? (
              <div className="mb-3">
                <p className="hint mb-2">{mensaje.aviso}</p>
                <Link className="btn btn-primary" to={{ pathname: "/verificar-correo", search: enlace.search }}>
                  Abrir enlace de verificación
                </Link>
              </div>
            ) : (
              <p className="hint mb-2">Si tu enlace venció o no está disponible, puedes pedir otro.</p>
            )}
            <BotonCarga type="button" className="btn btn-outline-primary" cargando={envio.cargando} onClick={() => void reenviar()}>
              <i className="bi bi-envelope-check" /> Reenviar enlace de verificación
            </BotonCarga>
          </div>
        )}
      </div>
    </section>
  );
}
