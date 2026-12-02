import { api } from "@/shared/api/client";
import type {
  Consentimiento,
  EventoSeguridad,
  Preferencias,
  TipoConsentimiento,
  Usuario,
  UsuarioRequest,
} from "./types";

const base = (id: number) => `/api/v1/usuarios/${id}`;

export const usuariosApi = {
  actualizar: (id: number, datos: UsuarioRequest) => api.put<Usuario>(base(id), datos),
  preferencias: (id: number) => api.get<Preferencias>(`${base(id)}/preferencias`),
  guardarPreferencias: (id: number, datos: Preferencias) => api.put<Preferencias>(`${base(id)}/preferencias`, datos),
  consentimientos: (id: number) => api.get<Consentimiento[]>(`${base(id)}/consentimientos`),
  cambiarConsentimiento: (id: number, tipo: TipoConsentimiento, otorgado: boolean) =>
    api.put<Consentimiento[]>(`${base(id)}/consentimientos`, { tipo, otorgado }),
  eventosSeguridad: (id: number) => api.get<EventoSeguridad[]>(`${base(id)}/eventos-seguridad`),
};
