import { useEffect, useRef, useState } from "react";

// Cuenta regresiva a partir de los segundos que informo el servidor al responder. `origen` es el objeto recibido:
// cada respuesta nueva reinicia la cuenta. Al llegar a cero avisa para volver a consultar, porque el estado real lo
// decide el servidor.
export function useCuentaRegresiva(
  origen: object | null,
  segundos: number,
  abierta: boolean,
  alTerminar: () => void,
): number {
  const [restantes, setRestantes] = useState(0);
  const terminar = useRef(alTerminar);
  terminar.current = alTerminar;

  useEffect(() => {
    if (!origen || !abierta) {
      setRestantes(0);
      return;
    }
    if (segundos <= 0) {
      // Abierta pero sin tiempo informado: se vuelve a consultar para que el servidor confirme el estado.
      setRestantes(0);
      const reintento = setTimeout(() => terminar.current(), 1500);
      return () => clearTimeout(reintento);
    }
    const fin = Date.now() + segundos * 1000;
    setRestantes(segundos);
    const reloj = setInterval(() => {
      const r = Math.max(0, Math.ceil((fin - Date.now()) / 1000));
      setRestantes(r);
      if (r === 0) {
        clearInterval(reloj);
        terminar.current();
      }
    }, 1000);
    return () => clearInterval(reloj);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [origen]);

  return restantes;
}

export const formatoCuenta = (segundos: number): string =>
  `${String(Math.floor(segundos / 60)).padStart(2, "0")}:${String(segundos % 60).padStart(2, "0")}`;
