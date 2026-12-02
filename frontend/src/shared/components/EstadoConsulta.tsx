import type { ReactNode } from "react";
import { MensajeError } from "./MensajeError";

interface Props {
  cargando: boolean;
  error: string | null | undefined;
  textoCarga: string;
  // Se muestra cuando la carga termino sin error y no hay nada que listar.
  vacio?: ReactNode;
}

// Estado comun de una consulta: texto de carga, mensaje de error o aviso de lista vacia.
export function EstadoConsulta({ cargando, error, textoCarga, vacio }: Props) {
  return (
    <>
      <div className="estado" aria-live="polite">{cargando ? textoCarga : !error && vacio}</div>
      <MensajeError texto={error} className="" />
    </>
  );
}
