import type { ModuloApp } from "@/app/modulo";
import { CuentasBancariasPage } from "./pages/CuentasBancariasPage";

export const moduloBancos: ModuloApp = {
  rutas: [
    {
      path: "/cuentas-bancarias",
      element: <CuentasBancariasPage />,
      disposicion: "principal",
      acceso: "protegida",
      hero: { eyebrow: "CUENTAS BANCARIAS", titulo: "Tus cuentas para enviar y recibir dinero" },
    },
  ],
  menu: [{ to: "/cuentas-bancarias", icono: "bi-bank", texto: "Cuentas bancarias", visible: "autenticado", grupo: 0, orden: 30 }],
};
