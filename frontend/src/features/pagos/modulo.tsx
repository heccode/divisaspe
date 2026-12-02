import type { ModuloApp } from "@/app/modulo";
import { PagoOrdenPage } from "./pages/PagoOrdenPage";

export const moduloPagos: ModuloApp = {
  rutas: [
    {
      path: "/ordenes/:id/pago",
      element: <PagoOrdenPage />,
      disposicion: "principal",
      acceso: "protegida",
      hero: { eyebrow: "PAGO", titulo: "Paga tu orden (simulación)" },
    },
  ],
};
