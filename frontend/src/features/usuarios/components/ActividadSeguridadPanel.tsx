import { forwardRef, useImperativeHandle } from "react";
import { MensajeError, PanelTitulo } from "@/shared/components";
import { fechaHora } from "@/shared/utils/format";
import { useConsulta } from "@/shared/utils/useConsulta";
import { usuariosApi } from "../api";

const EVENTOS: Record<string, string> = {
  USUARIO_REGISTRADO: "Cuenta creada",
  LOGIN_CORRECTO: "Inicio de sesión",
  LOGIN_FALLIDO: "Intento de acceso fallido",
  LOGIN_RECHAZADO: "Acceso rechazado por el estado de la cuenta",
  CUENTA_BLOQUEADA_TEMPORAL: "Bloqueo temporal por intentos fallidos",
  LOGOUT: "Cierre de sesión",
  PASSWORD_CAMBIADA: "Contraseña cambiada",
  PASSWORD_CAMBIO_FALLIDO: "Intento fallido de cambio de contraseña",
  RECUPERACION_SOLICITADA: "Recuperación de acceso solicitada",
  RECUPERACION_COMPLETADA: "Contraseña restablecida",
  VERIFICACION_ENVIADA: "Enlace de verificación enviado",
  CORREO_VERIFICADO: "Correo verificado",
  CORREO_CAMBIADO: "Correo cambiado",
  CONSENTIMIENTO_CAMBIADO: "Consentimiento actualizado",
  ESTADO_CAMBIADO: "Estado de la cuenta modificado",
  ROL_CAMBIADO: "Perfil de la cuenta modificado",
};

export interface ActividadSeguridadRef {
  recargar: () => void;
}

export const ActividadSeguridadPanel = forwardRef<ActividadSeguridadRef, { usuarioId: number }>(
  function ActividadSeguridadPanel({ usuarioId }, ref) {
    const carga = useConsulta(() => usuariosApi.eventosSeguridad(usuarioId));
    useImperativeHandle(ref, () => ({ recargar: () => void carga.recargar() }), [carga]);

    return (
      <section className="card panel h-100" aria-labelledby="t-act">
        <div className="card-body">
          <PanelTitulo
            className="mb-3"
            icono="bi-shield-check"
            id="t-act"
            titulo="Actividad de seguridad"
            descripcion="Tus últimos accesos y cambios importantes. Si ves algo que no reconoces, cambia tu contraseña."
          />
          <ul className="lista-perfil">
            {carga.datos?.length === 0 && <li className="hint">Aún no hay actividad registrada.</li>}
            {carga.datos?.slice(0, 10).map((e) => (
              <li key={e.id} className="lista-perfil-item">
                <span>{EVENTOS[e.tipo] ?? e.tipo}</span>
                <span className="hint">{fechaHora(e.fecha)}</span>
              </li>
            ))}
          </ul>
          <MensajeError texto={carga.error} className="mt-3" />
        </div>
      </section>
    );
  },
);
