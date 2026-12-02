import { useEffect } from "react";
import { useForm } from "react-hook-form";
import { useAuth } from "@/features/auth/AuthContext";
import { BotonCarga, CampoFlotante, CampoSelect, MensajeError, PanelTitulo } from "@/shared/components";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import { primerError } from "@/shared/utils/formularios";
import { MENSAJE_RUC, PATRON_RUC } from "@/shared/utils/validaciones";
import { useEnvio } from "@/shared/utils/useEnvio";
import { usuariosApi } from "../api";
import type { TipoDocumento, Usuario, UsuarioRequest } from "../types";

interface Campos {
  nombre: string;
  apellidos: string;
  tipoDocumento: TipoDocumento | "";
  numeroDocumento: string;
  ruc: string;
}

const FORMATO_DOCUMENTO: Record<TipoDocumento, [RegExp, string]> = {
  DNI: [/^\d{8}$/, "El DNI debe tener 8 dígitos."],
  CE: [/^\d{9,12}$/, "El carné de extranjería debe tener entre 9 y 12 dígitos."],
  PASAPORTE: [/^[A-Z0-9]{6,12}$/, "El pasaporte debe tener entre 6 y 12 letras o números."],
};

const valoresDe = (u: Usuario): Campos => ({
  nombre: u.nombre ?? "",
  apellidos: u.apellidos ?? "",
  tipoDocumento: u.tipoDocumento ?? "",
  numeroDocumento: u.numeroDocumento ?? "",
  ruc: u.ruc ?? "",
});

export function DatosPersonalesForm({ usuario }: { usuario: Usuario }) {
  const { actualizarUsuario } = useAuth();
  const { exito } = useNotificaciones();
  const { register, handleSubmit, reset, getValues } = useForm<Campos>({ defaultValues: valoresDe(usuario) });
  const envio = useEnvio();

  useEffect(() => reset(valoresDe(usuario)), [usuario, reset]);

  const validarDocumento = (numero: string) => {
    const tipo = getValues("tipoDocumento");
    const valor = numero.trim().toUpperCase();
    if (tipo && !valor) return "Escribe el número de tu documento.";
    if (!tipo && valor) return "Elige el tipo de documento.";
    if (tipo && !FORMATO_DOCUMENTO[tipo][0].test(valor)) return FORMATO_DOCUMENTO[tipo][1];
    return true;
  };

  const enviar = async (d: Campos) => {
    const cuerpo: UsuarioRequest = { nombre: d.nombre.trim(), email: usuario.email };
    if (d.apellidos.trim()) cuerpo.apellidos = d.apellidos.trim();
    if (d.tipoDocumento) {
      cuerpo.tipoDocumento = d.tipoDocumento;
      cuerpo.numeroDocumento = d.numeroDocumento.trim().toUpperCase();
    }
    if (d.ruc.trim()) cuerpo.ruc = d.ruc.trim();
    const u = await envio.ejecutar(() => usuariosApi.actualizar(usuario.id, cuerpo));
    if (u) {
      actualizarUsuario(u);
      exito("Datos actualizados", "Tu información personal quedó guardada.");
    }
  };

  return (
    <section className="card panel h-100" aria-labelledby="t-datos">
      <div className="card-body">
        <PanelTitulo
          className="mb-3"
          icono="bi-person-vcard"
          id="t-datos"
          titulo="Datos personales"
          descripcion="Completa tu información para tenerla lista cuando la necesites."
        />
        <form className="vstack gap-3" noValidate onSubmit={handleSubmit(enviar, (e) => envio.setError(primerError(e)))}>
          <div className="row g-3">
            <div className="col-12 col-md-6">
              <CampoFlotante
                id="dat-nombre"
                etiqueta="Nombre"
                maxLength={120}
                autoComplete="given-name"
                registro={register("nombre", { validate: (v) => v.trim() !== "" || "Escribe tu nombre para continuar." })}
              />
            </div>
            <div className="col-12 col-md-6">
              <CampoFlotante id="dat-apellidos" etiqueta="Apellidos" maxLength={120} autoComplete="family-name" registro={register("apellidos")} />
            </div>
            <div className="col-12 col-md-5">
              <CampoSelect id="dat-tipo" etiqueta="Tipo de documento" registro={register("tipoDocumento")}>
                <option value="">Sin indicar</option>
                <option value="DNI">DNI</option>
                <option value="CE">Carné de extranjería</option>
                <option value="PASAPORTE">Pasaporte</option>
              </CampoSelect>
            </div>
            <div className="col-12 col-md-7">
              <CampoFlotante
                id="dat-numero"
                etiqueta="Número de documento"
                maxLength={12}
                autoComplete="off"
                registro={register("numeroDocumento", { validate: validarDocumento })}
              />
            </div>
          </div>
          <CampoFlotante
            id="dat-ruc"
            etiqueta="RUC (opcional)"
            inputMode="numeric"
            maxLength={11}
            autoComplete="off"
            ayuda="Si tienes RUC, ponlo con sus 11 dígitos. Solo revisamos que el formato sea correcto."
            registro={register("ruc", { validate: (v) => v.trim() === "" || PATRON_RUC.test(v.trim()) || MENSAJE_RUC })}
          />
          <div>
            <div className="form-floating">
              <input type="email" className="form-control" id="dat-email" placeholder="Correo" value={usuario.email} disabled readOnly />
              <label htmlFor="dat-email">Correo electrónico</label>
            </div>
            <div className="form-text">Es tu usuario de acceso y no se puede cambiar desde aquí.</div>
          </div>
          <MensajeError texto={envio.error} />
          <div>
            <BotonCarga type="submit" className="btn btn-primary btn-lg" cargando={envio.cargando}>
              <i className="bi bi-check2-circle" /> Guardar cambios
            </BotonCarga>
          </div>
        </form>
      </div>
    </section>
  );
}
