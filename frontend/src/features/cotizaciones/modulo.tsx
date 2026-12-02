import type { ModuloApp } from "@/app/modulo";
import { CotizacionesPage } from "./pages/CotizacionesPage";
import { CotizacionPage } from "./pages/CotizacionPage";

export const moduloCotizaciones: ModuloApp = {
  rutas: [
    {
      path: "/cotizaciones",
      element: <CotizacionesPage />,
      disposicion: "principal",
      acceso: "protegida",
      hero: { eyebrow: "COTIZACIONES", titulo: "Tus cotizaciones con vigencia" },
    },
    {
      path: "/cotizaciones/:id",
      element: <CotizacionPage />,
      disposicion: "principal",
      acceso: "protegida",
      hero: { eyebrow: "COTIZACIÓN", titulo: "Condiciones fijas de tu cambio" },
    },
  ],
  menu: [
    { to: "/cotizaciones", icono: "bi-receipt", texto: "Mis cotizaciones", visible: "autenticado", grupo: 0, orden: 25 },
  ],
};
