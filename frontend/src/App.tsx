import { RouterProvider } from "react-router-dom";
import { AuthProvider } from "@/features/auth/AuthContext";
import { NotificacionesProvider } from "@/shared/notificaciones/NotificacionesContext";
import { router } from "./app/router";

export function App() {
  return (
    <NotificacionesProvider>
      <AuthProvider>
        <RouterProvider router={router} />
      </AuthProvider>
    </NotificacionesProvider>
  );
}
