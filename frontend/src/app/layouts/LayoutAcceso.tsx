import { Outlet } from "react-router-dom";
import { BarraNavegacion } from "../navegacion/BarraNavegacion";
import { PieDePagina } from "./PieDePagina";

export function LayoutAcceso() {
  return (
    <div className="auth-page">
      <BarraNavegacion />
      <main className="auth-wrap">
        <Outlet />
      </main>
      <PieDePagina oscuro />
    </div>
  );
}
