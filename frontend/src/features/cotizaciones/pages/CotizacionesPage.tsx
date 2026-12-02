import { Link } from "react-router-dom";
import { useAuth } from "@/features/auth/AuthContext";
import { EstadoConsulta, PanelListado, Tabla, type Columna } from "@/shared/components";
import { dinero, fechaOperacion } from "@/shared/utils/format";
import { useConsulta } from "@/shared/utils/useConsulta";
import { cotizacionesApi } from "../api";
import { EstadoBadge } from "../components/EstadoBadge";
import type { CotizacionEmitida } from "../types";

const COLUMNAS: Columna<CotizacionEmitida>[] = [
  { titulo: "Emitida", celda: (c) => fechaOperacion(c.fechaEmision) },
  { titulo: "Importe", celda: (c) => `${dinero(c.importeOrigen)} ${c.monedaOrigen}` },
  { titulo: "Recibes", destacado: true, celda: (c) => `${dinero(c.importeFinal)} ${c.monedaDestino}` },
  { titulo: "Tasa", celda: (c) => c.tasaOfrecida.toFixed(3) },
  { titulo: "Estado", celda: (c) => <EstadoBadge estado={c.estado} /> },
  { titulo: "", celda: (c) => <Link to={`/cotizaciones/${c.id}`}>Ver</Link> },
];

export function CotizacionesPage() {
  const { usuario } = useAuth();
  const { datos: cotizaciones, error, cargando, recargar } = useConsulta(
    () => cotizacionesApi.listar(usuario!.id),
    usuario !== null,
  );

  return (
    <PanelListado
      icono="bi-receipt"
      id="t-cotizaciones"
      titulo="Mis cotizaciones"
      descripcion="Las últimas cotizaciones que generaste, de la más reciente a la más antigua."
      cargando={cargando}
      onActualizar={() => void recargar()}
    >
      <EstadoConsulta
        cargando={cargando}
        error={error}
        textoCarga="Cargando tus cotizaciones..."
        vacio={cotizaciones?.length === 0 && (
          <>Todavía no generaste ninguna cotización. Ve a <Link to="/">convertir</Link>, pide la oferta de DivisaPE y genérala.</>
        )}
      />
      {!cargando && cotizaciones && cotizaciones.length > 0 && (
        <Tabla filas={cotizaciones} columnas={COLUMNAS} clave={(c) => c.id} />
      )}
    </PanelListado>
  );
}
