import type { ModuloApp } from "@/app/modulo";
import { ComprobantePage } from "./pages/ComprobantePage";

export const moduloComprobantes: ModuloApp = {
  rutas: [
    {
      path: "/ordenes/:id/comprobante",
      element: <ComprobantePage />,
      disposicion: "principal",
      acceso: "protegida",
      hero: { eyebrow: "COMPROBANTE", titulo: "Comprobante de tu orden" },
    },
  ],
};
