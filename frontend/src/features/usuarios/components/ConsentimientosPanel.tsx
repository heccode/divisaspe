import { MensajeError, PanelTitulo } from "@/shared/components";
import { fechaHora } from "@/shared/utils/format";
import { useConsulta } from "@/shared/utils/useConsulta";
import { useEnvio } from "@/shared/utils/useEnvio";
import { usuariosApi } from "../api";
import type { Consentimiento, TipoConsentimiento } from "../types";

export function ConsentimientosPanel({ usuarioId }: { usuarioId: number }) {
  const carga = useConsulta(() => usuariosApi.consentimientos(usuarioId));
  const envio = useEnvio();

  const cambiar = async (tipo: TipoConsentimiento, otorgado: boolean) => {
    const lista = await envio.ejecutar(() => usuariosApi.cambiarConsentimiento(usuarioId, tipo, otorgado));
    if (lista) carga.setDatos(lista);
    else void carga.recargar();
  };

  const fila = (c: Consentimiento) => (
    <li key={c.tipo} className="lista-perfil-item">
      <div>
        <strong>{c.titulo + (c.obligatorio ? "" : " (opcional)")}</strong>
        <div className="hint">{c.otorgado && c.fecha ? `Aceptado el ${fechaHora(c.fecha)}` : "Pendiente de aceptar"}</div>
      </div>
      {!c.obligatorio ? (
        <div className="form-check form-switch">
          <input
            className="form-check-input"
            type="checkbox"
            role="switch"
            aria-label={c.titulo}
            checked={c.otorgado}
            onChange={(ev) => void cambiar(c.tipo, ev.target.checked)}
          />
        </div>
      ) : (
        !c.otorgado && (
          <button type="button" className="btn btn-outline-primary btn-sm" onClick={() => void cambiar(c.tipo, true)}>
            Aceptar
          </button>
        )
      )}
    </li>
  );

  return (
    <section className="card panel h-100" aria-labelledby="t-cons">
      <div className="card-body">
        <PanelTitulo
          className="mb-3"
          icono="bi-file-earmark-check"
          id="t-cons"
          titulo="Consentimientos"
          descripcion="Lo que aceptaste para usar tu cuenta. Los obligatorios no se pueden retirar."
        />
        <ul className="lista-perfil">{carga.datos?.map(fila)}</ul>
        <MensajeError texto={envio.error ?? carga.error} className="mt-3" />
      </div>
    </section>
  );
}
