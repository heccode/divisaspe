import { useCallback, useEffect, useRef, useState } from "react";
import { ApiError } from "@/shared/api/client";

export function useConsulta<T>(consulta: () => Promise<T>, activo = true, clave?: string) {
  const [datos, guardarDatos] = useState<T | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [cargando, setCargando] = useState(activo);
  const ultima = useRef(consulta);
  const secuencia = useRef(0);
  ultima.current = consulta;

  const recargar = useCallback(async () => {
    const solicitud = ++secuencia.current;
    setCargando(true);
    setError(null);
    try {
      const resultado = await ultima.current();
      if (solicitud === secuencia.current) guardarDatos(resultado);
    } catch (e) {
      if (solicitud === secuencia.current) {
        setError(e instanceof ApiError ? e.message : "Algo salió mal. Inténtalo de nuevo.");
      }
    } finally {
      if (solicitud === secuencia.current) setCargando(false);
    }
  }, []);

  const setDatos = useCallback((valor: T | null) => {
    secuencia.current++;
    guardarDatos(valor);
    setError(null);
    setCargando(false);
  }, []);

  useEffect(() => {
    setDatos(null);
    if (activo) void recargar();
    return () => { secuencia.current++; };
  }, [activo, clave, recargar, setDatos]);

  return { datos, setDatos, error, cargando, recargar };
}
