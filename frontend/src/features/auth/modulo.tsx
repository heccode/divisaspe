import type { ModuloApp } from "@/app/modulo";
import { LoginPage } from "./pages/LoginPage";
import { RecuperarPage } from "./pages/RecuperarPage";
import { RegistroPage } from "./pages/RegistroPage";
import { RestablecerPage } from "./pages/RestablecerPage";
import { VerificarCorreoPage } from "./pages/VerificarCorreoPage";

export const moduloAuth: ModuloApp = {
  rutas: [
    { path: "/iniciar-sesion", element: <LoginPage />, disposicion: "acceso", acceso: "anonima" },
    { path: "/registro", element: <RegistroPage />, disposicion: "acceso", acceso: "anonima" },
    { path: "/recuperar", element: <RecuperarPage />, disposicion: "acceso", acceso: "anonima" },
    { path: "/restablecer", element: <RestablecerPage />, disposicion: "acceso", acceso: "anonima" },
    { path: "/verificar-correo", element: <VerificarCorreoPage />, disposicion: "acceso", acceso: "publica" },
  ],
  menu: [
    { to: "/iniciar-sesion", icono: "bi-box-arrow-in-right", texto: "Iniciar sesión", visible: "anonimo", grupo: 1, orden: 10 },
    { to: "/registro", icono: "bi-person-plus", texto: "Crear cuenta", visible: "anonimo", grupo: 1, orden: 20 },
  ],
};
