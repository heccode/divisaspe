import { useEffect } from "react";
import { useForm } from "react-hook-form";
import { BotonCarga, CampoFlotante, CampoSelect, MensajeError, Modal } from "@/shared/components";
import type { Moneda } from "@/shared/types/comun";
import { primerError } from "@/shared/utils/formularios";
import { useEnvio } from "@/shared/utils/useEnvio";
import { bancosApi } from "../api";
import { TEXTO_FLUJO } from "../textos";
import type { Banco, CuentaBancaria, FlujoCuenta } from "../types";

interface Campos {
  moneda: Moneda;
  bancoId: string;
  numeroCuenta: string;
  cci: string;
  titular: string;
}

interface Props {
  flujo: FlujoCuenta | null;
  bancos: Banco[];
  usuarioId: number;
  onCerrar: () => void;
  onGuardada: (cuenta: CuentaBancaria) => void;
}

const sinSeparadores = (v: string) => v.replace(/[\s-]/g, "");
const normalizarTitular = (v: string) => v.trim().replace(/\s+/g, " ");

export function FormularioCuenta({ flujo, bancos, usuarioId, onCerrar, onGuardada }: Props) {
  const { register, handleSubmit, reset, getValues, setFocus } = useForm<Campos>({
    defaultValues: { moneda: "USD", bancoId: "", numeroCuenta: "", cci: "", titular: "" },
  });
  const envio = useEnvio();
  const { setError } = envio;

  useEffect(() => {
    if (!flujo) return;
    reset({ moneda: "USD", bancoId: bancos[0] ? String(bancos[0].id) : "", numeroCuenta: "", cci: "", titular: "" });
    setError(null);
    setFocus("numeroCuenta");
  }, [flujo, bancos, reset, setError, setFocus]);

  const bancoElegido = () => bancos.find((b) => String(b.id) === getValues("bancoId"));

  const enviar = async (d: Campos) => {
    if (!flujo) return;
    const banco = bancoElegido();
    if (!banco) return;
    const cuenta = await envio.ejecutar(() =>
      bancosApi.registrarCuenta(usuarioId, {
        flujo,
        moneda: d.moneda,
        bancoId: banco.id,
        numeroCuenta: sinSeparadores(d.numeroCuenta),
        cci: sinSeparadores(d.cci),
        titular: normalizarTitular(d.titular),
      }),
    );
    if (cuenta) onGuardada(cuenta);
  };

  return (
    <Modal
      abierto={flujo !== null}
      titulo={flujo ? TEXTO_FLUJO[flujo].titulo : ""}
      tituloId="dlg-cuenta-titulo"
      onCerrar={onCerrar}
    >
      <form noValidate onSubmit={handleSubmit(enviar, (e) => envio.setError(primerError(e)))}>
        <div className="vstack gap-3 modal-app-cuerpo">
          <div className="row g-3">
            <div className="col-12 col-sm-5">
              <CampoSelect id="cta-moneda" etiqueta="Moneda" registro={register("moneda")}>
                <option value="USD">Dólares (USD)</option>
                <option value="PEN">Soles (PEN)</option>
              </CampoSelect>
            </div>
            <div className="col-12 col-sm-7">
              <CampoSelect
                id="cta-banco"
                etiqueta="Banco"
                registro={register("bancoId", { validate: (v) => v !== "" || "Elige un banco." })}
              >
                {bancos.map((b) => <option key={b.id} value={b.id}>{b.nombre}</option>)}
              </CampoSelect>
            </div>
          </div>
          <CampoFlotante
            id="cta-numero"
            etiqueta="Número de cuenta"
            inputMode="numeric"
            maxLength={20}
            autoComplete="off"
            ayuda="Solo números, entre 10 y 20 dígitos."
            registro={register("numeroCuenta", {
              validate: (v) => /^\d{10,20}$/.test(sinSeparadores(v)) || "El número de cuenta debe tener entre 10 y 20 dígitos, solo números.",
            })}
          />
          <CampoFlotante
            id="cta-cci"
            etiqueta="CCI"
            inputMode="numeric"
            maxLength={20}
            autoComplete="off"
            ayuda="20 dígitos. Los tres primeros identifican al banco."
            registro={register("cci", {
              validate: (v) => {
                const cci = sinSeparadores(v);
                if (!/^\d{20}$/.test(cci)) return "El CCI debe tener 20 dígitos, solo números.";
                const banco = bancoElegido();
                return !banco || cci.startsWith(banco.prefijoCci) ||
                  `Este CCI no corresponde a ${banco.nombre}. Revisa el banco o el número.`;
              },
            })}
          />
          <CampoFlotante
            id="cta-titular"
            etiqueta="Nombres y apellidos del titular"
            maxLength={120}
            autoComplete="off"
            registro={register("titular", {
              validate: (v) =>
                /^\p{L}[\p{L}'.-]*( \p{L}[\p{L}'.-]*)+$/u.test(normalizarTitular(v)) ||
                "Escribe los nombres y apellidos del titular, solo letras.",
            })}
          />
          <MensajeError texto={envio.error} />
        </div>
        <div className="modal-app-pie">
          <button type="button" className="btn btn-outline-secondary" onClick={onCerrar}>Cancelar</button>
          <BotonCarga type="submit" className="btn btn-primary" cargando={envio.cargando}>
            <i className="bi bi-check2-circle" /> Guardar cuenta
          </BotonCarga>
        </div>
      </form>
    </Modal>
  );
}
