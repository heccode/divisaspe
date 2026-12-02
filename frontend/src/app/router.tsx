import { createBrowserRouter, Navigate, type RouteObject } from "react-router-dom";
import { RutaProtegida, RutaSoloAnonimos } from "@/features/auth/RutasProtegidas";
import { LayoutAcceso } from "@/app/layouts/LayoutAcceso";
import { LayoutPrincipal } from "@/app/layouts/LayoutPrincipal";
import type { Acceso, Disposicion } from "./modulo";
import { rutasApp } from "./modulos";

const LAYOUTS = { principal: <LayoutPrincipal />, acceso: <LayoutAcceso /> } satisfies Record<Disposicion, React.ReactNode>;
const GUARDAS = {
  publica: null,
  protegida: <RutaProtegida />,
  anonima: <RutaSoloAnonimos />,
} satisfies Record<Acceso, React.ReactNode>;

function grupo(disposicion: Disposicion, acceso: Acceso): RouteObject | null {
  const hijas: RouteObject[] = rutasApp
    .filter((r) => r.disposicion === disposicion && r.acceso === acceso)
    .map((r) => ({ path: r.path, element: r.element, handle: { hero: r.hero } }));
  if (hijas.length === 0) return null;
  const guarda = GUARDAS[acceso];
  return { element: LAYOUTS[disposicion], children: guarda ? [{ element: guarda, children: hijas }] : hijas };
}

const rutas = (["principal", "acceso"] as const)
  .flatMap((d) => (["publica", "protegida", "anonima"] as const).map((a) => grupo(d, a)))
  .filter((r): r is RouteObject => r !== null);

export const router = createBrowserRouter([...rutas, { path: "*", element: <Navigate to="/" replace /> }]);
