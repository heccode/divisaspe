import { lazy, Suspense } from "react";
import type { ModuloApp } from "@/app/modulo";

const MercadoPage = lazy(() => import("./pages/MercadoPage").then((m) => ({ default: m.MercadoPage })));

export const moduloMercado: ModuloApp = {
  rutas: [
    {
      path: "/mercado",
      element: (
        <Suspense fallback={<div className="estado" aria-live="polite">Cargando el mercado...</div>}>
          <MercadoPage />
        </Suspense>
      ),
      disposicion: "principal",
      acceso: "publica",
      hero: { eyebrow: "MERCADO", titulo: "Tipo de cambio oficial, su evolución y la tasa de DivisaPE" },
    },
  ],
  menu: [
    { to: "/mercado", icono: "bi-graph-up-arrow", texto: "Mercado", visible: "todos", grupo: 0, orden: 15 },
  ],
};
