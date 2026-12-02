import { useCallback, useRef, useState } from "react";
import { ApiError } from "@/shared/api/client";

// Estado comun de un envio a la API: indicador de carga y mensaje de error de la ultima accion.
export function useEnvio() {
  const envioEnCurso = useRef(false);
  const [cargando, setCargando] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const ejecutar = useCallback(async <T,>(tarea: () => Promise<T>): Promise<T | undefined> => {
    if (envioEnCurso.current) return undefined;
    envioEnCurso.current = true;
    setError(null);
    setCargando(true);
    try {
      return await tarea();
    } catch (e) {
      setError(e instanceof ApiError ? e.message : "Algo salió mal. Inténtalo de nuevo.");
      return undefined;
    } finally {
      envioEnCurso.current = false;
      setCargando(false);
    }
  }, []);

  return { cargando, error, setError, ejecutar };
}
