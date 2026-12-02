import { useState } from "react";
import { useAuth } from "@/features/auth/AuthContext";
import { BotonCarga, MensajeError, PanelTitulo } from "@/shared/components";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import { useConsulta } from "@/shared/utils/useConsulta";
import { bancosApi } from "../api";
import { FormularioCuenta } from "../components/FormularioCuenta";
import { ListaCuentas } from "../components/ListaCuentas";
import { TEXTO_FLUJO, TEXTO_MONEDA } from "../textos";
import type { FlujoCuenta } from "../types";

const FLUJOS: { flujo: FlujoCuenta; icono: string; id: string; titulo: string; descripcion: string }[] = [
  {
    flujo: "ENVIO", icono: "bi-box-arrow-up-right", id: "t-envio", titulo: "Enviar dinero a la casa de cambio",
    descripcion: "Cuentas desde las que nos transfieres el monto a cambiar.",
  },
  {
    flujo: "RECEPCION", icono: "bi-box-arrow-in-down-left", id: "t-recepcion", titulo: "Recibir dinero de la casa de cambio",
    descripcion: "Cuentas donde te depositamos el resultado del cambio.",
  },
];

export function CuentasBancariasPage() {
  const { usuario } = useAuth();
  const { exito } = useNotificaciones();
  const idUsuario = usuario!.id;
  const bancos = useConsulta(bancosApi.bancos);
  const cuentas = useConsulta(() => bancosApi.cuentas(idUsuario));
  const [flujoAbierto, setFlujoAbierto] = useState<FlujoCuenta | null>(null);

  const error = cuentas.error ?? bancos.error;

  return (
    <>
      <MensajeError texto={error} className="mb-3" />
      <div className="row g-4">
        {FLUJOS.map((f) => (
          <div className="col-lg-6" key={f.flujo}>
            <section className="card panel h-100" aria-labelledby={f.id}>
              <div className="card-body">
                <div className="panel-head">
                  <PanelTitulo icono={f.icono} id={f.id} titulo={f.titulo} descripcion={f.descripcion} />
                  <BotonCarga type="button" className="btn btn-primary btn-sm" onClick={() => setFlujoAbierto(f.flujo)}>
                    <i className="bi bi-plus-lg" /> Agregar cuenta
                  </BotonCarga>
                </div>
                <ListaCuentas cuentas={(cuentas.datos ?? []).filter((c) => c.flujo === f.flujo)} />
              </div>
            </section>
          </div>
        ))}
      </div>

      <FormularioCuenta
        flujo={flujoAbierto}
        bancos={bancos.datos ?? []}
        usuarioId={idUsuario}
        onCerrar={() => setFlujoAbierto(null)}
        onGuardada={(c) => {
          setFlujoAbierto(null);
          exito(
            "Cuenta agregada",
            `Tu cuenta en ${c.banco.nombre} (${TEXTO_MONEDA[c.moneda]}) quedó registrada ${TEXTO_FLUJO[c.flujo].frase}.`,
          );
          void cuentas.recargar();
        }}
      />
    </>
  );
}
