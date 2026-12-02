import type { TasaVigente } from "../types";

export function AvisoFrescura({ tasa }: { tasa: Pick<TasaVigente, "origen" | "desactualizada" | "aviso"> }) {
  if (tasa.origen === "PROVEEDOR" && !tasa.desactualizada) return null;
  return (
    <div className="aviso-frescura" role="status">
      {tasa.origen === "ALMACENADA" && <span className="badge neutro">Dato guardado</span>}
      {tasa.desactualizada && <span className="badge aviso-badge">Desactualizado</span>}
      {tasa.aviso && <span>{tasa.aviso}</span>}
    </div>
  );
}
