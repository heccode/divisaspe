import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState, type ReactNode } from "react";
import { ApiError, almacenToken, registrarManejadorSesionInvalida } from "@/shared/api/client";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import type { Usuario } from "@/features/usuarios/types";
import { authApi } from "./api";
import type { LoginRequest, RegistroRequest } from "./types";

const CLAVE_USUARIO = "divisape.usuario";

interface AuthValor {
  usuario: Usuario | null;
  iniciarSesion: (datos: LoginRequest) => Promise<Usuario>;
  registrar: (datos: RegistroRequest) => Promise<Usuario>;
  cerrarSesion: () => Promise<void>;
  actualizarUsuario: (usuario: Usuario) => void;
}

const AuthContext = createContext<AuthValor | null>(null);

function usuarioGuardado(): Usuario | null {
  try {
    const crudo = localStorage.getItem(CLAVE_USUARIO);
    return almacenToken.leer() && crudo ? (JSON.parse(crudo) as Usuario) : null;
  } catch {
    return null;
  }
}

function persistirUsuario(usuario: Usuario | null): void {
  try {
    if (usuario) localStorage.setItem(CLAVE_USUARIO, JSON.stringify(usuario));
    else localStorage.removeItem(CLAVE_USUARIO);
  } catch {
    // Sin almacenamiento disponible la sesion dura solo mientras la pestana siga abierta.
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const { toast } = useNotificaciones();
  const [usuario, setUsuario] = useState<Usuario | null>(usuarioGuardado);
  const cerrando = useRef(false);

  const limpiar = useCallback(() => {
    almacenToken.borrar();
    persistirUsuario(null);
    setUsuario(null);
  }, []);

  const actualizarUsuario = useCallback((u: Usuario) => {
    persistirUsuario(u);
    setUsuario(u);
  }, []);

  const abrirSesion = useCallback(
    (r: { token: string; usuario: Usuario }) => {
      almacenToken.guardar(r.token);
      actualizarUsuario(r.usuario);
      return r.usuario;
    },
    [actualizarUsuario],
  );

  useEffect(() => {
    registrarManejadorSesionInvalida(() => {
      if (cerrando.current) return;
      limpiar();
      toast("Tu sesión expiró. Inicia sesión de nuevo.", true);
    });
    return () => registrarManejadorSesionInvalida(null);
  }, [limpiar, toast]);

  // Al abrir la aplicacion se confirma con el servidor que la sesion guardada sigue vigente.
  useEffect(() => {
    const token = almacenToken.leer();
    if (!token) return;
    let vigente = true;
    authApi
      .yo()
      .then((actual) => {
        if (vigente && almacenToken.leer() === token) actualizarUsuario(actual);
      })
      .catch((e: unknown) => {
        if (vigente && almacenToken.leer() === token && e instanceof ApiError && e.status === 404) limpiar();
      });
    return () => { vigente = false; };
  }, [actualizarUsuario, limpiar]);

  const iniciarSesion = useCallback((datos: LoginRequest) => authApi.login(datos).then(abrirSesion), [abrirSesion]);
  const registrar = useCallback((datos: RegistroRequest) => authApi.registro(datos).then(abrirSesion), [abrirSesion]);

  const cerrarSesion = useCallback(async () => {
    cerrando.current = true;
    try {
      // Se invalida el token en el servidor; si falla, igual se descarta localmente.
      await authApi.logout();
    } catch {
      // Sin conexion o token ya vencido: la sesion local se cierra de todos modos.
    } finally {
      cerrando.current = false;
      limpiar();
    }
  }, [limpiar]);

  const valor = useMemo(
    () => ({ usuario, iniciarSesion, registrar, cerrarSesion, actualizarUsuario }),
    [usuario, iniciarSesion, registrar, cerrarSesion, actualizarUsuario],
  );
  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthValor {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth requiere AuthProvider");
  return ctx;
}
