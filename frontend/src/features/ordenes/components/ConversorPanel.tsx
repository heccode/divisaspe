import { useState } from "react";
import { useForm } from "react-hook-form";
import { Link, useNavigate } from "react-router-dom";
import { cotizacionesApi } from "@/features/cotizaciones/api";
import type { Oferta } from "@/features/cotizaciones/types";
import { AvisoFrescura } from "@/features/mercado/components/AvisoFrescura";
import { divisasApi } from "@/features/divisas/api";
import type { Divisa } from "@/features/divisas/types";
import { useAuth } from "@/features/auth/AuthContext";
import { BotonCarga, CampoFlotante, CampoSelect, MensajeError, PanelTitulo } from "@/shared/components";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import type { Moneda } from "@/shared/types/comun";
import { dinero, fechaCorta } from "@/shared/utils/format";
import { primerError } from "@/shared/utils/formularios";
import { useConsulta } from "@/shared/utils/useConsulta";
import { useEnvio } from "@/shared/utils/useEnvio";
import { ordenesApi } from "../api";

interface Campos {
  monto: string;
  monedaOrigen: Moneda;
  monedaDestino: Moneda;
}

interface Resultado {
  etiqueta: string;
  guardada: boolean;
  monto: number;
  origen: Moneda;
  destino: Moneda;
  convertido: number;
  tipoCambio: number;
  fecha: string;
  fuente: string;
  nota: string;
}

const DIVISAS_BASE: Pick<Divisa, "codigo">[] = [{ codigo: "USD" }, { codigo: "PEN" }];

export function ConversorPanel() {
  const { usuario } = useAuth();
  const navegar = useNavigate();
  const { toast } = useNotificaciones();
  const { register, handleSubmit, getValues } = useForm<Campos>({
    defaultValues: { monto: "100", monedaOrigen: "USD", monedaDestino: "PEN" },
  });
  const { datos: divisas } = useConsulta(divisasApi.listar);
  const envio = useEnvio();
  const [resultado, setResultado] = useState<Resultado | null>(null);
  const [oferta, setOferta] = useState<Oferta | null>(null);

  const validarMonto = (v: string) => Number(v) > 0 || "El monto tiene que ser mayor que cero.";
  const validarDestino = (v: string) =>
    v !== getValues("monedaOrigen") || "Elige dos monedas distintas para convertir.";

  const solicitud = (d: Campos) => ({ monto: Number(d.monto), monedaOrigen: d.monedaOrigen, monedaDestino: d.monedaDestino });

  const preparar = async (accion: (d: Campos) => Promise<Resultado | undefined>) => {
    setResultado(null);
    setOferta(null);
    return handleSubmit(async (d) => setResultado((await accion(d)) ?? null), (e) => envio.setError(primerError(e)))();
  };

  const cotizar = () =>
    preparar((d) =>
      envio.ejecutar(async () => {
        const c = await cotizacionesApi.cotizar(solicitud(d));
        return {
          etiqueta: "Cotización · no se guardó", guardada: false, monto: c.montoOriginal, origen: c.monedaOrigen,
          destino: c.monedaDestino, convertido: c.montoEstimado, tipoCambio: c.tipoCambioAplicado, fecha: c.fechaReferencia,
          fuente: c.fuente, nota: "Es una estimación para que te hagas una idea.",
        };
      }),
    );

  const ofertar = async () => {
    setResultado(null);
    setOferta(null);
    await handleSubmit(
      async (d) => setOferta((await envio.ejecutar(() => cotizacionesApi.ofertar(solicitud(d)))) ?? null),
      (e) => envio.setError(primerError(e)),
    )();
  };

  const emitirCotizacion = async (o: Oferta) => {
    const emitida = await envio.ejecutar(() =>
      cotizacionesApi.emitir({ monto: o.montoOriginal, monedaOrigen: o.monedaOrigen, monedaDestino: o.monedaDestino }),
    );
    if (emitida) navegar(`/cotizaciones/${emitida.id}`);
  };

  const convertir = (registrar: boolean) =>
    preparar(async (d) => {
      if (registrar && !usuario) {
        envio.setError("Para guardar la conversión, primero inicia sesión o crea tu cuenta.");
        return undefined;
      }
      const r = await envio.ejecutar(() =>
        ordenesApi.convertir(registrar && usuario ? { ...solicitud(d), usuarioId: usuario.id } : solicitud(d)),
      );
      if (!r) return undefined;
      const guardada = r.operacionId != null;
      if (guardada) toast("Conversión guardada en tu historial.");
      return {
        etiqueta: guardada ? "Guardada en tu historial" : "Conversión · no se guardó", guardada, monto: r.montoOriginal,
        origen: r.monedaOrigen, destino: r.monedaDestino, convertido: r.resultado, tipoCambio: r.tipoCambioAplicado,
        fecha: r.fechaReferencia, fuente: r.fuente, nota: "Valor referencial: no es una operación real.",
      };
    });

  const opciones = divisas ?? DIVISAS_BASE;

  return (
    <section className="card panel panel-calc h-100" aria-labelledby="t-conv">
      <div className="card-body">
        <PanelTitulo
          className="mb-3"
          icono="bi-arrow-left-right"
          id="t-conv"
          titulo="Convertir"
          descripcion="Elige cuánto quieres cambiar y entre qué monedas."
        />

        <form noValidate onSubmit={(ev) => { ev.preventDefault(); void convertir(true); }}>
          <div className="row g-3">
            <div className="col-12 col-md-6">
              <CampoFlotante
                id="monto"
                etiqueta="Monto"
                type="number"
                min="0.01"
                step="0.01"
                claseInput="form-control-lg"
                registro={register("monto", { validate: validarMonto })}
              />
            </div>
            <div className="col-6 col-md-3">
              <CampoSelect id="origen" etiqueta="De" claseSelect="form-select-lg" registro={register("monedaOrigen")}>
                {opciones.map((d) => <option key={d.codigo}>{d.codigo}</option>)}
              </CampoSelect>
            </div>
            <div className="col-6 col-md-3">
              <CampoSelect
                id="destino"
                etiqueta="A"
                claseSelect="form-select-lg"
                registro={register("monedaDestino", { validate: validarDestino })}
              >
                {[...opciones].reverse().map((d) => <option key={d.codigo}>{d.codigo}</option>)}
              </CampoSelect>
            </div>
          </div>

          <div className="acciones">
            <BotonCarga type="submit" className="btn btn-primary btn-lg" cargando={envio.cargando}>
              <i className="bi bi-check2-circle" /> Convertir y guardar
            </BotonCarga>
            <BotonCarga type="button" className="btn btn-outline-primary btn-lg" cargando={envio.cargando} onClick={() => void convertir(false)}>
              Solo convertir
            </BotonCarga>
            <BotonCarga type="button" className="btn btn-outline-secondary btn-lg" cargando={envio.cargando} onClick={() => void cotizar()}>
              Solo cotizar
            </BotonCarga>
            <BotonCarga type="button" className="btn btn-outline-primary btn-lg" cargando={envio.cargando} onClick={() => void ofertar()}>
              <i className="bi bi-shop" /> Ver oferta de DivisaPE
            </BotonCarga>
          </div>

          <ul className="leyenda">
            <li><strong>Convertir y guardar</strong>: necesitas haber iniciado sesión; la conversión queda en tu historial.</li>
            <li><strong>Solo convertir</strong>: hace la conversión sin guardarla.</li>
            <li><strong>Solo cotizar</strong>: un cálculo rápido para tener una idea, tampoco se guarda.</li>
            <li><strong>Ver oferta de DivisaPE</strong>: lo que recibirías con la tasa de DivisaPE, su comisión y los límites; no se guarda. Desde ahí puedes generar una cotización con vigencia.</li>
          </ul>
        </form>

        <MensajeError texto={envio.error} className="" />
        {oferta && (
          <div className="msg ok oferta">
            <span className="badge">Oferta de DivisaPE · no se guardó</span>
            <div className="grande">
              {dinero(oferta.montoOriginal)} {oferta.monedaOrigen} = {dinero(oferta.montoEstimado)} {oferta.monedaDestino}
            </div>
            <dl className="oferta-detalle">
              <div><dt>Tasa oficial ({oferta.fuenteOficial})</dt><dd>{oferta.tasaOficial.toFixed(3)}</dd></div>
              <div><dt>Tasa de DivisaPE</dt><dd className="destacado">{oferta.tasaOfrecida.toFixed(3)}</dd></div>
              <div><dt>Margen aplicado</dt><dd>{oferta.margenPct.toFixed(2)} %</dd></div>
              <div><dt>Comisión</dt><dd>{dinero(oferta.comision)} {oferta.monedaOrigen}</dd></div>
              <div><dt>Con la tasa oficial y sin comisión recibirías</dt><dd>{dinero(oferta.montoReferencial)} {oferta.monedaDestino}</dd></div>
              <div><dt>Diferencia por margen y comisión</dt><dd>{dinero(oferta.diferenciaVsReferencial)} {oferta.monedaDestino}</dd></div>
            </dl>
            <AvisoFrescura tasa={{ origen: oferta.origenDato, desactualizada: oferta.desactualizada, aviso: oferta.advertencia }} />
            <em>Datos oficiales al {fechaCorta(oferta.fechaReferencia)}. Oferta simulada: no es una operación real.</em>
            <div className="oferta-accion">
              {usuario ? (
                <BotonCarga type="button" className="btn btn-primary" cargando={envio.cargando} onClick={() => void emitirCotizacion(oferta)}>
                  <i className="bi bi-receipt" /> Generar cotización con vigencia
                </BotonCarga>
              ) : (
                <Link className="btn btn-primary" to="/iniciar-sesion">Inicia sesión para generar una cotización</Link>
              )}
              <span className="hint">Una cotización fija estas condiciones por un tiempo limitado.</span>
            </div>
          </div>
        )}
        {resultado && (
          <div className="msg ok">
            <span className={"badge" + (resultado.guardada ? "" : " neutro")}>{resultado.etiqueta}</span>
            <div className="grande">
              {dinero(resultado.monto)} {resultado.origen} = {dinero(resultado.convertido)} {resultado.destino}
            </div>
            <div>
              Tipo de cambio aplicado: {resultado.tipoCambio} · Datos al {fechaCorta(resultado.fecha)} · Fuente: {resultado.fuente}
            </div>
            <em>{resultado.nota}</em>
            {resultado.guardada && <Link className="enlace-resultado" to="/historial">Ver mi historial</Link>}
          </div>
        )}
      </div>
    </section>
  );
}
