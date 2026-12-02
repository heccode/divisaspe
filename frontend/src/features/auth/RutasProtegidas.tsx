import { Navigate, Outlet, useLocation } from "react-router-dom";
import { useAuth } from "./AuthContext";

export function RutaProtegida() {
  const { usuario } = useAuth();
  const { pathname, search, hash } = useLocation();
  return usuario ? <Outlet /> : <Navigate to="/iniciar-sesion" state={{ destino: pathname + search + hash }} replace />;
}

export function RutaSoloAnonimos() {
  const { usuario } = useAuth();
  const { state } = useLocation();
  const destino = state?.destino;
  const esRutaInterna = typeof destino === "string" && /^\/(?![\/\\])/.test(destino);
  return usuario ? <Navigate to={esRutaInterna ? destino : "/"} replace /> : <Outlet />;
}
