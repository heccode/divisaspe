import { useEffect, useRef } from "react";
import { authApi } from "@/features/auth/api";
import { useAuth } from "@/features/auth/AuthContext";
import { ActividadSeguridadPanel, type ActividadSeguridadRef } from "../components/ActividadSeguridadPanel";
import { CambioPasswordForm } from "../components/CambioPasswordForm";
import { ConsentimientosPanel } from "../components/ConsentimientosPanel";
import { DatosPersonalesForm } from "../components/DatosPersonalesForm";
import { EstadoCuentaPanel } from "../components/EstadoCuentaPanel";
import { PreferenciasForm } from "../components/PreferenciasForm";

export function PerfilPage() {
  const { usuario, actualizarUsuario } = useAuth();
  const actividad = useRef<ActividadSeguridadRef>(null);

  useEffect(() => {
    authApi.yo().then(actualizarUsuario).catch(() => { /* el manejador global cierra la sesion si caduco */ });
  }, [actualizarUsuario]);

  if (!usuario) return null;

  return (
    <>
      <div className="row g-4">
        <div className="col-lg-7"><DatosPersonalesForm usuario={usuario} /></div>
        <div className="col-lg-5"><CambioPasswordForm onCambiada={() => actividad.current?.recargar()} /></div>
      </div>
      <div className="row g-4 mt-0">
        <div className="col-lg-5"><EstadoCuentaPanel usuario={usuario} /></div>
        <div className="col-lg-7"><PreferenciasForm usuarioId={usuario.id} /></div>
      </div>
      <div className="row g-4 mt-0">
        <div className="col-lg-6"><ConsentimientosPanel usuarioId={usuario.id} /></div>
        <div className="col-lg-6"><ActividadSeguridadPanel ref={actividad} usuarioId={usuario.id} /></div>
      </div>
    </>
  );
}
