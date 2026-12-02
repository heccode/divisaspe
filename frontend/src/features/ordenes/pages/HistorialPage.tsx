import { Link } from "react-router-dom";
import { useAuth } from "@/features/auth/AuthContext";
import { EstadoConsulta, PanelListado, Tabla, type Columna } from "@/shared/components";
import { dinero, fechaOperacion } from "@/shared/utils/format";
import { useConsulta } from "@/shared/utils/useConsulta";
import { ordenesApi } from "../api";
import type { Operacion } from "../types";

const COLUMNAS: Columna<Operacion>[] = [
  { titulo: "Fecha", celda: (o) => fechaOperacion(o.fechaOperacion) },
  { titulo: "Monto", celda: (o) => `${dinero(o.monto)} ${o.monedaOrigen}` },
  { titulo: "Tipo de cambio", celda: (o) => o.tipoCambioAplicado },
  { titulo: "Resultado", destacado: true, celda: (o) => `${dinero(o.resultado)} ${o.monedaDestino}` },
  {
    titulo: "Origen",
    celda: (o) =>
      o.ordenId ? (
        <span className="acciones-fila">
          <Link to={`/ordenes/${encodeURIComponent(o.ordenId)}`}>Orden</Link>
          <Link to={`/ordenes/${encodeURIComponent(o.ordenId)}/comprobante`}>Comprobante</Link>
        </span>
      ) : "Conversión",
  },
];

export function HistorialPage() {
  const { usuario } = useAuth();
  const { datos: operaciones, error, cargando, recargar } = useConsulta(
    () => ordenesApi.historial(usuario!.id),
    usuario !== null,
  );

  return (
    <PanelListado
      icono="bi-clock-history"
      id="t-hist"
      titulo="Mi historial"
      descripcion="Tus conversiones guardadas y órdenes completadas, de la más reciente a la más antigua."
      cargando={cargando}
      onActualizar={() => void recargar()}
    >
      <EstadoConsulta
        cargando={cargando}
        error={error}
        textoCarga="Cargando tu historial..."
        vacio={operaciones?.length === 0 && <>Todavía no tienes operaciones. <Link to="/">Ir a convertir</Link></>}
      />
      {!cargando && operaciones && operaciones.length > 0 && (
        <Tabla filas={operaciones} columnas={COLUMNAS} clave={(o) => o.id} />
      )}
    </PanelListado>
  );
}
