import type { ModuloApp } from "@/app/modulo";
import { ConversionPage } from "./pages/ConversionPage";
import { HistorialPage } from "./pages/HistorialPage";
import { NuevaOrdenPage } from "./pages/NuevaOrdenPage";
import { OrdenesPage } from "./pages/OrdenesPage";
import { OrdenPage } from "./pages/OrdenPage";

export const moduloOrdenes: ModuloApp = {
  rutas: [
    {
      path: "/",
      element: <ConversionPage />,
      disposicion: "principal",
      acceso: "publica",
      hero: { eyebrow: "USD / PEN", titulo: "Dólares y soles, con el último tipo de cambio publicado", principal: true },
    },
    {
      path: "/historial",
      element: <HistorialPage />,
      disposicion: "principal",
      acceso: "protegida",
      hero: { eyebrow: "HISTORIAL", titulo: "Tus conversiones guardadas" },
    },
    {
      path: "/ordenes/nueva",
      element: <NuevaOrdenPage />,
      disposicion: "principal",
      acceso: "protegida",
      hero: { eyebrow: "ORDEN", titulo: "Crea tu orden de cambio" },
    },
    {
      path: "/ordenes",
      element: <OrdenesPage />,
      disposicion: "principal",
      acceso: "protegida",
      hero: { eyebrow: "ÓRDENES", titulo: "Tus órdenes de cambio" },
    },
    {
      path: "/ordenes/:id",
      element: <OrdenPage />,
      disposicion: "principal",
      acceso: "protegida",
      hero: { eyebrow: "ORDEN", titulo: "Detalle de tu orden" },
    },
  ],
  menu: [
    { to: "/", icono: "bi-arrow-left-right", texto: "Convertir", visible: "todos", grupo: 0, orden: 10 },
    { to: "/historial", icono: "bi-clock-history", texto: "Mi historial", visible: "autenticado", grupo: 0, orden: 20 },
    { to: "/ordenes", icono: "bi-bag-check", texto: "Mis órdenes", visible: "autenticado", grupo: 0, orden: 27 },
  ],
};
