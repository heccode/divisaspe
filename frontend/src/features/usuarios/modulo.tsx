import type { ModuloApp } from "@/app/modulo";
import { PerfilPage } from "./pages/PerfilPage";

export const moduloUsuarios: ModuloApp = {
  rutas: [
    {
      path: "/perfil",
      element: <PerfilPage />,
      disposicion: "principal",
      acceso: "protegida",
      hero: { eyebrow: "MIS DATOS", titulo: "Tu información personal" },
    },
  ],
  menu: [{ to: "/perfil", icono: "bi-person-vcard", texto: "Mis datos", visible: "autenticado", grupo: 0, orden: 40 }],
};
