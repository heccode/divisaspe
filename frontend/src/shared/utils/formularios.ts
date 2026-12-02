import type { FieldErrors, FieldValues } from "react-hook-form";

// Los formularios muestran un solo aviso a la vez: el del primer campo con error.
export function primerError<T extends FieldValues>(errores: FieldErrors<T>): string {
  for (const campo of Object.values(errores)) {
    const mensaje = (campo as { message?: unknown } | undefined)?.message;
    if (typeof mensaje === "string" && mensaje) return mensaje;
  }
  return "Revisa los datos del formulario.";
}
